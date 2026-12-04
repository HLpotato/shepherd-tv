# Hisense Google TV Custom Launcher — Design Spec (v1)

## 1. Environment & Architecture

- **Target Device:** Hisense Google TV (non-root, post-CleanMyTV with stock launcher disabled, ADB over Wi-Fi/LAN enabled).
- **Form Factor:** Standalone native Android TV Launcher APK (`HOME` + `DEFAULT` intent filters) with an **embedded local HTTP server** (accessible from any phone/laptop on the same Wi-Fi via `http://<tv-ip>:8080` or QR code on screen).
- **Zero External Server Required:** All UI, caching, Psalm 23 rotation, and local configuration run directly on the TV.

```mermaid
flowchart LR
    Phone["Phone / Laptop Browser\n(Local Wi-Fi Config UI)"] -->|HTTP LAN :8080| WebServer["Embedded Ktor Server\n(Inside TV APK)"]
    WebServer --> Store["Local Storage\n(DataStore + Room Cache)"]
    Store --> TVUI["Jetpack Compose for TV\nHomescreen UI"]
    TMDB["TMDB / JustWatch + Trakt"] --> Sync["Background Sync Worker"]
    YT["YouTube Data API (OAuth)"] --> Sync
    ICS["Private iCal (.ics) + Open-Meteo"] --> Sync
    Sync --> Store
    TVUI -->|Deep-Link Intents| Apps["SmartTube / YouTube / Netflix /\nDisney+ / Prime / Max / Apple TV+"]
```

---

## 2. Visual Aesthetic & Spatial Layout (10-Foot UI)

- **Theme:** Warm cinematic dark — deep charcoal/slate base, subtle ambient color glow pulled from the currently focused show's backdrop art, **calm serif typography** for Psalm 23 & scripture, **crisp sans-serif** for apps, time, and media metadata.
- **Screen Hierarchy:**
  1. **Pinned Top Bar (Always Visible While Scrolling):**
     - **Left:** Clock + current weather/temperature (via Open-Meteo, no API key required).
     - **Center / Right:** **Psalm 23** rotating verse-by-verse (v1 → v6) with a gentle cross-fade (~15s interval, configurable in phone web UI).
     - **Far Right Quick Pill:** One-click **`Family` / `Evening`** mode toggle (changes content rating filter live) + subtle indicator for the Household Hub.
  2. **Primary Scrollable Canvas:**
     - **Pinned Apps Dock:** Clean horizontal row of favorite apps (SmartTube/YouTube, Netflix, Disney+, Prime Video, Max, Apple TV+, etc.) with an "All Apps" drawer trigger.
     - **Continue Watching / Watch Next Row:** Populated from Android TV's native `TvContract` Watch Next / Preview channels for apps that publish them.
     - **YouTube / SmartTube Row:** Subscriptions & Watch Later pulled via YouTube Data API (OAuth), opening directly in **SmartTube** (if installed) with fallback to stock YouTube.
     - **Per-App Streaming Recommendation Rows:** Dedicated rows for each enabled streaming service (Netflix, Disney+, Prime Video, Max, Apple TV+), powered by TMDB/JustWatch provider filtering + optional Trakt taste profile, launching straight into the target app via deep-link intents.
     - **Household Hub (Expandable Row / Quick-Toggle Drawer):**
       - **Daily Devotional / Verse of the Day:** Automatic daily scripture + optional custom household devotionals/notes entered via the phone web UI.
       - **Family Calendar & Reminders:** Read-only upcoming events parsed from one or more private iCal (`.ics`) URLs (Google/Apple Calendar) + custom family notes/reminders managed from the phone web UI.
       - **Smart Home Slot (v1.1 Reserved):** Clean modular card slot ready for future Home Assistant status & quick toggles without redesigning the layout.

---

## 3. Key Feature Specifications & Edge Cases

