# Mindo 🧠

Mindful Android video & Reel limiter with a **3D soft-clay Brain** mascot, **two-stage Grayscale Break → Soft/Hard Lock**, separate **YouTube Long vs YouTube Shorts** tracking, **Instagram Reels** (DM-safe), and **TikTok**.

## Download (Android 8.0+)
Grab the latest **`Mindo-v1.0-debug.apk`** from the [Releases](../../releases/latest) page and tap to install.

## Features
- **Separate counters:** YouTube Long, YouTube Shorts, Instagram Reels (DM-safe), and TikTok
- **Two-stage limits:** Hit **Break 1** → automatic Grayscale Break; hit **Daily Limit** → Soft Lock (10s breath + `+5`) or Hard Lock
- **Per-app Off Today toggle:** Pause any single app until tomorrow without breaking other streaks
- **Independent streaks:** Each app tracks its own `🔥` streak (paused days don't break it)
- **Live Dashboard:** Today / 7D / 30D tappable stacked bar chart + estimated time saved
- **Light & Dark themes:** Defaults to crisp warm Light Mode
- **100% local & private:** Zero accounts, zero ads, zero raw video titles saved

## Setup on Android
1. Install `Mindo-v1.0-debug.apk` (allow *Install unknown apps* once).
2. Open **Mindo** → tap **Setup** → enable **Video Counter (Accessibility)**, **Floating Popup & Lock**, and **Battery Guard**.
3. **Optional True 100% B&W Grayscale** (otherwise the Dim Veil fallback works automatically):
   ```sh
   adb shell pm grant com.mindo.app android.permission.WRITE_SECURE_SETTINGS
   ```
   *(Works via Shizuku directly on your phone too — no PC or root needed.)*

## Build from Source
Requires JDK 21, Gradle 8.8, and Android SDK 35.
```sh
gradle testDebugUnitTest assembleDebug
```
