# X-ISLAND UI design system (ST-29)

## Approved starting defaults

| Control | Default release design |
|---|---|
| Main APK theme | Pastel Jelly / Peach Mochi; independent of the floating pet, with optional synchronization |
| Navigation | Floating Dock; Home, Customize, Activities, Library, Settings |
| Density | Comfortable; three adjustable density modes |
| Card radius / spacing / screen padding | 24 dp / 12 dp / 20 dp, independently adjustable |
| Type | 100% of normal typography scale; respect Android's font scaling |
| Icons | Solid Filled project-original vector geometry; adjustable icon materials/packs |
| Screen / theme change | Fluid Screen Transition, 300 ms / 450 ms; honor reduced motion |
| Enabled by default | Live previews, supporting descriptions, haptics and automatic saving |

Default dashboard modules: Live Pet Preview, Pet Enable/Disable, Current Theme, Active Smart Profile, Service Health, Permission Status, Active Activities, Battery and Performance, Quick Customization Shortcuts, and Favourite Presets. Show only real state: disabled or unavailable information must not look active.

## Required coverage and quality

- Six navigation layouts, 16 dashboard modules, 16 universal setting component types, 16 main-interface animations, nine themes, 38 variants, six hybrid presets and 20 materials. Resolve the remaining exact layout/module/component/animation lists and visual references from the detailed approved design before claiming parity.
- Support dashboard ordering and sizing, independent materials, per-profile layouts, settings search, favourites, recent settings, preview, undo/redo, component reset, preset copy/rename, and local recovery. Keep settings available offline, with no mandatory permission, account, or ad.
- Guided first launch, optional permission flows, real status/diagnostics, gesture help, usable touch targets, directional navigation, accessible labels, TalkBack, contrast, system font scaling, portrait/landscape/tablet and reduced motion. No reliance on color alone.
- Obtain the approved reference, implement with native rendering and functioning controls, build, install, compare real screenshots to the intended materials and geometry, correct differences, validate interactions, and record results. Physical Nothing Phone (2) validation is mandatory for final acceptance. Pay particular attention to Liquid Glass, Paper Comic, Hybrid Glass, Anime and Nothing OS.

### Alpha15 implementation boundary

- The five named destinations are functional. The original-icon Floating Dock sits below the
  page on portrait phones and moves to the side at wider widths. The app uses the default
  independent Peach Mochi palette, 24 dp card corners, 12 dp spacing and 20 dp screen padding.
- Home shows the real pet preview, service and permission status, current theme, clock, battery,
  shortcuts and favourite count. Activities shares the existing monotonic timer/stopwatch and
  Android-reported power state. Library applies real built-in theme presets and persists
  favourites locally. Settings retains all existing permission and notification tools.
- This is one navigation layout and one reduced-motion-aware destination fade. It does not
  implement the full Fluid Screen transition, the alternative layouts, all dashboard modules,
  per-profile customization, independent palette switching, sync, or the other studio features
  listed above. Accessibility and layout parity remain device-unverified.
