# Native architecture

## Active path in the first milestone

```text
Compose PetDashboard → PetSettings (StateFlow + private preferences) → PetCanvas/PetWindow
Battery broadcast + monotonic IslandStore clock → IslandService → IslandSnapshot → PetWindow
Touch/long press/swipe → PetWindow → window state / clock event / Android control
```

- Reuses the existing Gradle wrapper, min SDK 33/compile-target 36 setup, foreground-service lifecycle, notification stop action, clock math, Android settings intents and battery observation. The legacy palette, dashboard and island window remain in source for reference but do not render on the pet path.
- `PetWindow`: user-enabled application overlay on the default display. Compact bounds are small, inset-safe, and do not intercept exterior touches. A full-screen surface exists only for edit/expansion and intercepts the intentional tap-outside gesture. Position is stored as fractions of safe bounds separately for portrait and landscape. During screen sleep/lock, the attached overlay is invisible and non-touchable; open controls and pending gestures are reset. Wake and unlock broadcasts plus the default display observer drive a bounded recheck of the power/display/keyguard signals.
- `PetCanvas`: original path silhouettes and independently rendered expressions, upright scale/translation-only motions, optional outline and silhouette shadow, AGSL material highlight (native local pet effect), solid Canvas fallback. AGSL is not a raw screen-capture or background-blur API.
- `PetWindow` uses platform blur-behind only while expanded and enabled, with dim when unavailable. Animation keeps current progress when reversed. System windows above X-ISLAND are unaffected. Rendering runs at a lower idle pace; interaction invalidates on frames. Actual achieved refresh and battery cost need device measurement.
- `PetSettings`: private preferences behind a StateFlow, no database needed for first milestone. A later migration can keep keys through a versioned DataStore profile; Room is intended for named timelines and preset collections. The debug package intentionally installs alongside the island APK, not as its update.

- The service keeps a separate private flag for a user-started pet. A sticky restart rechecks it and overlay access; the in-app Stop button and notification Stop action clear it. A non-exported boot receiver can restore only after normal boot and only with the separate opt-in enabled. No retry or battery exemption is requested if boot launch is blocked.

## Visual materials and idle expressions

The Canvas selects from nine native material finishes. Shared drawable code applies the chosen panel or tile material to each independently themed surface. Grain and dot patterns are small repeatable procedural tiles; sheen and cel shading use native paths/gradients. Supported glass body shaders have distinct rim weighting, with a static gradient fallback. These are local visual effects, not sampling or refracting arbitrary windows behind the app. Eye ink is adjusted against the selected body's base palette only if contrast would otherwise be insufficient.

The idle eye scheduler runs on the existing draw clock, with no new background service. Auto mode blends between short idle eye cues. A manual selection fixes the idle expression; existing tap and real activity reactions still override idle. Reduced Motion disables autonomous cycling and blending without hiding real activity states.

## Quick Panel controls

Each control is modeled as an action, custom 24-unit Canvas glyph, short caption, and spoken action name. The icon tile is a clickable, focusable native element. Captions are independent of accessibility and can be disabled; the tile's actual Android intent or local action is unchanged. Density, available panel width and font scale determine the number of columns on render. Colors follow the selected tile material with contrast correction.

## Notification foundation

`PetNotificationListener` is enabled only through Android's Notification access settings. `PetAlertSettings` keeps authorization, app selection and the optional text-preview choice separate from appearance. Only newly posted events from apps enabled by the current All or Selected policy, in the personal user profile, are eligible while the overlay is running and unlocked. Content extraction happens after eligibility and only when explicitly enabled. The feed contains one short-lived in-memory presentation and does not fetch notification history, call cancellation APIs, or store raw notifications. A compact, secure, non-modal popup window renders native text adjacent to the pet and respects the safe area. Screen-off, expiry, removal, dismissal and permission disconnect clear its state. No screen capture, DND modification or network transport. An opt-in RemoteInput adapter is described below. The Studio exposes access and connection separately and can request a documented listener rebind only when access is already granted. The optional quiet self-test posts a real own-package notification with a short-lived token; ordinary own-package notices still cannot be mirrored. A successful popup state means WindowManager accepted the window, not that a physical viewer has confirmed seeing it. A bounded placement search keeps the popup clear of both the pet and any open panel.

A small in-memory group buffer tracks eligible summaries for roughly half a second across all selected apps. A nearby child notification wins; if only the summary arrives, the pet can show an app-name-only bubble without reading group text. Removed summaries, changed app selection, lock state and disabled overlay are respected before flushing. The Studio keeps one ephemeral outcome for the last selected-app event, not a history.

## Staged interfaces

1. Event adapters report real data and supported actions; the notification adapter and future playback, call, transport, provider and device adapters stay isolated by permission and platform.
2. A reducer maintains independent activity actors and calculates priority/lifecycle, expiry and hide/reveal state without altering original notifications. Use monotonic time for elapsed activities and wall-clock time only where required by calendar/provider.
3. Theme resolution combines profile, app/activity scope and component overrides. Resolve content style separately from geometry.
4. Motion plans contain registry ID, keyframes, trigger, duration, delay, target track and reduced-motion behavior. Interruption springs preserve visible state; tracks include body, eyes, mouth, badge, card and background. Validate untrusted PNG and imported preset data before reading/drawing.
5. Native drawing consumes typed snapshots; UI selection exposes actual availability. Keep permission escapes and Android-only integrations out of the motion engine.

