# Known limitations

- Android and OEM notification delivery remain device dependent. Notification access is required. A quiet local bubble confirms that particular test, not WhatsApp or all real apps. DND, secure or restricted notifications, other profiles and special ongoing activity categories are not promised as ordinary pet bubbles.
- X-ISLAND does not turn off Android's native banner or cancel the underlying notification. Android's own category settings can be opened from the app. Use Pop on screen only where it exists, without disabling the category if originals should stay visible.
- All apps mode does not require an inventory of installed apps to receive eligible events. The search list is limited to packages visible under [Android package visibility](https://developer.android.com/training/package-visibility) plus saved toggles and the last known alert, without broadening package permissions.
- WhatsApp replies require a real supported Android Reply action, a visible non-secret notification, an enabled preview and a separate opt-in. An accepted Android handoff does not confirm message delivery.
- A normal root-free overlay cannot blur system status icons or optically refract arbitrary apps. Window blur may be disabled by Android; supported blur/dim fallbacks and app-drawn optical materials remain distinct.
- The clear Mini Control Center shows local rim artwork, not background refraction. Display and Volume tiles open Android controls rather than present pretend sliders; true per-control levels, broader material integration and on-device appearance remain unverified or pending.
- OEM service management, permission revocation, security screens, force-stop and reboot restrictions can hide the pet. Boot restore is optional and cannot bypass force-stop or unlock gates.
- The charging ring and panel reflect the state Android reports. Connection type does not prove charging speed or wattage. This build does not estimate time to full or promise charging classifications that the phone does not report directly.
- Hardware-specific Glyph, media capability, other external integrations, optical materials, and adaptive 120 Hz need real measurements and device verification. See the [feature matrix](FEATURE_MATRIX.md) and [test plan](DEVICE_TESTING.md).

Incoming-call animation is available only when Android 14+ supplies the source's incoming
[CallStyle state](https://developer.android.com/reference/android/app/Notification.CallStyle).
A dialer or calling app that does not expose this notification type may not appear. The pet does
not replace the lock-screen dialer, answer or decline a call, or report connected/missed state yet.
