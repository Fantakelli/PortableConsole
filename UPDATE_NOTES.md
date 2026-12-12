# Update Notes

One entry per `PortableConsole-Update.zip` you receive. Newest first.

---

## v0.4.1 — 2026-12-09

**Type:** Bug fix (UI only, no schema change — your local database is NOT
wiped by this update).

### Fixed
- "Enter manually" tab on Add Emulator Profile was unscrollable past the
  Package ID field — platform chips, launch method, and Save were all
  unreachable. Root cause and fix are detailed in `CHANGELOG.md`; short
  version: two independently-"scrolling" regions, one of which had no actual
  height bound to scroll within. Now there's a single, properly-bounded
  scroll region for the whole screen body in both tabs.

### Tests run before this ZIP was created
- Same sandbox limitation as always — structural + brace-balance checks
  only, no real Gradle/Compose build. This was a layout-only change (no new
  files, no logic change), so the existing `EmulatorsViewModelTest` suite is
  unaffected and still covers the ViewModel logic underneath this screen.
- **Please re-check "Enter manually" specifically** after this update — a
  layout bug that only showed up on a real screen size is exactly the kind
  of thing I can't fully verify without one.

---

## v0.4.0 — 2026-12-07

**Type:** Feature update — Stage 5 (Emulator Profiles).

### Added
- Emulator Profiles screen (icon on Home) — per-platform default emulator,
  with a count of compatible profiles when no default is set yet.
- Add Emulator Profile: pick from your installed apps (real package IDs,
  nothing guessed) or enter one manually for an app you'll install later.
- Multi-select platforms per profile + launch method (ACTION_VIEW /
  ACTION_SEND — the two standard Android mechanisms).
- Live "Installed" / "Not installed" badge per profile in the picker.
- `<queries>` manifest entry so the installed-app picker actually works on
  Android 11+ (package visibility) — see CHANGELOG for why this matters.
- Tests: `EmulatorsViewModelTest` + new `InMemoryEmulatorRepository` double.

### Changed
- Room schema v1 → v2 (two new tables). Same destructive-migration caveat
  as every schema change so far — see "Known gap" below.

### Removed
- Nothing.

### Known gaps — please read
- **Local DB wipes again** on this update (schema version bump + still no
  real migrations). Expected, not a regression.
- **No seeded "suggested emulators" list.** I deliberately did not hardcode
  package IDs for RetroArch, PPSSPP, DraStic, etc. from memory — the project
  rules explicitly forbid inventing package IDs, and I don't have reliable
  network access in the environment that prepares these ZIPs to verify a
  whole catalog of them confidently. The "Pick installed app" tab is the
  safe path: it reads real data from your device, so nothing can be wrong.
  If you want a short suggested list, ask me specifically and I'll verify
  each one with a web search rather than guess.
- Nothing launches yet. Setting a default emulator right now only writes a
  row to a table — stage 6 is what makes "Play" actually do something with
  it.
- A manually-entered package ID isn't validated against anything beyond
  "not installed right now" — a typo'd ID would look identical to a correct
  but not-yet-installed one until stage 6 tries to launch it.

### Tests run before this ZIP was created
- Same sandbox limitation as always: no real Gradle/KSP build here.
  Structural check + brace-balance heuristic only.
- `InstalledAppLister` and the `<queries>` manifest entry it depends on have
  **zero automated verification** — they only mean anything on a real
  device. Please check "Pick installed app" shows your actual installed
  apps (not an empty list) early, since that's the part of this update most
  likely to behave differently than expected.
- **Authoritative check:** push and watch `Android Build` in Actions, as
  always.

---

## v0.3.0 — 2026-12-07

**Type:** Feature update — Stage 4 (manual add + SAF folder scanning).

### Added
- "Add Game" screen (title/platform/developer/description) + "+" icon on
  Library.
- "Scan folder for games" icon on Library — picks a folder via Android's SAF
  folder picker, matches files by extension to a platform, imports new ones,
  skips duplicates on re-scan (matched by content URI).
- `RomExtensionMapper` — deliberately leaves ambiguous formats (`.iso`,
  `.bin`, `.cue`, `.chd`) unmapped rather than guessing wrong; see
  `CHANGELOG.md` for the full rationale and the exact extension list.
