# Changelog

All notable changes to this project. Dates are UTC.

## [Unreleased]

### Added
- Project architecture: Clean Architecture layers (`core`, `domain`, `data`,
  `presentation`) plus reserved packages `emulator`, `controller`, `library`,
  `settings` for upcoming stages.
- Home screen (Compose/Material 3): hero banner, Continue Playing, Recently
  Played, Favorites, My Games, Gaming Platforms rows. D-Pad/gamepad-navigable
  via standard Compose focus.
- `InMemoryGameRepository` with 10 fictional sample games, used only until
  Room is wired up — this is scaffolding, not a feature.
- Navigation scaffold (`Routes.HOME`, `Routes.GAME`, `Routes.SETTINGS`); Game
  Details and Settings are placeholder screens so navigation itself is
  testable before those screens have real content.
- GitHub Actions workflow (`android-build.yml`): Gradle validation, Kotlin
  compile check, Android Lint, unit tests, debug APK build + artifact upload;
  optional signed release APK build gated on repository secrets being present.
- Unit tests for `InMemoryGameRepository` and `HomeViewModel`.
- UI test for the Home screen's currently-real content (title, My Games
  section, Gaming Platforms row).

### Known limitations at this stage
- No persistence: data resets every process restart (Room is stage 3).
- No real game import / SAF folder scanning yet (stage 4).
- No emulator launching yet (stages 5-6).
- No gamepad-specific input handling beyond default Compose focus traversal
  yet (stage 7).
- No Big Picture full-screen mode toggle yet (stage 8).
- No real cover art / metadata fetching yet (stage 9); cards show a
  deterministic color generated from the title instead.
- Release signing is not configured; `android-build.yml`'s release job will
  report this plainly and skip, rather than produce an unsigned or
  fake-signed APK.
