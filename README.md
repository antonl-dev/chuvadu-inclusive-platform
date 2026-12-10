# Chuvadu — Inclusive Digital Platform

**Socially Relevant Project (SRP):** Centralised, accessible digital platform empowering differently abled people by connecting them with employment opportunities, education, skill development, government welfare schemes, and support organisations.

## Repository Structure

- **`android/`** — Native **Kotlin + Android Views (XML + RecyclerView)** app built for low-end / budget Android phones (`minSdk 24`), featuring:
  - Native Android `TextToSpeech` (*Read Page* & per-card *Listen*) and Voice Search (`RecognizerIntent`)
  - TalkBack-friendly layout, `48dp+` touch targets, High Contrast mode, Simple View, and text scaling (`A-` / `A` / `A+`)
  - Multilingual UI (English, Hindi, Tamil) and offline-ready local bookmarks
- **`web/`** — Lightweight, offline-capable **PWA** (vanilla HTML5, CSS, ES6 modules + Service Worker) for desktop evaluators, iOS users, and instant browser previews.

## Quick Start

### Android App (`android/`)
```bash
cd android
# Ensure local.properties points to your Android SDK (e.g. sdk.dir=/home/<user>/Android/Sdk)
./gradlew testDebugUnitTest assembleDebug
```

### Web / PWA (`web/`)
```bash
cd web
npm test
npm start
# Open http://localhost:8080
```
