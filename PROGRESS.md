# Progress

## 0.1.0-alpha01

- Initial native Kotlin/Compose project and Canvas overlay.
- Actual Android overlay permission and foreground service. The island hides in landscape and on the lock screen.
- Cutout measurement with fallback, saved calibration, five original palette presets, six shape choices and mix-and-match accent.
- In-memory countdown/stopwatch based on elapsed real time, pause/resume, foreground countdown notification, and live plugged-in and battery reads.
- Long-press quick controls. Internet, Bluetooth, display and volume open real Android surfaces. Torch uses the camera flash when supported and permission is granted.
- Evaluation version: not the 49-motion or 28-screen release. Work remaining is tracked in the feature matrix.
- The debug APK compiled and its signature verified. Four JVM unit tests and Android lint passed.
- This foundation is staged separately from `main`. Physical Phone (2) overlay testing is still pending.
