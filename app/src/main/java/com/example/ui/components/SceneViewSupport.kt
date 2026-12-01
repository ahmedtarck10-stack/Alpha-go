package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.opengl.EGLContext
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.Choreographer
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLight
import com.example.ui.theme.TextSecondary
import com.google.android.filament.Camera
import com.google.android.filament.ColorGrading
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.Filament
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.Skybox
import com.google.android.filament.SwapChain
import com.google.android.filament.ToneMapper
import com.google.android.filament.View as FilamentView
import com.google.android.filament.Viewport
import com.google.android.filament.android.UiHelper
import io.github.sceneview.SceneView
import io.github.sceneview.loaders.EnvironmentLoader
import io.github.sceneview.loaders.MaterialLoader
import io.github.sceneview.loaders.ModelLoader
import io.github.sceneview.math.Position
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node
import kotlinx.coroutines.delay
import kotlinx.coroutines.yield
import java.nio.ByteBuffer
import java.util.WeakHashMap

private const val TAG = "SceneViewSupport"

@Volatile
private var cachedFilamentSupport: Boolean? = null

@Volatile
private var lastFilamentDisposeUptimeMs: Long = 0L

@Volatile
private var sharedFilamentResourcesInstance: SharedFilamentResources? = null

private val nodeOwnerSceneMap = WeakHashMap<Node, Any>()

/**
 * Ensures loaded `.glb` materials render cleanly without back-face holes, frustum-culling
 * glitches during skeletal animations, or dark-metallic over-darkening.
 */
private fun hardenCharacterNodeMaterials(node: ModelNode) {
    runCatching { node.isShadowCaster = false }
    runCatching { node.isShadowReceiver = false }
    runCatching { node.setCulling(false) }
    runCatching {
        node.materialInstances.flatten().forEach { matInst ->
            runCatching { matInst.setDoubleSided(true) }
            runCatching { matInst.setParameter("metallicFactor", 0.0f) }
        }
    }
}

/**
 * Process-scoped shared Filament Engine & Loaders.
 *
 * Keeping the core `Engine` and `ModelLoader` alive across screen switches prevents
 * teardown panics and makes switching between Home and Live Call instantaneous.
 */
class SharedFilamentResources(
    val eglContext: EGLContext,
    val engine: Engine,
    val modelLoader: ModelLoader,
    val materialLoader: MaterialLoader,
    val environmentLoader: EnvironmentLoader,
    val blackSkybox: Skybox,
    val stageSkybox: Skybox
) {
    private val cachedNodes = LinkedHashMap<String, ModelNode>()

    fun getOrLoadAssetNode(
        assetPath: String,
        initialScale: Float,
        slotKey: String = "default"
    ): ModelNode? {
        val cacheKey = "$slotKey:asset:$assetPath"
        cachedNodes[cacheKey]?.let { existing ->
            hardenCharacterNodeMaterials(existing)
            return existing
        }
        return try {
            val instance = modelLoader.createModelInstance(assetFileLocation = assetPath)
            val node = ModelNode(
                modelInstance = instance,
                scaleToUnits = initialScale
            )
            hardenCharacterNodeMaterials(node)
            if (node.animationCount > 0) {
                runCatching { node.playAnimation(0, loop = true) }
            }
            cachedNodes[cacheKey] = node
            node
        } catch (t: Throwable) {
            Log.w(TAG, "Could not load 3D asset '$assetPath': ${t.message}")
            null
        }
    }

    fun getOrLoadCustomBufferNode(
        customPath: String,
        lastModified: Long,
        byteBuffer: ByteBuffer,
        initialScale: Float,
        slotKey: String = "default"
    ): ModelNode? {
        val cacheKey = "$slotKey:file:$customPath@$lastModified"
        cachedNodes[cacheKey]?.let { existing ->
            hardenCharacterNodeMaterials(existing)
            return existing
        }
        return try {
            val instance = modelLoader.createModelInstance(byteBuffer)
            val node = ModelNode(
                modelInstance = instance,
                scaleToUnits = initialScale
            )
            hardenCharacterNodeMaterials(node)
            if (node.animationCount > 0) {
                runCatching { node.playAnimation(0, loop = true) }
            }
            cachedNodes[cacheKey] = node
            node
        } catch (t: Throwable) {
            Log.w(TAG, "Could not load custom .glb '$customPath': ${t.message}")
            null
        }
    }
}

