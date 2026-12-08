# Feature matrix

| Capability | Alpha status |
|---|---|
| Android app, Compose dashboard, Gradle wrapper | Implemented; compilation is not device validation. |
| Cutout anchor math, countdown and stopwatch math | Covered by local JVM tests. |
| Foreground overlay, calibration, gesture hit boxes | Implemented; validate on Nothing Phone (2). |
| Rotation and lock behavior | Implemented as hide/re-show; target-device test pending. |
| Countdown alerts | Implemented while overlay service is alive; not a guaranteed lock/sleep or process-death alarm. |
| Charging state, battery reading | Implemented from system events; device test pending. |
| Five palettes, six native shapes, hybrid accent | Initial implementation; complete materials and per-element editor pending. |
| Compact-to-expanded motion | First transition only; complete 49-motion set pending. |
| Quick controls | Partial: four system surfaces, torch, one-minute timer, stopwatch, app settings. |
| Wi-Fi/Bluetooth protected toggles | Open system UI; no bypass or false success claims. |
| Music, calls, notification integrations | Pending. No notification-listener permission is requested by this build. |
| Multi-activity, Glyph, wallpaper, pets, stickers, customization studios | Pending. |
| Full settings navigation, accessibility semantics for Canvas tiles, release signing | Pending. |
