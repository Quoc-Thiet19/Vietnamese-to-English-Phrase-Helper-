/*
 * Author: [AI translation contributor]
 * Last modified by: [Integration contributor]
 * Last modified date: 2026-12-09
 * Description: Translates Vietnamese text to English with Google ML Kit's on-device
 *              Translation model (https://developers.google.com/ml-kit/language/translation).
 *              Failures are reported as TranslationException so the UI can explain them.
 * Revision history:
 * 2026-12-04 [AI translation contributor] Added ML Kit Vietnamese-to-English translation.
 * 2026-12-09 [Integration contributor] Added input check, timeouts and specific errors.
 */
package com.example.vietnamese_to_englishphrasehelper

import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Seconds to wait for the one-time model download (about 30 MB). */
private const val MODEL_DOWNLOAD_TIMEOUT_SECONDS = 90L

/** Seconds to wait for a single translation once the model is on the device. */
private const val TRANSLATE_TIMEOUT_SECONDS = 30L

/**
 * Downloads the model if needed and returns the English translation of [question].
 *
 * @throws TranslationException with [TranslationError.INPUT_TOO_LONG],
 *   [TranslationError.MODEL_DOWNLOAD_FAILED], [TranslationError.TRANSLATION_FAILED]
 *   or [TranslationError.EMPTY_RESULT].
 */
internal suspend fun translateVietnameseToEnglish(question: String): String {
    validateQuestion(question)

    return withContext(Dispatchers.IO) {
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.VIETNAMESE)
            .setTargetLanguage(TranslateLanguage.ENGLISH)
            .build()

        val translator = Translation.getClient(options)

        try {
            // Step 1: make sure the model is on the device (needs internet the first time).
            try {
                Tasks.await(
                    translator.downloadModelIfNeeded(DownloadConditions.Builder().build()),
                    MODEL_DOWNLOAD_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                throw TranslationException(TranslationError.MODEL_DOWNLOAD_FAILED, error)
            }

            // Step 2: translate on this background thread so the screen stays responsive.
            val raw = try {
                Tasks.await(
                    translator.translate(question),
                    TRANSLATE_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                throw TranslationException(TranslationError.TRANSLATION_FAILED, error)
            }

            cleanTranslation(raw)
        } finally {
            translator.close()
        }
    }
}
