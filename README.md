<div align="center">

<img src="docs/logo.png" alt="Alfgram Logo" width="140" height="140" />

# Alfgram

**A fast, lightweight, privacy-focused Telegram client for Android engineered for low battery, low RAM, minimal storage footprint, and full user control.**

[![Build Alfgram APK](https://github.com/anteikusec/telegram-optimized/actions/workflows/build-apk.yml/badge.svg)](https://github.com/anteikusec/telegram-optimized/actions/workflows/build-apk.yml)
[![Latest Release](https://img.shields.io/github/v/release/anteikusec/telegram-optimized?label=Download%20APK&color=2481CC&style=flat)](https://github.com/anteikusec/telegram-optimized/releases/latest)
[![Platform](https://img.shields.io/badge/Android-arm64--v8a-3DDC84?logo=android&logoColor=white)](https://github.com/anteikusec/telegram-optimized/releases/latest)
[![License](https://img.shields.io/badge/License-GPLv2-blue.svg)](LICENSE)

[**Download Latest APK**](https://github.com/anteikusec/telegram-optimized/releases/latest) · [**Features**](#features) · [**Optimizations**](#performance--storage-optimizations) · [**Build from Source**](#build-from-source)

</div>

---

## Features

### Privacy & Granular Ghost Mode
- **Master Ghost Mode & Per-Action Controls:** Independently toggle *Don't Read Messages*, *Don't Read Stories*, *Don't Send Typing*, *Stay Offline*, and *Read on Send* (marks chat as read only when you reply).
- **Per-Chat Ghost Exclusions:** Exclude specific chats from Ghost Mode directly from the chat menu.
- **Persistent Anti-Delete (SQLite):** Keeps messages deleted by others with a `deleted` badge, persisted across app restarts in a lightweight local SQLite database.
- **Persistent Edit History (SQLite):** Preserves previous message text whenever messages are edited.
- **Keep View-Once Media & Save Restricted:** Save and copy content from restricted chats and prevent self-destructing photos/videos from expiring.
- **Hide Phone Number & Confirm Before Call:** Mask your phone number in Settings and Profile and require confirmation before starting calls.

### Power Tools & Customization
- **Free Message & Chat Translator:** Translate individual messages and entire chats without Telegram Premium.
- **10 Simultaneous Accounts:** Log in to up to **10 accounts** without Premium (supported in both Java and native `tgnet` C++).
- **Hide Sponsored Ads:** Blocks channel sponsored messages and in-video ads before network requests are sent.
- **Jump to First Message:** One-tap jump to the very first message in any DM, group, channel, or Saved Messages.
- **Delete All My Messages:** Batch-delete all of your own messages in any supergroup from the chat menu with confirmation.
- **Tap-to-Copy Numeric ID & DC:** Dedicated `ID • DC` row in every user, bot, group, and channel profile.
- **Vazirmatn Typography & Multi-Language UI:** Clean Medium (500) body text and Bold (700) headings with instant UI localization across English, Persian, Arabic, Russian, Turkish, Spanish, German, and French.
- **Additional Controls:** Forward No-Quote, customizable Double-Tap Action (Reaction / Reply / Copy / Forward), Show Seconds, Hide Stories, Hide All Chats Tab, Hide Similar Channels, Disable Next Channel, and Disable Proximity Sensor.

---

## Performance & Storage Optimizations

| Area | Optimization |
| :--- | :--- |
| **Installed Footprint** | `useLegacyPackaging = false` (no duplicate `.so` extraction), `-Os` and `--strip-all` native builds, R8 Full Mode, and 2,000 redundant low-DPI drawables removed. |
| **Post-Install Storage** | Default **300 MB** auto-cache cap, automatic media cleanup (1d channels/stories, 2d groups, 7d private chats), and lean auto-download presets to prevent multi-gigabyte cache growth. |
| **Cold Start & RAM** | Lazy account initialization (inactive slots spawn no native threads), skipped eager widget sandbox and dictation ML prewarming, capped SQLite `cache_size` / `mmap_size` / WAL size, and automatic memory trimming in background. |
| **Battery & CPU** | Capped `AnimatedFileDrawable` decoder pool with 15s idle thread timeout, faster background queue recycling, disabled story preloading and push telemetry, and reduced `BatteryManager` polling. |
| **Reliable Uploads** | Proxy- and non-Premium-safe upload concurrency (2 connections / 2 MB window; 4 connections / 4 MB for Premium) to prevent `FLOOD_WAIT` and upload stalls. |

---

## Download & Install

1. Open the [**Releases**](https://github.com/anteikusec/telegram-optimized/releases/latest) page.
2. Download **`Alfgram-arm64-v8a.apk`**.
3. Install on Android (Android 6.0+ / `arm64-v8a`).
4. Open **Settings -> Alfgram Settings** to configure all options.

---

## Build from Source

```bash
git clone --recursive https://github.com/anteikusec/telegram-optimized.git
cd telegram-optimized
./gradlew :TMessagesProj_App:assembleStandalone
```

Automated builds run on **GitHub Actions** (`Build Alfgram APK`), executing unit tests (`:TMessagesProj:testDebugUnitTest`) and publishing signed `arm64-v8a` APKs directly to GitHub Releases.

---

<div align="center">
  <sub>Built on top of Telegram for Android (GPLv2).</sub>
</div>
