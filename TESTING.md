# Testing

## What's covered today

Tests exist only for code that is actually implemented (see `CHANGELOG.md`).
Writing tests against placeholder screens would just verify the placeholder,
not a feature, so that's deliberately deferred.

**Unit tests** (`app/src/test/.../domain`, `.../presentation/home`,
`.../presentation/library`):
- `InMemoryGameRepositoryTest` — sample data is present; `setFavorite` updates
  only the targeted game and is a no-op for an unknown id. (Used as a fast
  test double; the app itself now runs on `RoomGameRepository`, see below.)
- `HomeViewModelTest` — `recentlyPlayed` is ordered most-recent-first;
  `favorites` only contains favorited games; `toggleFavorite` flips state.
- `LibraryViewModelTest` — search is case-insensitive and matches title;
  platform filter restricts and clears correctly; `TITLE_AZ` and
  `MOST_PLAYED` sort orders are verified against the actual sorted output.
- `RomExtensionMapperTest` — recognized extensions map to the right platform
  (case-insensitively); deliberately-ambiguous extensions (`.iso`, `.bin`,
  `.cue`, `.chd`) return null on purpose; unknown/missing extensions return
  null.
- `InMemoryGameRepositoryTest` additions — `addManualGame` appends a visible
  new game; `importScannedGames` adds new entries and, on a second call with
  the same entries (simulating a re-scan), skips all of them as duplicates
  rather than adding them again.
- `EmulatorsViewModelTest` (with a new `InMemoryEmulatorRepository` test
  double) — a profile is only listed as compatible for the platforms it
  declares; `setDefault` only affects the platform it was called for;
  `deleteProfile` clears it as anyone's default too; adding a profile with
  no platforms selected is rejected rather than silently saved.

**Instrumented tests** (`app/src/androidTest/...`, need a device/emulator —
not plain JVM):
- `HomeScreenUiTest` — Home screen renders its title and the "My Games" /
  "Gaming Platforms" sections.
- `GameDaoTest` — against a real in-memory Room database: insert + observe,
  `setFavorite` touches only the targeted row, `recordLaunch` increments the
  count and sets the timestamp, `delete` removes the row. This is the
  database layer the original spec's "Unit Tests: Проверка базы данных"
  asked for; it's instrumented rather than a plain JVM unit test because
  Room needs the Android SQLite driver to run for real (versus mocking it,
  which would just test the mock).

## Not yet covered, and why

| Requested area | Status |
|---|---|

| Settings | Pending later stage |
| Game Details page content | Currently a placeholder screen |
| Launching an external emulator/app | Needs stage 6 (Intent-based launch) |
| Gamepad-specific input (vs. generic focus) | Needs stage 7; CI runners have
  no physical gamepad hardware — this will need either an instrumented fake
  input source or manual on-device testing, noted when stage 7 lands |
| Room schema migrations | Stage 3 uses `fallbackToDestructiveMigration()` —
  fine during early development, but must be replaced with real `Migration`
  objects + tests before any release that real users' data must survive |
| `FolderScanner` itself (real SAF/`DocumentFile` traversal) | Only the pure
  `RomExtensionMapper` is unit-tested. `FolderScanner` needs a real or faked
  `DocumentFile` tree, which means either an instrumented test with actual
  SAF documents or introducing a seam to inject a fake `DocumentFile` —
  neither exists yet. Until then, folder scanning is verified manually on a
  device, not by an automated test. |
| `InstalledAppLister` (real `PackageManager` queries) | Only reachable on a
  real device/emulator with other apps installed — not unit-tested. The
  `<queries>` manifest declaration it depends on is also unverified by any
  automated test; if the installed-app picker ever shows fewer apps than
  expected on a real device, check that element first. |
| Actually launching a game via a profile's packageId/launchMethod | Stage 6.
  Emulator Profiles are pure configuration until then — nothing calls
  `startActivity` yet. |

CI's Android Lint and unit test steps run on every push/PR regardless of this
table; this table only tracks the *feature-specific* tests the original spec
asked for, mapped to the stage that will introduce the feature they test.
Note: `android-build.yml` currently runs `testDebugUnitTest` only — the
instrumented tests (`GameDaoTest`, `HomeScreenUiTest`) need an emulator/device
and are not yet wired into the cloud workflow; see the note already in this
file's earlier section about adding an `android-emulator-runner` job.

## Running tests yourself without a PC

Push or open a PR; the Actions run executes `testDebugUnitTest` automatically
and uploads `unit-test-report` and `lint-report` artifacts you can open from
GitHub Mobile. Instrumented UI tests (`androidTest`) are not currently wired
into `android-build.yml` because they need a running emulator/device image;
see the note in the workflow file if you want this added — it requires an
`reactivecircus/android-emulator-runner` (or similar) step and a slower,
separate job.