### Psalm 23 & Daily Devotional
- **Always-On Guarantee:** Lives inside the fixed top header outside the `TvLazyColumn`, so it never scrolls off-screen while browsing rows.
- **Translations:** KJV and WEB bundled 100% offline. For copyrighted translations (ESV, NIV, NLT), the phone web UI allows pasting custom 6-verse text (stored locally) or entering a personal ESV API key.
- **Configurability:** Rotation interval (e.g., 10s–60s), font size, and verse reference toggle (`Psalm 23:1`) adjustable from the phone web UI.

### Family (PG) vs. Evening Mode & Settings Page
- **Scheduled PG Hours:** Configurable start and end time (e.g., PG/Family mode active `06:00–21:00`, Evening mode after `21:00`) managed from a dedicated **Settings page** (accessible both in the phone web UI and on the TV).
- **Quick Manual Toggle:** Pressing the mode pill on the top bar overrides the current mode immediately until the next scheduled transition.
- **PG Filtering:** Filters TMDB/JustWatch rows to `G / PG / PG-13` and `TV-Y / TV-G / TV-PG / TV-14` during PG hours, hiding mature posters.

### Privacy & Shareable Repository Hygiene
- **Zero Personal Data in Git:** No API keys, OAuth client secrets, private `.ics` calendar URLs, home location/coordinates, or family notes are ever hardcoded or committed.
- All personal configuration is entered at runtime via the on-device phone web UI (stored locally in Android DataStore/Room), with `.gitignore` guarding `local.properties`, keystores, and any local config files so the repo is safe to share publicly.

### YouTube OAuth Resilience
- Authenticated via Google OAuth 2.0 (personal Google Cloud project) initiated from the phone web UI or TV Device Code flow.
- **7-Day Token Expiry Handling:** If Google expires a test-mode refresh token, the TV continues showing cached thumbnails and surfaces a clean 1-tap **"Reconnect YouTube"** button in the phone web UI rather than breaking the homescreen.

### Offline & Low-RAM Resilience (Hisense Hardware)
- All API responses (weather, iCal, TMDB, YouTube) are cached locally in Room with Coil disk caching for artwork.
- If Wi-Fi drops, the launcher still boots instantly with cached rows, local clock, and offline Psalm 23.

---

## 4. Recommended Tech Stack

| Layer | Technology |
|---|---|
| Language & UI | Kotlin + Jetpack Compose for TV (`androidx.tv:tv-material`, `tv-foundation`) |
| Embedded Phone Web UI | Ktor Embedded Server (`CIO`) serving a lightweight responsive single-page HTML/JS config app on port `8080` |
| Local Storage & Cache | AndroidX DataStore (settings) + Room (cached recommendations, calendar events, notes) |
| Networking & Images | Ktor Client / Retrofit + Coil (with aggressive memory caps for Hisense TV RAM) |
| Background Refresh | AndroidX WorkManager (periodic sync for weather, iCal, TMDB/Trakt, YouTube) |
| Deployment | Sideload via `adb install` + `adb shell cmd package set-home-activity` |

---

## 5. Phased Delivery Plan

- **Phase 1 — Core Launcher & Always-Visible Psalm 23:**
  - `HOME` launcher shell, warm cinematic dark theme, pinned top bar (Clock, Open-Meteo Weather, rotating Psalm 23, `Family`/`Evening` pill), app dock + All Apps drawer, and embedded phone web UI on `:8080`.
- **Phase 2 — Household Hub:**
  - Expandable Household Hub drawer/row with private `.ics` calendar parser, family notes/reminders (editable from phone UI), and Daily Devotional / Verse of the Day.
- **Phase 3 — Hybrid Recommendations Engine:**
  - Native Android TV `Watch Next` row, TMDB/JustWatch per-app rows (with `Family`/`Evening` filtering and deep-links), optional Trakt integration, and YouTube OAuth (Subscriptions + Watch Later → SmartTube/YouTube).
- **Phase 4 (v1.1) — Smart Home Card:**
  - Drop Home Assistant status & quick-toggle card into the reserved Household Hub slot.
