# AGENTS.md

## Cursor Cloud specific instructions

### Overview

OfflinePe is a native Android app (Kotlin + Jetpack Compose) that enables UPI payments without internet via USSD `*99#`. It is a single-module Gradle project (`:app`).

### Prerequisites

- **JDK 17** — required by `compileOptions` in `app/build.gradle.kts`. Installed at `/usr/lib/jvm/java-17-openjdk-amd64`.
- **Android SDK (API 34)** — installed at `/opt/android-sdk`. Includes `platforms;android-34`, `build-tools;34.0.0`, and `platform-tools`.
- Environment variables are set in `~/.bashrc`:
  - `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64`
  - `ANDROID_HOME=/opt/android-sdk`
  - `ANDROID_SDK_ROOT=/opt/android-sdk`

### Build

```bash
./gradlew assembleDebug --no-daemon
```

The debug APK is output to `app/build/outputs/apk/debug/app-debug.apk`.

### Lint

```bash
./gradlew lintDebug --no-daemon
```

Note: The codebase currently has 7 pre-existing lint errors and ~50 warnings (primarily `MissingPermission`, accessibility, and hardcoded string issues). Lint will exit non-zero due to these. This is expected.

### Tests

There are **no unit or instrumented tests** in the repository. The `src/test/` and `src/androidTest/` directories do not exist.

### Gotchas

- The VM has JDK 21 as the system default, but this project requires JDK 17. The `JAVA_HOME` environment variable must point to JDK 17 for the Gradle build to succeed.
- The `scripts/android-env.sh` in the repo has macOS Homebrew paths — it does **not** work on this Linux VM. Use the env vars from `~/.bashrc` instead.
- First Gradle build downloads all dependencies and takes ~2 minutes. Subsequent builds are incremental and much faster (~7s for no-change rebuild).
- This is a purely client-side Android app with no backend services, databases, or APIs to start. The "hello world" for this project is a successful `assembleDebug` producing a valid APK.
- Running the app end-to-end requires an Android emulator or physical device, which is not available in the Cloud Agent VM. Build verification is the primary development check.
