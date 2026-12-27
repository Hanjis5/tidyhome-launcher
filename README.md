# TidyHome Launcher

A fresh, theme-library-first, privacy-first Android launcher built in **Kotlin + Jetpack Compose** for Pixel devices (API 26–35+).

- **Current version:** `0.4.0-phase2` (`versionCode = 5`)
- **Package:** `com.tidyhome.launcher`
- **Privacy:** Intentionally declares **no `INTERNET` permission**, no analytics, no telemetry, and no ads. Everything runs on-device.

---

## Screenshots

*(Rendered directly from the real Jetpack Compose UI using Paparazzi / layoutlib.)*

### Before & After — Sort A–Z & Compact
| Before (gaps across 2 pages) | After (0 gaps, 1 page, A–Z) |
| --- | --- |
| ![Home before Sort & Compact](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_home_before_sort_and_compact.png) | ![Home after Sort & Compact](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_home_after_sort_and_compact.png) |

### Search, Sticky Favorites + Widgets, Auto-Folders + Context Row + Rover
| Page 1 Search (`"cal"`) | Pinned Favorites + 4×2 Widget | Auto-Folders, Evening Row & Croissant Rover |
| --- | --- | --- |
| ![Page 1 instant search](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_home_search_cal.png) | ![Pinned favorites and widget](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_home_pinned_favorites_and_widget.png) | ![Auto-folders, Evening context row, and Croissant Rover](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_phase2_autofolders_context_and_rover.png) |

### Theme Library, Theme Creator, Backgrounds & App Drawer
| Theme Library (9 themes) | Theme Creator (Live Preview) | Backgrounds (12 bundled) | App Drawer |
| --- | --- | --- | --- |
| ![Theme Library](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_theme_gallery.png) | ![Theme Creator](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_phase2_theme_creator.png) | ![Backgrounds Gallery](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_backgrounds_gallery.png) | ![App Drawer](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_app_drawer_obsidian.png) |

### Featured Themes
| Croissant Rover (with wallpaper) | Sunset Glow | Deep Forest | Retro 80s | High Contrast | Chroma Pop |
| --- | --- | --- | --- | --- | --- |
| ![Croissant Rover](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_theme_croissant_rover_with_wallpaper.png) | ![Sunset Glow](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_theme_sunset_glow.png) | ![Deep Forest](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_theme_deep_forest.png) | ![Retro 80s](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_theme_retro_pixel.png) | ![High Contrast](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_theme_high_contrast.png) | ![Chroma Pop](app/src/test/snapshots/images/com.tidyhome.launcher_ScreenshotTest_home_chroma_pop_theme.png) |

---

## Features

### Home, Navigation & Organization (Phase 1 / 1.1)
- **Home pages + Dock + App Drawer (swipe up)** with configurable grid columns, rows, and dock count (per-theme defaults or Settings overrides).
- **Home button reset:** Pressing Home while inside TidyHome closes any open drawer, gallery, creator, settings, or dialog, clears Page 1 search, and smoothly returns to page 1.
- **One-tap Sort A–Z & Compact:** Removes dead/uninstalled icons, eliminates empty gaps, and removes empty trailing/intermediate pages.
- **Sticky page-1 favorites:** Long-press any app → **Pin to page 1**. Pinned apps stay at the top of page 1 in exact pin order with a corner badge, exempt from Sort & Compact and auto-compact.
- **Optional auto-compact on install/uninstall:** Backed by `LauncherApps.Callback`, package `BroadcastReceiver`, and resume-time reconciliation.
- **Optional Most-Used row:** Off/degraded gracefully unless the user explicitly enables it and grants Usage Access (`PACKAGE_USAGE_STATS`).
- **Default-launcher role request:** Uses `RoleManager.ROLE_HOME` (API 29+) with Settings fallback.
- **Real AppWidget hosting:** `AppWidgetHost` + `AppWidgetManager` lifecycle with `ACTION_APPWIDGET_BIND` and `ACTION_APPWIDGET_CONFIGURE` flows. Long-press an empty cell (or Settings → **Widget**) to place, use the widget's top-right tune button to resize (`Width ±` / `Height ±`) or remove. Widget cells stay reserved through Sort & Compact and persist across restarts/reboots.

### Instant Search & Schema v2
- **Persistent on-device search bar on page 1:** Filters installed apps instantaneously as you type and launches on tap. Zero network / zero `INTERNET` permission.
- **Theme Schema v2 (`LauncherTheme`, backward-compatible with v1 `.tidytheme.json`):** Single structured definition driving colors (including optional `onPrimaryHex`), typography, icon shape/tint, labels, dock style, grid spacing, wallpaper tint/blur/recommendation, page layout, and `searchBar` style (`PILL`, `ROUNDED`, `OUTLINED`, `MINIMAL`, `HIDDEN`).

