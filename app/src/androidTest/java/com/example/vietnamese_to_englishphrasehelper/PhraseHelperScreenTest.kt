/*
 * Author: [UI contributor]
 * Last modified by: [UI contributor]
 * Last modified date: 2026-12-02
 * Description: Verifies the phrase helper's local preview and editing behavior.
 * Revision history:
 * 2026-12-02 [UI contributor] Added coverage for samples, blank input, and unsupported input.
 */
package com.example.vietnamese_to_englishphrasehelper

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Exercises the preview through the activity's Compose UI. */
@RunWith(AndroidJUnit4::class)
class PhraseHelperScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    /** Verifies trimmed sample input and removal of the old result after editing. */
    @Test
    fun translatingThenEditingSampleQuestion() {
        val question = compose.onNode(hasSetTextAction())
        question.performTextReplacement("  Phòng B123 ở đâu?  ")
        compose.onNodeWithText("Translate").performClick()
        compose.onNodeWithText("Where is room B123?").assertIsDisplayed()

        question.performTextReplacement("Phòng B124 ở đâu?")
        compose.onNodeWithText("Where is room B123?").assertDoesNotExist()
        compose.onNodeWithText("Translate").performClick()
        compose.onNodeWithText("Where is room B124?").assertIsDisplayed()
    }

    /** Checks that blank input and unsupported questions show distinct feedback. */
    @Test
    fun blankAndUnsupportedQuestionsShowFeedback() {
        val question = compose.onNode(hasSetTextAction())
        question.performTextReplacement("   ")
        compose.onNodeWithText("Translate").performClick()
        compose.onNodeWithText("Enter a Vietnamese question.").assertIsDisplayed()

        question.performTextReplacement("Thư viện ở đâu?")
        compose.onNodeWithText("Translate").performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.preview_unsupported))
            .assertIsDisplayed()
    }
}
