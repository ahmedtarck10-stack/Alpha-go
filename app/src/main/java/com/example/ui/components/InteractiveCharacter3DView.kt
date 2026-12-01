package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.CharacterAnimationEntry
import com.example.data.model.FacialExpressionProfile
import com.example.service.PhoneticLipSyncEngine
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldHighlight
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import io.github.sceneview.node.ModelNode
import kotlinx.coroutines.delay
import java.util.WeakHashMap
import kotlin.math.sin

private val characterNormalizedScaleCache = WeakHashMap<ModelNode, Float>()
private val characterCenterYCache = WeakHashMap<ModelNode, Float>()

/**
 * Interactive 3D Character Viewport rendering `models/sample_boy_rigged.glb` with all 159
 * skeletal animations, 20 phonetic facial morph targets (Arabic & English visemes, blink,
 * gaze, expression prosody), touch orbit rotation, zoom, and tap-to-react interactions.
 */
@Composable
fun InteractiveCharacter3DView(
    activeAnimation: CharacterAnimationEntry?,
    facialProfile: FacialExpressionProfile?,
    appLanguage: AppLanguage,
    speechLanguage: AppLanguage = appLanguage,
    playbackSpeed: Float = 1.0f,
    isSpeaking: Boolean = false,
    rmsDb: Float = 0f,
    spokenWord: String = "",
    spokenPhrase: String = "",
    transparentStage: Boolean = true,
    showControlBar: Boolean = false,
    suppressOverlay: Boolean = false,
    onTapCharacter: () -> Unit = {},
    onDoubleTapCharacter: () -> Unit = {},
    onOneShotFinished: () -> Unit = {},
    modifier: Modifier = Modifier,
    sceneSlot: String = "shared_alpha_go_character"
) {
    val context = LocalContext.current
    val sharedResources = remember(context) {
        if (isFilament3DSupported(context)) getOrCreateSharedFilamentResources(context) else null
    }
    var mount3DEngine by remember { mutableStateOf(false) }

    LaunchedEffect(sharedResources) {
        if (sharedResources != null) {
            awaitSafeFilamentEngineMount()
            mount3DEngine = true
        }
    }

    var userRotationY by remember { mutableFloatStateOf(0f) }
    var userRotationX by remember { mutableFloatStateOf(0f) }
    var zoomFactor by remember { mutableFloatStateOf(1.0f) }
    var autoRotate by remember { mutableStateOf(false) }
    var tapBurstCounter by remember { mutableIntStateOf(0) }

    val isArabic = appLanguage == AppLanguage.ARABIC

    // Subtle auto-orbit ticker when toggled on
    LaunchedEffect(autoRotate) {
        while (autoRotate) {
            userRotationY = (userRotationY + 0.9f) % 360f
            delay(33L)
        }
    }

    val stageModifier = if (transparentStage) {
        modifier.background(Color.Transparent)
    } else {
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF331B4D),
                        Color(0xFF1E1032),
                        Color(0xFF140A24)
                    )
                )
            )
            .border(1.2.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
    }

    Box(
        modifier = stageModifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        tapBurstCounter += 1
                        onTapCharacter()
                    },
                    onDoubleTap = {
                        userRotationY = 0f
                        userRotationX = 0f
                        zoomFactor = 1.0f
                        autoRotate = false
                        tapBurstCounter += 1
                        onDoubleTapCharacter()
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    autoRotate = false
                    userRotationY = (userRotationY + dragAmount.x * 0.55f) % 360f
                    userRotationX = (userRotationX + dragAmount.y * 0.18f).coerceIn(-16f, 20f)
                }
            }
            .testTag("interactive_character_3d_viewport")
    ) {
        if (sharedResources != null) {
            if (mount3DEngine) {
                CharacterFilamentViewport(
                    shared = sharedResources,
                    activeAnimation = activeAnimation,
                    facialProfile = facialProfile,
                    appLanguage = appLanguage,
                    speechLanguage = speechLanguage,
                    playbackSpeed = playbackSpeed,
                    isSpeaking = isSpeaking,
                    rmsDb = rmsDb,
                    spokenWord = spokenWord,
                    spokenPhrase = spokenPhrase,
                    transparentStage = transparentStage,
                    suppressOverlay = suppressOverlay,
                    userRotationY = userRotationY,
                    userRotationX = userRotationX,
                    zoomFactor = zoomFactor,
                    tapBurstCounter = tapBurstCounter,
                    onOneShotFinished = onOneShotFinished,
                    sceneSlot = sceneSlot
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(36.dp),
                        color = GoldAccent,
                        strokeWidth = 3.dp
                    )
                }
            }
        } else {
            InteractiveCharacterFallbackView(
                activeAnimation = activeAnimation,
                isArabic = isArabic,
                transparentStage = transparentStage,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Compact interactive stage controls (hidden by default when placed directly on primary background, preserved in code)
        if (showControlBar) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xBB190C29),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { zoomFactor = (zoomFactor - 0.14f).coerceAtLeast(0.65f) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("char_zoom_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = if (isArabic) "تصغير" else "Zoom Out",
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { zoomFactor = (zoomFactor + 0.14f).coerceAtMost(1.65f) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("char_zoom_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = if (isArabic) "تكبير" else "Zoom In",
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { autoRotate = !autoRotate },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("char_autorotate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Autorenew,
                            contentDescription = if (isArabic) "تدوير تلقائي" else "Auto Rotate",
                            tint = if (autoRotate) GoldHighlight else GoldAccent.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            userRotationY = 0f
                            userRotationX = 0f
                            zoomFactor = 1.0f
                            autoRotate = false
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("char_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = if (isArabic) "إعادة ضبط" else "Reset View",
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterFilamentViewport(
    shared: SharedFilamentResources,
    activeAnimation: CharacterAnimationEntry?,
    facialProfile: FacialExpressionProfile?,
    appLanguage: AppLanguage,
    speechLanguage: AppLanguage,
    playbackSpeed: Float,
    isSpeaking: Boolean,
    rmsDb: Float,
    spokenWord: String,
    spokenPhrase: String,
    transparentStage: Boolean,
    suppressOverlay: Boolean,
    userRotationY: Float,
    userRotationX: Float,
    zoomFactor: Float,
    tapBurstCounter: Int,
    onOneShotFinished: () -> Unit,
    sceneSlot: String
) {
    var modelNode by remember { mutableStateOf<ModelNode?>(null) }
    var normalizedBaseScale by remember { mutableFloatStateOf(0.76f) }
    var baseRotationY by remember { mutableFloatStateOf(0f) }
    var isStaticMorphAvatar by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }

    val latestFacialProfile by rememberUpdatedState(facialProfile)
    val latestIsSpeaking by rememberUpdatedState(isSpeaking)
    val latestRmsDb by rememberUpdatedState(rmsDb)
    val latestSpokenWord by rememberUpdatedState(spokenWord)
    val latestSpokenPhrase by rememberUpdatedState(spokenPhrase)
    val latestLanguage by rememberUpdatedState(speechLanguage)
    val morphFrameState = remember(modelNode) { PhoneticLipSyncEngine.MorphFrameState() }
    val context = LocalContext.current

    LaunchedEffect(tapBurstCounter) {
        if (tapBurstCounter > 0) {
            morphFrameState.winkBurstLeft = 0.28f
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            modelNode = null
        }
    }

    LaunchedEffect(sceneSlot) {
        isLoading = true
        loadFailed = false
        val availableModels = runCatching {
            context.assets.list("models")?.toSet().orEmpty()
        }.getOrDefault(emptySet())

        val resolved = if ("sample_boy_rigged.glb" in availableModels) {
            shared.getOrLoadAssetNode(
                assetPath = "models/sample_boy_rigged.glb",
                initialScale = 1.08f,
                slotKey = sceneSlot
            )
        } else {
            null
        }

        if (resolved != null) {
            val base = characterNormalizedScaleCache.getOrPut(resolved) {
                val rawHeight = runCatching { resolved.extents.y }.getOrDefault(1.80f).coerceAtLeast(0.5f)
                (1.08f / rawHeight).coerceIn(0.35f, 1.35f)
            }
            val centerY = characterCenterYCache.getOrPut(resolved) {
                runCatching { resolved.boundingBox.center[1] }.getOrDefault(0.90f)
            }
            val hasRiggedClips = resolved.animationCount > 0

            normalizedBaseScale = base
            baseRotationY = 0f
            isStaticMorphAvatar = !hasRiggedClips

            val targetScale = base * zoomFactor
            val centeredY = -(centerY * targetScale) - 0.01f
            runCatching {
                resolved.rotation = Rotation(x = userRotationX, y = userRotationY % 360f, z = 0f)
                resolved.position = Position(x = 0f, y = centeredY, z = 0f)
                resolved.scale = Scale(targetScale, targetScale, targetScale)
                if (hasRiggedClips) {
                    val targetIdx = activeAnimation?.glbIndex ?: 9
                    playExclusiveAnimation(
                        node = resolved,
                        animIndex = targetIdx,
                        speed = playbackSpeed,
                        loop = activeAnimation?.loop ?: true
                    )
                }
            }
            modelNode = resolved
        } else {
            loadFailed = true
        }
        isLoading = false
    }

    // Switch seamlessly among all 159 animations synced to Gemini speech & state when rigged clips exist
    LaunchedEffect(modelNode, activeAnimation?.glbIndex, playbackSpeed, isStaticMorphAvatar) {
        val node = modelNode ?: return@LaunchedEffect
        val anim = activeAnimation ?: return@LaunchedEffect
        if (!isStaticMorphAvatar && node.animationCount > 0) {
            playExclusiveAnimation(
                node = node,
                animIndex = anim.glbIndex,
                speed = playbackSpeed,
                loop = anim.loop
            )
        }
        if (!anim.loop) {
            val waitMs = ((anim.defaultDuration / playbackSpeed.coerceAtLeast(0.5f)) * 1000f)
                .toLong()
                .coerceIn(700L, 6000L)
            delay(waitMs)
            onOneShotFinished()
        }
    }

    // Apply user rotation, zoom, and vertical centering so head and feet stay fully visible
    LaunchedEffect(modelNode, baseRotationY, userRotationY, userRotationX, zoomFactor, normalizedBaseScale) {
        val node = modelNode ?: return@LaunchedEffect
        val targetScale = normalizedBaseScale * zoomFactor
        val centerY = characterCenterYCache.getOrPut(node) {
            runCatching { node.boundingBox.center[1] }.getOrDefault(0.90f)
        }
        val centeredY = -(centerY * targetScale) - 0.01f
        runCatching {
            node.rotation = Rotation(x = userRotationX, y = (baseRotationY + userRotationY) % 360f, z = 0f)
            node.position = Position(x = 0f, y = centeredY, z = 0f)
            node.scale = Scale(targetScale, targetScale, targetScale)
        }
    }

    // Continuous 30fps Phonetic Lip-Sync, Facial Prosody & Breathing Motion Loop
    LaunchedEffect(modelNode, isStaticMorphAvatar, baseRotationY, userRotationY, userRotationX) {
        val node = modelNode ?: return@LaunchedEffect
        var elapsed = 0f
        while (true) {
            val dt = 0.033f
            elapsed += dt
            val weights = PhoneticLipSyncEngine.stepMorphFrame(
                state = morphFrameState,
                dt = dt,
                elapsed = elapsed,
                isSpeaking = latestIsSpeaking,
                spokenWord = latestSpokenWord,
                spokenPhrase = latestSpokenPhrase,
                rmsDb = latestRmsDb,
                facialProfile = latestFacialProfile,
                languageHint = latestLanguage
            )
            if (isStaticMorphAvatar) {
                val mouthOpen = if (latestIsSpeaking) {
                    val rmsEnergy = (latestRmsDb.coerceIn(0f, 15f) / 15f)
                    maxOf(weights[0], rmsEnergy * 0.75f).coerceIn(0.10f, 1.0f)
                } else {
                    0f
                }
                val handGesture = if (latestIsSpeaking) {
                    (0.84f + sin(elapsed * 3.4f) * 0.12f).coerceIn(0.65f, 1.0f)
                } else {
                    0f
                }
                safeApplyMorphWeights(shared.engine, node, floatArrayOf(mouthOpen, handGesture))

                val idleSwayY = sin(elapsed * 1.4f) * 2.2f
                val bobY = sin(elapsed * 2.0f) * 0.008f
                val tapSway = if (morphFrameState.winkBurstLeft > 0f) {
                    sin(morphFrameState.winkBurstLeft * 22f) * 8f
                } else 0f
                val centerY = characterCenterYCache.getOrPut(node) {
                    runCatching { node.boundingBox.center[1] }.getOrDefault(0.90f)
                }
                val centeredY = -(centerY * normalizedBaseScale * zoomFactor) - 0.01f
                runCatching {
                    node.rotation = Rotation(
                        x = userRotationX,
                        y = (baseRotationY + userRotationY + idleSwayY + tapSway) % 360f,
                        z = 0f
                    )
                    node.position = Position(x = 0f, y = centeredY + bobY, z = 0f)
                }
            } else {
                safeApplyMorphWeights(shared.engine, node, weights)
            }
            delay(33L)
        }
    }

    val activeNodes = remember(modelNode) {
        modelNode?.let { listOf(it) } ?: emptyList()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val safeW = maxWidth.value.coerceAtLeast(1f)
        val safeH = maxHeight.value.coerceAtLeast(1f)
        val aspect = safeW / safeH
        val adaptiveZ = if (aspect > 0.85f) {
            1.26f * (aspect / 0.85f).coerceIn(1.0f, 1.45f)
        } else {
            1.26f
        }
        val framedCameraPos = remember(adaptiveZ) {
            Position(x = 0f, y = 0.0f, z = adaptiveZ)
        }

        if (loadFailed) {
            InteractiveCharacterFallbackView(
                activeAnimation = activeAnimation,
                isArabic = appLanguage == AppLanguage.ARABIC,
                transparentStage = transparentStage,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            SafeFilamentScene(
                modifier = Modifier.fillMaxSize(),
                shared = shared,
                childNodes = activeNodes,
                useStageSkybox = !transparentStage,
                transparentBackground = transparentStage,
                suppressOverlay = suppressOverlay,
                cameraPosition = framedCameraPos
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    color = GoldAccent,
                    strokeWidth = 3.dp
                )
            }
        }
    }
}

@Composable
private fun InteractiveCharacterFallbackView(
    activeAnimation: CharacterAnimationEntry?,
    isArabic: Boolean,
    transparentStage: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("interactive_character_fallback"),
        contentAlignment = if (transparentStage) Alignment.TopCenter else Alignment.Center
    ) {
        if (transparentStage) {
            Image(
                painter = painterResource(id = R.drawable.alpha_go_explorer_clean),
                contentDescription = if (isArabic) "الشخصية التفاعلية ثلاثية الأبعاد" else "Interactive 3D Character",
                modifier = Modifier
                    .padding(top = 10.dp)
                    .fillMaxSize(0.84f)
                    .sizeIn(maxWidth = 240.dp, maxHeight = 240.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    GoldAccent.copy(alpha = 0.26f),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(1.5.dp, GoldAccent.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.alpha_go_explorer_clean),
                        contentDescription = if (isArabic) "الشخصية التفاعلية ثلاثية الأبعاد" else "Interactive 3D Character",
                        modifier = Modifier.size(122.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = activeAnimation?.let {
                        if (isArabic) it.labelAr else it.labelEn
                    } ?: if (isArabic) "الشخصية التفاعلية (159 حركة)" else "Interactive Character (159 Animations)",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = GoldHighlight,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
