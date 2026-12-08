# Nothing Phone (2) device testing

Physical Android 16 verification is required; passing a compiler or unit test is not a device pass.

## First install

1. Stop the old island overlay. Keep the old app installed if desired; the pet uses a separate package for testing.
2. Install the signed debug APK, then open **X-ISLAND Pet**. Tap **Allow display over other apps**, enable access, return and tap **Start floating pet**. Posting the timer alert is optional.
3. Go to Home or another non-sensitive app. The pet should float and touches away from the compact pet should work normally.
4. Hold the idle pet: Mini Quick Settings should open beneath the pet in portrait. Tap outside to close. Check the status icons remain visible; if blur is unavailable the app underneath should dim.

## Focused checks

| Check | Expected |
|---|---|
| Try dragging immediately | Pet stays locked |
| Triple tap, drag, tap outside | Pet position saves; no movement when dragged again while locked |
| Rotate, move pet and rotate back | Each orientation restores its own position; no cutout/gesture-bar overlap |
| Hold to open, immediately tap outside | Reverses without leaving a blocking transparent window |
| Change shape, eyes, movement, four theme components, outline and shadow | Preview and floating pet show changes; selections survive reopening |
| Start 1-min timer, collapse, then tap/hold | Tap pauses/resumes; hold shows actual countdown; completion alerts if permitted |
| Connect power, hold pet, swipe | Real charge state shown; can switch with Quick Settings |
| Tap Internet/Bluetooth/Display/Volume/Flashlight | Android controls open; no fake toggle. Flashlight asks for camera grant when necessary |
| Lock and unlock, turn Battery Saver on, revoke overlay, stop via notification | No pet on lock screen; fallback and service shutdown recover cleanly |

Collect the Nothing OS version and which step failed if reporting a bug. If useful, share a screen recording without personal notifications. Later milestones add tests for real WhatsApp reception/replies, shade preservation, auto-hide, activity concurrency, Glyph, GPU/CPU frame traces, and signing/upgrade.
