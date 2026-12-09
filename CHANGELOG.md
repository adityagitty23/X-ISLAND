# Changelog

## 0.2.0-pet-alpha19

- Add opt-in Liquid Mochi and Comic Mochi character presets, with original Kawaii Sparkle eyes, a W-shaped mouth, and the approved peach body.
- Liquid Mochi adds a quarter-strength local clear coat and moving reflection. Comic Mochi uses 35% matte grain and a cream, drawn sticker edge with no backing.
- Keep the Control Center, activity panels, alert bubble themes, permissions and existing default character unchanged.

## 0.2.0-pet-alpha18

- Add a sculpted Clear Liquid Glass Mini Control Center with Device and Pet tools groups, native icons and optional captions.
- Use a 5% neutral surface tint, a curved local rim with a peak 16% reflection, and no backdrop blur or dim in this style.
- Keep the same real Android shortcuts and clock actions. The original themed panel layout remains selectable.
- No new Android permissions or screen capture. Independent tests were skipped as requested.

## 0.2.0-pet-alpha17

- Add moving reflection, breathing rear glow, charging energy rim, liquid highlights, soft light pulse and dynamic colour glow as independently selectable effects.
- Share rendering between the Customize preview and floating pet. The charging rim appears only when Android reports active charging and remains separate from the percentage ring.
- Pause lighting animation with Reduce Motion, the system animation setting or Battery Saver. No new permission or background work.
- Compile and sign without separate unit, lint, emulator or phone tests, as requested.

## 0.2.0-pet-alpha16

- Add all 12 approved static lighting styles to Customize with a shared live pet preview.
- Store adjustable intensity, direction, softness, rear glow and separate key/fill/glow colours. Reset only lighting to Natural Diffuse at 65%, 315°, softness 70%, rear glow 30%.
- Apply local Canvas lighting without replacing the theme, moving the pet, adding a ground shadow or capturing the screen. No Android permission change.
- Compile and sign without unit, lint, emulator or phone tests, as requested.

## 0.2.0-pet-alpha15

- Organize working controls into Home, Customize, Activities, Library and Settings with the Floating Dock.
- Add live home cards and actual timer, stopwatch and power readouts. The main app uses its own Peach Mochi palette without changing the floating pet's materials.
- Apply any of the nine existing pet theme presets and persist favourites locally.
- No overlay or notification behavior changes, or new permissions. Separate testing skipped as requested.

## 0.2.0-pet-alpha14

- Add the optional Charging Energy Ring. It tracks the real battery percentage and pulses only while Android reports active charging.
- Add a live battery panel with the reported power source and distinguish connected but not charging from active charging and charge complete.
- Keep call overlays, notification handling and existing settings unchanged. No additional Android permissions.
- Compile and sign without separate unit, lint, emulator or device testing, as requested.

## 0.2.0-pet-alpha13

- Add an enabled-by-default incoming call animation for Android 14+ notifications that expose actual incoming CallStyle state. Existing app exclusions and Android privacy filters still apply.
- Show a bounce and incoming-call bubble ahead of ordinary alerts. Restore one still-fresh alert when ringing ends; never queue notification history.
- Caller text is optional through the existing unlocked preview switch. Keep Android’s original alert and answer/decline controls untouched. No additional permissions.
- At the owner’s request, compile and sign this APK without separate unit, lint, emulator or phone test runs.

## 0.2.0-pet-alpha12

- Fresh installs start with the approved Peach Mochi pet: Mochi body, Pastel Jelly surfaces, Kawaii Sparkle eyes, 100% eye size and spacing, and adjustable blush at 80%.
- Add separate eye style, eye size and spacing, cheek visibility, cheek size, and blush intensity; preserve Auto and activity expressions.
- Apply Peach Mochi look without resetting gesture, service or motion settings. Existing custom settings are otherwise preserved.
- Separate eye, mouth and cheek rendering so an eye transition no longer fades the cheeks.

## 0.2.0-pet-alpha11

- Fresh setups mirror eligible new alerts from all apps after Notification access and a running pet, including newly installed apps.
- Add all/selected modes, app search, individual switches, Select all and Deselect all. Preserve previously saved selections and global enable/disable choices.
- Keep app-name-only defaults and no cancellation of originals. Drop grouped work on policy changes; do not retain report labels from secret alerts or other profiles.
- Record the finalized 29-studio scope and separate device acceptance from build verification.

## 0.2.0-pet-alpha10

- Add optional WhatsApp quick replies from eligible individual notifications. Requires selected WhatsApp, unlocked message previews and the separate replies switch.
- Use the actual Android free-form Reply action. A private composer opens by tap, expires after two minutes, and hands off to WhatsApp only on explicit Send after rechecking the same active notification.
- Prevent replies to grouped summaries or stale, removed, private, managed-profile or unsupported notifications. Never retain drafts or automatically send messages.
- Device validation is still required. WhatsApp or Android may omit the action; the original notification is not canceled by X-ISLAND.

## 0.2.0-pet-alpha09

