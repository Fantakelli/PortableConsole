# Why `gradle-wrapper.jar` is not committed here

`gradlew` / `gradlew.bat` are plain scripts and are safe to hand-write — they're
standard Gradle boilerplate. `gradle-wrapper.jar`, however, is a compiled
binary that is normally produced by running `gradle wrapper` with real network
access (it downloads/embeds the wrapper launcher). This project is developed
in a sandbox with no network and no local Gradle install, so that binary
cannot be generated or verified here.

**This does not block your cloud builds.** `android-build.yml` uses
`gradle/actions/setup-gradle@v4` to install Gradle directly and runs plain
`gradle` commands — it does not depend on this wrapper at all.

To get a real, verified `gradle-wrapper.jar` committed (useful if you ever
want `./gradlew` to work, e.g. from Termux), run the one-time workflow
**Bootstrap Gradle Wrapper** from the Actions tab (manual trigger). It runs
`gradle wrapper` on GitHub's own runner — which has both Gradle and network —
and commits the resulting jar back to this branch.
