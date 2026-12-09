/*
 * Author: [Original author]
 * Last modified by: [UI contributor]
 * Last modified date: 2026-12-02
 * Description: Hosts the phrase helper screen and selects its translator.
 * Revision history:
 * 2026-12-02 [UI contributor] Replaced the starter greeting with the phrase helper.
 */
package com.example.vietnamese_to_englishphrasehelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.vietnamese_to_englishphrasehelper.ui.theme.VietnamesetoEnglishPhraseHelperTheme

/** Hosts the single-screen app in the existing Material theme. */
class MainActivity : ComponentActivity() {
    /** Applies edge-to-edge layout and supplies the local preview translator. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VietnamesetoEnglishPhraseHelperTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PhraseHelperScreen(
                        translate = ::translateVietnameseToEnglish,
                        isPreview = false,
                        modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
                    )
                }
            }
        }
    }
}