@Synchronized
fun getOrCreateSharedFilamentResources(context: Context): SharedFilamentResources? {
    if (!isFilament3DSupported(context)) return null
    sharedFilamentResourcesInstance?.let { return it }

    return try {
        val appContext = context.applicationContext
        val eglContext = SceneView.createEglContext()
        val engine = SceneView.createEngine(eglContext)
        val modelLoader = SceneView.createModelLoader(engine, appContext)
        val materialLoader = SceneView.createMaterialLoader(engine, appContext)
        val environmentLoader = SceneView.createEnvironmentLoader(engine, appContext)
        val blackSkybox = Skybox.Builder()
            .color(0f, 0f, 0f, 1f)
            .build(engine)
        val stageSkybox = Skybox.Builder()
            .color(0.114f, 0.063f, 0.188f, 1f)
            .build(engine)

        SharedFilamentResources(
            eglContext = eglContext,
            engine = engine,
            modelLoader = modelLoader,
            materialLoader = materialLoader,
            environmentLoader = environmentLoader,
            blackSkybox = blackSkybox,
            stageSkybox = stageSkybox
        ).also { created ->
            sharedFilamentResourcesInstance = created
        }
    } catch (t: Throwable) {
        Log.e(TAG, "Failed initializing shared Filament resources; falling back to 2D view: ${t.message}")
        cachedFilamentSupport = false
        null
    }
}

private class SafeSceneViewHost(context: Context) : FrameLayout(context) {
    var sceneView: SceneView? = null
    var textureHost: SafeTextureFilamentHost? = null
}

/**
 * Lightweight, Compose-friendly `TextureView` Filament stage that composites cleanly with
 * true alpha transparency inside Jetpack Compose hierarchies (zero SurfaceView z-order punching
 * or overlapping screens, plus warm studio lighting and `ToneMapper.Generic()` true-color output).
 */
