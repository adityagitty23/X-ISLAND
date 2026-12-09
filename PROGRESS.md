# Progress

- Retrieved the approved pet specification and all 178 preset names from the design discussion, including all 16 downloads/progress entries from the approved gallery. No missing preset names.
- Kept the original `main` and `codex/android-foundation` histories as separate baselines.
- Created native character rendering, configuration UI, floating window, basic gestures, activity panels, and the orientation/persistence layer. Reused real battery, clock, torch and Android control code. Shader shading and Android system blur are intentionally separate.
- Device-test verdict remains pending for Nothing Phone (2). The release cannot be called complete until hardware and permission tests pass.
- Next gates: first device-test round, then notification foundation with preservation of originals, live event adapter architecture and supported reply path. See [DEVELOPMENT_PLAN.md](DEVELOPMENT_PLAN.md) for the remaining release work.

## Alpha01 automated checks

- :app:assembleDebug, :app:testDebugUnitTest (15 passed) and :app:lintDebug passed.
- Verified the APK signature, Android 16 target, and 16 KB ZIP alignment.
- This debug-signed device artifact is size-optimized and not debuggable. A physical install and test remain pending.

## Alpha02 wake recovery

Aditya reproduced the missing pet after screen-off and wake on Nothing Phone (2). Changed wake handling to keep the window safely suspended during lock, watch the display and recheck while unlock settles. Added recovery after Android restarts the enabled service, plus a separate optional setting to restore after a full phone restart.

Assemble, lint and 20 unit tests passed, including five new recovery tests. Verified the APK, 16 KB ZIP alignment, package/version and the matching alpha01 signer for an in-place update. Physical confirmation of lock/unlock and optional reboot restore is pending. Notification mirroring is still not implemented in this build.

## Alpha03 pet notification popups

Implemented opt-in notification mirroring for selected launcher apps, a short secure popup, default app-name-only display, opt-in temporary text, and local dismissal that leaves the source notification intact. No background data transfer, notification history, native-popup suppression or WhatsApp reply sending in this APK.

Assemble, lint and 25 unit tests passed, including five new tests for opt-in, filtering, preview text, duplicate timing and placement. Verified Android 16 target, package/version, the listener binding permission, no Internet permission, 16 KB ZIP alignment and the same signing certificate as alpha02. Nothing Phone (2) tests remain pending, including whether the OS permits listener access for the install method.

Next separate milestone: supported reply actions surfaced by WhatsApp through Android RemoteInput, with an explicit-send UI and no action on expired or removed source notifications. Verify that the action exists on-device before marking WhatsApp replies fully supported. See Android's [RemoteInput API](https://developer.android.com/reference/android/app/RemoteInput) and [notification action API](https://developer.android.com/reference/android/app/Notification.Action.html).

## Alpha04 auto expressions and theme finishes

Responded to device feedback that idle eyes stayed fixed and themes lacked their own materials. Added Auto idle eyes while retaining the manual selector, smooth idle changes, motion preferences, and supported real event reactions. Shipped first-pass procedural body and panel materials across nine themes, independent tile material, and safer contrast when mixing eye and body palettes. Notifications behave like alpha03; in-pet WhatsApp replies and deeper customization are still pending.

Assemble, lint and 32 unit tests passed. The seven new tests cover idle/override behavior, transition boundaries, a settings migration, finish selection, and all 81 base body/eye palette pairs. The APK package/version, signer continuity and 16 KB ZIP alignment were verified. On-device visual review and performance verification are pending.

## Visual specification review

Recorded all 14 approved additions and mapped them against alpha04. Stability, real notification delivery and autonomous expressions are the first priorities. The separate 14-feature matrix distinguishes partial implementation from pending work and physical-device verification. This documentation revision does not change the latest APK.

## Alpha05 icon-first Quick Panel

Replaced the text-only Quick Panel with eight project-drawn glyphs for existing actions, an activity shortcut icon, and optional captions. The icons use the tile theme and retain an accessible action name in both display modes. Layout changes its column count for compact widths and large font sizes when the panel opens. No new controls or fake states.

Assemble, Android lint, and 36 unit tests passed. The APK version, matching signer and 16 KB alignment were verified. Actual interaction and TalkBack testing on Nothing Phone (2) are still pending. Notification behavior is unchanged in this APK.

## Alpha06 popup diagnostics and Android settings shortcut

