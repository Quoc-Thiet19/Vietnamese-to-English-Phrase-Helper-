/*
 * Author: [UI contributor]
 * Last modified by: [Integration contributor]
 * Last modified date: 2026-12-09
 * Description: UI tests for the phrase helper screen using fake translators, plus one
 *              end-to-end test of the real ML Kit model (skipped when offline).
 * Revision history:
 * 2026-12-02 [UI contributor] Added coverage for samples, blank input, and unsupported input.
 * 2026-12-09 [Integration contributor] Rewrote tests for the real translator: fake
 *            translators for success and each error, and a real-model test.
 */
package com.example.vietnamese_to_englishphrasehelper

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Exercises the screen with fake translators so results do not depend on the network. */
@RunWith(AndroidJUnit4::class)
class PhraseHelperScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    /** Shows [translate] on screen the same way MainActivity does. */
    private fun show(translate: suspend (String) -> String?) {
        compose.setContent { PhraseHelperScreen(translate = translate, isPreview = false) }
    }

    /** Types [text] into the question box and taps Translate. */
    private fun submit(text: String) {
        compose.onNode(hasSetTextAction()).performTextReplacement(text)
        compose.onNodeWithText(context.getString(R.string.translate)).performClick()
    }

    /** The trimmed question reaches the translator and its result is displayed. */
    @Test
    fun successfulTranslationIsDisplayed() {
        var received: String? = null
        show { question -> received = question; "Where is room B123?" }

        submit("  Phòng B123 ở đâu?  ")

        compose.onNodeWithText("Where is room B123?").assertIsDisplayed()
        assertTrue(received == "Phòng B123 ở đâu?")
    }

    /** Editing the question removes the old result so it cannot be mistaken for a new one. */
    @Test
    fun editingQuestionClearsOldResult() {
        show { "Where is room B123?" }
        submit("Phòng B123 ở đâu?")
        compose.onNodeWithText("Where is room B123?").assertIsDisplayed()

        compose.onNode(hasSetTextAction()).performTextReplacement("Phòng B124 ở đâu?")

        compose.onNodeWithText("Where is room B123?").assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.translation_idle)).assertIsDisplayed()
    }

    /** Blank input shows a prompt and never calls the translator. */
    @Test
    fun blankInputShowsPromptAndSkipsTranslator() {
        var calls = 0
        show { calls++; "unused" }

        submit("   ")

        compose.onNodeWithText(context.getString(R.string.question_required)).assertIsDisplayed()
        assertTrue(calls == 0)
    }

    /** The button is disabled and a loading message appears while translating. */
    @Test
    fun loadingStateDisablesButtonUntilResultArrives() {
        val gate = CompletableDeferred<String?>()
        show { gate.await() }

        submit("Phòng B123 ở đâu?")

        compose.onNodeWithText(context.getString(R.string.translation_loading)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.translate)).assertIsNotEnabled()

        gate.complete("Where is room B123?")
        compose.waitForIdle()

        compose.onNodeWithText("Where is room B123?").assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.translate)).assertIsEnabled()
    }

    /** A failed model download shows the internet message and keeps the input for a retry. */
    @Test
    fun modelDownloadFailureShowsInternetMessage() {
        show { throw TranslationException(TranslationError.MODEL_DOWNLOAD_FAILED) }

        submit("Phòng B123 ở đâu?")

        compose.onNodeWithText(context.getString(R.string.error_model_download)).assertIsDisplayed()
        compose.onNodeWithText("Phòng B123 ở đâu?").assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.translate)).assertIsEnabled()
    }

    /** Shows a screen whose translator throws [error] and checks the message in [messageRes]. */
    private fun assertErrorShowsMessage(error: Exception, messageRes: Int) {
        show { throw error }
        submit("Phòng B123 ở đâu?")
        compose.onNodeWithText(context.getString(messageRes)).assertIsDisplayed()
    }

    /** An over-long question gets its own message. */
    @Test
    fun inputTooLongShowsItsMessage() =
        assertErrorShowsMessage(
            TranslationException(TranslationError.INPUT_TOO_LONG), R.string.error_input_too_long)

    /** A blank model result gets its own message. */
    @Test
    fun emptyResultShowsItsMessage() =
        assertErrorShowsMessage(
            TranslationException(TranslationError.EMPTY_RESULT), R.string.error_empty_result)

    /** A translation failure shows the generic retry message. */
    @Test
    fun translationFailureShowsRetryMessage() =
        assertErrorShowsMessage(
            TranslationException(TranslationError.TRANSLATION_FAILED), R.string.translation_failed)

    /** An unexpected exception is caught and shows the generic retry message. */
    @Test
    fun unexpectedExceptionShowsRetryMessage() =
        assertErrorShowsMessage(IllegalStateException("unexpected"), R.string.translation_failed)

    /** A null result is reported as a failure instead of a blank card. */
    @Test
    fun nullResultShowsFailureMessage() {
        show { null }

        submit("Phòng B123 ở đâu?")

        compose.onNodeWithText(context.getString(R.string.translation_failed)).assertIsDisplayed()
    }

    /**
     * End-to-end check of the real ML Kit model. Needs internet the first time the model
     * is downloaded, so it is skipped when the download fails.
     */
    @Test
    fun realModelTranslatesRoomQuestion() = runBlocking {
        val result = try {
            translateVietnameseToEnglish("Phòng B123 ở đâu?")
        } catch (error: TranslationException) {
            assumeTrue("Model unavailable (offline?): ${error.error}",
                error.error != TranslationError.MODEL_DOWNLOAD_FAILED)
            throw error
        }

        assertTrue("Unexpected translation: $result",
            result.contains("where", ignoreCase = true) && result.contains("B123"))
    }
}
