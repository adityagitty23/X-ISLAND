# X-ISLAND

Native Android Dynamic Island with hybrid themes and fluid animations.

A root-free, local-first Dynamic Island-inspired overlay for Nothing Phone (2).
This repository holds the **0.1.0-alpha01 device-test build**, not the complete V1.0.

### Install and test

1. Open the attached APK on your Android device. If Android prompts for permission to install from that source, allow it temporarily and turn that permission off again after installing.
2. Open **X-ISLAND → Open overlay settings**, choose X-ISLAND, and allow drawing over other apps.
3. Return to X-ISLAND and tap **Start island**. Grant notifications to see countdown alerts.
4. Go home. Check the island around the camera and touch controls outside it. If the phone’s status bar takes the island’s touches, move the island slightly down with **Camera fit**.
5. Long-press the idle island for quick controls. Try **1m timer**, return home, and check the countdown. See [the full device checklist](DEVICE_TESTING.md).

### Build

Requirements: JDK 17, Android platforms;android-36 and build-tools;36.0.0. Set `ANDROID_HOME` or create an untracked `local.properties` using your SDK directory.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. A debug signature is for sideload testing only. Builds from a different debug signing key may require uninstalling the prior build, which clears its local settings.

See [progress](PROGRESS.md), [feature matrix](FEATURE_MATRIX.md), [permissions](PERMISSIONS.md) and the [V1.0 specification](docs/MASTER_SPEC.md).
