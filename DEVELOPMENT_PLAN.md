# Development plan

Repository baseline: `62d6b7c` from `codex/android-foundation`; work on `codex/pet-development`. Preserve alpha02 as published and leave `main` untouched. The original alpha03 working copy is not a released dependency.

| Phase | Deliverable | Exit gate |
|---|---|---|
| 1. Scope and baseline | Recover approved names and interactions; audit repository; preserve legacy work | Exactly 178 scoped presets, 12 categories, baseline recorded |
| 2. Native pet | Service + window, layered Canvas, 12/15/8 library, 9 themes, reduced motion, positions and gestures | Unit tests, build and lint; device checks for placement, touch, rotation and lifecycle |
| 3. Panels and controls | Real Mini Quick Settings, original icon set, brightness/volume/torch/settings with correct grants; adaptive layout | Verify actual Android control outcomes; no dead toggles |
| 4. Notifications | Local event adapter, allowlist, transient pet banners, shade preservation, optional user channel controls and verified WhatsApp RemoteInput | Test permission denial/revocation, lock screen, reply, removal and no duplicate/canceled originals |
| 5. Playback and power | MediaSession capabilities, music styles, live battery state, ring and supported visualizer | Playback pause/resume/next with approved active sessions, no faked spectrum or charging mode |
| 6. Calls and connectivity | Calls, Bluetooth/earbuds and applicable device states | Only allowed controls and reported battery/connection data; real-device tests |
| 7. Local live activities | Multi-timer, stopwatch laps, Pomodoro, queue, priorities and restoration | Monotonic timing and concurrent activities, with denied notification permission tested |
| 8. Third-party activities | Navigation, transfers, recording signals, calendar, fitness, sports, travel, deliveries and weather from supported sources | Provider capability list and unsupported states; no simulated data presented as live |
| 9. Visual system | All approved presets wired to their real triggers, original icon assets, adaptive layout, AGSL glass and safe fallbacks | Compare every entry with approved meaning; test transitions, interactions, reduce-motion path |
| 10. Customization | Hybrid timeline/tracks/presets, remaining studios, PNG import and wallpaper sync; optional Glyph | Persistence through restarts, asset/path validation, preview/apply and import/export tests |
| 11. Compatibility and performance | Nothing OS video/gaming profiles, rotation, battery saver, 60/120 Hz traces, lifecycle, permission coverage | Test matrix on Nothing Phone (2) / Android 16; benchmark jank and battery, fix blockers |
| 12. Release | Signed APK, release notes and upgrading instructions | Full regression, signing material approved and held securely, APK verified and installed before release |

## Current build cadence (owner direction)

Continue implementing and assembling APKs without waiting for a phone test. Do not run separate
unit, lint, emulator or device checks until the owner requests them again. Retain the test suites and
separate build and signer verification from product behavior; do not describe unchecked milestones
as tested or accepted. The validation gates below remain available as reference, not work blocking
current implementation.

## Release discipline and optional validation reference

- When testing is resumed, build/test/lint at each milestone. Keep machine-checkable tests for positioning, gestures, clocks, registry cardinality and state/event reducers.
- Any data source must pass privacy and failure-path tests before use. Prefer local sources; no mandatory service. If a provider or credential is needed, defer only that integration and describe what is needed.
- Do not show a preset in the runtime selection menu until that preset is bound to real signals and has a renderer. Mark tested regions separately from device-dependent or restricted behavior.
- Progress gates determine delivery; the first APK is for focused validation, not an estimate for final release.

## Additive visual update

[VISUAL_ENGINE.md](VISUAL_ENGINE.md) maps the 14 approved visual upgrades onto this roadmap. Prioritize screen-wake and notification reliability, then autonomous expressions, before layering in broader effects. This does not discard original milestones or require restarting development.

## Latest forward execution milestones

The [master specification](MASTER_SPECIFICATION.md) expands the original phases into the current
29-studio scope. Apply these milestones in order of dependency; advance independent work when a
physical device check is the only blocker, without marking that check complete.

1. Foundation and APK repair (real multi-app notification acceptance first).
2. Living Pet Engine.
3. Advanced Visual Engine.
4. Gestures and interactions.
5. Main APK and Quick Settings.
6. Complete Theme and Hybrid Engine.
7. Core Android activities.
8. Advanced activities and smart profiles.
9. Privacy, performance and optimization.
10. Final UI and device validation.
11. Stable release.

Document actual APK screenshots for each major UI before acceptance; automated tests alone
do not establish visual quality. See [UI_DESIGN_SYSTEM](UI_DESIGN_SYSTEM.md).
