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


## Alpha02 screen wake regression

1. Update in place from pet alpha01. Open it once and tap **Start floating pet**.
2. From Home or another app, press the power button to lock. Wake the phone without unlocking: the pet must be invisible and must not intercept touches.
3. Unlock and return to the same foreground app. The pet should return to the saved position without opening Pet Studio. Repeat three times, including holding the lock screen more than 15 seconds before unlocking.
4. Repeat with the pet panel expanded before locking. It should return collapsed, with no stale blur or touch-blocking panel.
5. Optional: switch on **Restore after phone restart**, leave the pet running, restart the phone and unlock. It should return. Stop the pet via its notification, restart and confirm it stays off. Repeat with restore disabled and confirm no auto-start.
6. If it fails after a regular screen lock, check whether the **Stop pet** notification is still present after unlock; tell us which step failed. The status distinguishes window visibility from service restart.


## Alpha03 notifications

1. Install over alpha02 and start the floating pet. Under **Pet notifications**, grant Notification access through Android Settings and return to the app.
2. Select a test app in **Choose apps**, save, and enable **Show pet popups**. Receive a new ordinary notification from that app while unlocked. A short popup should name the app beside the pet; the original should still be in the notification shade. It is normal for an Android heads-up to appear as well.
3. Close the pet popup with × (or tap the pet). The original should remain in the shade. Receive another alert; the pet popup should expire without removing the original.
4. Enable **Show message text while unlocked** and receive a non-sensitive test message. Verify the short preview; disable the switch and verify the next popup contains no message text.
5. Verify excluded app, grouping, lock screen, disabled/revoked access, and stopped pet produce no popup or history replay. Retest a normal screen lock and unlock from alpha02. 
6. If Android denies access, report the exact message; the pet continues to work without notification access. No permission restriction is bypassed.


## Alpha04 visual check

1. Update over alpha03. Open **Character → Eye expression → Auto**. Wait about 10 seconds on the settings preview and separately with the floating pet. The pet should blink, look curious, return to neutral, and smile without tapping.
2. Select **Wink** manually and wait. The idle face should not cycle. A tap, charging state, or allowed app notification should still produce its real reaction. Re-enable Auto and toggle Reduce motion to check that autonomous transitions stop.
3. Compare Nothing OS (dot-matrix), Paper Comic (paper fibers), Pastel Jelly (soft gloss), and Anime (hard shade edge and sparkle), then compare the three glass finishes. Check both the pet body and expanded panel. AMOLED and Minimal Mono are deliberately restrained.
4. Mix a dark body with a light-theme eye style and a colored panel with differently themed tiles. Check that the eye marks and controls are still readable, including on a light wallpaper. No full-screen refraction is simulated.

The visual acceptance gates for future device builds are listed in [VISUAL_ENGINE.md](VISUAL_ENGINE.md).


## Alpha05 Quick Panel check

1. Install the update, start the pet if needed, and hold it while idle. On a typical display, verify eight icon tiles in two rows: Internet, Bluetooth, Torch, Display, Volume, Timer, Stopwatch and Studio.
2. Turn off **Quick Panel labels** in Pet Studio, then re-open the panel. Only the glyphs should remain visible. With TalkBack enabled, each tile should still announce its action.
3. Check that Internet, Bluetooth, Display and Volume open Android controls; flashlight uses the existing permission path; Timer and Stopwatch start actual local activities; Studio opens the pet app.
4. With large text or a narrow panel, re-open Quick Settings and scroll if necessary. The controls should remain reachable. Switch the tile theme and check icon and caption legibility.


## Alpha06 missing-popup check

1. Start the pet, enable Notification access and select an app in Pet Studio. Turn on **Show pet popups**. The setup line distinguishes Android permission from listener connection and app selection.
2. Tap **Send quiet test notification** while unlocked and grant posting permission if Android requests it. Confirm the listener gets the test and the pet bubble appears. The test is a real local Android notification; it is quiet and remains in the shade until dismissed normally.
3. With the pet idle, then while Quick Settings is open, receive a new alert from the selected app. It should appear beside the pet if a clear region exists. The Android original remains in the shade in every case.
4. If Android also pops up above the status area, open **Android popup settings**, choose the source app, and open the relevant notification category. If a separate **Pop on screen** switch exists, disable only that switch. Do not turn off the app or category or use DND just to remove the duplicate.
5. If access is granted but the listener is disconnected, try **Reconnect notification listener**. Record the exact setup/test status if it fails. Some Android install methods restrict notification access; X-ISLAND does not bypass those restrictions.


