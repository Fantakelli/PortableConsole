# Portable Console

Turns an Android phone into a portable gaming-console frontend (inspired by Daijishō,
ES-DE, Steam Big Picture). Built with Kotlin, Jetpack Compose and Material 3.

## Current status

Stages completed so far: **1 (project architecture)** and **2 (Home screen)**.
See `CHANGELOG.md` for exactly what exists today versus what's still a placeholder.

## Install the app on your phone (no PC required)

1. Open this repository's **Actions** tab on GitHub (web or GitHub Mobile app).
2. Pick the latest successful run of **Android Build** on the `main` branch.
3. Under **Artifacts**, download `PortableConsole-debug` — this contains
   `PortableConsole-debug.apk`.
4. On your phone, open the downloaded file. Android will ask to allow installing
   from this source the first time; allow it, then install.
5. This is a debug build for testing: expect placeholder screens for anything
   not yet listed as done in `CHANGELOG.md`.

No Android Studio installation is required to install or try the app.

## Developing from a phone only

See `BUILDING.md` for how Gradle validation, Kotlin compilation, Lint, unit
tests and the APK build all run on GitHub's cloud runners via GitHub Actions —
nothing needs to run on your device. See `TESTING.md` for what the test suite
currently covers and what's intentionally not tested yet. See `CONTRIBUTING.md`
for the branch/commit/PR workflow.

## Project layout
app/src/main/java
app/src/main/java/com
```
app/src/main/java/com/portableconsole/
  core/          theme, shared utilities
  domain/        models + repository interfaces (platform-agnostic)
  data/          repository implementations (Room arrives in stage 3)
  presentation/  Compose screens, ViewModels, navigation
  emulator/      Emulator Profiles (stage 5) — not yet implemented
  controller/    gamepad input handling (stage 7) — not yet implemented
  library/       game library + SAF scanning (stage 3-4) — not yet implemented
  settings/      settings screens/storage (later stages) — not yet implemented
.github/workflows/android-build.yml   cloud CI: lint, tests, debug/release APK
docs/                                 development stage notes
```
