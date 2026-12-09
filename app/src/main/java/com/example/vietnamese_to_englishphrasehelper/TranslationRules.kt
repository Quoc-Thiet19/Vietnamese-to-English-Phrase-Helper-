/*
 * Author: [Integration contributor]
 * Last modified by: [Integration contributor]
 * Last modified date: 2026-12-09
 * Description: Pure Kotlin rules shared by the translator and the UI: error types,
 *              input validation and result cleanup. Has no Android dependencies, so it
 *              can be unit tested on the development machine.
 * Revision history:
 * 2026-12-09 [Integration contributor] Created error types, input and result checks.
 */
package com.example.vietnamese_to_englishphrasehelper

/** Longest Vietnamese question (in characters) that the app will send to the model. */
const val MAX_QUESTION_LENGTH = 300

/** Reasons a translation can fail; the UI maps each one to its own message. */
enum class TranslationError {
    /** The question is longer than [MAX_QUESTION_LENGTH]. */
    INPUT_TOO_LONG,

    /** The language model could not be downloaded (usually no internet on first use). */
    MODEL_DOWNLOAD_FAILED,

    /** The model was ready but translating the text failed or timed out. */
    TRANSLATION_FAILED,

    /** The model returned blank text. */
    EMPTY_RESULT,
}

/** Thrown by the translator so the UI can show a specific message for [error]. */
class TranslationException(
    val error: TranslationError,
    cause: Throwable? = null,
) : Exception(error.name, cause)

/** Throws [TranslationException] when [question] is too long to translate. */
internal fun validateQuestion(question: String) {
    if (question.length > MAX_QUESTION_LENGTH) {
        throw TranslationException(TranslationError.INPUT_TOO_LONG)
    }
}

/** Returns [raw] trimmed, or throws [TranslationException] when it is null or blank. */
internal fun cleanTranslation(raw: String?): String {
    val text = raw?.trim().orEmpty()
    if (text.isEmpty()) throw TranslationException(TranslationError.EMPTY_RESULT)
    return text
}