## Alpha07 selected-app notifications

Aditya confirmed the alpha06 quiet test displayed a bubble on his Nothing Phone (2). That verifies the test path, not that every third-party app delivers eligible listener events.

1. In alpha07 with the floating pet running, choose WhatsApp and one other app in **Pet notifications → Choose apps** and enable **Show pet popups**. Receive fresh ordinary alerts from each while the apps are in the background and the phone is unlocked.
2. Receive multiple messages so Android groups them. If an individual event arrives, it should take precedence. If Android exposes only the group summary, expect a generic app-name popup rather than message text.
3. Check the original stays in Android's shade and that an unselected app does not appear through the pet. Android's separate heads-up behavior is unchanged.
4. If an expected popup does not appear, look at **Last selected app**. The status differentiates no selected-app event from a profile/privacy filter, deferred ongoing event, duplicate, or a popup that couldn't open on the current screen.

## Alpha08 material and settings checks (not yet executed on device)

- Verify the update keeps notification access, existing selected apps, pet shape, size, and prior outline preference. Start the overlay again if needed.
- Try Whole theme → Paper Comic / Pastel Journal: matte fibers and layered edges; readable Quick Panel and notification text in both orientations.
- Switch to Minimal Mono / Outline Mono and use Off / Follow theme / Custom colour for the body. Verify pure black body and panel in AMOLED, with no highlight in idle.
- Mix Peach Mochi body, Kawaii eyes, Nothing Classic tiles and a Pastel Journal notification bubble; close and reopen Pet Studio and verify the mix persists. Use the existing quiet test to verify the bubble's material, not a claim of third-party delivery.
- Inspect Clear Glass, Clear Liquid and Frosted Liquid on white, busy and black backgrounds with/without system blur. Verify text remains readable and measure drawing cost separately from notifications.

## Alpha09 notification placement and category checks (not yet executed on device)

- With the pet around the middle of a short landscape window, receive a new selected-app alert and verify its popup can fit beside, rather than over, the pet and expanded controls. Move the pet near both edges separately and verify short notifications still prefer vertical placement where it fits.
- After a new eligible individual alert, tap **Android category for last alert** in Pet notifications and compare it to the category shown for that same notification in the shade. Verify an absent OEM category screen falls back to app settings where Android rejects the launch.
- Do not turn the notification category off; only change **Pop on screen** if available and wanted. Verify the original remains in the shade. Recheck quiet self-test and real selected-app delivery separately.
- The category shortcut disappears when the pet is stopped or locked, within two minutes, on notification setting changes, and on listener disconnect. Group-only, secret or managed-profile notices must not expose a category shortcut.

## Alpha10 WhatsApp reply checks (not yet executed on device)

1. Select WhatsApp, enable show popups and unlocked text, then enable WhatsApp quick replies.
2. Receive a fresh direct message while elsewhere on the unlocked phone. Check the notification
   offers Reply in Android; if it is a grouped summary or an unsupported Android action, expect no
   Reply in the pet. Tap Reply only on a notification from a test contact, then cancel first.
3. Repeat with a new message. Check the composer identifies the intended conversation, enter a short
   test reply and explicitly press Send. Verify it arrived in the expected chat, did not duplicate,
   and distinguish any source-app notification updates from X-ISLAND cancellation.
4. Repeat without sending: swipe away the source alert, replace it with a fresh alert, lock the
   screen, leave the composer, take longer than two minutes, and rotate. The draft must not send
   or be restored. Check no exposed composer for work-profile or unsupported actions and test
   toggling access/permissions separately.
5. Use a quiet X-ISLAND self-test plus an unselected-app notification. Neither should show Reply.

