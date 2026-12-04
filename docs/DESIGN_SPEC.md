# Shepherd TV — Architecture & Design Spec

## 1. Overview & Architecture

- **Base:** Built on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) (`com.gathin.tvhome`, MIT License).
- **Target Hardware:** Android TV / Google TV devices with ~1 GB RAM (`minSdk 26`, tested on **Hisense SmartTV 4K FFM** / `lushan` / Android 12).
- **Zero Bloat / Zero Network in Launcher:** Plain Java + AndroidX `RecyclerView` + `DynamicAnimation`, ~577 KB R8-minified release APK, no `INTERNET` permission, no background polling, no live blur or video overlays.

---

## 2. Visual Layout (10-Foot Living-Room UI)

### Home Screen
- **Symmetric Top Margins:** Both the top-left header (`leftBlock`) and top-right icon buttons (`topButtons`) align flush to `26dp` top and `56dp` side overscan margins.
- **Top-Left Header:**
  - Time-of-day greeting (**Good morning** `05:00–11:59`, **Good afternoon** `12:00–16:59`, **Good evening** `17:00–04:59`).
  - Large `Outfit` light clock (`62sp`) + `AM/PM` (`17sp`) + vertical divider + uppercase date (`16sp`).
  - Rotating **Psalm 23 (NKJV)** verse-by-verse (`18sp`, up to 3 lines) inside a fixed-height (`96dp`) container so the screen never shifts between 1-line and multi-line verses.
  - `PSALM 23:x · NKJV` reference sits snugly beneath the verse alongside a minimalist `84×2dp` white progress bar synced to exact wall-clock time (`SystemClock.uptimeMillis()`, 12s interval, immune to Android's animator duration scale).
- **Top-Right Controls & Live HDMI/CEC Shortcuts:**
  - Frosted circular icon-only buttons for **Inputs**, **Wi-Fi**, and **Settings**.
  - Directly beneath them, live connected HDMI / HDMI-CEC shortcut pills (up to 4) appear automatically when a device is detected (`INPUT_STATE_CONNECTED`), showing the CEC device name (e.g., *Nintendo Switch*, *PC*) or port label (e.g., *HDMI 3*). Pressing **Up → Down** from the dock focuses the shortcut pills; pressing **OK** switches straight to that input.
- **Bottom 5-Column Frosted-Glass Dock (`rows_below_dock: 0`):**
  - Clean inline focused app name flushed beside the 5 dock pagination dots (`— • • • •   YouTube`).
  - 5-column translucent glass dock anchored at the bottom edge so the panoramic **shepherd & sheep** wallpaper sits completely unobstructed above it. Pressing **Down** scrolls smoothly into the remaining installed apps grid.
  - Full-screen color wash disabled (`ambient_glow: false`, `cinematic_art: 0`) to preserve the pastoral landscape; localized per-tile focus halo (`app_glow: true`) highlights the active app tile.

### Ambient Screensaver Clock
- Shared by both the system screensaver (`ClockDream`) and Home idle clock (`ClockActivity`, opens after 5 idle minutes or on pressing **Back** from Home).
- Stationary at the **left-middle** (`x ≈ 6.2%`, `y ≈ 54%`, `420dp` column width) so it aligns horizontally with the shepherd and sheep on the right without ever drifting over them.
- Displays a `104sp` `Outfit` extralight clock, uppercase date, and the same 6-verse rotating **NKJV Psalm 23** + snug reference + wall-clock white progress bar inside a fixed-height (`148dp`) container (verified on Psalm 23:4 with zero clipping).

---

## 3. On-TV Customization & Theme Overlay

- **On-TV Editing (`tile_menu: true`):**
  - Hold **OK** on any tile (or press Menu) to **Replace with another app**, **Add to dock**, **Move**, or view **App info**.
  - Hold **OK** on the top-right **Settings** gear for **Edit dock**, **Reorder apps**, and **Launcher settings** (columns `4–7`, rows below dock `0–3`, dock opacity, wallpaper picker, 12h/24h clock, animations).
- **Theme Folder (`theme/shepherd-valley/`):**
  - `config.json` overlays the launcher's built-in `config.xml` without rebuilding the APK.
  - `wallpaper.jpg` is a dark-room-friendly golden-twilight 16:9 pastoral landscape framed with darkened top-left sky and shadowed foreground grass along the bottom dock band.

---

## 4. Verification & QA Gates

- **Automated Checks:** `./gradlew --no-daemon testReleaseUnitTest lintRelease assembleRelease` (0 unit test failures, 0 lint errors, ~577 KB release APK).
- **Real-TV Visual & D-Pad QA:** Verified via `adb shell screencap` across Home, D-pad Left/Right/Up/Down, connected HDMI pill focus, screensaver entry, longest verse (Psalm 23:4), and exact 12s progress-bar transition timing.
- **Privacy Hygiene:** No personal IP addresses, Wi-Fi SSIDs, device backups, or prebuilt APKs are stored in the repository.
