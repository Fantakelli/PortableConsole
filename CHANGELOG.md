# Changelog

All notable changes to this project. Dates are UTC.

## [0.3.0] - 2026-12-07

Stage 4: adding your own games — manually, and by scanning a folder via SAF.

### Added
- **Add Game manually**: new screen (title, platform, developer, description)
  reachable from a "+" icon on the Library screen.
- **Scan folder for games**: new icon on the Library screen opens Android's
  folder picker (`ACTION_OPEN_DOCUMENT_TREE`, Storage Access Framework — no
  broad storage permission requested). Scans the chosen folder plus one level
  of subfolders, matches file extensions to a platform, and imports new
  matches. Re-scanning the same folder skips files already in your library
  (matched by their SAF content URI) instead of duplicating them.
- `RomExtensionMapper`: maps unambiguous ROM extensions (`.nes`, `.sfc`/`.smc`,
  `.gba`, `.nds`, `.3ds`/`.cia`, `.n64`/`.z64`/`.v64`, `.gen`/`.md`/`.smd`,
  `.gdi`, `.pbp`, `.zip`→Arcade) to a `Platform`. Deliberately does **not**
  guess for `.iso`/`.bin`/`.cue`/`.chd`/`.cso`, since those are shared across
  many platforms and there's no metadata-edit screen yet to fix a wrong
  guess — those files are skipped, with a note that you can add them
  manually for now.
- `GameRepository.addManualGame(...)` and `.importScannedGames(...)`,
  implemented in both `RoomGameRepository` and `InMemoryGameRepository`.
- `Game.contentUri`: new field holding the SAF URI of an imported game's
  file, for stage 6 to actually launch it later. Null for manually-added
  games with no linked file.
- Unit tests: `RomExtensionMapperTest` (recognized vs. deliberately-ambiguous
  vs. unknown extensions), plus new `InMemoryGameRepositoryTest` cases for
  `addManualGame` and duplicate-safe `importScannedGames`.

### Changed
- `GameEntity` gained a nullable `contentUri` column.

### Known limitations at this stage
- **Schema change, no migration**: this adds a column to the Room schema.
  `fallbackToDestructiveMigration()` is still in effect from stage 3, so
  upgrading from v0.2.0 wipes the local database (you'll see the 10 sample
  games again, freshly reseeded) — any games you'd added by then are lost.
  This is expected during early development; real migrations land before any
  public release.
- Folder scanning only goes one level into subfolders (not fully recursive),
  to keep it fast on a phone.
- Android games (installed apps) still can't be added this way — that needs
  querying installed packages, not folder scanning, and isn't built yet.
- Scanned/added games have no cover art, screenshots, or edited metadata yet
  — that's stage 9. You also can't yet edit a game's platform after the fact
  if the scanner skipped it as ambiguous.
- Nothing launches yet from a tap on "Play" — `contentUri` is stored but
  unused until stage 6 wires it to an actual emulator/Intent launch.

## [0.2.0] - 2026-12-07

Stage 3: real persistence + a real library screen.

### Added
- Room database (`PortableConsoleDatabase`, `GameEntity`, `GameDao`) with a
  one-time seed of the same 10 sample games used previously, so the app
  isn't empty on first launch.
- `RoomGameRepository`, now the app's actual `GameRepository` implementation
  (wired in `AppContainer`). `InMemoryGameRepository` is kept as a fast test
  double for ViewModel unit tests — it's no longer used by the running app.
- Library screen (`Routes.LIBRARY`): search by title, filter by platform
  (chips, including "All"), sort by Title A–Z / Recently Played / Most
  Played, in a scrollable grid. Reachable from a new icon in the Home
  screen's top bar.
- `GameRepository.recordLaunch(gameId)` — bumps launch count and timestamp;
  not yet called anywhere (Game Details / actual launching is stage 6), but
  the Room-backed implementation and its DAO query are tested now.
- Unit tests: `LibraryViewModelTest` (search, filter, both sort orders).
- Instrumented test: `GameDaoTest` against a real in-memory Room database.

### Changed
- `AppContainer` now takes a `Context` (needed to open the Room database).
- Home screen's "My Games" row is capped at 10 items (the full list lives in
  Library now).
- Gradle: added Room (`room-runtime`, `room-ktx`, `room-compiler` via KSP)
  and the KSP Gradle plugin.

### Known limitations at this stage
- No schema migrations yet — `fallbackToDestructiveMigration()` is used,
  acceptable for development but would silently wipe a real user's library
  on a schema change; must be replaced before any public release.
- No way to add/import games yet (stage 4) — the library only ever shows
  the seeded sample games.
- `recordLaunch` exists but nothing calls it yet; Game Details (stage 6) will
  call it when "Play" actually launches something.
- Instrumented tests (`GameDaoTest`, `HomeScreenUiTest`) still aren't wired
  into `android-build.yml`'s cloud run — see `TESTING.md`.

## [0.1.1] - 2026-12-07

Infrastructure-only update delivered as `PortableConsole-Update.zip`. See
`UPDATE_NOTES.md` for the full version-by-version log going forward; this
entry just marks the point where that process started.

### Added
- Gradle wrapper scripts (`gradlew`, `gradlew.bat`,
  `gradle/wrapper/gradle-wrapper.properties`); the wrapper jar itself is
  generated by a dedicated CI workflow rather than hand-written — see
  `gradle/wrapper/README.md`.
- `scripts/apply_update_android.sh` and `scripts/make_update_zip.sh` for the
  ZIP-based update workflow.
- `.github/workflows/bootstrap-gradle-wrapper.yml`.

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
