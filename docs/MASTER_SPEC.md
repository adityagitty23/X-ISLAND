# X-ISLAND V1.0 — Complete Android Application Development

## 1. Role and objective

Act as a senior Android engineer, Kotlin developer, UI/UX designer, graphics programmer and Android performance specialist.

Build a complete, production-quality, standalone Android application named **X-ISLAND**.

X-ISLAND is an advanced, highly customizable Dynamic Island-inspired application specifically optimized for Nothing Phone (2), running Android 16.

Combine the best design principles of Apple Dynamic Island, iOS Liquid Glass, Samsung Now Bar, Samsung Quick Panel, Android Material 3 Expressive and Nothing OS, while creating original assets and native Android implementations.

Do not create a simple demonstration, static mockup, WebView application or basic notification overlay. Build a genuinely functional native Android application.

## 2. Development environment

- Development platform: GitHub Codespaces
- Language: Kotlin
- Settings UI: Jetpack Compose
- Overlay rendering: Native Android Canvas
- Package name: `com.xisland.app`
- Application name: X-ISLAND
- Minimum SDK: 33
- Compile SDK: 36
- Target SDK: 36
- Java: JDK 17
- Gradle: 8.13
- Android Gradle Plugin: 8.11.1
- Kotlin: 2.1.21
- Build Tools: 36.0.0
- Architecture: Modular, maintainable, event-driven MVVM

Use compatible dependencies. Verify compatibility before changing any existing versions.

The repository may already contain Gradle configuration, Android SDK setup, application resources, directory structure and a basic Compose dashboard.

Inspect all existing files before modifying them. Preserve working implementations wherever possible.

Always use `mkdir -p` before creating files in new directories.

## 3. Target device

Optimize the application for Nothing Phone (2):

- Snapdragon 8+ Gen 1
- 6.7-inch LTPO OLED display
- 1080 × 2412 resolution
- Adaptive refresh rate up to 120Hz
- Centered punch-hole front camera
- Nothing OS
- Android 16
- Glyph Interface

Do not hardcode the camera cutout position or display resolution. Detect the actual cutout, screen density, orientation, display insets and available screen dimensions.

Provide manual calibration as a fallback.

## 4. Non-negotiable requirements

- No root access.
- No bootloader unlocking.
- No system APK modification.
- No replacement of Android System UI.
- No advertisements.
- No subscriptions.
- No mandatory accounts.
- No mandatory backend.
- Core features must work offline.
- No unnecessary background processing.
- No continuous screen recording.
- No unauthorized collection of personal information.
- No copyrighted Apple or Samsung icon assets.
- No fake functionality presented as working functionality.
- No placeholder buttons in completed modules.
- No unsupported Android permission bypasses.

Use public Android APIs and clearly distinguish supported, partially supported and unavailable features.

## 5. Core architecture

Implement the following processing pipeline:

Android System Events
→ Event Manager
→ Activity State Manager
→ Activity Priority Manager
→ Personalization Engine
→ Hybrid Theme Engine
→ Motion Engine
→ Native Rendering Engine
→ WindowManager Overlay

Use modular components for:

- Overlay lifecycle
- Camera cutout detection
- Gesture recognition
- Activity management
- Notification processing
- Media sessions
- Charging and battery events
- Call events
- Timer and stopwatch
- Theme rendering
- Animation scheduling
- Asset management
- User preferences
- Privacy
- Performance monitoring

Use Kotlin Coroutines, StateFlow, DataStore, Room where necessary, and lifecycle-aware components.

## 6. Dynamic Island overlay

Implement a persistent, root-free overlay using WindowManager and TYPE_APPLICATION_OVERLAY.

Use a properly declared foreground service with an appropriate service type and user-visible notification.

Implement:

- Enable and disable island.
- Automatic camera cutout detection.
- Manual horizontal and vertical calibration.
- Adjustable island width and height.
- Adjustable corner radius.
- Screen orientation handling.
- Fullscreen application handling.
- Gaming mode.
- Battery saver mode.
- Per-app visibility rules.
- Automatic activity restoration.
- Touch handling restricted to necessary overlay regions.

The overlay must not block unrelated screen touches or interfere unnecessarily with other applications.

Support these island states:

1. Idle
2. Compact
3. Active
4. Dual activity
5. Triple activity where layout permits
6. Expanded
7. Notification banner
8. Control Center
9. Hidden

## 7. Island shapes

Implement six independently selectable shapes:

1. Classic Pill
2. Dual Bubble
3. Liquid Capsule
4. Comic Bubble
5. Minimal Ring
6. Floating Dock

Shape selection must remain independent of theme selection.