- Try a narrower side placement when a popup does not fit vertically, without covering the pet or expanded panel.
- Add a private, short-lived shortcut to the actual Android notification category after an eligible individual alert. The existing per-app settings shortcut remains.
- Keep a just-received individual notification status when a matching group summary is already folded into it.
- No automatic changes to Android popup settings, no cancellation of source alerts, and no claim of fixing third-party alert delivery on a specific device.

## 0.2.0-pet-alpha08

- Add the nine approved named defaults, a coordinated Whole theme picker and an independent notification bubble theme.
- Use pure black AMOLED, outlined monochrome surfaces, matte Pastel Journal paper fibers and torn layers, and soft radial Peach Mochi shading. Refine the Nothing Classic and Kawaii natural eyes.
- Allow theme, custom or no pet outline, preserving existing outline preferences. No changes to which app notifications are received or mirrored.
- Full theme animation sets, optical layers, alternate presets and physical visual validation are still pending.

## 0.2.0-pet-alpha07

- Add group fallback for all selected apps, not just WhatsApp. Wait briefly for an individual alert, then use a generic app-name popup if only the group summary arrived.
- Prefer the individual alert when both arrive, and drop removed summaries. No notification text is read from a grouped summary.
- Show the last selected-app event outcome in Pet Studio without recording notification bodies, senders or history.
- The alpha06 quiet test was seen on the Nothing Phone (2). Actual WhatsApp/other app group delivery still needs device verification. Native Android alerts and the shade are untouched.

## 0.2.0-pet-alpha06

- Show whether Android access is granted, the listener is connected, the pet is running, and chosen apps are ready.
- Add a quiet, explicit self-test that passes through Android's real notification listener, then reports whether a pet popup window opened.
- Let pet popups appear near the expanded panel when there is enough room, instead of blocking them for every expanded state.
- Add an Android notification settings shortcut for selected apps. The user controls any native heads-up switch; this APK does not turn off or cancel Android notifications.

## 0.2.0-pet-alpha05

- Replace the eight text-only Mini Quick Settings controls with icon-first tiles drawn for X-ISLAND, and an icon for the active-activity shortcut.
- Keep every control wired to its existing real action without displaying fabricated device states.
- Add a saved Quick Panel labels toggle. Icons keep their spoken action names with captions on or off. Tight layouts can use fewer columns and scroll.
- Icon and tile colors use the selected theme, with a contrast fallback. Custom per-icon materials and active-state animation remain pending.

## 0.2.0-pet-alpha04

- Add Auto idle expressions, with smooth blink, curiosity, smile, wink and sleepy changes. Preserve previously selected manual eye styles.
- React to actual alerts, timer completion and charging/battery state; respect reduced motion for the automatic cycle.
- Add distinct pet, panel, tile and popup treatments: Nothing OS dot matrix, Paper Comic grain, frosted Glassmorphism, Liquid Glass highlight/rim, Hybrid Glass grain, Pastel Jelly sheen, and Anime cel shading. AMOLED and Minimal Mono intentionally remain mostly flat.
- Protect mixed body/eye palette contrast when the selected eye ink would be too close to the body base color. No claim of device-specific color accuracy or glass refraction.
- Notification behavior is unchanged; in-pet WhatsApp replies are not included.

## 0.2.0-pet-alpha03

- Show an animated pet popup for new notifications from apps explicitly selected in Pet Studio.
- Keep original Android notifications untouched. Popups expire, can be dismissed locally, and do not appear when the pet is locked or stopped.
- Default to app-name-only popups; optional short message text is processed on-device and is never saved.
- Add opt-in notification access, a launcher-app picker, permission/revocation handling, and behind-the-scenes filtering of summaries, ongoing, secret and work-profile notifications.
- This milestone does not suppress Android heads-up notifications or send replies.

## 0.2.0-pet-alpha02

- Restore the floating pet after normal screen wake and unlock without recreating the overlay window.
- Watch display state and retry briefly when Android is still dismissing the keyguard. Leave no touchable pet or blur on the lock screen.
- Preserve the user's enabled state across system service restarts; explicit Stop still wins.
- Add optional **Restore after phone restart**. It is off by default and never takes effect before first unlock.
- No notification integration changes.

## 0.2.0-pet-alpha01

- Begin the pet companion on an independent development branch and test package.
- Add the native 12-shape, 15-eye, eight-motion pet, base theme mixing, outline and back shadow.
- Add editable per-orientation positioning, adaptive Quick Settings and clock/charging panels with conditional blur.
- Record the 178 approved activity presets without claiming runtime completion.
- Keep earlier island releases below for reference.

## 0.1.0-alpha02

- Fixed compact island height being overridden by the camera cutout bounds.
- Kept camera alignment and expanded control panel sizing.
- Added regression tests for a tall cutout and the Minimal Ring.

## 0.1.0-alpha01

- First native build: foreground overlay, fit controls, five palettes and six shapes.
- Added countdown/stopwatch, real battery state and a compact quick-controls panel.
- Added local timer and display anchor tests.

## Planning update after alpha04 (no APK change)

- Record and track the 14 approved advanced visual upgrades without changing the existing release scope or device status.
