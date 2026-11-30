package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SocialStudiesRagTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `Students can open Prep 1 History RAG reader from Library and browse lesson paragraphs`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("start_journey_button").performClick()
        composeTestRule.waitForIdle()

        // Open Library tab and launch Curriculum Study Reader from header pill
        composeTestRule.onNodeWithTag("nav_library").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_curriculum_reader_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("curriculum_reader_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("curriculum_reader_search_input").assertIsDisplayed()

        // Scroll folder index to Unit 1 History lesson and open its paragraphs
        composeTestRule.onNodeWithTag("curriculum_folders_list")
            .performScrollToNode(hasTestTag("curriculum_folder_prep1_ss_f04_u1_l3"))
        composeTestRule.onNodeWithTag("curriculum_folder_prep1_ss_f04_u1_l3")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("curriculum_lesson_quiz_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("curriculum_chunks_list")
            .performScrollToNode(hasTestTag("curriculum_chunk_prep1_ss_c12_ancient_african_civs"))
        composeTestRule.onNodeWithTag("curriculum_chunk_prep1_ss_c12_ancient_african_civs").assertIsDisplayed()

        // Verify live search filters across all History paragraphs
        composeTestRule.onNodeWithTag("curriculum_reader_search_input").performTextInput("سنوسرت")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("curriculum_chunks_list")
            .performScrollToNode(hasTestTag("curriculum_chunk_prep1_ss_c16_middle_kingdom_kings"))
        composeTestRule.onNodeWithTag("curriculum_chunk_prep1_ss_c16_middle_kingdom_kings").assertIsDisplayed()

        composeTestRule.onNodeWithTag("curriculum_reader_close_button").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `Students can open Prep 2 History RAG reader from Library and browse Iraq and Islamic History`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("start_journey_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_library").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("library_books_grid")
            .performScrollToNode(hasTestTag("open_curriculum_reader_button_book_prep2_t1_social_studies"))
        composeTestRule.onNodeWithTag("open_curriculum_reader_button_book_prep2_t1_social_studies")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("curriculum_reader_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("curriculum_folders_list")
            .performScrollToNode(hasTestTag("curriculum_folder_prep2_ss_f04_u2_l1"))
        composeTestRule.onNodeWithTag("curriculum_folder_prep2_ss_f04_u2_l1")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("curriculum_reader_search_input").performTextInput("حمورابي")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("curriculum_reader_close_button").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `Students can open Prep 3 History RAG reader from Library and browse lesson paragraphs`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("start_journey_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_library").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("library_books_grid")
            .performScrollToNode(hasTestTag("open_curriculum_reader_button_book_prep3_t1_social_studies"))
        composeTestRule.onNodeWithTag("open_curriculum_reader_button_book_prep3_t1_social_studies")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("curriculum_reader_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("curriculum_folders_list")
            .performScrollToNode(hasTestTag("curriculum_folder_prep3_ss_f03_u1_l2"))
        composeTestRule.onNodeWithTag("curriculum_folder_prep3_ss_f03_u1_l2")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("curriculum_chunks_list")
            .performScrollToNode(hasTestTag("curriculum_chunk_prep3_ss_c07_maya_civilization"))
        composeTestRule.onNodeWithTag("curriculum_chunk_prep3_ss_c07_maya_civilization")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("curriculum_reader_search_input").performTextInput("كوكولكان")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("curriculum_chunks_list")
            .performScrollToNode(hasTestTag("curriculum_chunk_prep3_ss_c07_maya_civilization"))
        composeTestRule.onNodeWithTag("curriculum_chunk_prep3_ss_c07_maya_civilization")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("curriculum_reader_close_button").performClick()
        composeTestRule.waitForIdle()
    }
}