Support smooth shape morphing between states without abruptly replacing views.

## 8. Five complete themes

### AMOLED

- Pure black surfaces.
- Minimal white typography.
- OLED-friendly rendering.
- Clean, rounded geometry.
- Minimal visual distractions.

### Nothing OS

- Monochrome black, white and grey.
- Nothing-inspired dot-matrix details.
- Selective red accents.
- Industrial minimalist design.
- Original icons and typography treatments.

### Glassmorphism

- Translucent panels.
- Soft borders.
- Frosted material appearance.
- Layered highlights.
- Adjustable opacity and simulated blur.

### Paper Comic

Create a premium scrapbook and sticker-collage visual style.

Use:

- Warm cream and peach.
- Muted coral.
- Dusty pink.
- Lavender.
- Butter yellow.
- Powder blue.
- Dark brown hand-drawn details.
- Matte paper grain.
- Torn-paper layers.
- Washi tape.
- Sticker borders.
- Comic halftones.
- Subtle paper shadows.
- Playful doodles.

Avoid glossy or metallic materials in the standalone Paper Comic theme.

### Liquid Glass Hybrid

Combine glassmorphism with fluid glass-inspired materials.

Include:

- Animated highlights.
- Curved reflections.
- Soft specular lighting.
- Fluid edges.
- Adjustable glass intensity.
- Adjustable transparency.
- Glassmorphism-to-liquid-glass blend slider.
- Simulated refraction.

Use AGSL RuntimeShader and RenderEffect where supported and appropriate.

Do not claim real cross-application background refraction when Android does not expose the necessary background pixels.

## 9. Hybrid Theme Engine

This is a core requirement, not an optional feature.

Allow users to mix themes independently across:

- Idle island.
- Compact island.
- Expanded island.
- Secondary bubbles.
- Notification banners.
- Control Center.
- Energy Ring.
- Panel backgrounds.
- Tiles.
- Icons.
- Borders.
- Typography.
- Sliders.
- Stickers.
- Animation phases.
- Individual applications.
- Individual activity types.
- Smart profiles.

Allow materials and colours to transition smoothly during animations.

Provide initial hybrid presets:

- Liquid Paper
- Nothing Glass
- Dark Liquid
- Comic Frost
- Nothing Paper
- Liquid Nothing

Users must also be able to create their own combinations.

## 10. Icon design system

Create an original iOS-inspired vector icon system.

Icons should have:

- Smooth rounded geometry.
- Bold recognizable silhouettes.
- Balanced negative space.
- Consistent proportions.
- Consistent visual weight.
- Premium minimal styling.
- Smooth active and inactive transitions.

Do not use emojis as functional icons.

Do not simply use generic Material icons for every feature.

Create original vector glyphs for important controls.

Preserve the same recognizable icon geometry across themes while adapting colours and materials.

Support custom PNG icons and user-selected icon colours.

## 11. Native motion engine

Create an advanced reusable motion engine.

Use:

- SpringAnimation.
- SpringForce.
- Choreographer.
- Native Canvas.
- Bézier paths.
- Shape interpolation.
- Velocity-aware gesture transitions.
- AGSL shaders where beneficial.
- Frame-time-aware rendering.

Implement:

- Fluid expansion.
- Elastic collapse.
- Organic bubble separation.
- Organic bubble merging.
- Metaball-inspired connections.
- Continuous shape morphing.
- Interruptible animations.
- Gesture-following movement.
- Velocity-based settling.
- Synchronized content transitions.
- Smooth opacity transitions.
- Animated material transitions.
- Reduced-motion mode.

Target smooth rendering up to 120Hz when supported by the device and operating conditions.

Do not force unnecessary 120Hz rendering while idle.

Stop animation callbacks when no animation is required.

## 12. All 49 approved animation concepts

Implement all of the following animation concepts using shared, reusable motion primitives.

### Music — 3 animations

1. iOS Spectrum
2. Elastic Capsules
3. Liquid Wave

Provide adjustable animation speed, sensitivity, smoothing, bar count, bar width, spacing, amplitude, colour, gradient and album-art colour synchronization.

Use genuine audio-responsive signals only when supported and authorized. Otherwise, provide a clearly identified simulated visualization.

Never present simulated animations as genuine frequency analysis.

### Charging — 4 animations

1. iOS Charging
2. Liquid Energy
3. Electric Pulse
4. Dual Bubble

Support:

- Wired charging.
- Wireless charging.
- Battery percentage.
- Charging connection and disconnection.
- Full charge.
- Charging type where reliably available.
- Charging animation duration.
- Energy intensity.
- Glow.
- Custom colours.
- Haptics.
- Energy Ring integration.
- Optional Glyph synchronization.

