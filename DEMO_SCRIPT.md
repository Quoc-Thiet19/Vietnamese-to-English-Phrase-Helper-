# Demo video script (3–5 minutes)

Record the emulator screen with voice-over. Aim for about 4 minutes. Do a dry run first, and download the model before recording so the happy path is fast.

| Time | Speaker | Show | Say |
| --- | --- | --- | --- |
| 0:00–0:30 | Integration | Title slide or app icon | The problem: Vietnamese students need to ask questions in English on campus. The app translates a typed Vietnamese question to English. |
| 0:30–1:15 | UI | App launch, point at the text box, Translate button, and result card | Walk through the screen: input, Translate button, English result, bilingual labels. |
| 1:15–2:00 | AI translation | Slide or code view of `VietnameseTranslator.kt` | Why ML Kit: pre-trained, on-device, free, works offline after a one-time download of about 30 MB. |
| 2:00–3:00 | Integration | Type "Phòng B123 ở đâu?", tap Translate, then try 2 more questions | Show loading state, result, and that editing the text clears the old result. |
| 3:00–4:00 | Integration | Airplane mode on with a new emulator or cleared app data, translate; then blank input; then a very long text | Show each error message and that the input stays for a retry. |
| 4:00–4:30 | Integration | Android Studio test results (unit and UI tests passing) | Summarize testing: unit tests, UI tests with fake translators, one real-model test, manual checklist. |
| 4:30–5:00 | All | Team slide | Limitations (short phrases work best, 300-character limit) and next steps (history, voice input). |

## Before recording

- Fresh emulator that meets the project's `minSdk` (see `app/build.gradle.kts`).
- Run the manual checklist in the README once.
- Text size and display size at default so the UI is readable at 1080p.
- Close other apps and turn on Do Not Disturb.

## Submission checklist

- [ ] ZIP of the project (exclude the `build/` and `.gradle/` folders)
- [ ] Presentation file
- [ ] Demo video, 3–5 minutes
- [ ] Program header filled in with real names in every Kotlin file (they still say `[UI contributor]`, `[AI translation contributor]`, `[Integration contributor]`)
- [ ] ML Kit cited as the external source
