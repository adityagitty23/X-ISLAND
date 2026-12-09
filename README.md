# X-ISLAND Pet

A native, root-free floating Android companion for Nothing Phone (2) on Android 16. The pet replaces the original island as the main character; the approved activity and control features remain in the release scope. No ads, subscription, sign-in or mandatory backend.

## Current device-test milestone

- Floating Canvas pet with a Compose studio, 12 shape paths, 15 eye styles and 8 body motions.
- Nine distinct visual finishes for the pet and panel surfaces, including dot matrix, paper grain, three glass treatments, jelly and cel shading. Choose a named Whole theme or mix body, eyes, panel, tiles and notification bubble independently. Optional theme/custom outline and soft back shadow.
- Under **Character → Eye expression**, choose **Auto** for changing idle expressions or pick a fixed eye style. Activity reactions remain separate.
- Hold for Mini Quick Settings or the current activity. Triple tap to unlock dragging; tap outside to save. Set a double-tap shortcut in Pet Studio.
- Eight original Quick Panel icons for the existing controls. **Quick Panel labels** toggles captions without removing accessible action names.
- Local timer and stopwatch, charging/battery status, and controls that open Android panels or toggle the actual flashlight with consent.
- Optional animated app notification popups for every selected app, including an app-name-only fallback for grouped alerts. Grant Notification access in Pet Studio, choose apps, then turn on **Show pet popups**. The original stays in the shade. Use **Send quiet test notification** to check listener delivery and **Android popup settings** to reach each chosen app’s Android controls, or **Android category for last alert** when a recent eligible individual alert provides a category. X-ISLAND does not disable heads-up popups automatically.
- Conditional **WhatsApp quick replies** under Pet notifications. Enable message text and select WhatsApp first. An eligible popup offers **Reply**; the composer hands off only if the original Android action is still active when you press **Send**. This requires device validation.
- The pet is hidden while locked and is restored after unlock. Whole-phone restart restoration is a separate opt-in toggle. Confirm both on-device.
- Portrait/landscape geometry and independently saved positions; system blur behind the expanded panel when Android exposes it, with a dim fallback.

This is a **test build**, not the finished X-ISLAND release. See [feature matrix](FEATURE_MATRIX.md) for availability and [animation registry](ANIMATION_REGISTRY.md) for approved presets. The test app ID `com.xisland.pet` installs separately from `com.xisland.app`. Stop the original island overlay before testing.

## Build

Use JDK 17 and Android SDK 36 with Build Tools 36.0.0.

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Windows: `gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. See [device testing](DEVICE_TESTING.md), [development plan](DEVELOPMENT_PLAN.md), [architecture](ARCHITECTURE.md), [permissions](PERMISSIONS.md), [progress](PROGRESS.md), and [changelog](CHANGELOG.md).

[Original island branch](https://github.com/adityagitty23/X-ISLAND/tree/codex/android-foundation) remains separately available. [Legacy master spec](docs/MASTER_SPEC.md) records the original design; the [pet product scope](docs/PET_SPEC.md) and approved pet animation registry supersede conflicting island-specific presentation and gestures.

See [Advanced Visual Engine](VISUAL_ENGINE.md) for the 14 approved upgrades and their implementation status.

See the [approved theme defaults and current Android implementation](THEME_SPECIFICATION.md).