- `Game.contentUri` field (for stage 6's future launcher).
- Tests: `RomExtensionMapperTest`, plus `addManualGame`/`importScannedGames`
  cases in `InMemoryGameRepositoryTest`.

### Changed
- `GameEntity` gained a nullable `contentUri` column — **this is a schema
  change**. See "Known gap" below.

### Removed
- Nothing.

### Known gaps — please read
- **This wipes your local library on upgrade.** Stage 3's
  `fallbackToDestructiveMigration()` is still active, and this update adds a
  database column. Room will drop and recreate the local table on first
  launch after updating — you'll see the 10 sample games again, not
  whatever you'd added before. Expected for now; will be fixed with real
  migrations before any public release.
- Folder scan is one-level-deep (root + immediate subfolders), not fully
  recursive.
- No Android/installed-app game support via this flow yet.
- No way to edit a game's platform/metadata after adding — if the scanner
  skips a file as ambiguous, your only option right now is "Add Game"
  manually for it.
- Tapping a scanned game still only reaches the Game Details placeholder —
  nothing can actually launch yet (stage 6).

### Tests run before this ZIP was created
- **Still not a real Gradle/KSP/Kotlin build** — same sandbox limitation as
  every prior ZIP. Structural check (new files present/non-empty) + brace
  balance heuristic only.
- `FolderScanner`'s actual SAF traversal logic has **no automated test at
  all** yet (see `TESTING.md` for why) — it's the one new piece of this
  update I have the least confidence in without a real device. Please try
  "Scan folder" against an actual folder of ROM files early and tell me what
  happens; I'd rather hear about a real bug there than have you discover it
  quietly later.
- **Authoritative check:** push and watch `Android Build` in Actions, same as
  always.

---

## v0.2.0 — 2026-12-07

**Type:** Feature update — Stage 3 (Room Database + Library screen).

### Added
- Real persistence: Room database replaces the in-memory sample repository
  as the app's actual data source. Same 10 sample games are seeded once on
  first launch, so the app looks the same on first run as before — but now
  your favorites/changes actually persist across restarts.
- A real Library screen: search box, platform filter chips, 3 sort orders
  (Title A–Z / Recently Played / Most Played), reachable from a new icon on
  the Home screen's top bar.
- `GameRepository.recordLaunch()` — not called from the UI yet (that's
  stage 6), but implemented and tested at the database layer.
- Unit tests for the new `LibraryViewModel` (search/filter/sort logic).
- Instrumented `GameDaoTest` against a real in-memory Room database.

### Changed
- `app/build.gradle.kts`: Room + KSP dependencies added; versionCode 2→3,
  versionName 0.1.1→0.2.0.
- Root `build.gradle.kts` and `gradle/libs.versions.toml`: KSP plugin added.
- `AppContainer` now requires a `Context` (to open the Room database).
- Home screen's "My Games" row now shows up to 10 items; full list lives in
  the new Library screen.

### Removed
- Nothing. `InMemoryGameRepository` is kept intentionally — it's now a test
  double used by ViewModel unit tests, not dead code.

### Known gaps — please read
- No Room migrations yet (`fallbackToDestructiveMigration()`); fine for now,
  must change before a real release.
- Still no way to add your own games (stage 4) — library only shows the
  seeded sample titles.
- Instrumented tests (`GameDaoTest`, `HomeScreenUiTest`) aren't in the cloud
  CI run yet — only `testDebugUnitTest` runs there today.

### Tests run before this ZIP was created
- **Not a real Gradle/KSP/Kotlin build, Lint run, or Unit Test run** — same
  limitation as every prior ZIP: the environment that prepares these has no
  network and no Android SDK, so Gradle itself cannot execute here. What was
  actually done:
  - Structural check: every new/changed file for this stage exists and is
    non-empty.
  - Heuristic brace-balance check on every `.kt` file in the project.
  - Manual cross-check that both `GameRepository` implementations
    (`RoomGameRepository`, `InMemoryGameRepository`) override all 3 interface
    methods, by grepping override counts against the interface's method
    count.
- **Authoritative check:** push this update and watch the `Android Build`
  run in the Actions tab. Room + KSP annotation processing in particular is
  exactly the kind of thing that can fail at real compile time in ways this
  sandbox's checks can't catch (e.g. a Room schema validation error) — don't
  treat this ZIP as "verified," treat it as "ready to try."

---

## v0.1.1 — 2026-12-07

**Type:** Infrastructure-only update (no app features added or changed).

### Added
- `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties` —
  standard Gradle wrapper scripts, committed for the first time.
- `.github/workflows/bootstrap-gradle-wrapper.yml` — one-time manual workflow
  to generate and commit a verified `gradle-wrapper.jar` using GitHub's own
  Gradle + network access (see note below on why it's not included yet).
- `scripts/apply_update_android.sh` — Termux script that safely replaces all
  tracked project files with a new update ZIP's contents, without touching
  `.git`, keystores, or secret files.
- `UPDATE_NOTES.md` (this file).

### Changed
- `app/build.gradle.kts`: versionCode 1 → 2, versionName 0.1.0 → 0.1.1.
- `BUILDING.md`: documents the ZIP-based update workflow end to end.
- `README.md`: updated install/update instructions for the ZIP process.

### Removed
- Nothing.

### Fixed
- N/A (no bugs were open against the app itself at this point — the two
  previous fixes were to `.github/workflows/android-build.yml` directly on
  GitHub, not delivered via a ZIP, and are already recorded in that file's
  own history / your repo's commits).

### Known gap — please read
- `gradle/wrapper/gradle-wrapper.jar` is **not included in this ZIP**. It's a
  binary normally generated by `gradle wrapper` with network access, which
  isn't available in the environment that builds these ZIPs. It is not
  required for your cloud builds (`android-build.yml` installs Gradle itself
  via `gradle/actions/setup-gradle@v4`). If you want a working `./gradlew`
  (e.g. to experiment from Termux), run the **Bootstrap Gradle Wrapper**
  workflow once from the Actions tab — see `gradle/wrapper/README.md`.

### Tests run before this ZIP was created
- **Not a real Gradle/Kotlin compile, Lint, or Unit Test run** — the
  environment that prepares these ZIPs has no network and no Android SDK, so
  it cannot execute Gradle. What was actually checked:
  - Structural check: every path listed in this ZIP's manifest (below) is
    present and non-empty.
  - Manual review of the 3 new/changed text files for syntax issues.
- **Authoritative check:** push this update and let `android-build.yml` run —
  that cloud build is the real compile + Lint + unit test gate. Treat this
  ZIP as "ready to try," not "verified green."

### Files in this ZIP (top-level)
```
settings.gradle.kts
build.gradle.kts
gradle.properties
gradlew
gradlew.bat
gradle/
app/
.github/
README.md
CHANGELOG.md
CONTRIBUTING.md
BUILDING.md
TESTING.md
UPDATE_NOTES.md
docs/
scripts/
.gitignore
```
