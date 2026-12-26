# TidyHome Launcher (Phase 1 MVP)

A fresh, privacy-first Android launcher built in **Kotlin + Jetpack Compose** for Pixel devices (API 26–35+).

## Phase 1 Features
- **Home pages + Dock + App Drawer (swipe up)** with configurable grid columns, rows, and dock count.
- **One-tap Sort A–Z & Compact**: removes dead/uninstalled icons, sorts home icons alphabetically, eliminates all empty gaps, and removes extra empty pages.
- **Optional auto-compact on install/uninstall** toggle, backed by `LauncherApps.Callback`, package `BroadcastReceiver`, and resume-time reconciliation.
- **Default-launcher role request** via `RoleManager.ROLE_HOME` (API 29+) with Settings fallback.
- **Theme-library-first architecture**: a single serializable `LauncherTheme` schema (`.tidytheme.json`) driving colors, typography, icon shape/tint, labels, dock style, grid spacing, wallpaper tint/blur, and page layout.
- **4 bundled themes**:
  1. **Obsidian Dark** (dark, squircle icons, floating pill dock)
  2. **Paper Light** (light, circle icons, serif headers, full-bar dock)
  3. **Chroma Pop** (colorful gradient, teardrop icons, pastel wash, bordered dock)
  4. **Zen Minimal** (monochrome minimal, hidden home labels, generous spacing, transparent dock)
- **Theme Library**: gallery grid, live interactive preview, one-tap apply, import (`.tidytheme.json` via SAF), and export/share via `FileProvider`.
- **100% on-device**: intentionally declares **no `INTERNET` permission**, no analytics, no telemetry, and no ads.
- **Persistence**: atomic JSON writes in app-private storage survive restarts and device reboots.

## Explicitly Out of Scope (Later Phases)
- Phase 2: icon packs, notification badges, app shortcuts.
- Phase 3: Android AppWidgets.

## Build
```bash
gradle assembleDebug
gradle testDebugUnitTest
gradle recordPaparazziDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.
