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

Alpha11 remains a functional Compose settings baseline. This document defines the target, not completed visuals.
