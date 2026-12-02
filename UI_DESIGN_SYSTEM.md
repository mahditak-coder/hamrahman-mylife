# Design System — 2.6.0

منبع واحد: `core/DesignTokens.java` → `tools/sync_design_tokens.py` → `assets/visual/tokens.css`.

- Color Tokens: light/dark، accent، ok/warn/danger, surface.
- Typography: Display/Title/Card/Body/Caption/Label، فونت Noto Naskh Arabic UI.
- Spacing/Radius/Elevation/Motion در DesignTokens.
- کامپوننتها: Ui.card/glass/btn/text/iconView/actionButton/emptyState.
- Native و WebView همان مقادیر را مصرف میکنند.
- Reduce Motion و Power Save در Ui.animate و MotionController رعایت میشوند.
