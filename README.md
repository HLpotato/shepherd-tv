# Shepherd TV

A calm, ultra-lightweight (~577 KB) Apple TV-style Android TV / Google TV launcher built on [CleanYourTV](https://github.com/Gathin23/cleanyourtv), featuring a rotating **Psalm 23 (NKJV)** scripture header with a wall-clock transition progress bar, live connected HDMI/CEC input shortcut pills, a 5-column frosted-glass dock, and a matching stationary ambient screensaver clock.

Tested on a **Hisense SmartTV 4K FFM** (`lushan`, Android 12 / Google TV).

## Screenshots (Real TV)

### Home Screen
![Shepherd TV Home Screen](screenshots/home.png)

### Ambient Screensaver Clock (Stationary Left-Middle + Rotating NKJV Psalm 23)
![Shepherd TV Screensaver](screenshots/screensaver.png)

### Longest Verse Check (Psalm 23:4 — Zero Clipping, Clear of Subject)
![Shepherd TV Screensaver Long Verse](screenshots/screensaver-long-verse.png)

---

## Highlights

- **Ultra-lightweight & 60fps on 1 GB RAM TVs:** Plain Java + AndroidX `RecyclerView` + `DynamicAnimation` (~577 KB release APK, zero network permissions, zero background polling, zero blur/video overhead).
- **Psalm 23 (NKJV) on Home & Screensaver:**
  - Smoothly rotates through all 6 NKJV verses every 12 seconds with a wall-clock-locked white progress bar (`SystemClock.uptimeMillis()`, immune to Android's animator duration scale).
  - Fixed-height outer container prevents any layout shift between 1-line and 4-line verses while keeping `PSALM 23:x · NKJV` snugly below the text.
  - Greeting uses **Good morning** / **Good afternoon** / **Good evening**.
- **Live Connected HDMI / CEC Input Shortcuts:** Automatically displays frosted shortcut pills directly beneath the top-right **Inputs / Wi-Fi / Settings** buttons whenever an HDMI or CEC device (e.g., *Nintendo Switch*, *PC*, *HDMI 3*) is connected. Navigate with **Up → Down** from the dock and press **OK** to switch straight to it.
- **Custom `shepherd-valley` Theme:**
  - Moody golden-twilight pastoral landscape framed so the **shepherd and sheep** sit completely unobstructed above the 5-column frosted-glass dock.
  - Full-screen color tinting disabled (`ambient_glow: false`, `cinematic_art: 0`) so the landscape stays calm and natural, while localized per-tile focus glow (`app_glow: true`) keeps remote focus unmistakable.
  - Inline focused app label flushed cleanly beside the 5 dock dots.
- **Stationary Ambient Screensaver Clock:** Pressing **Back** on Home (or leaving Home idle for 5 minutes) opens the left-middle clock + date + rotating Psalm 23 aligned horizontally with the shepherd and sheep.
- **On-TV Dock & Layout Editing:** Hold **OK** on any app tile to replace or move it, or hold **OK** on the top-right **Settings** gear for **Edit dock**, **Reorder apps**, and **Launcher settings**.

---

## Build & Install

Requires JDK 17 and Android SDK platform 34 (`build-tools;34.0.0`).

```bash
cd launcher
./gradlew --no-daemon testReleaseUnitTest lintRelease assembleRelease
```

Install the built APK and set as Home over ADB:

```bash
adb connect <tv-ip>:5555
adb install -r launcher/app/build/outputs/apk/release/app-release.apk
adb shell cmd package set-home-activity com.gathin.tvhome/.MainActivity
adb shell input keyevent KEYCODE_HOME
```

### Push the `shepherd-valley` Theme

Push `theme/shepherd-valley/config.json` and `theme/shepherd-valley/wallpaper.jpg` to `/sdcard/Android/data/com.gathin.tvhome/files/` (or via CleanYourTV's `tools/theme.sh` / `tools/theme.ps1`), then restart `com.gathin.tvhome`.

### Optional Private DNS (Android 9+)

```bash
# Cloudflare 1.1.1.1 (default)
adb shell settings put global private_dns_specifier one.one.one.one
adb shell settings put global private_dns_mode hostname

# AdGuard DNS (ad-blocking alternative)
adb shell settings put global private_dns_specifier dns.adguard-dns.com
adb shell settings put global private_dns_mode hostname

# Reset to automatic
adb shell settings put global private_dns_mode opportunistic
```

When finished, turn **USB debugging** off on the TV, revoke USB debugging authorizations, and reboot so port `5555` is closed.

---

## Credits & License

Built on [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) — huge thanks to the CleanYourTV maintainers and community. Released under the [MIT License](LICENSE).
