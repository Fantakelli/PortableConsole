# Contributing

This project is developed stage-by-stage (see the original spec's 10 stages).
Each stage must compile and pass its tests before the next one starts.

## Branching

- `main` only receives code that has passed CI (see `BUILDING.md`).
- Create a branch per stage or per feature: `stage-3-room-database`,
  `fix-home-screen-focus`, etc.
- Open a Pull Request into `main`. Do not push directly to `main` for
  anything beyond trivial doc fixes.
- Squash or keep history as you prefer, but keep commit messages descriptive:
  `stage3: add Room entities and DAOs`, not `wip` or `fix`.

## Before opening a PR

1. Confirm GitHub Actions is green on your branch (Actions tab shows ✅).
2. If you changed behavior, update `CHANGELOG.md` under `[Unreleased]`.
3. If you added a feature with no automated test, say so explicitly in the PR
   description and why (e.g. "requires a physical gamepad, not testable in
   CI").

## What not to do

- Don't disable a lint check or delete a failing test to make CI pass —
  fix the underlying issue, or explain in the PR why the check doesn't apply.
- Don't commit ROM files, BIOS files, API keys, keystores, or passwords.
  `.gitignore` already excludes common keystore/secret file patterns; extend
  it rather than removing entries.
- Don't claim a stage is "done" in a PR description if its tests are stubs —
  reference `TESTING.md`'s coverage notes honestly.