Added distinct setup states and safe listener reconnection, a real local quiet test notification, and bounded popup placement that can work near an open panel. Added a shortcut to the selected app's Android notification settings. X-ISLAND does not disable Android's own heads-up popups, alter DND, or remove original notifications. The root cause of missing pet popups on the target device remains unverified pending the real self-test on the phone.

Assemble, Android lint and 41 unit tests passed. Verified the APK version, signer continuity and 16 KB alignment. On-device notification delivery, placement and OS category settings are not yet verified.

## Alpha07 selected-app and grouped notification delivery

Aditya saw the alpha06 quiet test on his Nothing Phone (2), so the device can receive and show the app's own test. Real WhatsApp alerts were still reported missing, and the behavior should apply to all selected apps. Added an app-name-only fallback for summaries for every selected app, preference for individual events, and one temporary last-app outcome for troubleshooting. No source notifications are changed. Confirmation of the exact cause and any real third-party alerts showing on Nothing Phone (2) remains pending.

Assemble, Android lint, and 47 unit tests passed. Version, signer continuity and 16 KB alignment were verified.

## Alpha08 approved theme foundations

All nine default names now appear in Pet Studio, plus Whole theme application with separately saved body, eyes, panel, tiles and notification bubble choices. Native material changes include matte cream/lavender paper layers, a real pure-black AMOLED surface, dark Outline Mono borders, soft radial Peach Mochi shading and first-pass Nothing Classic/Kawaii eye details. See [THEME_SPECIFICATION.md](THEME_SPECIFICATION.md) for the remaining acceptance work.

Assemble, 52 unit tests and Android lint passed; verified Android 16 target, APK version/code, 16 KB alignment and the matching alpha07 debug signer. Real surface appearance and speed still require device testing. Notification routing and quiet diagnostics are unchanged.

## Alpha09 native notification controls and fit

An eligible individual alert can expose its actual Android notification category through a two-minute,
in-memory shortcut. No original notification is removed or settings changed. Popups can fit beside
the pet or expanded panel in short layouts, and folded summaries keep a recent individual outcome.
Existing selected-app policy, quiet test and privacy filters are preserved.

Gradle assemble, 57 unit tests and Android lint passed; verified Android 16 target, signer continuity,
16 KB alignment and APK version. The actual settings page and real app delivery still need device checks.

## Alpha10 conditional WhatsApp reply

Added an opt-in Reply entry on eligible WhatsApp popups, backed by the installed app's native
reply action. The unexported composer requires an explicit Send, revalidates the same active
notification and releases no draft to storage. If the notification cannot be verified or Android
did not expose a supported reply action, it fails closed. No system permission was added and
X-ISLAND does not cancel the source notification.

Gradle assemble, 62 unit tests and Android lint passed; verified package, Android 16 target,
APK version, signer continuity, 16 KB alignment, unexported composer and unchanged permissions.
No live WhatsApp messages were sent in development. End-to-end notification and reply behavior
remains to be checked on the Nothing Phone (2).

## Alpha11 default notification scope and finalized release scope

Fresh setup defaults to all eligible personal-profile app alerts once Android Notification access
is granted and the pet is running. All apps includes newly installed apps without collecting an
inventory. The user can keep exceptions, search for visible apps, or choose a selected-only list.
Saved settings upgrade without silently enabling additional apps. The app still preserves Android's
original notifications and hides text by default. Secret and other-profile alerts are not retained
in the report. The finalized 29-studio scope, UI acceptance protocol and Android restrictions
are documented separately from working features.

Gradle assemble, 68 unit tests and Android lint passed. Verified package/version, Android 16 target,
matching signer, 16 KB alignment and unchanged permissions. Real multi-app popup delivery still
requires Nothing Phone (2) validation; the prior quiet test only verified the local diagnostic.

## Alpha12 Mochi starter and independent face settings

Fresh setups start with Peach Mochi, the approved rounded Mochi body and Kawaii Sparkle eyes.
Eye style is independent of Auto and fixed expressions, with separate size/spacing and blush
settings. Cheeks, mouth and eye layers now render separately. The explicit Peach Mochi look
button changes appearance without resetting controls, position, or notification settings.

Gradle assemble, 73 unit tests and Android lint passed. Verified package/version, Android 16 target,
signer continuity, 16 KB alignment and unchanged permissions. On-device design fidelity and real
notification delivery remain open acceptance checks.

## Alpha13 incoming-call animation (build-only milestone)

