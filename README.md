# Vietnamese-to-English Phrase Helper

A COMP318 group project at Centennial College. This Android app helps students ask questions in English by letting them type a question in Vietnamese, tap **Translate**, and read or show the English result.

## Current status

The Android UI runs in preview mode. It supports two sample questions so the team can test the interface while the pre-trained translation model is being integrated.

| Vietnamese input | English result |
| --- | --- |
| Phòng B123 ở đâu? | Where is room B123? |
| Phòng B124 ở đâu? | Where is room B124? |

The screen accepts multiline input, prompts for a question when the input is blank, and clears the old result when the question changes. It preserves the input if translation fails so the student can retry.

## Run the app

1. Clone the repository.

   ```bash
   git clone https://github.com/Quoc-Thiet19/Vietnamese-to-English-Phrase-Helper-.git
   ```

2. Open the cloned folder in Android Studio and let Gradle sync. Install any Android SDK components prompted by Android Studio.
3. Select the **app** run configuration and an Android emulator or connected Android phone.
4. Click **Run**. Enter the B123 sample and tap **Translate**. Change B123 to B124 and translate again to check that the result follows the current input.

The project uses Kotlin, Jetpack Compose, Material, and the included Gradle Wrapper.

## Build and test

Run these PowerShell commands from the project root on Windows.

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

The last command requires a running emulator or connected Android device. On macOS or Linux, use `./gradlew` in place of `.\gradlew.bat`. The Compose tests cover both sample questions, editing the room number, whitespace-only input, and unsupported input.

## Connect the translation model

1. Open `MainActivity.kt` under `app/src/main/java/com/example/vietnamese_to_englishphrasehelper/`.
2. In the `PhraseHelperScreen` call, replace `translate = ::translateSampleQuestion` with the real translation callback and set `isPreview = false`.
3. The callback has type `suspend (String) -> String?`. It receives trimmed Vietnamese text and returns the English result. Return `null` for unsupported input. A translation exception triggers the retry message.
4. Test a question beyond the preview samples and verify loading and retry behavior. Update the preview-specific tests and README when the real model is wired in.

## Team responsibilities

| Area | Work |
| --- | --- |
| Android UI | Build the input, Translate button, result area, and screen states. |
| AI translation | Select and implement a pre-trained Vietnamese-to-English model. |
| Integration and testing | Connect the model to the UI, verify the full flow, and coordinate the demo. |

The final submission includes a ZIP of the Android prototype, a presentation, and a 3–5 minute demo video. Cite the source and author of any external code in the relevant source files.
