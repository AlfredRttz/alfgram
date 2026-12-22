<div align="center">

<img src="docs/logo.png" alt="Alfgram Logo" width="140" height="140" />

# Alfgram

**A fast, lightweight, privacy-focused Telegram client for Android engineered for low battery, low RAM, minimal storage footprint, and full user control.**

[![Build Alfgram APK](https://github.com/AlfredRttz/alfgram/actions/workflows/build-apk.yml/badge.svg)](https://github.com/AlfredRttz/alfgram/actions/workflows/build-apk.yml)
[![Latest Release](https://img.shields.io/github/v/release/AlfredRttz/alfgram?label=Download%20APK&color=2481CC&style=flat)](https://github.com/AlfredRttz/alfgram/releases/latest)
[![Platform](https://img.shields.io/badge/Android-arm64--v8a%20%7C%20armeabi--v7a-3DDC84?logo=android&logoColor=white)](https://github.com/AlfredRttz/alfgram/releases/latest)
[![License](https://img.shields.io/badge/License-GPLv2-blue.svg)](LICENSE)

</div>

---

## Features

### Privacy & Granular Ghost Mode
- **Master Ghost Mode & Per-Action Controls:** Independently toggle *Don't Read Messages*, *Don't Read Stories*, *Don't Send Typing*, *Stay Offline*, and *Read on Send* (marks chat as read only when you reply), with full leak protection in groups and channels (blocks view increments, `readMessageContents`, mention/reaction reads, and emoji interaction typing).
- **Per-Chat Independent Ghost Mode:** Enable or disable Ghost Mode for any individual chat directly from the chat menu, even when global Ghost Mode is OFF.
- **Per-Account Independent Alfgram Settings:** All custom *Alfgram Settings* (Ghost Mode and per-chat overrides, Anti-Delete, Edit History, Save Restricted, Double-Tap, Smart Data Saver, Free Translator, etc.) are stored independently per account (only the Vazirmatn font is shared app-wide).
- **Local Story Viewer Cache (SQLite):** Caches viewers of your own stories fetched while active (and within the 24h post-expiry window) so non-Premium accounts can still view the cached list after expiry (up to 150 recent stories per account).
- **Per-Chat Auto-Delete My Sent Messages:** Automatically delete your own sent messages and GIFs in any chat after `1s`, `3s`, `5s`, `15s`, `30s`, or `60s`.
- **Persistent Anti-Delete (SQLite):** Keeps messages deleted by others with a `deleted` badge, persisted across app restarts in a lightweight local SQLite database.
- **Persistent Edit History (SQLite):** Preserves previous message text inside Telegram's native collapsible blockquote with proper RTL/LTR and multi-line alignment.
- **Keep View-Once Media & Save Restricted:** Unlocks message-level and chat-level `noforwards` to save GIFs, photos, videos, and copy text from restricted chats, and prevents self-destructing media from expiring.
- **Hide Phone Number & Confirm Before Call:** Mask your phone number in Settings and Profile and require confirmation before starting calls.

### Power Tools & Customization
- **Free Message & Chat Translator + Translate Draft:** Translate received messages, entire chats, and your own draft text before sending (long-press the **Send** button in PMs, groups, or channels) without Telegram Premium — powered by a lightweight bounded thread pool with `sl=auto`, lean `dt=t` POST queries, multi-endpoint fallback, LRU caching, per-account scoping, and timeouts.
- **16 Simultaneous Accounts:** Log in to up to **16 accounts** without Premium (supported in both Java and native `tgnet` C++).
- **Smart Data Saver (ON by default):** Blocks hidden background story, video, and audio preloading and reduces call data consumption.
- **Hide Sponsored Ads:** Blocks channel sponsored messages and in-video ads before network requests are sent.
- **Repeat Message & Copy Photo:** One-tap *Repeat* on messages and *Copy Photo* directly to the Android clipboard.
- **Remove My Reactions & Delete All My Messages:** Batch-remove all of your reactions from the last 1,000 messages or batch-delete all of your own messages in any group from the chat menu.
- **Tap-to-Copy Numeric ID, DC & Account Creation Date:** Dedicated `ID / DC` row in every user, bot, group, and channel profile showing exact server registration month when available or a calibrated 128-point offline creation date estimate (2013–2026).
- **Jump to First Message & Hide Keyboard on Scroll:** One-tap jump to the first message in any chat, and automatic keyboard dismissal when scrolling.
- **Always Send Silently:** Option to send messages and GIFs silently without notification sound by default.
- **Vazirmatn Typography & Multi-Language UI:** Clean Medium (500) body text and Bold (700) headings with instant UI localization across English, Persian, Arabic, Russian, Turkish, Spanish, German, and French.
- **Additional Controls:** Forward No-Quote, customizable Double-Tap Action (Reaction / Reply / Copy / Forward), Show Seconds, Hide Stories, Hide All Chats Tab, Hide Similar Channels, Disable Next Channel, and Disable Proximity Sensor.

---

## Performance & Storage Optimizations

| Area | Optimization |
| :--- | :--- |
| **APK & Installed Footprint** | Compact `~42 MB` `arm64-v8a` APK with `MinSizeRel` / `--strip-all` native builds, R8 Full Mode, compressed jniLibs/dex, and over 3,000 redundant drawables removed. |
| **Download Speed Boost** | 8 native download sockets with 512 KB chunks scoped to files `>= 2 MB` (`8–12 MB` window, `16` big / `6` animation max requests) so galleries and avatars stay fast with 32 KB chunks and zero stalls. |
| **Post-Install Storage** | Default **300 MB** auto-cache cap, automatic media cleanup (1d channels/stories, 2d groups, 7d private chats), indexed/throttled SQLite pruning, and Smart Data Saver. |
| **Cold Start & RAM** | Lazy account initialization, optimized Vazirmatn font caching, tightened `ImageLoader` caches (`10/7 MB` main, `2 MB` Lottie, `cacheSize/6` wallpaper evicted on `clearMemory()`), losslessly minified `res/raw` Lottie JSONs (`~372 KB` saved), capped SQLite `cache_size` / `mmap_size` / WAL size, trimmed UI animations, and automatic background memory trimming. |
| **Battery & CPU** | Capped FFmpeg decoder pool (`min(2, max(1, cores/4))`) and `RLottieDrawable` daemon pools (`2`/`1` threads, `30s` idle timeout), spoiler particles off in `PRESET_HIGH`, earlier Power Saver (`50% / 45% / 40%`), and blocked eager featured-sticker & forum-topic preloading under Smart Data Saver. |
| **Gallery & Media Reliability** | Fixed avatar/profile loading stalls, fixed false red `!` badge on the Gallery tab on Android 13+ (no longer requires `CAMERA`), and added Android 14+ partial media access (`READ_MEDIA_VISUAL_USER_SELECTED`) support. |
| **Reliable Uploads** | Proxy- and non-Premium-safe upload concurrency (2 connections / 2 MB window; 4 connections / 4 MB for Premium) to prevent `FLOOD_WAIT` and upload stalls. |

---

## Download & Install

1. Open the [**Releases**](https://github.com/AlfredRttz/alfgram/releases/latest) page.
2. Download the APK for your device:
   - **`Alfgram-arm64-v8a.apk`** — for modern 64-bit Android phones (recommended).
   - **`Alfgram-armeabi-v7a.apk`** — for older 32-bit Android devices.
3. Install on Android (Android 7.0+).
4. Open **Settings -> Alfgram Settings** to configure all options.

---

## Build from Source

```bash
git clone --recursive https://github.com/AlfredRttz/alfgram.git
cd alfgram
# 64-bit (modern phones)
./gradlew :TMessagesProj_AppStandalone:assembleAfatStandalone -PABI_FILTER=arm64-v8a
# 32-bit (older devices)
./gradlew :TMessagesProj_AppStandalone:assembleAfatStandalone -PABI_FILTER=armeabi-v7a
```

Automated builds run on **GitHub Actions** (`Build Alfgram APK`), executing unit tests (`:TMessagesProj:testDebugUnitTest`) and publishing signed **`arm64-v8a`** and **`armeabi-v7a`** APKs directly to GitHub Releases.

---

<div align="center">
  <sub>Built on top of Telegram for Android (GPLv2).</sub>
</div>