The pet reacts to real incoming CallStyle notifications that Android 14+ exposes for enabled
apps in the personal profile. The bounce respects reduced motion, the short incoming-call
bubble takes priority over ordinary alerts, and one unexpired alert can be restored. Caller
text uses the existing unlocked opt-in; no dialer role, call-control action, new permission,
or simulated call is used.

Assemble completed; package, version, Android 16 target, matching signer and 16 KB alignment
verified. Existing permission list is unchanged. As requested, separate unit, lint, emulator
and device tests were not run. Live compatibility has not been verified.

## Alpha14 charging energy ring (build-only milestone)

The optional ring is driven by the battery percentage reported by Android and pulses only during
active charging. Hold the plugged-in pet for the percentage, power source and charging state.
Charging, charge complete and connected-but-not-charging are separate. No charge-rate, time-to-full
or other device values are inferred. Battery Saver, reduced motion and incoming-call priority
are respected; there is no new permission or background polling.

Gradle assemble succeeded. Verified package/version, Android 16 target, the unchanged signer,
16 KB ZIP alignment and the unchanged permissions list. Separate unit, lint, emulator and phone
checks were not run per the owner's current direction. Rendering and hardware behavior are unverified.

## Alpha15 five-destination dashboard (build-only milestone)

The approved Home, Customize, Activities, Library and Settings destinations now have real
content and the default Floating Dock. Home reflects live service, permission, theme,
clock and power data. Customization and notification controls remain available in their new
tabs; Activities uses the existing clock and battery state. Library can apply any of the nine
built-in pet theme presets and save favourites locally. The app keeps its own Peach Mochi palette.
The remaining navigation layouts, full dashboard and personalization studio are still pending.

Gradle assembly completed. Verified package/version, Android 16 target, the matching signer,
16 KB ZIP alignment and an unchanged Android permission list. Unit, lint, emulator and phone
checks were not run at the owner's request. Physical layout and gesture verification remain open.

## Alpha16 shape-local lighting (build-only milestone)

Customize exposes the 12 approved static body lighting styles and a live preview. Intensity,
direction, softness and rear glow use the approved adjustable defaults. Key, fill and rear colours
are independent, and resetting light does not modify theme or other pet settings. The renderer
retains theme textures, performs no screen capture and draws no ground shadow. Animated,
activity-driven and wallpaper lighting features remain pending.

Gradle assembly completed. Verified package/version, Android 16 target, matching signer,
16 KB ZIP alignment and unchanged permissions. No separate unit, lint, emulator or phone runs
were made at the owner's request. Visual quality and performance are not yet verified.

## Alpha17 animated lighting (build-only milestone)

Six approved optional lighting effects now use the same native Canvas code for the preview
and overlay. The charging rim is gated by active charging, not simulated data; energy percentage
and charging rim controls are independent. Reduced motion or Battery Saver stops the effect
motion without removing a supported steady charging indication. Remaining adaptive inputs and
per-surface multi-light animation still need implementation.

Gradle assemble completed. Verified package/version, Android 16 target, signer continuity,
16 KB ZIP alignment and unchanged permissions. Unit, lint, emulator and device checks were
not run, as requested. Visual and device behavior remain unverified.


## Alpha18 Clear Liquid Glass Mini Control Center (build-only milestone)

Sculpted native Device and Pet tools groups use the current Android tile actions and optional
captions. The clear tray uses a 5% neutral tint, a local curved edge and no backdrop blur or
dim. Its highlight moves with the existing expansion spring. Keep earlier saved component
themes and switch back to the themed grid in Settings. The notification bubble and activity
panel do not use this forced finish. No screen capture, private content sampling or new
permissions. True backdrop refraction, live in-panel brightness and volume sliders, and
broader Glass Studio features are not included.

Gradle assembly and static APK identity, signer, target, alignment and permission checks
completed. Unit, lint, emulator and phone checks were skipped per the owner's direction;
physical appearance and behavior are unverified.


## Alpha19 Liquid Mochi and Comic Mochi (build-only milestone)

The exact character approvals are recorded in THEME_SPECIFICATION. The optional presets use
the native floating and preview renderer. Liquid Mochi uses a soft peach base, local quarter
strength coating, gradient blush and a moving reflection. Comic Mochi uses native paper grain,
a hand-drawn cream outline and transparent surroundings. No ground shadow, backing or material
changes to the Clear Liquid Glass Control Center. The four full Comic theme variations remain
in scope but separate. No new Android permissions or screen capture.

Gradle assembly and static APK identity, signer, target, alignment and permission checks
completed. No unit, lint, emulator or phone runs at the owner's request.
