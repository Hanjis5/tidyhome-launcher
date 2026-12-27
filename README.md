# TidyHome Launcher

**Version:** `0.7.0-local-panel` (`versionCode = 19`)  
A privacy-first, theme-library-first Android launcher built with **Kotlin + Jetpack Compose** for Pixel devices (API 26–35+).

**Strictly on-device:** **NO `INTERNET` permission**, no analytics, no telemetry, no ads, no accounts.

---

## Highlights

- **Gap-Free Auto-Organizing Home Pages**
  - Configurable grid, dock, and one-tap **Sort & Compact** with zero empty gaps.
  - **Sort by A–Z, Date (newest), or Size (largest)** — accessible straight from the home screen sort pill dropdown (`▾`) or inside Settings.
  - **Sticky Page-1 Favorites:** long-press any app → *Pin to page 1*. Pinned apps stay at the top of page 1 in pin order through every sort and compact.
  - **Home Button Reset:** pressing Home from any page or overlay returns cleanly to Main Page 1 and closes the drawer/search.
  - **Install / Uninstall Detection:** automatic reconciliation with zero dead icons; full uninstall dialog via `REQUEST_DELETE_PACKAGES`.
  - **Customizable Clock & Date:** show/hide clock or date, 12/24-hour, seconds, 4 date styles, Small/Medium/Large size, Left/Center/Right alignment, live ticking.
- **19 Bundled Themes + On-Device Material You**
  - Structured single-schema `LauncherTheme` engine driving colors, typography, icon shape/tint, labels, dock, grid spacing, wallpaper tint/blur, and search bar styling — **no special-case theme code**.
  - Core & Signature: **Obsidian Dark**, **Paper Light**, **Chroma Pop**, **Zen Minimal**, **Sunset Glow**, **Deep Forest**, **Retro 80s**, **High Contrast**, **Croissant Rover**.
  - Popular & Genre Pack: **Material You** (dynamic on-device `WallpaperColors`), **Nothing Matrix**, **AMOLED Neon**, **Pastel Kawaii**, **Medieval**, **Apocalypse**, **Hacking**, **Anime Sky**, **Myths**, **Horror**.
  - **Theme Creator:** customize and save themes locally, export/import `.json` theme files.
- **25 Icon Shapes (5 Built-In + 20 Custom Vector Masks)**
  - Crisp, zero-bitmap `100×100` vector masks (`CustomIconMasks.kt`, ~36 KB total) including `evenOdd` cutouts like **Muse Palette**.
  - **Every theme ships with a linked default icon shape** (e.g., *Myths → Hoplite Shield*, *Croissant Rover → Orbit Diamond*, *Medieval → Keyhole Reliquary*, *AMOLED Neon → Circuit Corner*, *Horror → Moon Bite*), with a global **Icon Shape** override picker in Settings.
- **Custom Icon Imports**
  - **Single app icons:** long-press any app → *Change icon* (`PNG`, `WebP`, `JPEG`, `GIF` first frame, `BMP`) via Storage Access Framework + *Reset custom icon*.
  - **ZIP icon packs (`.zip`):** auto-matched by app label or package name with zip-slip protection.
  - **Installed Android icon packs:** auto-discovers standard Nova / ADW / Go (`appfilter.xml`) packs with one-tap **Apply**.
- **42 Bundled Wallpapers ("Offer, Don't Force")**
  - 22 original theme backgrounds + 20 scenic & genre `1080×2000` WebP wallpapers stored right inside the APK — no downloads.
  - Applying a theme (or tapping a background in **Themes → Backgrounds**) offers **Apply to Home & Lock screen**, **Home only**, **Lock only**, or **Keep current** via `WallpaperManager`.
- **100% Local-Only Left-of-Home Panel ("Local Hub")**
  - Swipe right from Main Page 1 for a strictly offline dashboard (switchable to **Open app** or **Off** in Settings):
    - **Today's Agenda** *(optional `READ_CALENDAR` runtime permission — works gracefully without it)*
    - **Quick Toggles** (Wi-Fi, Bluetooth, Display, Sound, Notification Shade, Lock Screen)
    - **Battery & Storage** (live % / charging state + free/total GB bar)
    - **Expanded Context Apps** (clock-only Morning / Workday / Evening / Night)
    - **Most-Used & Recently Updated / Installed** (`Most-Used` requires optional Usage Access; `Recently Installed` needs zero permissions)
    - **Local Notes Scratchpad** (persisted atomically on-device)
    - **Auto-Folder Shortcuts** (one-tap jump into existing folders or create auto-folders by category)
- **App Drawer & Page-1 Search**
  - Opaque, ghost-free drawer with swipe-down dismissal anywhere on the grid.
  - Instant on-device app search at the top of Page 1, with an optional **Search the web** fallback that opens your default browser via `Intent.ACTION_VIEW` (zero `INTERNET` permission inside TidyHome).
- **Normal-Page Widgets & Phase 2 Features**
  - Real `AppWidgetHost` support on normal home pages (`page >= 0`): long-press empty space or use **Settings → Widget** to pick, place, resize, and remove. Widgets reserve their cells across Sort & Compact and survive reboot.
  - Auto-folders by category with rename/merge/split/undo, optional double-tap lock (`TidyHomeAccessibilityService` reading zero screen content), swipe-down notification shade (`GLOBAL_ACTION_NOTIFICATIONS` + `EXPAND_STATUS_BAR` fallback), optional Croissant Rover patrol, and local-only SAF backup/restore (`.tidybackup.json`).

---

## Permissions (`aapt2 dump permissions`)

TidyHome has **NO `INTERNET` permission**. Exact permissions declared in `v0.7.0-local-panel`:

| Permission | Type | Why it's used |
|---|---|---|
| `android.permission.READ_CALENDAR` | Optional runtime | Requested **only** if you tap *Enable calendar agenda* in the Local Hub panel. |
| `android.permission.PACKAGE_USAGE_STATS` | Optional special | Used **only** if you enable the Most-Used row and grant Usage Access. |
| `android.permission.REQUEST_DELETE_PACKAGES` | Normal install | Required on Android 9+ to open the system Uninstall dialog. |
| `android.permission.EXPAND_STATUS_BAR` | Normal install | Fallback for swipe-down notification shade gesture. |
| `android.permission.SET_WALLPAPER` | Normal install | Lets you opt in to applying bundled wallpapers to the lock screen. |
| `com.tidyhome.launcher.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | Internal signature | Standard AndroidX internal receiver protection. |

---

## Building & Testing

```bash
gradle --no-daemon assembleDebug testDebugUnitTest recordPaparazziDebug
/opt/android-sdk/build-tools/35.0.0/aapt2 dump permissions app/build/outputs/apk/debug/app-debug.apk
```

Screenshots are rendered via **Paparazzi** (JVM layoutlib) into `app/src/test/snapshots/images/`.
