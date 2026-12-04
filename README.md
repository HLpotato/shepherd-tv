# Shepherd TV

A calm, informative, family-friendly custom Android TV / Google TV launcher designed for post-CleanMyTV setups (non-root, ADB sideloaded).

## Features (v0.1 — Phase 1 & 2)

- **Always-Visible Rotating Psalm 23 Header:** Cross-fades verse-by-verse (`Psalm 23:1–6`) in a pinned top bar that stays visible while scrolling. Bundled offline with KJV & WEB, plus custom verse support (ESV/NIV/NLT) via the local web UI.
- **Scheduled PG / Family vs. Evening Mode:** Configure PG hours on the TV Settings page or phone web UI, with a 1-click quick override pill on the homescreen.
- **Built-in Phone Web Config UI (`:8080`):** No external server required. Configure weather, private iCal (`.ics`) calendar URL, family notes, daily devotional, PG schedule, and Psalm 23 settings from your phone on the same Wi-Fi.
- **Household Hub:** Daily Devotional, Family Calendar & Notes, and a reserved slot for Home Assistant (v1.1).
- **100% Private & Shareable:** Zero personal details, API keys, or calendar URLs are stored in this repository. All personal settings stay strictly on-device in Android DataStore.

## Building & Sideloading (Non-Root ADB)

1. Build the APK:
   ```bash
   gradle assembleDebug
   ```
   The APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

2. Connect to your Hisense Google TV over ADB and install:
   ```bash
   adb connect <TV_IP>:5555
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

3. Set Shepherd TV as your default launcher (if stock launcher is already disabled):
   ```bash
   adb shell cmd package set-home-activity com.shepherdtv.launcher/.MainActivity
   ```

4. Open **Settings** on the TV to view your local phone config URL (`http://<TV_IP>:8080`).

## Roadmap

See [docs/DESIGN_SPEC.md](docs/DESIGN_SPEC.md) for the full architecture and Phase 3 (YouTube OAuth + TMDB/JustWatch + Android TV Watch Next recommendations) & Phase 4 (Home Assistant) roadmap.
