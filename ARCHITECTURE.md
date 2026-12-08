# Architecture

- `core`: testable clock math, display anchor calculations, appearance data, local preferences and StateFlow.
- `ui`: Compose settings, preview, calibration and clock controls.
- `overlay`: foreground lifecycle, display-scoped WindowManager, bounded Canvas and control/gesture dispatch.
- Battery status uses a system broadcast. The clock uses elapsed realtime to avoid wall-clock changes. UI refresh work runs only while relevant; no remote services are used.
- Android draws the status bar and protected windows above application overlays. No attempt is made to bypass OS restrictions or touch policies.
- Initial presets combine a surface and independently chosen accent. The final V1.0 theme engine needs per-element styling, assets and import validation.
