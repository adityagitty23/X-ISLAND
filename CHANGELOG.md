# Changelog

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
