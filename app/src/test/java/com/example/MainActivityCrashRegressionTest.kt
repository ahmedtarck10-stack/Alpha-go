package com.example

import android.Manifest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityCrashRegressionTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `MainActivity launches in clean Go Alpha UI without Ramses 3D, welcome banner, suggested prompts, or seed books`() {
        Shadows.shadowOf(composeTestRule.activity.application)
            .grantPermissions(Manifest.permission.RECORD_AUDIO)

        composeTestRule.waitForIdle()

        // 0. Welcome / Start Journey Screen appears on launch with interactive Start Journey CTA
        composeTestRule.onNodeWithTag("opening_logo_splash").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_journey_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // 1. Go Alpha Header (no language pill), Dedicated GLB Slot, Input Bar, and 4-tab Bottom Bar
        composeTestRule.onNodeWithTag("menu_button").assertIsDisplayed()
        assertTrue(
            "Expected language toggle to be hidden from top header",
            composeTestRule.onAllNodesWithTag("header_language_toggle").fetchSemanticsNodes().isEmpty()
        )
        composeTestRule.onNodeWithTag("header_alpha_go_logo").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_glb_slot").assertIsDisplayed()
        composeTestRule.onNodeWithTag("interactive_character_3d_viewport").assertIsDisplayed()
        composeTestRule.onNodeWithTag("alpha_go_home_watermark").assertIsDisplayed()
        assertTrue(
            "Expected grade chips to be hidden on Home without deletion",
            composeTestRule.onAllNodesWithTag("grade_chip_1").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("grade_chip_2").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("grade_chip_3").fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected manual animation controls to be hidden on Home",
            composeTestRule.onAllNodesWithTag("open_all_159_animations_button").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("quick_animations_row").fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected welcome + 5 books banner to be removed",
            composeTestRule.onAllNodesWithTag("home_welcome_title").fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected Ramses 3D fallback card to be removed from Home",
            composeTestRule.onAllNodesWithTag("pharaonic_3d_fallback").fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected Ramses 3D avatar viewport to be removed from Home",
            composeTestRule.onAllNodesWithTag("ramses_3d_avatar_viewport").fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected suggested prompts under Ramses model to be removed",
            composeTestRule.onAllNodesWithTag("suggested_prompt_0").fetchSemanticsNodes().isEmpty()
        )
        composeTestRule.onNodeWithTag("chat_input_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_quizzes").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_videos").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_library").assertIsDisplayed()

        // 2. Navigate across Simplified Kid-Friendly Quizzes, Videos (by Grade + Unit), 3-Book Library, and back to Home
        composeTestRule.onNodeWithTag("nav_quizzes").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quizzes_tab_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_grade_prep1_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_grade_prep2_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_grade_prep3_button").performScrollTo().assertIsDisplayed()
        assertTrue(
            "Expected Go-To-Library PDF upload CTA to be hidden on Quizzes",
            composeTestRule.onAllNodesWithTag("quizzes_go_to_library_button").fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected Prep 2 adventure game button to be hidden on Quizzes",
            composeTestRule.onAllNodesWithTag("quizzes_open_prep2_game_button").fetchSemanticsNodes().isEmpty()
        )
        composeTestRule.onNodeWithTag("quiz_grade_prep1_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("start_curriculum_quiz_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_unit_all_chip").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_videos").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("videos_tab_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("videos_grade_prep1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("videos_grade_prep2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("videos_grade_prep3").assertIsDisplayed()
        composeTestRule.onNodeWithTag("videos_unit_all").assertIsDisplayed()
        composeTestRule.onNodeWithTag("videos_empty_simple_state").assertIsDisplayed()
        assertTrue(
            "Expected video upload button and upload guide to be hidden",
            composeTestRule.onAllNodesWithTag("upload_video_button").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("videos_empty_guide").fetchSemanticsNodes().isEmpty()
        )

        composeTestRule.onNodeWithTag("nav_library").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("library_tab_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_curriculum_reader_button").performScrollTo().assertIsDisplayed()
        assertTrue(
            "Expected PDF upload, empty guide, server sync, and adventure game to be hidden in Library",
            composeTestRule.onAllNodesWithTag("library_upload_pdf_button").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("library_empty_guide").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("library_open_prep2_game_button").fetchSemanticsNodes().isEmpty() &&
                composeTestRule.onAllNodesWithTag("sync_curriculum_cloud_button_book_prep1_t1_social_studies").fetchSemanticsNodes().isEmpty()
        )

        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_glb_slot").assertIsDisplayed()

        // 3. Test Alpha Go Live Voice overlay renders interactive 3D character (.glb)
        composeTestRule.onNodeWithTag("gemini_live_call_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("gemini_live_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gemini_live_character_stage").assertIsDisplayed()
        composeTestRule.onNodeWithTag("interactive_character_3d_viewport").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_silence_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gemini_live_close_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // 4. Open Control Center Drawer and verify New UI items, language toggle, and integrated old Control Center tools
        composeTestRule.onNodeWithTag("menu_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("drawer_my_account_item").assertIsDisplayed()
        composeTestRule.onNodeWithTag("drawer_curriculum_item").assertIsDisplayed()
        assertTrue(
            "Expected Prep 2 adventure game to be hidden from Control Center drawer",
            composeTestRule.onAllNodesWithTag("drawer_prep2_game_item").fetchSemanticsNodes().isEmpty()
        )
        composeTestRule.onNodeWithTag("drawer_achievements_item").assertIsDisplayed()
        composeTestRule.onNodeWithTag("drawer_language_toggle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("side_menu_drawer_scroll")
            .performScrollToNode(hasTestTag("drawer_contact_item"))
        composeTestRule.onNodeWithTag("drawer_contact_item").assertIsDisplayed()
        composeTestRule.onNodeWithTag("side_menu_drawer_scroll")
            .performScrollToNode(hasTestTag("drawer_settings_item"))
        composeTestRule.onNodeWithTag("drawer_settings_item").assertIsDisplayed()
        composeTestRule.onNodeWithTag("side_menu_drawer_scroll")
            .performScrollToNode(hasTestTag("drawer_new_chat_item"))
        composeTestRule.onNodeWithTag("drawer_new_chat_item").assertIsDisplayed()
        composeTestRule.onNodeWithTag("drawer_sign_out_item").assertIsDisplayed()
        assertTrue(
            "Expected RAG drawer item to be removed from Control Center",
            composeTestRule.onAllNodesWithTag("drawer_rag_files_item").fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected 3D Artifacts drawer item to be removed from Control Center",
            composeTestRule.onAllNodesWithTag("drawer_artifacts_item").fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected Ramses 3D switcher to be removed from Control Center",
            composeTestRule.onAllNodesWithTag("drawer_gems_section").fetchSemanticsNodes().isEmpty()
        )
        composeTestRule.onNodeWithTag("side_menu_drawer_scroll")
            .performScrollToNode(hasTestTag("drawer_curriculum_item"))
        composeTestRule.onNodeWithTag("drawer_curriculum_item").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("library_tab_view").assertIsDisplayed()

        // 5. Open Profile / Auth Sign-In Dialog
        composeTestRule.onNodeWithTag("profile_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(
            composeTestRule.onAllNodesWithTag("auth_dialog_scroll").fetchSemanticsNodes().isNotEmpty()
        )
        assertTrue(
            composeTestRule.onAllNodesWithTag("change_profile_photo_button").fetchSemanticsNodes().isNotEmpty()
        )
    }
}
