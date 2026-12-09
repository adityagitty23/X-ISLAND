# Feature matrix

**Implemented** means wired to a real local data source or action. **Partial** means only the named portion exists. **Pending** means not in this APK. **Restricted** means a documented Android limit applies; remaining supported paths are tracked separately. See [PROGRESS](PROGRESS.md) for actual executed checks and [DEVICE_TESTING](DEVICE_TESTING.md) for unverified physical-device behavior.

| Area | Status | Current behavior / remaining condition |
|---|---|---|
| Main app dashboard and navigation | Partial | Five working Compose destinations, default Floating Dock, independent Peach Mochi app palette, live service/permission/clock/battery readouts, and persistent favourites for nine built-in pet presets. Other layouts, complete modules, configurable app appearance and full studio pending |
| User-controlled overlay | Implemented | Foreground service and stop action, hidden and non-touchable during sleep or lock, restores after unlock, safe bounds. Physical retest pending |
| Whole-phone restart | Implemented, device verification pending | Optional boot restore, off by default; requires a previously started pet and overlay permission; OEM restrictions may block it |
| Shapes, eyes, motion | Implemented | 12 body paths, 15 eye styles, eight selectable moves, no flips/spins/bottom shadows; Auto idle eye changes and supported real reactions; Kawaii Sparkle eye style independent of expression with real size and spacing controls and separately rendered adjustable blush; full face-style registry and activity-specific sequencing pending |
| Portrait and landscape | Implemented, device verification pending | Separate normalized positions and adaptive panel placement |
| Gestures | Implemented, device verification pending | Single, configurable double, triple-unlock, edit-only drag, outside save/close, hold, page swipe for available active/tools pages |
| Themes and character customization | Partial | Nine named defaults; real first-pass materials with refined paper, mono, jelly, dark and facial details; coordinated picker, separate body, eyes, panel, tiles and notification bubble. Full appearance validation, 29 alternatives, custom textures and full component controls are pending. See [THEME_SPECIFICATION](THEME_SPECIFICATION.md) |
| Independent Mochi characters | Implemented, build only | Opt-in Liquid Mochi and Comic Mochi presets customize the character without changing the Control Center or alert surfaces. Four complete Comic theme variations and their native layouts are not finished. |
| Lighting and reflections | Partial | All 12 approved selectable body lighting styles, live preview, independent light colours and adjustable strength/position/softness/glow. Six optional animated effects including a genuinely charging-gated rim. Wallpaper, additional event inputs and independent multi-light controls pending |
| Hybrid Studio | Partial | Instant component mix saved locally; timeline, keyframes, tracks, variants, ordering, saved collections, import/export pending |
| Expansion, blur and motion | Partial / restricted | Interruptible spring panel and cross-window blur with dim fallback implemented on non-clear pages; no claim of all 18 expansion presets or 120 Hz hardware validation. Cannot blur status bar icons from application overlay |
| Mini Control Center | Partial | Native Clear Liquid Glass layout groups Device and Pet tools, with curved local rims, original icons, no blur/dim and optional captions. The themed grid is still selectable. Internet, Bluetooth, Display and Volume open Android controls; flashlight, studio and clocks keep their real actions. Live sliders, arbitrary layout, texture/refraction enhancements and phone checks pending |
| Timer/stopwatch | Partial | Foreground local single clock, start/pause/resume/clear, timer completion notification if allowed; laps, multi-timer and exact wake alerts pending |
| Charging and battery | Partial | Reported charge level, AC/USB/wireless/dock source, charging vs. paused/full state, optional theme-aware energy ring, and expanded readout. No guessed charging speed/wattage or time to full; broader studio and other presets pending |
| Notification popups | Partial; device retest pending | Opt-in Android listener; all eligible apps by default on fresh setup, exceptions and selected-only mode, app-only/optional text, grouped fallback and one last-event status. No notification cancellation. Listener setup, a quiet real Android diagnostic, side-placement fallback, and user-facing app and recent-channel settings shortcuts are available. App-side native heads-up suppression is restricted; video reveal remains pending. |
| WhatsApp reply | Partial; device validation pending | Opt-in short-lived private composer, explicit Send with active-source revalidation and a real WhatsApp free-form Reply action; unavailable on summaries, lock screen and unsupported notifications |
| Video/gaming and selected apps | Pending / restricted | Only hide when locally verified by a supported signal; no blanket video detection claim |
| Incoming call animation | Implemented; build only | Android 14+ actual incoming CallStyle notifications, as available; bounce, configurable toggle, priority and optional caller title. No answer/reject, cellular fallback or ongoing-call states. No device validation. |
| Music, broader calls, Bluetooth and earbuds | Pending / restricted | Capability-driven media/call/device events; no simulated data or unauthorized controls |
| Navigation, downloads/uploads and screen recording indicators | Pending / restricted | Derive only from supported activity sources; use indeterminate progress when real percentage unavailable |
| Multi-activity, smart live activities | Pending | Priority queue; sports, weather, travel, deliveries, calendar, fitness and device monitors need separate sources and tests |
| Animation registry | Partial | 178 approved names; first-pass Speech Bubble and partial incoming call behavior are implemented, with no device acceptance. See the registry for individual statuses. |
| Remaining studios | Pending | Animation, Blur, Position, Quick Settings, Notification, Live Activity, Music, Sticker, Privacy and Performance, and deeper implementations within existing character settings |
| PNG, wallpaper sync, rings and Glyph | Pending / conditional | Use photo picker, local decode, platform wallpaper colour where exposed; Glyph depends on supported Nothing APIs and device |
| Release signing / validation | Pending | A debug APK is not a production release |

Studio IDs and target scope: [MASTER_SPECIFICATION](MASTER_SPECIFICATION.md). Main-app design: [UI_DESIGN_SYSTEM](UI_DESIGN_SYSTEM.md).

For the per-feature status of all 14 additive visual upgrades, see [VISUAL_ENGINE.md](VISUAL_ENGINE.md).