private class SafeTextureFilamentHost(
    context: Context,
    private val engine: Engine
) : TextureView(context) {

    private val uiHelper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK)
    private val renderer: Renderer = engine.createRenderer()
    private val filamentView: FilamentView = engine.createView()
    private val scene: Scene = engine.createScene()
    private val cameraEntity: Int = EntityManager.get().create()
    private val camera: Camera = engine.createCamera(cameraEntity)
    private val keyLightEntity: Int = EntityManager.get().create()
    private val fillLightEntity: Int = EntityManager.get().create()
    private val indirectLight: IndirectLight
    private val colorGrading: ColorGrading

    private var swapChain: SwapChain? = null
    private var attachedNodes: List<Node> = emptyList()
    private var attachedEntities: IntArray = IntArray(0)
    private var currentCameraPos: Position = Position(0f, 0f, 1.50f)
    private var isPaused: Boolean = false
    private var isDestroyed: Boolean = false
    private var isLoopRunning: Boolean = false

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (isDestroyed || isPaused) {
                isLoopRunning = false
                return
            }
            Choreographer.getInstance().postFrameCallback(this)

            try {
                for (node in attachedNodes) {
                    runCatching { node.onFrame(frameTimeNanos) }
                }
                val sc = swapChain ?: return
                if (uiHelper.isReadyToRender && renderer.beginFrame(sc, frameTimeNanos)) {
                    renderer.render(filamentView)
                    renderer.endFrame()
                }
            } catch (t: Throwable) {
                Log.w(TAG, "TextureFilament frame notice: ${t.message}")
            }
        }
    }

    init {
        isOpaque = false
        uiHelper.isOpaque = false

        colorGrading = ColorGrading.Builder()
            .toneMapper(ToneMapper.Generic())
            .contrast(1.03f)
            .saturation(1.06f)
            .build(engine)

        filamentView.scene = scene
        filamentView.camera = camera
        filamentView.blendMode = FilamentView.BlendMode.TRANSLUCENT
        filamentView.isPostProcessingEnabled = true
        filamentView.colorGrading = colorGrading
        filamentView.setShadowingEnabled(false)

        renderer.clearOptions = renderer.clearOptions.apply {
            clear = true
            clearColor = floatArrayOf(0f, 0f, 0f, 0f)
        }

        // Neutral warm 3-band spherical harmonics ambient IBL for natural bright skin & clothing tones
        val shIrradiance = floatArrayOf(
            0.88f, 0.86f, 0.90f,
            0.00f, 0.14f, 0.16f,
            0.04f, 0.04f, 0.06f,
            -0.04f, -0.02f, 0.00f,
            0.00f, 0.00f, 0.00f,
            0.00f, 0.02f, 0.02f,
            0.02f, 0.02f, 0.02f,
            0.00f, 0.00f, 0.00f,
            0.02f, 0.02f, 0.02f
        )
        indirectLight = IndirectLight.Builder()
            .irradiance(3, shIrradiance)
            .intensity(28_000f)
            .build(engine)
        scene.indirectLight = indirectLight

        // Warm front-top key light
        LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .color(1.0f, 0.97f, 0.92f)
            .intensity(46_000f)
            .direction(0.22f, -0.32f, -0.92f)
            .castShadows(false)
            .build(engine, keyLightEntity)
        scene.addEntity(keyLightEntity)

        // Soft front-side fill light
        LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .color(0.92f, 0.95f, 1.0f)
            .intensity(24_000f)
            .direction(-0.55f, 0.15f, -0.82f)
            .castShadows(false)
            .build(engine, fillLightEntity)
        scene.addEntity(fillLightEntity)

        camera.setExposure(16.0f, 1.0f / 125.0f, 100.0f)
        updateCameraPosition(currentCameraPos)

        uiHelper.renderCallback = object : UiHelper.RendererCallback {
            override fun onNativeWindowChanged(surface: Surface) {
                swapChain?.let { old ->
                    runCatching { engine.destroySwapChain(old) }
                    swapChain = null
                }
                if (!isDestroyed) {
                    runCatching {
                        swapChain = engine.createSwapChain(surface, uiHelper.swapChainFlags)
                    }.onFailure { err ->
                        Log.w(TAG, "createSwapChain warning: ${err.message}")
                    }
                    ensureLoopRunning()
                }
            }

            override fun onDetachedFromSurface() {
                swapChain?.let { old ->
                    runCatching { engine.destroySwapChain(old) }
                    swapChain = null
                }
                runCatching { engine.flushAndWait() }
            }

            override fun onResized(width: Int, height: Int) {
                val safeW = width.coerceAtLeast(1)
                val safeH = height.coerceAtLeast(1)
                filamentView.viewport = Viewport(0, 0, safeW, safeH)
                val aspect = safeW.toDouble() / safeH.toDouble()
                camera.setProjection(42.0, aspect, 0.05, 100.0, Camera.Fov.VERTICAL)
            }
        }
        uiHelper.attachTo(this)
    }

    fun updateCameraPosition(pos: Position) {
        currentCameraPos = pos
        camera.lookAt(
            pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble(),
            0.0, 0.0, 0.0,
            0.0, 1.0, 0.0
        )
    }

    fun setSuppressed(suppressed: Boolean) {
        isPaused = suppressed
        val targetVis = if (suppressed) View.INVISIBLE else View.VISIBLE
        if (visibility != targetVis) visibility = targetVis
        if (suppressed) {
            stopLoop()
        } else {
            ensureLoopRunning()
        }
    }

    fun setChildNodesList(nodes: List<Node>) {
        if (attachedNodes == nodes) return

        // Detach from any previous scene owner cleanly
        for (node in nodes) {
            val prevOwner = nodeOwnerSceneMap[node]
            if (prevOwner != null && prevOwner !== this) {
                when (prevOwner) {
                    is SceneView -> runCatching { prevOwner.removeChildNode(node) }
                    is SafeTextureFilamentHost -> runCatching { prevOwner.detachNode(node) }
                }
            }
            nodeOwnerSceneMap[node] = this
        }

        if (attachedEntities.isNotEmpty()) {
            runCatching { scene.removeEntities(attachedEntities) }
            attachedEntities = IntArray(0)
        }
        attachedNodes = nodes

        val collected = buildList {
            for (node in nodes) {
                if (node.entity != 0) add(node.entity)
                node.childNodes.forEach { if (it.entity != 0) add(it.entity) }
                if (node is ModelNode) {
                    node.renderableNodes.forEach { if (it.entity != 0) add(it.entity) }
                    runCatching { addAll(node.modelInstance.asset.entities.toList()) }
                }
            }
        }.distinct().filter { it != 0 }.toIntArray()

        attachedEntities = collected
        if (collected.isNotEmpty()) {
            runCatching { scene.addEntities(collected) }
        }
    }

    private fun detachNode(node: Node) {
        if (node !in attachedNodes) return
        val remaining = attachedNodes.filter { it !== node }
        setChildNodesList(remaining)
    }

    private fun ensureLoopRunning() {
        if (!isDestroyed && !isPaused && !isLoopRunning && isAttachedToWindow) {
            isLoopRunning = true
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    private fun stopLoop() {
        if (isLoopRunning) {
            isLoopRunning = false
            Choreographer.getInstance().removeFrameCallback(frameCallback)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        ensureLoopRunning()
    }

    override fun onDetachedFromWindow() {
        stopLoop()
        super.onDetachedFromWindow()
    }

    fun release() {
        if (isDestroyed) return
        isDestroyed = true
        stopLoop()

        if (attachedEntities.isNotEmpty()) {
            runCatching { scene.removeEntities(attachedEntities) }
            attachedEntities = IntArray(0)
        }
        for (node in attachedNodes) {
            if (nodeOwnerSceneMap[node] === this) {
                nodeOwnerSceneMap.remove(node)
            }
        }
        attachedNodes = emptyList()

        runCatching { uiHelper.detach() }
        swapChain?.let { old ->
            runCatching { engine.destroySwapChain(old) }
            swapChain = null
        }
        runCatching { scene.removeEntity(keyLightEntity) }
        runCatching { scene.removeEntity(fillLightEntity) }
        runCatching { engine.destroyEntity(keyLightEntity) }
        runCatching { engine.destroyEntity(fillLightEntity) }
        runCatching { EntityManager.get().destroy(keyLightEntity) }
        runCatching { EntityManager.get().destroy(fillLightEntity) }
        runCatching { engine.destroyCameraComponent(cameraEntity) }
        runCatching { EntityManager.get().destroy(cameraEntity) }
        runCatching { engine.destroyIndirectLight(indirectLight) }
        runCatching { engine.destroyColorGrading(colorGrading) }
        runCatching { engine.destroyView(filamentView) }
        runCatching { engine.destroyScene(scene) }
        runCatching { engine.destroyRenderer(renderer) }
    }
}

/**
 * Lifecycle-safe Compose wrapper around Filament backed by [SharedFilamentResources].
 *
 * Uses a `TextureView` (`SafeTextureFilamentHost`) for `transparentBackground = true` so the 3D
 * character composites natively inside Compose layers without SurfaceView overlap glitches,
 * and falls back cleanly to `SceneView` for opaque skybox stages.
 */
@Composable
fun SafeFilamentScene(
    modifier: Modifier = Modifier,
    shared: SharedFilamentResources,
    childNodes: List<Node>,
    pureBlackBackground: Boolean = false,
    useStageSkybox: Boolean = false,
    transparentBackground: Boolean = false,
    suppressOverlay: Boolean = false,
    cameraPosition: Position = Position(0f, 0f, 1.50f)
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            SafeSceneViewHost(ctx).apply {
                try {
                    if (transparentBackground) {
                        val texHost = SafeTextureFilamentHost(ctx, shared.engine).apply {
                            updateCameraPosition(cameraPosition)
                            setSuppressed(suppressOverlay)
                            setChildNodesList(childNodes)
                        }
                        textureHost = texHost
                        addView(
                            texHost,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    } else {
                        val sv = SceneView(
                            ctx,
                            null,
                            0,
                            0,
                            shared.engine,
                            shared.modelLoader,
                            shared.materialLoader,
                            shared.environmentLoader,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            true
                        ).apply {
                            cameraManipulator = null
                            onTouchEvent = { _, _ -> false }
                            cameraNode.position = cameraPosition
                            if (pureBlackBackground) {
                                skybox = shared.blackSkybox
                            } else if (useStageSkybox) {
                                skybox = shared.stageSkybox
                            }
                            visibility = if (suppressOverlay) View.INVISIBLE else View.VISIBLE
                        }
                        sceneView = sv
                        addView(
                            sv,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                } catch (t: Throwable) {
                    Log.e(TAG, "3D surface creation failed safely: ${t.message}")
                }
            }
        },
        update = { host ->
            val texHost = host.textureHost
            if (texHost != null) {
                try {
                    texHost.setSuppressed(suppressOverlay)
                    texHost.updateCameraPosition(cameraPosition)
                    texHost.setChildNodesList(childNodes)
                } catch (t: Throwable) {
                    Log.w(TAG, "SafeTextureFilament update warning: ${t.message}")
                }
                return@AndroidView
            }

            val sv = host.sceneView ?: return@AndroidView
            try {
                val targetVis = if (suppressOverlay) View.INVISIBLE else View.VISIBLE
                if (sv.visibility != targetVis) {
                    sv.visibility = targetVis
                }
                if (sv.cameraNode.position != cameraPosition) {
                    sv.cameraNode.position = cameraPosition
                }
                if (sv.childNodes != childNodes) {
                    for (node in childNodes) {
                        val previousOwner = nodeOwnerSceneMap[node]
                        if (previousOwner != null && previousOwner !== sv) {
                            when (previousOwner) {
                                is SceneView -> runCatching { previousOwner.removeChildNode(node) }
                                is SafeTextureFilamentHost -> {} // handled when detached
                            }
                        }
                        nodeOwnerSceneMap[node] = sv
                    }
                    sv.childNodes = childNodes
                }
            } catch (t: Throwable) {
                Log.w(TAG, "SafeFilamentScene update warning: ${t.message}")
            }
        },
        onRelease = { host ->
            val texHost = host.textureHost
            host.textureHost = null
            if (texHost != null) {
                runCatching { host.removeAllViews() }
                runCatching { texHost.release() }
                markFilamentEngineDisposed()
                return@AndroidView
            }

            val sv = host.sceneView
            host.sceneView = null
            if (sv != null) {
                runCatching {
                    val attached = sv.childNodes.toList()
                    sv.clearChildNodes()
                    for (node in attached) {
                        if (nodeOwnerSceneMap[node] === sv) {
                            nodeOwnerSceneMap.remove(node)
                        }
                    }
                }
                runCatching { host.removeAllViews() }
                runCatching { sv.destroy() }
                markFilamentEngineDisposed()
            }
        }
    )
}

fun markFilamentEngineDisposed() {
    lastFilamentDisposeUptimeMs = SystemClock.uptimeMillis()
}

suspend fun awaitSafeFilamentEngineMount(minCooldownMs: Long = 100L) {
    yield()
    val lastDispose = lastFilamentDisposeUptimeMs
    if (lastDispose > 0L) {
        val elapsed = SystemClock.uptimeMillis() - lastDispose
        if (elapsed in 0L until minCooldownMs) {
            delay(minCooldownMs - elapsed)
        }
    }
}

/**
 * Safely applies morph target weights only on Filament renderable entities that actually
 * declare morph targets (`getMorphTargetCount > 0`). Calling `setMorphWeights` on static
 * `.glb` meshes with 0 morph targets triggers an uncatchable native C++ `SIGABRT` panic.
 */
fun safeApplyMorphWeights(engine: Engine, node: ModelNode, weights: FloatArray) {
    if (weights.isEmpty()) return
    try {
        val rm = engine.renderableManager
        val entities = buildList {
            add(node.entity)
            node.renderableNodes.forEach { add(it.entity) }
            runCatching { addAll(node.modelInstance.asset.entities.toList()) }
        }.distinct()
        for (entity in entities) {
            if (entity == 0 || !rm.hasComponent(entity)) continue
            val inst = rm.getInstance(entity)
            if (inst == 0) continue
            val count = rm.getMorphTargetCount(inst)
            if (count > 0) {
                val safeWeights = if (weights.size <= count) weights else weights.copyOf(count)
                rm.setMorphWeights(inst, safeWeights, 0)
            }
        }
    } catch (_: Throwable) {
    }
}

/**
 * Stops any previously active skeletal animations on [node] and starts [animIndex]
 * cleanly so tracks from different clips never fight each other.
 */
fun playExclusiveAnimation(
    node: ModelNode,
    animIndex: Int,
    speed: Float = 1.0f,
    loop: Boolean = true
) {
    try {
        val count = node.animationCount
        if (count <= 0) return
        val clamped = animIndex.coerceIn(0, count - 1)
        val currentlyPlaying = node.playingAnimations.keys.toList()
        for (idx in currentlyPlaying) {
            runCatching { node.stopAnimation(idx) }
        }
        node.playAnimation(clamped, speed.coerceIn(0.25f, 2.5f), loop)
    } catch (t: Throwable) {
        Log.w(TAG, "Failed playing animation #$animIndex: ${t.message}")
    }
}

fun isRobolectricRuntime(): Boolean {
    return Build.FINGERPRINT.equals("robolectric", ignoreCase = true) ||
        runCatching {
            Class.forName("org.robolectric.Robolectric")
            true
        }.getOrDefault(false)
}

/**
 * Safely verifies whether native Filament + OpenGL ES 3.0+ 3D rendering is supported
 * on the current runtime before initializing Filament.
 */
fun isFilament3DSupported(context: Context): Boolean {
    cachedFilamentSupport?.let { return it }

    val supported = try {
        if (isRobolectricRuntime()) {
            false
        } else {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val glEsVersion = activityManager?.deviceConfigurationInfo?.reqGlEsVersion ?: 0
            if (glEsVersion < 0x00030000) {
                Log.w(TAG, "Device OpenGL ES version (0x${glEsVersion.toString(16)}) < 3.0; using 2D royal fallback.")
                false
            } else {
                Filament.init()
                true
            }
        }
    } catch (t: Throwable) {
        Log.w(TAG, "Native Filament 3D engine unavailable (${t.javaClass.simpleName}: ${t.message}); using 2D royal fallback.")
        false
    }

    cachedFilamentSupport = supported
    return supported
}

@Composable
fun Pharaonic3DFallbackEmblem(
    modifier: Modifier = Modifier,
    appLanguage: AppLanguage = AppLanguage.ARABIC,
    titleOverride: String? = null,
    pureBlackBackground: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (pureBlackBackground) Modifier.background(Color.Black) else Modifier)
            .testTag("pharaonic_3d_fallback"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                RoyalGold.copy(alpha = 0.28f),
                                if (pureBlackBackground) Color.Black else Color(0xFF0A1428),
                                Color.Transparent
                            )
                        )
                    )
                    .border(2.dp, RoyalGold.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.alpha_go_logo),
                    contentDescription = if (appLanguage == AppLanguage.ARABIC) "ألفا جو" else "Alpha Go",
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = titleOverride ?: if (appLanguage == AppLanguage.ARABIC) "ألفا جو" else "Alpha Go",
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = RoyalGoldLight,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (appLanguage == AppLanguage.ARABIC) "النموذج التفاعلي الثلاثي الأبعاد (.GLB)" else "Interactive 3D Model (.GLB)",
                fontFamily = AmiriFontFamily,
                fontSize = 11.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