Support hybrid charging sequences that combine multiple approved animation styles.

### Notifications — 8 animations

1. iOS Compact Expansion
2. iOS Expanded Alert
3. iOS Dual Activity
4. iOS Triple Activity
5. Samsung Card Stack
6. Android Status Chip
7. iOS Content Replacement
8. iOS Fluid Collapse

Implement automatic animation selection based on notification type, priority, content and existing island activities.

Support application icons, sender names, notification previews, grouped notifications, supported actions and privacy filters.

Use NotificationListenerService with explicit user permission.

### Calls — 10 animations

1. iOS Incoming Call
2. Compact Call Capsule
3. Call Connecting
4. Ongoing Call Spectrum
5. Expanded Call Controls
6. Dual Activity Call
7. Call Waiting
8. Call End Collapse
9. Missed Call
10. Video Call

Support caller information, duration, ringing animations, call state transitions, supported call controls and automatic restoration of previous activities.

Support cellular calls and third-party calling applications where Android exposes reliable information.

Answer, decline, mute and speaker controls must use supported notification actions or authorized Android APIs.

Do not record private call audio.

Use simulated call spectrum animations.

### Timer and stopwatch — 12 animations

1. iOS Compact Timer
2. Expanded Timer Controls
3. Circular Countdown
4. Rolling Digits
5. Pause & Resume
6. Timer Completion
7. Compact Stopwatch
8. Expanded Stopwatch
9. Lap Transition
10. Multi-Timer Stack
11. Dual Activity Timer
12. Fluid Collapse

Implement a fully functional native timer and stopwatch.

Support:

- Multiple simultaneous timers.
- Timer labels.
- Custom presets.
- Pause and resume.
- Repeat.
- Add time.
- Cancel.
- Stopwatch laps.
- Lap history.
- Pomodoro.
- Completion alerts.
- Optional sound and vibration.
- Background timing.
- Energy Ring integration.

Use Android monotonic timing APIs for accurate elapsed time.

Persist appropriate timer state and handle process recreation and device reboot safely.

### Control Center — 12 animations

1. iOS Fluid Expansion
2. Liquid Glass Reveal
3. Elastic Expansion
4. Gesture Pull Down
5. Staggered Tile Reveal
6. Control Detail Morph
7. Liquid Slider
8. Toggle Shape Morph
9. Page Swipe
10. Tile Rearrangement
11. Hybrid Material Transition
12. Fluid Collapse

All 49 concepts must support the applicable themes, shape system, motion engine and personalization settings.

## 13. Music and media integration

Use MediaSessionManager and supported MediaController APIs.

Implement:

- Album artwork.
- Song title.
- Artist name.
- Play and pause.
- Previous track.
- Next track.
- Playback progress.
- Seek controls where supported.
- Audio visualizer.
- Album-art colour extraction.
- Expanded media controls.
- Multiple media session handling.
- Per-player customization.

Support applications such as Spotify, YouTube Music and other compatible Android media players through exposed media sessions.

Do not depend on undocumented private APIs.

## 14. Mini Control Center

Long-pressing the idle island or swiping downward should open a compact, customizable Control Center.

Long-pressing an active island should expand its current activity instead.

The Control Center must visually morph from the island itself.

Use a customizable four-column layout as the initial default.

Support:

- Rounded control tiles.
- Multiple pages.
- Resizable tiles.
- Drag-and-drop rearrangement.
- Custom icons.
- Custom colours.
- Per-tile material selection.
- Brightness slider.
- Media volume slider.
- Detailed control expansion.
- Animated active and inactive states.
- Hybrid themes.

Include controls and shortcuts for:

- Wi-Fi.
- Bluetooth.
- Mobile data.
- Airplane mode.
- Flashlight.
- Brightness.
- Volume.
- Silent mode.
- Do Not Disturb.
- Auto rotation.
- Battery saver.
- Camera.
- X-CAM application shortcut if installed.
- Calculator.
- Timer.
- Stopwatch.
- Pomodoro.
- QR scanner.
- Notes.
- Glyph controls where supported.
- Music.
- Theme switcher.
- Screen recording through supported user-consent flows.
- X-ISLAND settings.
- Custom application shortcuts.

Restricted system controls must open the appropriate Android system panel or settings page.

Never display a successful toggle when the underlying setting did not actually change.

## 15. Gesture system

Implement customizable gestures:

- Tap: Open associated application or activity.
- Long press idle island: Open Control Center.
- Long press active island: Expand current activity.
- Double tap: User-selected shortcut.
- Swipe inward: Minimize.
- Swipe outward: Restore.
- Swipe left or right: Switch activities or pages.
- Swipe down: Open Control Center from idle.
- Swipe up: Collapse or dismiss eligible content.
- Tap outside: Collapse expanded panel.
- Drag during calibration: Reposition island.
- Drag in Control Center edit mode: Rearrange tiles.

Prevent gesture conflicts and accidental activation.

Support configurable gesture sensitivity and long-press duration.

## 16. Multi-activity system

Allow simultaneous activities such as:

- Music and charging.
- Music and incoming call.
- Timer and music.
- Navigation and charging.
- Notification and music.
- Multiple timers.
- Calls and background activities.

Use configurable priority rules.

Proposed initial priority:

1. Incoming calls and call waiting.
2. Ongoing calls.
3. Important notifications.
4. Urgent timer completion.
5. Navigation.
6. Charging.
7. Music.
8. Other activities.

Do not discard lower-priority activities unnecessarily.

Minimize them, move them into secondary bubbles or restore them when the higher-priority activity ends.

## 17. All 15 advanced modules

### 1. Custom Theme Studio

Support custom colours, fonts, PNG textures, gradients, icons, wallpaper colours, borders, shadows, materials and saved presets.

### 2. iPhone-inspired Motion Engine

Provide customizable spring physics, animation speed, damping, stiffness, elasticity, transition effects and bubble morphing.

### 3. Camera Energy Ring

Render an adjustable ring around the camera cutout for:

- Battery percentage.
- Charging progress.
- Timer countdown.
- Notification indicators.
- Download progress.
- Music activity.

Allow independent colour, thickness, opacity and animation configuration.

### 4. Glyph Sync

Integrate Nothing's supported Glyph SDK where available and authorized.

Support charging, notifications, timers and compatible activity synchronization.

Gracefully disable unsupported features.

### 5. Island Quick Tools

Provide native quick utilities including timer, stopwatch, Pomodoro, notes, calculator, QR scanner and application shortcuts.

### 6. Per-App Personalization

Allow individual applications to have independent themes, shapes, colours, notification styles, animations, visibility rules and priorities.

### 7. Smart Profiles

Provide:

- Morning.
- Night.
- Study.
- Gaming.
- Work.
- Driving.
- Battery Saver.
- Music.
- Custom profiles.

Allow automatic switching using reliable Android events and user-defined schedules.

### 8. Island Pets

Create optional lightweight animated pets:

- Pixel cat.
- Robot.
- Ghost.

Support idle animations, sleeping, simple reactions, configurable position and visibility.

### 9. Wallpaper Colour Sync

Extract available wallpaper colours using supported Android APIs.

Apply them to themes, tiles, icons and activity accents.

### 10. Custom PNG Stickers

Allow importing transparent PNG stickers.

Support placement, scaling, rotation, opacity, layering and theme-specific visibility.

Use Android's supported document or photo picker.

### 11. Multi-Activity Island

Implement simultaneous activity rendering, activity switching, secondary bubbles and restoration.

### 12. Animation Studio

Allow users to configure animation speed, spring physics, bubble elasticity, transitions, visualizer settings, charging effects, notification effects and Control Center animations.

Include functional live previews.

### 13. Theme Import and Export

Implement a custom `.xisland` theme package using ZIP, versioned JSON metadata and assets.

Validate imported files, schemas, sizes and paths.

Prevent ZIP path traversal and malicious asset handling.

Support sharing, importing, exporting, duplication and resetting themes.

### 14. Smart Live Activities

Support available information for:

- Cricket scores.
- Food delivery.
- Cab tracking.
- Train information.
- Navigation.
- Weather.
- Calendar.
- Reminders.
- Pomodoro.
- Download progress.
- Screen recording.
- Bluetooth and earbuds.
- Earbud battery.
- Data speed.
- Fitness steps.
- Storage.
- Thermal information.
- Battery status.
- Connectivity.
- Sound profiles.

Use native Android events, supported notifications or documented APIs.

External live services must be optional integrations.

Do not invent live data, use fabricated API responses or require paid APIs for the offline core.

### 15. Privacy and Battery Controls

Include:

- Sensitive notification filtering.
- Private application exclusion.
- Hidden message previews.
- Lock-screen privacy.
- Local-only settings.
- Reduced-motion mode.
- Battery saver profile.
- Adaptive rendering.
- Background activity controls.
- Diagnostic information.
- Permission management.

## 18. Settings application screens

Build a polished native Compose application with the following functional screens:

1. Dashboard
2. Theme Gallery
3. Theme Studio
4. Hybrid Theme Editor
5. Island Shapes
6. Camera Cutout Calibration
7. Animation Studio
8. Live Activities
9. Music Visualizer Settings
10. Charging Studio
11. Notification Settings
12. Call Settings
13. Timer and Stopwatch
14. Control Center Editor
15. Quick Tools
16. App Personalization
17. Smart Profiles
18. Island Pets
19. Sticker Studio
20. Wallpaper Colour Sync
21. Energy Ring
22. Glyph Sync
23. Gesture Settings
24. Theme Import and Export
25. Privacy
26. Battery and Performance
27. Permissions
28. About and Diagnostics

Use navigation, reusable UI components and persistent preferences.

Provide real interactive previews that share configuration with the actual overlay rendering engine.

The settings application should feel premium, modern and consistent rather than like a generic Android settings clone.

## 19. Android permissions and compatibility

Request permissions only when the corresponding feature is enabled.

Handle:

- SYSTEM_ALERT_WINDOW.
- POST_NOTIFICATIONS.
- Foreground service permissions.
- Notification listener access.
- Bluetooth permissions where required.
- Do Not Disturb access.
- WRITE_SETTINGS where necessary.
- Camera permission for supported features.
- Relevant activity recognition permissions.
- User-consented screen recording.

Explain why each permission is needed.

Handle denied permissions, revoked permissions, service termination, process recreation and unavailable capabilities.

Do not unnecessarily request accessibility service access.

Do not use accessibility APIs as a shortcut to bypass Android security restrictions.

Respect secure applications, lock-screen restrictions, protected windows and operating-system overlay restrictions.

## 20. Performance requirements

Optimize for Nothing Phone (2).

Implement:

- Adaptive animation scheduling.
- Frame-rate-aware motion.
- No unnecessary idle rendering.
- Efficient Canvas drawing.
- Cached paths and paints.
- Cached and bounded bitmap assets.
- Limited allocations during rendering.
- Appropriate coroutine cancellation.
- Lifecycle-aware listeners.
- Efficient notification processing.
- No unnecessary polling.
- Reduced background activity.
- Graceful thermal and battery-saver behaviour.

Use event-driven updates wherever possible.

Ensure the application does not claim exact iPhone animation fidelity or guaranteed 120Hz performance without device measurements.

## 21. Suggested project structure

Use a modular structure under:

`app/src/main/java/com/xisland/app/`

Create packages for:

- core
- overlay
- animation
- rendering
- themes
- shapes
- activities
- audio
- media
- charging
- notifications
- calls
- timers
- controlcenter
- quicktools
- gestures
- icons
- materials
- hybrid
- energyring
- glyph
- profiles
- personalization
- pets
- stickers
- wallpaper
- themeimport
- privacy
- performance
- permissions
- integrations
- settings
- data
- utils

Create asset directories for:

- themes
- materials
- icons
- textures
- stickers
- pets
- shaders
- fonts

Adapt the structure if a better modular architecture is necessary, but explain any major architectural changes.

## 22. Development phases

Implement the project in the following order.

### Phase 1 — Foundation

Inspect existing repository, validate SDK and Gradle configuration, establish Compose navigation, application resources, settings architecture and successful APK compilation.

### Phase 2 — Actual overlay

Implement foreground service, WindowManager overlay, camera cutout detection, calibration, enable/disable functionality and gestures.

### Phase 3 — Motion engine

Implement native spring animations, shape morphing, bubble separation, merging and interruptible transitions.

### Phase 4 — Control Center

Implement functional quick controls, expandable panels, sliders, multiple pages, customization and all 12 approved Control Center animations.

### Phase 5 — Theme system

Implement all five themes, six shapes, original icons and Hybrid Theme Engine.

### Phase 6 — Core activities

Implement music, charging, notifications, calls, timer and stopwatch, including their approved animation concepts.

### Phase 7 — Multi-activity engine

Implement priorities, secondary bubbles, activity switching and automatic restoration.

### Phase 8 — Personalization

Implement per-app customization, gesture settings, persistent preferences and smart profiles.

### Phase 9 — Creative tools

Implement Theme Studio, Animation Studio, pets, stickers, wallpaper synchronization and theme import/export.

### Phase 10 — Smart integrations

Implement Energy Ring, Glyph Sync and supported Smart Live Activities.

### Phase 11 — Optimization and testing

Test lifecycle handling, permission denial, animation performance, memory usage, configuration changes, timer accuracy and battery-related behaviour.

### Phase 12 — Release

Build an installable APK, complete documentation, provide feature compatibility reports and prepare release configuration.
