# Permissions and platform boundaries

| Access | Used in this build | Purpose |
|---|---|---|
| Display over other apps (`SYSTEM_ALERT_WINDOW`) | Yes; off until granted | Show pet only after user starts it |
| Foreground service / special use | Yes | User-enabled live pet; can be stopped from app and its notification |
| Boot completed | Optional behavior, off by default | Start the previously enabled pet after reboot and unlock only if the user enables Restore after phone restart |
| Post notifications | Optional | Foreground service notification visibility, timer-finished alert and optional quiet self-test; denial does not automatically revoke listener access or stop the clock |
| Camera | Optional, requested only when flashlight is tapped | Control the torch through public CameraManager APIs; no capture |
| Notification access | Requires an explicit Android grant; active with the running pet | Mirror eligible personal-profile notices while unlocked; fresh setup includes all apps, individual exceptions available; optional app-supplied WhatsApp reply action; no dismissal access used |
| Notification policy access | No | Do not enable broad DND merely to hide another app's popup; evaluate only opt-in policies |
| Accessibility, storage, microphone, screen capture, internet | No | Not required by this build |

Private settings stay on-device in this milestone. No analytics, network permission, mandatory account, or backend. Only selected app identifiers and settings are stored. Optional preview text is transient and on-device only; the popup uses Android's secure-window flag, and never appears over the lock screen. Android controls its redactions and user-profile restrictions. No companion-device association or accessibility workaround is used.

- Android places [application overlays below the status bar and IME](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY). [Blur-behind](https://developer.android.com/reference/android/view/Window.html#setBackgroundBlurRadius(int)) operates below the overlay and may be disabled by hardware or the OS. A dimming fallback does not blur pixels or status icons.
- [Notification channel behavior](https://developer.android.com/design/ui/mobile/guides/home-screen/notifications) belongs to Android and the user. DND [suppression of peeking](https://developer.android.com/reference/android/app/NotificationManager.Policy#SUPPRESSED_EFFECT_PEEK) is a DND behavior, not permission to silently change another app's channel. Do not cancel originals. **Android popup settings** opens the chosen app’s standard notification settings without changing them. The user can turn off a category’s separate heads-up switch where their Android build offers it, leaving category delivery enabled. [Android redacts sensitive notification content](https://developer.android.com/about/versions/15/behavior-changes-all#security) regardless of mirroring preferences.
- [Foreground-service rules](https://developer.android.com/develop/background-work/services/fgs/changes) restrict starting overlays from the background. Start manually from the visible app. An explicit, optional restore uses the [boot broadcast exemption](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start#exemptions) for the special-use overlay service. Android or OEM restrictions and force-stop can still prevent restore. No background-start bypass is used.

## Android category shortcut

For an eligible personal-profile alert from a selected app, the Android category ID of the last
individual event may be retained in memory for up to two minutes. It is neither logged nor saved,
is not shown as text, and is removed on a settings change, overlay stop, screen sleep or listener
disconnect. The explicit shortcut opens [Android's channel settings](https://developer.android.com/reference/android/provider/Settings#ACTION_CHANNEL_NOTIFICATION_SETTINGS)
for that app and category; it does not change any system settings. No category ID is kept for
secret or work-profile alerts, grouped summaries, or the local diagnostic.

## Optional WhatsApp quick replies

Quick replies use the existing Notification access and overlay grants; no new Android permission,
backend or WhatsApp login. They are off by default and require unlocked previews, app selection and a
separate switch. X-ISLAND uses the actual [Android RemoteInput](https://developer.android.com/reference/android/app/RemoteInput)
action from an active personal-profile WhatsApp notification. It does not open other actions,
respond to group summaries, automate sending, change Android notification settings, or report
delivery to the contact. WhatsApp can independently update its own notification.

The composer is not exported, hides screenshots and recents, does not restore a draft, disables
autofill and requests that the keyboard not learn from the draft. Android keyboards still process
typing as usual. Drafts and capability state are not logged or saved; the session ends on
replacement or removal, leaving the composer, opt-out, expiry, sleep or
notification-service loss. Only explicit Send hands the typed text to the installed WhatsApp app.

## Android incoming calls

The optional incoming-call animation reads Android 14+ CallStyle incoming state from the existing
listener permission. It does not request phone, contacts, microphone or call log access, invoke
any call action, or cancel a notification. App names alone are sufficient to render the animation
without message-preview permission. Only the user's unlocked-preview choice allows a sanitized
title, never persisted or shown on the lock screen. Protected notifications may not be available.
