# Vietnamese-to-English Phrase Helper

A COMP318 group project at Centennial College. This Android app helps students ask questions in English by letting them type a question in Vietnamese, tap **Translate**, and read or show the English result.

## Current status

The app translates Vietnamese questions to English on the device with Google ML Kit's pre-trained Translation model. The screen accepts multiline input, prompts for a question when the input is blank, shows a loading state while translating, and clears the old result when the question changes.

| Vietnamese input | Expected English result (approximate) |
| --- | --- |
| Phòng B123 ở đâu? | Where is room B123? |
| Thư viện ở đâu? | Where is the library? |

Model output can vary slightly between ML Kit versions, so the automated test only checks that the result mentions the room number.

### Error handling

| Situation | What the student sees |
| --- | --- |
| Blank input | "Enter a Vietnamese question" under the text box; the model is not called |
| Question longer than 300 characters | "This question is too long…" |
| First use without internet (model download fails or times out after 90 s) | "Couldn't download the translation model. Connect to the internet and try again." |
| Translation fails or times out (30 s) | "Couldn't translate this question. Please try again." |
| Model returns blank text | "The model returned no text. Try rewording the question." |

The input is kept after every error so the student can retry. The Translate button is disabled while a request is running.

## Run the app

1. Clone the repository.

   ```bash
   git clone https://github.com/Quoc-Thiet19/Vietnamese-to-English-Phrase-Helper-.git
   ```

2. Open the cloned folder in Android Studio and let Gradle sync. Install any Android SDK components prompted by Android Studio.
3. Select the **app** run configuration and an Android emulator or connected Android phone.
4. Make sure the device has internet for the first translation. ML Kit downloads the Vietnamese model (about 30 MB) once, then translation works offline.
5. Click **Run**, type a Vietnamese question, and tap **Translate**.

The project uses Kotlin, Jetpack Compose, Material, ML Kit Translate, and the included Gradle Wrapper.

## Build and test

Run these PowerShell commands from the project root on Windows.

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

The last command requires a running emulator or connected Android device. On macOS or Linux, use `./gradlew` in place of `.\gradlew.bat`.

- **Unit tests** (`TranslationRulesTest`) cover the length check and the blank-result check.
- **UI tests** (`PhraseHelperScreenTest`) use fake translators to cover a successful translation, input trimming, editing, blank input, the loading state, each error message, and retry. One extra test calls the real ML Kit model and is skipped automatically when the model cannot be downloaded.

### Manual test checklist

Run these on the emulator before recording the demo.

1. Airplane mode on, fresh install, translate: the internet message appears and the text stays in the box.
2. Airplane mode off, tap Translate again: the translation appears.
3. Airplane mode on, translate a new question: it still works because the model is already downloaded.
4. Leave the box blank and tap Translate: the prompt appears.
5. Paste more than 300 characters: the too-long message appears.
6. Rotate the device: the typed question is kept.
7. Translate, then edit the text: the old result disappears.

## Team responsibilities

| Area | Work |
| --- | --- |
| Android UI | Build the input, Translate button, result area, and screen states. |
| AI translation | Select and implement a pre-trained Vietnamese-to-English model. |
| Integration and testing | Connect the model to the UI, handle errors, test the app, and coordinate the demo. See [DEMO_SCRIPT.md](DEMO_SCRIPT.md). |

The final submission includes a ZIP of the Android prototype, a presentation, and a 3–5 minute demo video. Cite the source and author of any external code in the relevant source files. The translation model comes from Google ML Kit: https://developers.google.com/ml-kit/language/translation
