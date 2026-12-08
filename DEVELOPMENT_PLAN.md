# Development plan

The [master spec](docs/MASTER_SPEC.md) is the V1.0 source of scope. Keep the stable device-tested overlay as the gate for higher phases.

| Phase | Work and evidence |
|---|---|
| 1 · Foundation | Native Gradle build, resources, Compose dashboard and reproducible wrapper. |
| 2 · Overlay | Foreground service, permission, cutout alignment, manual offsets, bounded input and device checks. |
| 3 · Motion | Interruptible transitions, shape and activity morphs; measure on-device frame times. |
| 4 · Control Center | Functional controls, truthful system settings fallback, layouts, customization, 12 motions. |
| 5 · Theme | Five materials, six shapes, original icons and per-element hybrid editing. |
| 6 · Activities | Music, charging, notifications, calls, timer and stopwatch with approved motions. |
| 7 · Multi-activity | Priority, contention, switching, secondary bubbles and restoration. |
| 8 · Personalization | Per-app settings, gesture remapping, persisted profiles. |
| 9 · Creative tools | Theme/animation studios, pets, stickers, wallpaper and validated import/export. |
| 10 · Smart integrations | Supported battery, Glyph and live activity integrations. |
| 11 · Verification | Test permission/revocation, background, touch, thermal, battery and lifecycle. |
| 12 · Release | Complete matrix, hardware validation, release signing and installable V1.0 APK. |

Start from the owner’s authorized GitHub checkout when available. This alpha snapshot was built separately so no existing files were overwritten.
