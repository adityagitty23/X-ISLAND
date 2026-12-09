# X-ISLAND Pet theme specification

The [owner-approved defaults](https://chatgpt.com/c/6b1829d7-5e78-83ec-ab4d-226eba33fa71?messageId=bbb2112f-46e4-4200-83c2-740253e7ce18) define the starting look of each theme. Reference materials and motion directions are captured here; a name or color match does not mean a complete theme.

| Theme / approved default | Alpha08 native implementation | Next visual acceptance gate |
|---|---|---|
| AMOLED / Pure Black | Unshaded #000000 pet and panel, #252525 tiles, white ink, undecorated face | Independent rear glow and alert accent; restrained expansion/pulse; no lifted blacks by default |
| Nothing OS / Nothing Classic | #181818 body and panel, #353535 tile, original dot-matrix texture and natural blink treatment, #D71920 popup edge | Segmented motion, readable dot typography and custom icon materials; physical Glyph only if documented and supported |
| Glassmorphism / Clear Glass | Cool translucent tint and soft native highlights; higher-opacity panel backing for readability | Tunable diffusion and reflection; device-capability checks; no lens distortion by default |
| Paper Comic / Pastel Journal | Matte procedural fibers, cream body outline when enabled, lavender torn-paper edge on panels, tiles and popups, warm ink and subtle blush | Project-original tape, layered stickers, hand-drawn accessories and paper motion; no glossy gradients |
| Liquid Glass / Clear Liquid | Cool translucent body with local AGSL rim lighting and native fallback; distinct rim on overlays | Adjustable specular/edge treatment, spring deformation and liquid connections; no captured pixels from another app |
| Hybrid Glass / Frosted Liquid | Lavender frosted tint, subdued grain and local optical highlights | Independent frost/liquid layers and adjustable mix; this theme is separate from universal Hybrid Studio |
| Minimal Mono / Outline Mono | Light matte surfaces; dark panel, tile and bubble outlines, with optional matching body line | Dark variation, adjustable line width and restrained motion |
| Pastel Jelly / Peach Mochi | Warm peach/cream and a soft radial shading bloom instead of a hard glint | Tunable subsurface-inspired shading, coordinated squash/wobble and independent accent controls |
| Anime / Kawaii | Pink cel shading and native eyes with twin highlights in Natural blink, independent soft blush | Independent brows, pupils and lashes, emotion tracks and layered highlights for all applicable expressions |

**How to use this build:** Pet Studio → Themes → Whole theme applies the chosen finish as a set. Keep or customize the separate Body, Eyes, Panel, Tiles and Notification bubble selectors. Choosing the whole theme explicitly relinks the individual selections; changing a single component does not reset the others. The pet's motion, position and notification permissions do not change. Fresh installations start with Follow theme outlines; existing upgrades keep their previous custom color or no outline until changed. Off, Follow theme and Custom colour are selectable.

**Architecture and limits:** Keep stable enum IDs for existing preferences. Render local procedural art through Canvas, with the existing AGSL shader on supported hardware and native gradient fallback. Do not use proprietary icon assets or screen capture. Keep informative icons and text above material effects. Android [cross-window blur](https://source.android.com/docs/core/display/window-blurs) availability is separate from the painted glass finishes. Status bar icons and optical refraction of arbitrary apps are not controlled by X-ISLAND.

**Alpha12 character baseline:** Mochi, Peach Mochi and Kawaii Sparkle now form the fresh-install character default. Kawaii Sparkle is separate from the Anime theme and the selected expression; changing eye size, spacing and blush affects the native pet. Existing settings remain in effect unless the user explicitly applies the new look.

**Pending:** Physical appearance and frame cost in portrait and landscape; exact optional variations (29) to be recovered from their source gallery before implementation; true per-layer sliders, independent icon materials, blend/animation transitions, accessibility appearance profiles, per-app and per-activity override, additional assets, and the full Hybrid Studio. All 178 motion presets and the [14 approved visual requirements](VISUAL_ENGINE.md) retain their own implementation gates. Do not report complete themes before these and their device tests.
