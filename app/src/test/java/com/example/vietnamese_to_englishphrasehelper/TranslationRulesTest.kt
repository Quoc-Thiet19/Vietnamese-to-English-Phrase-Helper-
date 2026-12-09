/*
 * Author: [Integration contributor]
 * Last modified by: [Integration contributor]
 * Last modified date: 2026-12-09
 * Description: Local unit tests for the input and result checks in TranslationRules.kt.
 * Revision history:
 * 2026-12-09 [Integration contributor] Replaced the starter example test.
 */
package com.example.vietnamese_to_englishphrasehelper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Checks the pure Kotlin rules that guard the translator. */
class TranslationRulesTest {
    /** A normal question passes validation without an exception. */
    @Test
    fun validateQuestion_acceptsNormalQuestion() {
        validateQuestion("Phòng B123 ở đâu?")
    }

    /** A question of exactly the maximum length is still allowed. */
    @Test
    fun validateQuestion_acceptsMaximumLength() {
        validateQuestion("a".repeat(MAX_QUESTION_LENGTH))
    }

    /** One character over the maximum is rejected as too long. */
    @Test
    fun validateQuestion_rejectsTooLong() {
        val error = assertThrows(TranslationException::class.java) {
            validateQuestion("a".repeat(MAX_QUESTION_LENGTH + 1))
        }
        assertEquals(TranslationError.INPUT_TOO_LONG, error.error)
    }

    /** Surrounding whitespace is removed from a good result. */
    @Test
    fun cleanTranslation_trimsResult() {
        assertEquals("Where is room B123?", cleanTranslation("  Where is room B123?\n"))
    }

    /** Null and blank results are reported as an empty result. */
    @Test
    fun cleanTranslation_rejectsNullAndBlank() {
        listOf(null, "", "   \n").forEach { raw ->
            val error = assertThrows(TranslationException::class.java) { cleanTranslation(raw) }
            assertEquals(TranslationError.EMPTY_RESULT, error.error)
        }
    }
}
