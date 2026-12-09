# X-ISLAND 1.0: product specification

The target is a local-first, root-free native animated pet for Nothing Phone (2) on Android 16, with no ads, mandatory subscriptions, accounts or backend. It is not just an island clone. Keep the existing working pet branch and its installable test package `com.xisland.pet`. The stable package name, signing, and migration from installed alphas must be settled together; do not overwrite the legacy `com.xisland.app` package during alpha development.

## Notification policy (latest decision)

Fresh installs enable mirroring for every eligible Android notification after the owner explicitly grants Notification access and starts the pet. All apps mode includes newly installed apps. Users can exclude individual apps, search, select all, deselect all, or build a selected-only list. Previously saved allowlists and the global popup switch are preserved on upgrade. Private or work-profile content is not shown; no message text by default, no persistent notification history, no testing with actual contacts by the developer. Brief text and conditional WhatsApp replies need separate user opt-ins. Only use Android-supported native banner preferences; do not cancel or mutate notifications to replace their appearance. A local quiet test alone is not acceptance for real app alerts. Temporarily revealing the pet during future smart auto-hide is a requirement, not a current capability.

## Studio registry

These identifiers are permanent scope references. See [Feature Matrix](FEATURE_MATRIX.md) for actual progress. Consolidated scope does not replace the earlier detailed studio choices; reconcile the original references before implementing each studio rather than inventing missing presets.

| ID | Approved studio |
|---|---|
| ST-01 | Pet Shape |
| ST-02 | Eyes |
| ST-03 | Mouth |
| ST-04 | Cheeks |
| ST-05 | Material and Advanced Colour |
| ST-06 | Lighting |
| ST-07 | Accessories |
| ST-08 | Body Animation and Expressions |
| ST-09 | Adaptive Size and Position |
| ST-10 | Speech Bubble |
| ST-11 | Expanded Quick Settings |
| ST-12 | Music Player |
| ST-13 | Charging and Battery |
| ST-14 | Bluetooth and Earbuds |
| ST-15 | Timer, Stopwatch and Pomodoro |
| ST-16 | Navigation |
| ST-17 | Downloads, Uploads and File Transfers |
| ST-18 | Screen Recording and Microphone |
| ST-19 | Multi-Activity Manager |
| ST-20 | Smart Live Activities |
| ST-21 | Expansion, Collapse and Fluid Transitions |
| ST-22 | Advanced Blur and Background |
| ST-23 | Smart Profiles and Per-App Personalization |
| ST-24 | Camera Energy Ring and Glyph Synchronization |
| ST-25 | Custom PNG Stickers and Assets |
| ST-26 | Theme Import, Export and Hybrid Customization |
| ST-27 | Privacy, Permissions and Security |
| ST-28 | Battery, Performance and Adaptive Rendering |
| ST-29 | Main APK Dashboard, Settings Navigation and Complete UI Design |

## System and visual acceptance

- Default design: Mochi with Peach Mochi/Pastel Jelly and Kawaii Sparkle eye style. Alpha12 adopts this starter on fresh installs with native Kawaii Sparkle, 100% eye size and spacing, and softly drawn adjustable blush at 80%. This is only the first visual milestone; visual acceptance remains pending. Nine distinct official themes, 38 total variations, six built-in hybrid presets (Liquid Anime, Nothing Glass, Paper Jelly, Dark Liquid, Anime Comic, Minimal Frost), 20 configurable materials, independent face and component layers, 12 body shapes, 15 eye expressions and eight approved body motions. See [Theme Specification](THEME_SPECIFICATION.md), [Visual Engine](VISUAL_ENGINE.md) and the [178 core animations](ANIMATION_REGISTRY.md).
- Use real Android events and original art. Never animate full-body flips/spins or bottom shadows. Use native gestures and real controls; preserve gesture/rotation state; render only when allowed. Portrait and landscape should be supported.
- Hybrid customization needs independent material and animation layers, parallel/sequential tracks, timeline and keyframes, reusable profiles, instant preview, and local import/export. Recommended visual motion or materials are adjustable defaults, not fixed limitations.
- Start with actual notifications and approved visual quality. Validate the real APK against supplied visuals and usability on the target phone before marking acceptance. Build/lint/unit verification does not count as device validation. For testing and Android limits, see [Device Testing](DEVICE_TESTING.md) and [Known Limitations](KNOWN_LIMITATIONS.md).
- Preserve existing numbered development phases for traceability. Use the eleven execution milestones in [Development Plan](DEVELOPMENT_PLAN.md) as the forward sequence. Record uniquely identified features as not started, in development, implemented, build verified, device tested, accepted, or blocked by Android/hardware; do not turn untested effects into completed claims.
