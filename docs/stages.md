# Development stages

Tracks the 10 stages from the original project spec and this CI/testing
addendum. Updated as each stage lands; see CHANGELOG.md for details.

- [x] Stage 1 — Project + base architecture
- [x] Stage 2 — Home screen design
- [x] Stage 3 — Game library + Room database (search/filter/sort; no
      migrations yet, no add/import yet — that's stage 4)
- [x] Stage 4 — Adding games + SAF folder scanning (manual add + folder scan
      with conservative extension mapping; no recursive deep scan, no
      Android/installed-app games, no metadata editing yet)
- [ ] Stage 5 — Platforms + Emulator Profiles
- [ ] Stage 6 — Launching Android games + compatible emulators
- [ ] Stage 7 — Gamepad support
- [ ] Stage 8 — Big Picture Mode
- [ ] Stage 9 — Metadata + cover art
- [ ] Stage 10 — Testing, bug fixes, APK prep
- [x] CI/CD — GitHub Actions cloud build, lint, unit tests, APK artifact
- [ ] CI/CD — Instrumented (on-device) UI test job
- [ ] CI/CD — Release signing (needs user-provided keystore secrets)
