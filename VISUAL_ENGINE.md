# X-ISLAND Pet: Advanced Visual Engine

The 14 approved visual improvements are **additive**. Keep the nine themes, 12 shapes, 15 eyes, eight body movements, 178 activity/transition presets, original activity feature scope, and Hybrid Customization Studio. Preserve working behavior on the existing pet branch. The rendered Android app, not the design preview, determines implementation status.

## What the current alpha actually does

Alpha04 includes the wake-recovery path, opt-in notification popups without changing the Android originals, deterministic Auto idle eyes, and the first theme-specific native finishes for pet, panel, tiles, and popups. Alpha05 adds the original Quick Panel icon baseline. Alpha08 adopts the [nine approved named defaults](THEME_SPECIFICATION.md), adds independent popup styling, and refines paper, mono and jelly surfaces and selected facial details. Actual lock/unlock, notification delivery, and visual results still require Nothing Phone (2) verification.

| # | Approved upgrade | Status and acceptance gate |
|---|---|---|
| 1 | Adaptive lighting | **Partial.** Alpha16 adds twelve static body styles, live directional highlights, softness, key/fill/rear colours and optional rear glow. Alpha17 adds the six approved optional native light motions and an Android charging gate. Additional activity/wallpaper inputs, per-surface modulation and independent multi-source options are still pending. No screen capture. |
| 2 | Dynamic gradient body | **Partial.** Presets use static theme gradients. Add solid, dual and multistop linear/radial/animated modes, direction, speed and intensity. Use real artwork, charging or activity cues for optional blending without jumps. |
| 3 | Independent facial layers | **Partial.** Native face rendering has separate eye, mouth and cheek passes; Alpha12 adds Kawaii Sparkle and adjustable eye/cheek proportions while preserving Auto eye reactions. Give left/right eyes, pupils/irises, brows, eyelashes, mouth, cheeks, highlights and emotional effects independent tracks; keep them aligned during body deformation. |
| 4 | Organic speech bubbles | **Partial.** There is one animated bounded notification popup. Add organic pet-to-bubble shape emergence, elastic entry/exit, curvature, padding and typography controls; use it for supported replies and activity information. |
| 5 | Liquid connections | **Pending.** Add optional native curves or optimized shaders for merge/separate transitions; thickness, elasticity and viscosity must be adjustable independently. |
| 6 | Animated typography | **Pending.** Current timer and battery text reflect real data but do not have a dedicated type system. Add stable-width animated digits to clocks, battery, transfer progress and real scores, and configurable font/size/weight/color. |
| 7 | Micro-particles | **Pending.** Reusable particles for hearts, stars, sparks, energy, notes, rain, confetti, anime emotions and completion. Expose count, size, speed, lifetime, color, opacity and intensity; verify idle battery cost. |
| 8 | Adaptive contrast | **Partial.** The 81 base body/eye theme pairs are checked, and unreadable eye ink is corrected against the base pigment. Add a manual mode and safe outline/text/highlight adaptation where reliable background information is available; do not capture other apps' screens. |
| 9 | Automatic accessories | **Pending.** Accessories such as headphones, sleeping cap, gaming visor, rain umbrella, study glasses, charge symbol, travel and sports items need real state or an explicit profile. Add independent position, scale, rotation, color, opacity and visibility. Rotation applies to accessories only; the pet never flips or spins. |
| 10 | Ambient rear glow | **Partial.** An optional centered silhouette back shadow exists. Add glow color, radius, spread, intensity, animation and activity reaction separately. No ground shadow, bottom shadow or platform. |
| 11 | Autonomous expressions | **Partial; high priority.** Auto and fixed-eye options, idle crossfades, breathing, and existing real event overrides are in alpha04. Add randomized blink and cue intervals, gaze/looking around, richer independent expressions, and frequency/intensity/transition controls; resume idle after the activity. Proposed personality options: Calm, Playful, Curious, Energetic, Sleepy and Minimal. |
| 12 | Advanced material layering | **Partial.** First-pass paper, jelly, frosted/liquid/hybrid glass, AMOLED, dot matrix, mono and anime finishes plus independent theme selection. Add layer opacity, blend, lighting, border and reflection controls, pearlescence and user PNG textures; integrate with saved Hybrid presets. |
| 13 | Edge-aware expansion | **Partial.** Existing safe insets, cutout avoidance, orientation positions and adaptive panel layout. Test keyboard and small available space, never change the saved idle position when repositioning a panel, keep controls on-screen and prefer downward expansion when it fits. |
| 14 | Custom icon materials | **Partial.** Eight native Quick Panel glyphs now use the chosen tile theme; captions are optional and action names remain accessible. Independent icon materials, gradients, alpha, size, outlines, glow, active/inactive customization and state transitions are pending. Do not redistribute proprietary icon assets. |

All 14 should integrate with Hybrid Studio over time: independent components and layers, per-app/per-activity styles, simultaneous and sequential timeline tracks, entry/active/exit transitions, live preview, saved presets, undo/redo, component reset and import/export.

## Implementation order

1. **Stability first.** Verify the overlay through wake, unlock, rotation, permission changes and supported reboot restore; then validate actual event delivery and offline privacy. Only add WhatsApp actions when the original notification exposes a supported reply action. Keep the original in Android's shade.
2. **Core visual behavior.** Stabilize autonomous facial expressions and real activity overrides; bring material, contrast and panel placement improvements in incrementally with measured cost.
3. **Advanced capabilities.** Add the rest of the renderer, live activities, timeline authoring, customization and the complete animation registry on top of those foundations. Keep 120 Hz an instrumented device target, not a release claim.
4. **Every code milestone.** Build, test, lint, update the matrix/changelog and ship a signed installable test APK. A documentation-only revision is not a new APK. Continue independent work without waiting for feedback; report Android restrictions and device-only verification separately.

### Alpha16 lighting boundary

The native pet body has **Natural Diffuse, Soft Studio, Satin Highlight, Glossy Jelly,
Liquid Reflection, Glass Edge, Pearlescent Light, Ambient Glow, Neon Rim, Anime Lighting,
Dual Colour Lighting and Flat Matte**. The styles choose broad/local spots, directional
ribbons, opposed colours, inside edge lighting, stepped cel lighting or a matte falloff.
The Ambient Glow preset emphasizes the same independent rear-glow setting. The halo follows
the body and clips out its interior; it is not a ground shadow.

Natural Diffuse defaults to intensity 65%, direction 315° (upper left), softness 70%,
rear glow 30%. Key, fill and rear-glow colour can be entered independently with RGB hex codes.
Alpha16 shipped the static styles; Alpha17 adds the six selectable effects below. Independent
multi-light sources, adaptive wallpaper and most activity inputs, individual light/surface
tracks, and the full colour studio remain pending. Visual fidelity has not been verified on-device.

### Alpha17 animated effects

- **Moving reflection** sweeps a directional ribbon; **Liquid highlights** moves two shape-clipped glints.
- **Breathing rear glow** modulates halo opacity; **Dynamic colour glow** cycles its hue. Both require a nonzero rear-glow amount.
- **Soft light pulse** adds a broad, subdued illumination; **Charging energy rim** follows real Android active charging.
- Effects can run together and default off. System/Studio reduced motion and Battery Saver pause motion, with a steady rim still available on charge. These are local materials, not live optics or a third-party screen reflection.