### 9 Bundled Themes (Zero Special-Case Code)
1. **Croissant Rover** *(Signature)* — midnight indigo, golden amber accents, squircle plates, frosted floating pill dock, matching starfield/crescent background.
2. **Obsidian Dark** *(Dark)* — deep slate, indigo accents, squircle icons, floating pill dock.
3. **Paper Light** *(Light)* — warm ivory daylight palette, circle icons, serif headers, full-bar dock.
4. **Chroma Pop** *(Colorful)* — violet/teal gradient, teardrop icons, pastel wash, bordered card dock.
5. **Zen Minimal** *(Minimal)* — matte charcoal, monochrome icons, hidden home labels, generous spacing, transparent dock.
6. **Sunset Glow** *(Warm)* — twilight plum/coral/amber gradient, rounded squares, floating pill dock.
7. **Deep Forest** *(Nature)* — pine/emerald palette, serif headings, squircle icons, bordered dock.
8. **Retro 80s** *(Retro)* — warm cream, terracotta & teal accents, monospace uppercase labels, sharp square icons, full-bar dock.
9. **High Contrast** *(Accessibility)* — pure `#000000` black, bold white labels, electric yellow `#FFE600` borders, zero blur.

### 12 Bundled Backgrounds ("Offer, Don't Force")
Stored directly in `app/src/main/res/drawable-nodpi/` (824 KB total, original artwork generated locally, zero downloads):
- **9 theme-matched:** `wp_croissant_rover`, `wp_obsidian_dark`, `wp_paper_light`, `wp_chroma_pop`, `wp_zen_minimal`, `wp_sunset_glow`, `wp_deep_forest`, `wp_retro_pixel`, `wp_high_contrast`.
- **3 extras:** `wp_extra_ocean` (Pacific Midnight), `wp_extra_dune` (Desert Dunes), `wp_extra_aurora` (Arctic Aurora).
- Applying a theme **never** silently overwrites your wallpaper. Instead, a skippable **Try the matching wallpaper?** dialog offers it in one tap; declining keeps your current wallpaper untouched. You can also browse all 12 backgrounds or revert to your phone's system wallpaper anytime from **Theme Library → Backgrounds**.

### Phase 2 Features
- **Auto-folders by category:** One tap in Settings groups apps into single-cell folders using strictly on-device signals (`AppCategorizer`: package hints, Android category codes, and conservative keywords). Uncategorized apps stay ungrouped, pinned favorites/dock apps stay untouched, and folders only form with ≥ 2 apps. Open any folder to launch apps, **Pull out** an app, **Rename**, **Merge**, or **Split / Ungroup**. Includes one-tap **Undo** in Settings.
- **Context row (clock-only):** Off by default. Displays a compact row for **Morning**, **Workday**, **Evening**, or **Night** based solely on device clock (no location, no tracking), with manual override chips (**Auto / AM / Work / Eve / Night**).
- **In-app Theme Creator:** Launch via **+ New** in Theme Library. Edit name, colors, icon shape, dock style, search bar style, labels, wallpaper tint, and grid spacing with a live mock home-screen preview. Always saves as a new copy—bundled themes are never mutated. Export/share directly as `.tidytheme.json`.
- **Local Backup / Restore (SAF):** Export/restore a single `.tidybackup.json` file containing pages, dock, pins, folders, widgets, settings, active theme snapshot, and custom themes. Missing apps are skipped and reported; gaps are compacted. Local only—no cloud, no account.
- **Gestures (individually toggleable):**
  - **Double-tap empty space to lock** via an optional lock-only `TidyHomeAccessibilityService` (`canRetrieveWindowContent="false"`).
  - **Swipe down anywhere on home** to expand notifications (without breaking swipe-up app drawer or horizontal page swipes).
- **Optional Croissant Rover live patrol *(Signature)*:** Off by default. An amber-eyed rover patrols softly along a track above the dock and pauses automatically when overlays open, another app is foregrounded, or the screen turns off.

---

## Permissions
Verified via `aapt2 dump permissions` on the built debug APK:
- `android.permission.PACKAGE_USAGE_STATS` *(optional — only for the opt-in Most-Used row)*
- `com.tidyhome.launcher.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` *(AndroidX internal)*
- **No `INTERNET` permission.**

`TidyHomeAccessibilityService` is also strictly opt-in, disabled by default, sets `canRetrieveWindowContent="false"`, and is used solely for `GLOBAL_ACTION_LOCK_SCREEN`.

---

## Build & Test
```bash
gradle assembleDebug
gradle testDebugUnitTest
gradle recordPaparazziDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

---

## Known Gaps / Next Polish
- **Hardware testing:** Built and verified with JVM unit tests (26/26 passing) and Paparazzi Compose renders; live device-specific flows (`AppWidgetHost` binding across reboot, `AccessibilityService` lock, `StatusBarManager` shade expand on Android 16/17, and live battery draw for the rover) should be validated on a physical Pixel.
- **Per-context app picker UI:** The context row model, renderer, override chips, and backup schema are wired; an in-app checklist UI for assigning apps to Morning/Workday/Evening/Night is planned next.
- **Swipe-up app-icon shortcuts:** Deferred to avoid conflicting with vertical app-drawer swiping.
- **Icon packs & notification badges:** Not yet implemented.