## Alpha11 default and exclusion checks (not yet executed on device)

1. On a clean setup, start the pet but do not grant Notification access. Verify no mirroring. Grant access and verify app-name-only popups from fresh real WhatsApp plus at least one unrelated app, without opening Choose apps. Verify the original notifications remain in the shade.
2. Install another app that really posts a notification. In All apps mode its eligible events should require no new setting. No personal notification history should appear or survive app restart.
3. Open Choose apps, search and disable only one app, then tap Save. Retest that app and another app. Deselect all plus Save should include neither present nor future apps; enable only one and retest. Select all plus Save should reset app exceptions.
4. Update over alpha10 with a selected allowlist. Verify its switches, global Off, and the existing privacy choices are preserved. Select all in this case to adopt the new default policy deliberately.
5. Validate quiet self-test, real alert delivery, privacy/profile exclusion, unlocked preview and the optional WhatsApp reply separately. Do not use a personal screenshot containing message text as routine evidence.

## Alpha12 starter look and face controls (not yet executed on device)

- Verify the fresh-install look matches the approved Mochi silhouette, peach matte finish, two
  readable eye highlights, balanced 100% size/spacing and soft 80% blush at the minimum and
  maximum overlay sizes. Inspect it over both light and dark apps.
- Update over an alpha with an existing Mix theme: confirm its chosen look and fixed/Auto expression
  remain. Apply the Peach Mochi look deliberately and verify it does not change gestures or position.
- Change eye size and spacing while controlling cheek size and intensity separately. Confirm blink,
  wink, curiosity and real activity reactions still work; cheeks do not disappear during eye fades.
- Record actual screenshots in portrait and landscape, compare to the approved reference, and retain
  any visual discrepancies as open acceptance items. Recheck device readability and TalkBack.

## Alpha14 charging and battery checks (deferred by request)

- Compare native battery state and pet percentage over cable connect/disconnect, source change,
  charge pause/resume and completion. Include a wireless charger when available.
- Hold for the expanded battery readout. Check that unknown data is not presented as a measurement,
  and the connected battery summary does not displace the existing timer controls.
- Check ring legibility over light and dark apps, minimum/default/max pet size, portrait/landscape,
  incoming call priority, and static behavior with reduced motion or Battery Saver enabled.

## Alpha15 dashboard checks (deferred by request)

- Verify Dock tabs and Back behavior, including a large font size and a narrow/wide window.
  Check readable, correctly labelled targets and that each tab retains its scroll position.
- Verify start/stop and permissions are accurate in Home, Settings can still run the actual
  quiet notification diagnostic, and previously saved pet and notification preferences survive.
- Use the timer and stopwatch from Activities, verify matching values on the overlay, and check
  real battery changes when the overlay is off. Verify theme favourites survive restart and
  applying a pet theme does not recolour the app shell. Inspect the 300 ms destination fade and
  reduced-motion behavior from the rendered APK.

## Alpha16 lighting checks (deferred by request)

- Compare every lighting style to the approved reference, over several underlying finishes and
  light/dark apps. Verify the same material appearance in Customize and on the floating pet.
- Verify direction, intensity, softness and rear glow change the corresponding render layers.
  Check separate key/fill/glow colours, 0% glow, saved changes, and reset without changing the pet's theme.
- Verify Natural Diffuse preserves AMOLED black, Flat Matte retains applicable grain/dots without
  glossy decorations, and motion/rotation never draws a ground shadow or lights outside the intended
  rear-glow edge. Confirm that no eye, outline, gesture or notification setting changes.

## Alpha17 lighting motion checks (deferred by request)

- Toggle each of the six effects separately and together in Customize; compare with the floating
  pet, verify settings survive restart, and check reset removes only lighting overrides.
- The charging rim should appear during actual active charging only, independently of the battery
  percentage ring and disappear on disconnect, charging pause or incoming-call priority.
- Verify reduced-motion and Battery Saver behavior, no illumination of other apps, and no clipping
  outside the separate intentional rear glow. Compare dark, paper and glass finishes on the device.
