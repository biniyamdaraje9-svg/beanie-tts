# Beanie — Free, Fully Offline Text-to-Speech Engine

Beanie is a real Android system **TextToSpeechService** (not a reader app). Users can select it in
**Settings → Text-to-speech output**, and it works with **TalkBack, Zema Screen Reader**, and any app
that uses Android's TTS API.

## Languages & voices

| Language | Voices | Status |
|----------|--------|--------|
| English | Male + Female | ✅ Works immediately (built-in offline synthesizer, no download) |
| Amharic (አማርኛ) | Male + Female | ⏳ Model pending — add a `.onnx` model when available |
| Afaan Oromo | Male + Female | ⏳ Model pending — add a `.onnx` model when available |

**Never pretends to speak a language it does not have a model for.** Amharic and Afaan Oromo text
frontends (normalization, sentence splitting) are ready; synthesis reports "missing data" until a
voice model is installed.

English uses a dependency-free offline formant synthesizer, so it works the moment you install the
app — no internet, no model download, light enough for 2 GB RAM phones. If you want natural neural
voices later, drop Piper `.onnx` model files into `Android/data/com.beanie.tts/files/voices/` and
they will be picked up automatically (see Voice models below).

## Features

- Completely offline speech synthesis (after install)
- Male and female voices, selectable per language
- Adjustable speech rate and pitch
- Sentence-by-sentence audio streaming
- Immediate stop / interruption
- 16-bit mono PCM audio, correct Android TTS callbacks
- Low-memory optimization for 2 GB RAM devices
- TalkBack-accessible UI (content descriptions, large touch targets, high contrast)

## Project structure

```
app/src/main/AndroidManifest.xml          # Declares BeanieTtsService + launcher activity
app/src/main/res/xml/tts_service.xml      # Supported languages (en, am, or)
app/src/main/java/com/beanie/tts/tts/
    BeanieTtsService.kt                   # Android TextToSpeechService
    BeanieEngine.kt                       # Engine: language load, speak, stop, callbacks
    VoiceManager.kt                       # Voice registry, defaults, model files
    Synthesizer.kt                        # Synthesizer interface
    FormantSynthesizer.kt                 # English offline synthesizer (built in)
    VoiceManager.kt                       # downloads optional Piper .onnx models when added
    UnavailableSynthesizer.kt             # Honest "model missing" for am/or
    TtsSettingsActivity.kt                # Settings activity stub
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
- Kotlin 1.9.0, AGP 8.2.0, Jetpack Compose
- ARM64 + ARMv7 (via onnxruntime-android when used)

## GitHub Actions (cloud build — no computer needed)

Push this repo to GitHub. On every push to `main`/`master` (or manually via the
**Actions → Build Beanie APK → Run workflow** button), GitHub Actions:

1. Checks out the code
2. Installs JDK 17 and the Android SDK
3. Runs `gradle assembleDebug`
4. Uploads `app-debug.apk` as a workflow artifact (kept 30 days)

Download the APK from the Actions run page → Artifacts → `beanie-debug-apk`.

## Voice models, licenses & install path

- **English:** built-in offline synthesizer — no model file required.
- **Amharic / Afaan Oromo:** no freely licensed neural model is bundled. When a model becomes
  available (e.g. a Piper `.onnx` voice), place it at:

  ```
  /storage/emulated/0/Android/data/com.beanie.tts/files/voices/<voice>.onnx
  ```

  and update `app/src/main/assets/voices/manifest.json` (or add it at runtime via the app).
  VoiceManager then marks that voice available.

Model entries should record: voice id, name, locale, gender, model filename, download URL, and
license (e.g. CC0, CC-BY, or similar permissive license). Do not redistribute models whose license
forbids it.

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
- `app/src/main/java/com/beanie/tts/**` (all Kotlin files)
- `.github/workflows/build.yml`
- `README.md`, `.gitignore`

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

Beanie is now the system TTS engine: TalkBack, Zema Screen Reader, and any app using Android's
TTS API will speak through Beanie, completely offline.

## Testing
- Open the Beanie app → **Test** → type text → **Speak**. You should hear English immediately.
- In **Settings** try different rate/pitch and male/female voices.
- Turn on TalkBack and navigate the UI; every control is labelled.

## License
Beanie is free software. English synthesis uses a built-in offline synthesizer (no third-party
model). Amharic/Afaan Oromo models are user-supplied; respect each model's license.
