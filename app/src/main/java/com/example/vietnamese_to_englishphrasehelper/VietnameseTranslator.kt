package com.example.vietnamese_to_englishphrasehelper

import com.google.android.gms.tasks.Tasks
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Downloads the model if needed and returns the English translation. */
internal suspend fun translateVietnameseToEnglish(question: String): String =
    withContext(Dispatchers.IO) {
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.VIETNAMESE)
            .setTargetLanguage(TranslateLanguage.ENGLISH)
            .build()

        val translator = Translation.getClient(options)

        try {
            // Wait on a background thread so the screen stays responsive.
            Tasks.await(translator.downloadModelIfNeeded())
            Tasks.await(translator.translate(question))
        } finally {
            translator.close()
        }
    }