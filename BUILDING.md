# Building (entirely from GitHub's cloud, no PC/Android Studio needed)

## Updating the project via ZIP (the normal workflow for this repo)

Each update to this project is delivered as one file: `PortableConsole-Update.zip`.
It's a complete, current copy of the project — not a diff — with no outer
wrapping folder, so its contents (`app/`, `settings.gradle.kts`, `.github/`,
etc.) land directly in your repo root when extracted there.

**What's deliberately excluded from every ZIP** (so you never need to worry
about these being overwritten or leaked):
`.git/`, `build/`, `.gradle/`, `local.properties`, any keystore (`*.keystore`,
`*.jks`), anything matching `*secret*` or `*.env`.

### Applying an update — recommended path (Termux)

Termux gives you a real `git` and shell on your phone, so updates are a
review-then-push flow instead of a blind overwrite.

One-time setup:
```
pkg install git unzip -y
termux-setup-storage
git clone https://github.com/<you>/PortableConsole.git
cd PortableConsole
```
(Use a GitHub Personal Access Token as the password when prompted — create
one at GitHub → Settings → Developer settings → Personal access tokens.)

Every update after that:
```
cd PortableConsole
git pull
./scripts/apply_update_android.sh ~/storage/downloads/PortableConsole-Update.zip
# review the `git status` output the script prints
git add -A
git commit -m "Update to vX.Y.Z"
git push
```
The script refuses to run if you have uncommitted local changes (so it can't
silently destroy anything), deletes tracked files except secrets/`.git`, then
extracts the new ZIP — it never commits or pushes for you, so you always get
to look at `git status` first.

### Applying an update without Termux (GitHub Mobile/web only, less safe)

If you really don't want to install Termux: delete the files you see listed
in the ZIP's root one by one via GitHub's web UI, then use **Add file →
Upload files** to add the extracted contents back. This is slower, doesn't
protect you from mistakes the way the script does, and mobile browsers
sometimes can't upload a whole folder tree at once — Termux is strongly
preferred for anything beyond a one-file tweak.

### After pushing, either way

Open the **Actions** tab and check the **Android Build** run. That's the real
verification — see the next section for exactly what it checks. A ZIP's own
`UPDATE_NOTES.md` may say "structural check only, not a real build" (see
`UPDATE_NOTES.md` for what that distinction means) — only a green Actions run
means the code actually compiles, lints clean, and passes its tests.

---

## Automatic builds

`.github/workflows/android-build.yml` runs on every push, every pull request,
on manual trigger, and when a GitHub Release is published. It runs on
GitHub-hosted `ubuntu-latest` runners — your phone or PC does no compilation.

**Note:** this repository does not (yet) commit a Gradle wrapper
(`gradlew` / `gradlew.bat` / `gradle/wrapper/gradle-wrapper.jar`). CI installs
Gradle itself via `gradle/actions/setup-gradle@v4` (pinned to Gradle 8.9,
matching AGP 8.5.2) and runs plain `gradle` instead of `./gradlew`. If you add
a committed wrapper later, switch the workflow back to `./gradlew` and run
`chmod +x gradlew` before it.

Steps it performs, in order, any of which can fail the build:
1. `gradle --no-daemon help` — Gradle/project validation.
2. `gradle --no-daemon :app:compileDebugKotlin` — Kotlin compilation.
3. `gradle --no-daemon lintDebug` — Android Lint.
4. `gradle --no-daemon testDebugUnitTest` — unit tests.
5. `gradle --no-daemon assembleDebug` — debug APK.
6. The APK is renamed to `PortableConsole-debug.apk`, its size is recorded,
   and it's uploaded as a workflow artifact alongside lint/test reports.

If any step fails, the workflow is marked failed — it does not continue to
build an APK from broken code, and it does not report success it didn't earn.

## Running a build manually

1. Open the repo on GitHub (web or mobile) → **Actions** tab.
2. Select **Android Build** in the left sidebar → **Run workflow** → choose
   the branch → **Run workflow**.
3. Watch the run; expand any red step to see the Gradle output.

## Getting the APK

- Open the finished run → **Artifacts** section at the bottom → download
  `PortableConsole-debug`. GitHub Mobile supports this download directly.

## Release (signed) builds

The `release-apk` job only runs when a GitHub Release is published, and only
actually builds if these **Settings → Secrets and variables → Actions**
secrets are all set:
- `KEYSTORE_BASE64` — your release keystore file, base64-encoded.
- `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

If any secret is missing, the job prints exactly that and exits without
building — it will never produce an unsigned or fake-signed "release" APK.
Debug builds remain available regardless.

### Generating a keystore (one-time, needs a terminal — e.g. Termux on
Android, Codespaces, or any machine)
```
keytool -genkey -v -keystore release.keystore -alias portableconsole \
  -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 release.keystore > release.keystore.b64   # paste this into KEYSTORE_BASE64
```
Never commit `release.keystore` or `release.keystore.b64` to the repo.
