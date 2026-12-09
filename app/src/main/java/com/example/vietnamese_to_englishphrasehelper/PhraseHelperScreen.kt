/*
 * Author: [UI contributor]
 * Last modified by: [Integration contributor]
 * Last modified date: 2026-12-09
 * Description: Composes the phrase helper screen and provides local sample translations.
 * Revision history:
 * 2026-12-02 [UI contributor] Added question entry, translation states, and sample results.
 * 2026-12-09 [Integration contributor] Show a specific message for each translation error.
 */
package com.example.vietnamese_to_englishphrasehelper

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Colours used on the campus phrase helper screen. */
private val CampusColors = darkColorScheme(
    surface = Color(0xFF10251F),             // Forest-green screen
    onSurface = Color(0xFFFFF8E8),           // Warm white title and input text
    surfaceVariant = Color(0xFF223C32),
    onSurfaceVariant = Color(0xFFCFDBCF),    // Preview notice and field label
    primary = Color(0xFFF3C568),             // Gold button and focused field
    onPrimary = Color(0xFF302200),           // Dark text on the gold button
    primaryContainer = Color(0xFFF8EFD9),    // Cream result card
    onPrimaryContainer = Color(0xFF18392C),  // Dark green result text
    outline = Color(0xFF94A99A),             // Input border
)

/** Describes what the result card displays for the current question. */
private sealed interface TranslationState {
    data object Idle : TranslationState
    data object Loading : TranslationState
    data object Unsupported : TranslationState
    data class Failed(@StringRes val messageRes: Int) : TranslationState
    data class Success(val text: String) : TranslationState
}

/** Picks the message that explains [error] to the student. */
@StringRes
private fun errorMessageRes(error: Exception): Int =
    when ((error as? TranslationException)?.error) {
        TranslationError.INPUT_TOO_LONG -> R.string.error_input_too_long
        TranslationError.MODEL_DOWNLOAD_FAILED -> R.string.error_model_download
        TranslationError.EMPTY_RESULT -> R.string.error_empty_result
        TranslationError.TRANSLATION_FAILED, null -> R.string.translation_failed
    }

/**
 * Displays a Vietnamese input field and an English result card.
 * Passes the trimmed question to [translate] when the user taps Translate.
 * A null result means the input is unsupported. Set [isPreview] when using
 * the local sample translator.
 */
@Composable
fun PhraseHelperScreen(
    translate: suspend (String) -> String?,
    isPreview: Boolean,
    modifier: Modifier = Modifier,
) {
    var question by rememberSaveable { mutableStateOf("") }
    var showBlankError by remember { mutableStateOf(false) }
    var translationState by remember {
        mutableStateOf<TranslationState>(TranslationState.Idle)
    }
    var requestInProgress by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    MaterialTheme(colorScheme = CampusColors) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() },
                )

                // The cream card puts the English phrase in a prominent spot.
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.english_translation),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.semantics { heading() },
                        )

                        val state = translationState

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (state == TranslationState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    strokeWidth = 2.dp,
                                )
                            }

                            Text(
                                text = when (state) {
                                    TranslationState.Idle ->
                                        stringResource(R.string.translation_idle)

                                    TranslationState.Loading ->
                                        stringResource(R.string.translation_loading)

                                    TranslationState.Unsupported -> stringResource(
                                        if (isPreview) R.string.preview_unsupported
                                        else R.string.translation_failed
                                    )

                                    is TranslationState.Failed ->
                                        stringResource(state.messageRes)

                                    is TranslationState.Success -> state.text
                                },
                                style = if (state is TranslationState.Success) {
                                    MaterialTheme.typography.headlineMedium
                                } else {
                                    MaterialTheme.typography.bodyMedium
                                },
                            )
                        }
                    }
                }

                if (isPreview) {
                    Text(
                        text = stringResource(R.string.translation_preview),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                OutlinedTextField(
                    value = question,
                    onValueChange = { newQuestion ->
                        question = newQuestion
                        showBlankError = false

                        // Clear the old result when the student edits the question.
                        translationState = TranslationState.Idle
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.vietnamese_question)) },
                    placeholder = { Text(stringResource(R.string.sample_question_b123)) },
                    isError = showBlankError,
                    supportingText = if (showBlankError) {
                        { Text(stringResource(R.string.question_required)) }
                    } else {
                        null
                    },
                    minLines = 3,
                    maxLines = 5,
                )

                Button(
                    modifier = Modifier.align(Alignment.End),
                    enabled = !requestInProgress,
                    onClick = {
                        val submittedQuestion = question.trim()

                        if (submittedQuestion.isEmpty()) {
                            showBlankError = true
                        } else {
                            focusManager.clearFocus()
                            translationState = TranslationState.Loading
                            requestInProgress = true

                            scope.launch {
                                try {
                                    val result = translate(submittedQuestion)

                                    // Display the result only if the input is still current.
                                    if (translationState == TranslationState.Loading) {
                                        translationState = result?.let {
                                            TranslationState.Success(it)
                                        } ?: TranslationState.Unsupported
                                    }
                                } catch (cancelled: CancellationException) {
                                    if (translationState == TranslationState.Loading) {
                                        translationState = TranslationState.Idle
                                    }
                                    throw cancelled
                                } catch (error: Exception) {
                                    if (translationState == TranslationState.Loading) {
                                        translationState =
                                            TranslationState.Failed(errorMessageRes(error))
                                    }
                                } finally {
                                    requestInProgress = false
                                }
                            }
                        }
                    },
                ) {
                    Text(stringResource(R.string.translate))
                }
            }
        }
    }
}

/** Returns the English phrase for either supported preview question. */
internal suspend fun translateSampleQuestion(question: String): String? =
    when (question) {
        "Phòng B123 ở đâu?" -> "Where is room B123?"
        "Phòng B124 ở đâu?" -> "Where is room B124?"
        else -> null
    }