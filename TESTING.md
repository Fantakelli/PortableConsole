# Testing

## What's covered today

Tests exist only for code that is actually implemented (see `CHANGELOG.md`).
Writing tests against placeholder screens would just verify the placeholder,
not a feature, so that's deliberately deferred.

**Unit tests** (`app/src/test/.../domain`, `.../presentation/home`):
- `InMemoryGameRepositoryTest` — sample data is present; `setFavorite` updates
  only the targeted game and is a no-op for an unknown id.
- `HomeViewModelTest` — `recentlyPlayed` is ordered most-recent-first;
  `favorites` only contains favorited games; `toggleFavorite` flips state.

**UI tests** (`app/src/androidTest/.../HomeScreenUiTest`):
- Home screen renders its title and the "My Games" / "Gaming Platforms"
  sections.

## Not yet covered, and why

| Requested area | Status |
|---|---|
| Database tests | Pending stage 3 (Room not implemented yet) |
| Game file handling, SAF import | Pending stage 4 |
| Emulator Profiles | Pending stage 5 |
| Settings | Pending later stage |
| Library search / navigation to library | Library screen doesn't exist yet |
| Game Details page content | Currently a placeholder screen |
| Launching an external emulator/app | Needs stage 6 (Intent-based launch) |
| Gamepad-specific input (vs. generic focus) | Needs stage 7; CI runners have
  no physical gamepad hardware — this will need either an instrumented fake
  input source or manual on-device testing, noted when stage 7 lands |

CI's Android Lint and unit test steps run on every push/PR regardless of this
table; this table only tracks the *feature-specific* tests the original spec
asked for, mapped to the stage that will introduce the feature they test.

## Running tests yourself without a PC

Push or open a PR; the Actions run executes `testDebugUnitTest` automatically
and uploads `unit-test-report` and `lint-report` artifacts you can open from
GitHub Mobile. Instrumented UI tests (`androidTest`) are not currently wired
into `android-build.yml` because they need a running emulator/device image;
see the note in the workflow file if you want this added — it requires an
`reactivecircus/android-emulator-runner` (or similar) step and a slower,
separate job.
