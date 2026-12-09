# X-ISLAND Pet

A native, root-free floating Android companion for Nothing Phone (2) on Android 16. The pet replaces the original island as the main character; the approved activity and control features remain in the release scope. No ads, subscription, sign-in or mandatory backend.

## Current device-test milestone

The app now opens to a five-tab Floating Dock: **Home** (preview and service status), **Customize**
(character and materials), **Activities** (timer, stopwatch and battery), **Library** (theme presets
and favourites), and **Settings** (permissions, notifications and gestures). The app's Peach Mochi
palette stays separate from the floating pet's theme.

- Floating Canvas pet with a Compose studio, 12 shape paths, 15 eye styles and 8 body motions.
- Nine distinct visual finishes for the pet and panel surfaces, including dot matrix, paper grain, three glass treatments, jelly and cel shading. Choose a named Whole theme or mix body, eyes, panel, tiles and notification bubble independently. Optional theme/custom outline and soft back shadow.
- New setups start with the Peach Mochi look. In **Character**, apply it to an existing install or tune eye style, size, spacing and blush independently.
- In **Customize → Lighting**, choose from 12 native body lighting styles. Adjust direction, softness, strength, separate light colours, and the optional rear glow without changing the eyes or theme. Open **Animated effects** there to combine six optional light motions. The charging rim responds only to Android's actual charging state.
- Under **Character → Eye expression**, choose **Auto** for changing idle expressions or pick a fixed eye style. Activity reactions remain separate.
- Hold for Mini Quick Settings or the current activity. Triple tap to unlock dragging; tap outside to save. Set a double-tap shortcut in Pet Studio.
- Eight original Quick Panel icons for the existing controls. **Quick Panel labels** toggles captions without removing accessible action names.
- Local timer and stopwatch, plus a battery activity that shows the reported percentage, power source and charging status. **Charging & battery → Charging energy ring** toggles the live ring. Hold the plugged-in pet for details. System controls open Android panels or toggle the actual flashlight with consent.
- Animated notifications from all eligible apps are on by default after granting Android Notification access and starting the pet. New apps are included in All apps mode. Use **Choose apps** for exceptions or selected-only mode; upgrades retain saved choices. The original stays in the shade. Use **Send quiet test notification** to check listener delivery and **Android popup settings** to reach each chosen app’s Android controls, or **Android category for last alert** when a recent eligible individual alert provides a category. X-ISLAND does not disable heads-up popups automatically.
- Conditional **WhatsApp quick replies** under Pet notifications. Enable message text and allow WhatsApp alerts first. An eligible popup offers **Reply**; the composer hands off only if the original Android action is still active when you press **Send**. This requires device validation.
- **Incoming call animation** uses compatible Android 14+ call notifications. It shows a ringing bubble but leaves call controls to Android. Call content is hidden unless unlocked text previews are enabled.
- The pet is hidden while locked and is restored after unlock. Whole-phone restart restoration is a separate opt-in toggle. Confirm both on-device.
- Portrait/landscape geometry and independently saved positions; system blur behind the expanded panel when Android exposes it, with a dim fallback.

This is a **test build**, not the finished X-ISLAND release. See [feature matrix](FEATURE_MATRIX.md) for availability and [animation registry](ANIMATION_REGISTRY.md) for approved presets. The test app ID `com.xisland.pet` installs separately from `com.xisland.app`. Stop the original island overlay before testing.

## Build

Use JDK 17 and Android SDK 36 with Build Tools 36.0.0.

```bash
./gradlew :app:assembleDebug -x :app:lintVitalDebug -x :app:lintVitalAnalyzeDebug -x :app:lintVitalReportDebug
```

On Windows, replace `./gradlew` with `gradlew.bat`. Build-only milestones do not run separate checks; the existing test and lint tasks are available on request.

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. See [device testing](DEVICE_TESTING.md), [development plan](DEVELOPMENT_PLAN.md), [architecture](ARCHITECTURE.md), [permissions](PERMISSIONS.md), [progress](PROGRESS.md), and [changelog](CHANGELOG.md).

[Original island branch](https://github.com/adityagitty23/X-ISLAND/tree/codex/android-foundation) remains separately available. [Legacy master spec](docs/MASTER_SPEC.md) records the original design; the [pet product scope](docs/PET_SPEC.md) and approved pet animation registry supersede conflicting island-specific presentation and gestures.

See [Advanced Visual Engine](VISUAL_ENGINE.md) for the 14 approved upgrades and their implementation status.

See the [approved theme defaults and current Android implementation](THEME_SPECIFICATION.md).

See the [master specification](MASTER_SPECIFICATION.md), [main APK design](UI_DESIGN_SYSTEM.md) and [known limitations](KNOWN_LIMITATIONS.md) for scope and acceptance gates.
