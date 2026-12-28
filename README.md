# Beanie TTS — Offline Android Text-to-Speech Engine

Beanie is an Android system **TextToSpeechService** (not a reader app). Users can select it in
**Settings → Text-to-speech output**, and it works with **TalkBack, Zema Screen Reader**, and any app
that uses Android's TTS API.

## Languages & voices

| Language | Voices | Status |
|----------|--------|--------|
| English (US) | Female Amy + Male Joe | ✅ Bundled Piper neural voices; work offline after install |
| Amharic (አማርኛ) | Male + Female | ⏳ No usable voice package is included |
| Afaan Oromo | Male + Female | ⏳ No usable voice package is included |

Beanie reports Amharic and Afaan Oromo as missing voice data; it does not expose unavailable voices
to Android as ready-to-use voices. The English voices are locally synthesized by bundled Piper
models through sherpa-onnx; no network or phone-installed voice is needed for English speech.

The Android TTS service exposes both English voices at once, keeps a separate default for each
language, and streams synthesized audio through Android's standard callbacks.

## Features

- Offline speech synthesis for bundled American English male and female voices
- Per-language default voice selection, with all installed language voices exposed together
- Adjustable speech rate and pitch
- PCM audio streamed to Android in bounded chunks
- Immediate stop / interruption
- 16-bit mono PCM audio, correct Android TTS callbacks
- TalkBack-accessible UI (content descriptions, large touch targets, high contrast)

## Project structure

```
app/src/main/AndroidManifest.xml          # Declares BeanieTtsService + launcher activity
app/src/main/res/xml/tts_service.xml      # Engine metadata and settings activity
app/src/main/java/com/beanie/tts/tts/
    BeanieTtsService.kt                   # Android TextToSpeechService
    BeanieEngine.kt                       # Engine: language load, speak, stop, callbacks
    PiperSynthesizer.kt                   # Bundled Piper models through sherpa-onnx
    VoiceManager.kt                       # Voice registry and per-language defaults
    Synthesizer.kt                        # Synthesizer interface
    UnavailableSynthesizer.kt             # Honest "model missing" for am/or
    TtsSettingsActivity.kt                # Opens the voice configuration screen
app/libs/sherpa-onnx-1.13.2.aar           # Offline Android inference runtime
app/src/main/assets/voices/piper/         # Bundled English ONNX models and eSpeak data
app/src/main/java/com/beanie/tts/language/
    TextProcessor.kt, EnglishProcessor.kt, AmharicProcessor.kt, OromoProcessor.kt
    EnglishG2P.kt
app/src/main/java/com/beanie/tts/ui/
    BeanieApp.kt, MainScreen.kt, VoicesScreen.kt, SettingsScreen.kt, TestScreen.kt
    SpeechPlayer.kt, BeanieViewModel.kt, BeanieAppActivity.kt
    theme/Theme.kt
.github/workflows/build.yml               # CI: builds debug APK on push
```

## Build requirements

- minSdk 24, targetSdk 34
- Gradle Kotlin DSL
- Kotlin 1.9.20, AGP 8.6.0, Gradle 8.7, Jetpack Compose
- sherpa-onnx 1.13.2 Android runtime (vendored AAR)
- ARM64 + ARMv7 native runtime plus bundled Amy/Joe voice assets

## GitHub Actions (cloud build — no computer needed)

Push this repo to GitHub. On every push to `main`/`master` (or manually via the
**Actions → Build Beanie APK → Run workflow** button), GitHub Actions:

1. Checks out the code
2. Installs JDK 17 and the Android SDK
3. Runs `gradle assembleDebug`
4. Uploads `app-debug.apk` as a workflow artifact (kept 30 days)

Download the APK from the Actions run page → Artifacts → `beanie-debug-apk`.

## Voice packages and current limitations

- **English:** Piper Amy (female) and Joe (male), US English, medium int8 models. The models and
  eSpeak-NG phonemizer data are bundled in the APK.
- **Amharic / Afaan Oromo:** voice entries are placeholders and are not usable. The current app
  does not include compatible voice models, so copying an arbitrary model file into the app will
  not enable speech.
- The voice assets add roughly 54 MB and the inference runtime AAR adds roughly 55 MB. Attribution,
  licenses, and verified source hashes are in [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
- Piper's eSpeak phonemizer requires a filesystem directory, not an APK asset path. On first
  synthesis Beanie copies only the phonemizer data into app-private storage; it does not copy or
  preload the other voice model.
- The Home and Test screens show a scrollable speech debug log. It records asset checks, phonemizer
  extraction, model load, generated samples, audio output setup, playback, and visible errors.

## Step-by-step: upload to GitHub, build, install, select as engine

You only need your Android phone and a GitHub account.

### 1. Create the GitHub repository
- On your phone, go to github.com and create a new repository (e.g. `beanie-tts`). Make it public or private.
- Do **not** initialize it with a README (we already have one).

### 2. Upload the project files
From your phone's file manager (or a Git client app), upload every file in this workspace to the
repository's `main` branch. Key files to include (all paths are relative to the repo root):

- `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/**` (all XML, drawables, values)
- `app/libs/sherpa-onnx-1.13.2.aar`
- `app/src/main/assets/voices/piper/**`
- `app/src/main/java/com/beanie/tts/**` (all Kotlin files)
- `.github/workflows/build.yml`
- `README.md`, `THIRD_PARTY_NOTICES.md`, `LICENSE`, `licenses/**`, `.gitignore`

If you have a Git client on your phone:

```sh
git init
git add .
git commit -m "Initial Beanie TTS release"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/beanie-tts.git
git push -u origin main
```

### 3. Build the APK
- Open the repository on GitHub → **Actions** → **Build Beanie APK**.
- Click **Run workflow** (or it runs automatically on push).
- When it finishes, click the run → **Artifacts** → download `beanie-debug-apk` (`app-debug.apk`).

### 4. Install on your phone
- Open the downloaded `app-debug.apk` in your phone's file manager.
- If asked, enable **Install unknown apps** for your browser/file manager, then tap **Install**.
- Open **Beanie** from your app launcher.

### 5. Select Beanie as the system TTS engine
- Open **Settings → Accessibility → Text-to-speech output** (exact path varies by device; on some
  devices it's **Settings → Languages & input → Text-to-speech output**).
- Under **Preferred engine** (or **Text-to-speech output engine**), choose **Beanie**.
- Tap **Beanie** to open its settings: adjust speech rate, pitch, and the default voice per language.

Beanie is now the system TTS engine. English requests use the bundled offline Piper voices;
Amharic and Afaan Oromo remain unavailable until compatible voice packages are integrated.

## Testing
- Open the Beanie app → **Test** → type text → **Speak**. You should hear English immediately.
- In **Settings** try different rate/pitch and male/female voices.
- Turn on TalkBack and navigate the UI; every control is labelled.

## License
Beanie is distributed under GPL-3.0; see [`LICENSE`](LICENSE). Third-party licenses and voice
package attributions are listed in [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