## Main limitations
Overlay cannot render above status bar/IME or override protected apps and critical system surfaces. Blur enablement and refresh rate depend on GPU/display/system policy. Battery-saver and reduced-motion pathways must remain legible without shaders. No accessibility privilege or capture permission is used by this milestone.

The 14-upgrade implementation gates and native-only restrictions are tracked in [VISUAL_ENGINE.md](VISUAL_ENGINE.md).

## Theme baseline

Stable `PetTheme` preference IDs map to the nine named defaults. A coordinated selection keeps
body/eyes and panel/tiles/bubble linked, while component overrides are stored independently.
`PetMaterialSpec` selects finishes, base palette contrast and standard outline widths;
`PetMaterialArt` paints clipped native layers for views and overlay surfaces. The notification
window receives only the resolved bubble material; eligibility and delivery state are not
part of theme configuration. See [THEME_SPECIFICATION](THEME_SPECIFICATION.md).

### Reply action lifetime

A WhatsApp popup can expose Reply only if previews and replies are enabled and Android delivered a
unique supported action from that package and profile. The listener re-reads that notification by
key and platform post time after a tap and again before Send, checking active state, privacy,
ranking and exact action identity. The reply coordinator grants one in-memory token to an unexported
composer and consumes it before handing off the text. Backgrounding or screen-off clears the draft;
no RemoteInput payload is persisted. The SDK handoff is distinct from message delivery.

### Incoming-call alert routing

A genuine personal-profile Android CallStyle incoming event can bypass the ordinary ongoing
notification exclusion, but not Android ranking, DND, app filters or lock/privacy gating. The
short-lived feed preempts ordinary previews and owns at most one unexpired previous/incoming
ordinary alert while a call is visible. Notification replacement/removal, rank filtering, screen
suspension and lifetime expiry clear the call overlay. The original app remains responsible for
telephony, answer/decline and any full-screen UI.

### Live charging readout

The running overlay reuses its non-exported battery broadcast receiver. `DevicePower` parses
battery percentage, Android's reported power source and charge state independently. A connected
but paused charger stays visible in the panel but does not pulse. Missing values are not estimated.
The optional `PetCanvas` ring advances only with the actual percentage and is static at charge
completion, in Battery Saver or with motion disabled. The overlay removes the ring on disconnect
and hides it during an incoming-call animation so it cannot compete with the higher priority cue.
No additional permission, polling, background worker or notification is added.

### Five-destination main app

`PetDashboard` owns a saved top-level route and per-tab scroll state. Compose draws a solid
original-glyph Floating Dock, with a side placement in wide windows. Existing character and
behavior controls feed `PetSettings`; the Settings tab hosts the unchanged notification tools.
Home and Activities read the same `IslandStore` clock and service state. The visible Activity
observes the protected Android battery broadcast only while started, independent of the overlay;
there is no persistent battery history. Library's private preference set contains only names of
favourited built-in theme presets. Applying one updates the real floating pet without recolouring
the current app palette. No navigation or appearance change needs service restart.

### Shape-local lights

`PetLight` stores stable style and local adjustment preferences separately from the coordinated
palette in `PetAppearance`. `PetLightingRenderer` precomputes native Gradient/Paint layers
when those values change, so frames do not build new gradients or allocate texture buffers.
Compose preview and service both render the same Canvas path. The halo is clipped outside the
moving silhouette, while lit fills and rim accents are drawn within it, before texture/outline
and face layers. Flat Matte omits body specular art but retains texture patterns; default
Natural Diffuse protects an AMOLED pure-black fill. No camera, ambient sensor, wallpaper
sampling or cross-app optical refraction is invoked by this milestone.

### Composable lighting motion

`PetLightMotion` updates cached Canvas shaders and paths using the existing pet draw clock.
The approved six effects can be combined and start disabled. Moving reflection, liquid highlights
and soft light pulse stay inside the body; breathing and colour cycling affect the rear halo only.
The charging rim is driven by Android's active charging phase independently of known percentage
and the percentage ring toggle. It does not compete with an incoming-call animation. Battery Saver,
reduced motion, and system-disabled animation pause the modulation; a genuinely charging rim
can remain static. No additional scheduler, input permission, sensor, or pixel capture is added.


### Clear Mini Control Center

`PetWindow` reuses the existing dispatch and true Android actions. It builds two adaptive
view groups and uses `QuickGlassDrawable` for local tint/rim layers. Only the tray reflection
moves with expansion progress. The clear quick page overrides blur/dim while it is displayed;
activity content and the themed fallback retain their settings and existing blur path. Original
icons are painted above the material without observing other windows. No new service or sensor.
