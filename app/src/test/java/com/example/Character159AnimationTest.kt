package com.example

import android.Manifest
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.model.CharacterAnimationCatalog
import com.example.service.CharacterSpeechChoreographer
import com.example.service.PhoneticLipSyncEngine
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.nio.ByteBuffer
import java.nio.ByteOrder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Character159AnimationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `sample_boy_rigged glb has valid binary container, JPEG textures, and all 159 animations`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bytes = context.assets.open("models/sample_boy_rigged.glb").use { it.readBytes() }
        assertTrue("GLB file should be non-trivial", bytes.size > 1_000_000)

        val header = ByteBuffer.wrap(bytes, 0, 12).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(0x46546C67, header.int)
        assertEquals(2, header.int)
        assertEquals(bytes.size, header.int)

        val chunk0 = ByteBuffer.wrap(bytes, 12, 8).order(ByteOrder.LITTLE_ENDIAN)
        val jsonChunkLen = chunk0.int
        assertEquals(0x4E4F534A, chunk0.int)

        val gltfJson = JSONObject(
            String(bytes, 20, jsonChunkLen, Charsets.UTF_8).trim { it <= ' ' || it == '\u0000' }
        )

        val animations = gltfJson.getJSONArray("animations")
        assertEquals("Expected exact 159 embedded animations in GLB", 159, animations.length())

        for (i in 0 until animations.length()) {
            val anim = animations.getJSONObject(i)
            assertTrue("Animation #$i should have channels", anim.getJSONArray("channels").length() > 0)
            assertTrue("Animation #$i should have samplers", anim.getJSONArray("samplers").length() > 0)
        }

        val extensionsUsed = gltfJson.optJSONArray("extensionsUsed")
        if (extensionsUsed != null) {
            for (i in 0 until extensionsUsed.length()) {
                assertFalse(
                    "EXT_texture_webp should be converted for Filament compatibility",
                    extensionsUsed.getString(i) == "EXT_texture_webp"
                )
            }
        }

        val bufferViews = gltfJson.getJSONArray("bufferViews")
        assertTrue("Expected bufferViews in GLB", bufferViews.length() > 0)

        val accessors = gltfJson.getJSONArray("accessors")
        assertTrue("Expected accessors in GLB", accessors.length() > 0)
        for (i in 0 until accessors.length()) {
            val acc = accessors.getJSONObject(i)
            if (acc.has("bufferView")) {
                val bv = acc.getInt("bufferView")
                assertTrue("Accessor #$i bufferView=$bv out of bounds (${bufferViews.length()})", bv in 0 until bufferViews.length())
            }
            if (acc.has("sparse")) {
                val sparse = acc.getJSONObject("sparse")
                val idxBv = sparse.getJSONObject("indices").getInt("bufferView")
                val valBv = sparse.getJSONObject("values").getInt("bufferView")
                assertTrue("Sparse accessor #$i indices bufferView=$idxBv out of bounds", idxBv in 0 until bufferViews.length())
                assertTrue("Sparse accessor #$i values bufferView=$valBv out of bounds", valBv in 0 until bufferViews.length())
            }
        }

        val images = gltfJson.getJSONArray("images")
        assertTrue(images.length() > 0)
        for (i in 0 until images.length()) {
            val img = images.getJSONObject(i)
            if (img.has("bufferView")) {
                val bv = img.getInt("bufferView")
                assertTrue("Image #$i bufferView=$bv out of bounds", bv in 0 until bufferViews.length())
            }
            val mime = img.optString("mimeType")
            assertTrue(
                "Expected JPEG/PNG texture mimeType in GLB, got: $mime",
                mime == "image/jpeg" || mime == "image/png"
            )
        }
    }

    @Test
    fun `CharacterAnimationCatalog loads 159 animations, 10 categories, and 14 facial expressions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalog = CharacterAnimationCatalog.loadFromAssets(context)

        assertEquals(159, catalog.totalCount)
        assertEquals(159, catalog.animations.size)
        assertEquals(10, catalog.categories.size)
        assertEquals(14, catalog.facialExpressions.size)

        val uniqueIndices = catalog.animations.map { it.glbIndex }.toSet()
        assertEquals(159, uniqueIndices.size)
        assertEquals(0, uniqueIndices.min())
        assertEquals(158, uniqueIndices.max())

        assertNotNull(catalog.findById("Idle_Normal"))
        assertNotNull(catalog.findById("Backflip_Enhanced"))
        assertNotNull(catalog.findById("Hero_Confident"))

        assertEquals("Backflip_Enhanced", catalog.pickAnimationForText("اعمل شقلبة")?.id)
        assertEquals("Wave_Hello", catalog.pickAnimationForText("أهلا بك")?.id)
        assertEquals("Think_HandOnChin", catalog.pickAnimationForText("think carefully")?.id)
    }

    @Test
    fun `CharacterSpeechChoreographer synchronizes Arabic and English phrases across all 159 animations`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalog = CharacterAnimationCatalog.loadFromAssets(context)

        val arGreeting = CharacterSpeechChoreographer.pickForSpokenSegment(
            catalog = catalog,
            phrase = "أهلاً بك يا بطل في الدرس!",
            word = "أهلاً",
            fullText = "أهلاً بك يا بطل في الدرس!",
            segmentIndex = 0,
            appLanguage = AppLanguage.ARABIC
        )
        assertEquals("Wave_Hello", arGreeting.animation.id)

        val arQuestion = CharacterSpeechChoreographer.pickForSpokenSegment(
            catalog = catalog,
            phrase = "لماذا سمي عصر الدولة القديمة بعصر بناة الأهرام؟",
            word = "الأهرام؟",
            fullText = "لماذا سمي عصر الدولة القديمة بعصر بناة الأهرام؟",
            segmentIndex = 0,
            appLanguage = AppLanguage.ARABIC
        )
        assertEquals("Ask_Student", arQuestion.animation.id)

        val arPraise = CharacterSpeechChoreographer.pickForSpokenSegment(
            catalog = catalog,
            phrase = "أحسنت! إجابة صحيحة وممتازة",
            word = "ممتازة",
            fullText = "أحسنت! إجابة صحيحة وممتازة",
            segmentIndex = 0,
            appLanguage = AppLanguage.ARABIC
        )
        assertEquals("Celebrate_Correct_Answer", arPraise.animation.id)

        val enCompare = CharacterSpeechChoreographer.pickForSpokenSegment(
            catalog = catalog,
            phrase = "Let's compare the Old Kingdom and Middle Kingdom",
            word = "compare",
            fullText = "Let's compare the Old Kingdom and Middle Kingdom",
            segmentIndex = 0,
            appLanguage = AppLanguage.ENGLISH
        )
        assertEquals("Explain_Compare", enCompare.animation.id)

        val counting = CharacterSpeechChoreographer.pickForSpokenSegment(
            catalog = catalog,
            phrase = "ثانياً: الحضارة المصرية",
            word = "ثانياً:",
            fullText = "ثانياً: الحضارة المصرية",
            segmentIndex = 0,
            appLanguage = AppLanguage.ARABIC
        )
        assertEquals("Explain_Count_Two", counting.animation.id)

        val thinkCue = CharacterSpeechChoreographer.pickThinkingAnimation(catalog, 0)
        assertEquals("Think_HandOnChin", thinkCue.animation.id)
        val listenCue = CharacterSpeechChoreographer.pickListeningAnimation(catalog, 0)
        assertEquals("Listen_Attentive", listenCue.animation.id)

        val arAction = CharacterSpeechChoreographer.pickActionForUserPrompt(catalog, "اعمل شقلبة دلوقتي", 0)
        assertEquals("Backflip_Enhanced", arAction?.animation?.id)
        val enAction = CharacterSpeechChoreographer.pickActionForUserPrompt(catalog, "can you dance for me", 0)
        assertEquals("Dance_Victory", enAction?.animation?.id)
        val hiFiveAction = CharacterSpeechChoreographer.pickActionForUserPrompt(catalog, "high five!", 0)
        assertEquals("React_HighFive", hiFiveAction?.animation?.id)
    }

    @Test
    fun `PhoneticLipSyncEngine produces distinct Arabic and English mouth visemes synced to speech`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalog = CharacterAnimationCatalog.loadFromAssets(context)
        val state = PhoneticLipSyncEngine.MorphFrameState()

        // Arabic bilabial + open vowel word ("مرحبا")
        var bilabialWeights = FloatArray(20)
        repeat(6) { step ->
            bilabialWeights = PhoneticLipSyncEngine.stepMorphFrame(
                state = state,
                dt = 0.033f,
                elapsed = step * 0.033f,
                isSpeaking = true,
                spokenWord = "مَرحباً",
                spokenPhrase = "مرحباً بك!",
                rmsDb = 8f,
                facialProfile = catalog.findExpression("happy"),
                languageHint = AppLanguage.ARABIC
            )
        }
        assertEquals(20, bilabialWeights.size)
        assertTrue(
            "Expected jawOpen or viseme_PP active for Arabic bilabial speaking",
            bilabialWeights[0] > 0.05f || bilabialWeights[7] > 0.15f
        )

        // English labiodental ("five")
        var fvWeights = FloatArray(20)
        repeat(6) { step ->
            fvWeights = PhoneticLipSyncEngine.stepMorphFrame(
                state = state,
                dt = 0.033f,
                elapsed = 0.4f + step * 0.033f,
                isSpeaking = true,
                spokenWord = "five",
                spokenPhrase = "five steps",
                rmsDb = 7f,
                facialProfile = catalog.findExpression("explaining"),
                languageHint = AppLanguage.ENGLISH
            )
        }
        assertTrue("Expected jaw/mouth articulation for English word", fvWeights[0] + fvWeights[6] + fvWeights[8] > 0.1f)
    }

    @Test
    fun `Home screen renders transparent interactive 3D character on primary background with manual controls hidden`() {
        Shadows.shadowOf(composeTestRule.activity.application)
            .grantPermissions(Manifest.permission.RECORD_AUDIO)

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("start_journey_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // Transparent interactive character viewport visible directly on primary background
        composeTestRule.onNodeWithTag("home_glb_slot").assertIsDisplayed()
        composeTestRule.onNodeWithTag("interactive_character_3d_viewport").assertIsDisplayed()
        composeTestRule.onNodeWithTag("interactive_character_fallback").assertIsDisplayed()

        // Grade chips, manual animation button, quick animations bar, and stage zoom bar are hidden
        assertTrue(
            "Expected grade chips to be hidden",
            composeTestRule.onAllNodesWithTag("grade_chip_1").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("grade_chip_2").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("grade_chip_3").fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected animation picker UI to be hidden",
            composeTestRule.onAllNodesWithTag("open_all_159_animations_button").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("quick_animations_row").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("char_zoom_in_button").fetchSemanticsNodes().isEmpty()
        )
    }
}
