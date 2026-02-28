## Cursor Cloud specific instructions

### Project Overview

AutoCallAnswer is a single Android application (Kotlin) that auto-answers incoming phone calls. There are no backend services, databases, or Docker dependencies. Build instructions are in `AutoCallAnswer/README.md`.

### Prerequisites

- **Android SDK** must be installed at `/opt/android-sdk` with `ANDROID_HOME` set. The update script handles this.
- **Java 21** (system default) works with Gradle 8.13 and AGP 8.13.2.

### Building

```bash
cd AutoCallAnswer
./gradlew assembleDebug
```

The repo is missing the `gradlew` unix wrapper and `gradle-wrapper.jar` — the update script regenerates them using `gradle wrapper`.

A `local.properties` file with `sdk.dir=/opt/android-sdk` is needed and is created by the update script.

### Lint

```bash
cd AutoCallAnswer
./gradlew lint
```

Lint exits non-zero due to a pre-existing `PermissionImpliesUnsupportedChromeOsHardware` error in `AndroidManifest.xml`. This is not a build-blocking issue.

### Running on Emulator

The cloud VM lacks KVM hardware acceleration, so the Android emulator runs in software-only mode and is extremely slow (System UI ANR dialogs are common). To set up an emulator:

```bash
sdkmanager "emulator" "system-images;android-34;google_apis;x86_64"
echo "no" | avdmanager create avd -n test_avd -k "system-images;android-34;google_apis;x86_64" --device "pixel_6" --force
emulator -avd test_avd -no-window -no-audio -gpu swiftshader_indirect -no-snapshot -no-boot-anim -no-accel &
```

Boot takes ~5 minutes without KVM. Expect frequent ANR dialogs from system processes.

### Tests

There are no unit or instrumentation tests in the repository. `testInstrumentationRunner` is configured in `app/build.gradle.kts` but no test sources exist.
