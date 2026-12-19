<div align="center">

<img src="docs/logo.png" alt="Alfgram Logo" width="140" height="140" />

# Alfgram

**A fast, lightweight, privacy-focused Telegram Android client engineered for low battery, low RAM, minimal storage footprint, and full user control.**

[![Build Alfgram APK](https://github.com/anteikusec/telegram-optimized/actions/workflows/build-apk.yml/badge.svg)](https://github.com/anteikusec/telegram-optimized/actions/workflows/build-apk.yml)
[![Latest Release](https://img.shields.io/github/v/release/anteikusec/telegram-optimized?label=Download%20APK&color=2481CC&style=flat)](https://github.com/anteikusec/telegram-optimized/releases/latest)
[![Platform](https://img.shields.io/badge/Android-arm64--v8a-3DDC84?logo=android&logoColor=white)](https://github.com/anteikusec/telegram-optimized/releases/latest)
[![License](https://img.shields.io/badge/License-GPLv2-blue.svg)](LICENSE)

[**Download Latest APK**](https://github.com/anteikusec/telegram-optimized/releases/latest) · [**Features**](#-features) · [**Optimizations**](#-performance--storage-optimizations) · [**معرفی فارسی**](#-معرفی-فارسی)

</div>

---

## 📱 Interface Preview

<div align="center">
  <table>
    <tr>
      <td align="center"><img src="docs/preview-chats.png" alt="Alfgram Chats" width="240" /><br/><sub><b>Clean Chats & Vazirmatn Font</b></sub></td>
      <td align="center"><img src="docs/preview-settings.png" alt="Alfgram Settings" width="240" /><br/><sub><b>Alfgram Settings & Ghost Mode</b></sub></td>
      <td align="center"><img src="docs/preview-profile.png" alt="Alfgram Profile & Chat Tools" width="240" /><br/><sub><b>ID & DC Copy · Chat Tools</b></sub></td>
    </tr>
  </table>
</div>

---

## ✨ Features

### 👻 Privacy & Granular Ghost Mode
- **Master Ghost Mode + Per-Action Controls:** Independently toggle *Don't Read Messages*, *Don't Read Stories*, *Don't Send Typing*, *Stay Offline*, and *Read on Send* (marks chat read only when you reply).
- **Per-Chat Ghost Exclusions:** Exclude specific chats from Ghost Mode directly from the chat 3-dot menu.
- **Persistent Anti-Delete (SQLite):** Keeps deleted messages with a `deleted` / `حذف‌شده` badge — persisted across app restarts in a lightweight local SQLite database.
- **Persistent Edit History (SQLite):** Preserves previous message text whenever messages are edited.
- **Keep View-Once Media & Save Restricted:** Save/copy from restricted chats and prevent self-destructing photos/videos from expiring.
- **Hide Phone Number & Confirm Before Call:** Mask your phone number in Settings/Profile and prevent accidental calls.

### 🛠️ Power Tools & Customization
- **Free Message & Chat Translator:** Translate individual messages and entire chats for free without Telegram Premium.
- **10 Simultaneous Accounts:** Log in to up to **10 accounts** without Premium (matched in both Java and native `tgnet` C++).
- **Hide Sponsored Ads:** Blocks channel sponsored messages and in-video ads before the network request is even sent.
- **Jump to First Message:** One-tap jump to the very first message in any DM, group, channel, or Saved Messages.
- **Delete All My Messages:** Safely batch-delete all of your own messages in any supergroup from the chat menu.
- **Tap-to-Copy Numeric ID & DC:** Dedicated `ID • DC` row in every user, bot, group, and channel profile.
- **Vazirmatn Typography & Full Multi-Language UI:** Crisp Persian & English typography (Medium 500 messages + Bold 700 headings) with instant UI localization in Persian, English, Arabic, Russian, Turkish, Spanish, German, and French.
- **Extra QoL Toggles:** Forward No-Quote, customizable Double-Tap Action (Reaction / Reply / Copy / Forward), Show Seconds, Hide Stories, Hide All Chats Tab, Hide Similar Channels, Disable Next Channel, and Disable Proximity Sensor.

---

## ⚡ Performance & Storage Optimizations

| Area | Optimization |
| :--- | :--- |
| **Installed Footprint** | `useLegacyPackaging = false` (zero duplicate `.so` extraction), `-Os` + `--strip-all` native builds, R8 Full Mode, and 2,000 redundant low-DPI drawables removed. |
| **Post-Install Storage** | Default **300 MB** auto-cache cap + automatic media cleanup (1d channels/stories, 2d groups, 7d private chats) + lean auto-download presets so storage never balloons to gigabytes. |
| **Cold Start & RAM** | Lazy account initialization (inactive slots spawn zero native threads), skipped eager widget sandbox & dictation ML prewarming, capped SQLite `cache_size` / `mmap_size` / WAL size, and auto-shrinking memory on background. |
| **Battery & CPU** | Capped `AnimatedFileDrawable` decoder pool with 15s idle thread timeout, faster background queue recycling, disabled story preloading & push telemetry, and 3× less `BatteryManager` polling. |
| **Reliable Uploads** | Proxy- & non-Premium-safe upload concurrency (2 connections / 2 MB window; 4 connections / 4 MB for Premium) to prevent `FLOOD_WAIT` and upload stalls. |

---

## 📥 Download & Install

1. Open the [**Releases**](https://github.com/anteikusec/telegram-optimized/releases/latest) page.
2. Download **`Alfgram-arm64-v8a.apk`**.
3. Install on Android (Android 6.0+ / `arm64-v8a`).
4. Open **Settings → Alfgram Settings** to customize every toggle.

---

## 🔨 Build from Source

```bash
git clone --recursive https://github.com/anteikusec/telegram-optimized.git
cd telegram-optimized
./gradlew :TMessagesProj_App:assembleStandalone
```

Automated builds run on **GitHub Actions** (`Build Alfgram APK`), executing unit tests (`:TMessagesProj:testDebugUnitTest`) and publishing signed `arm64-v8a` APKs directly to GitHub Releases.

---

## 🇮🇷 معرفی فارسی

**آلفگرام (Alfgram)** یک کلاینت سبک، سریع و بهینه‌سازی‌شده تلگرام برای اندروید است که با تمرکز بر **مصرف کم باتری و رم، جلوگیری از افزایش حجم پس از نصب، و امکانات کامل حریم خصوصی** ساخته شده است:

- **حالت روح پیشرفته با تنظیمات ریز** (تیک دوم، سین استوری، وضعیت تایپینگ، آفلاین ماندن، سین هنگام پاسخ + **استثنا کردن چت‌های دلخواه**)
- **آنتی‌دیلیت و تاریخچه ادیت دائمی** (ذخیره در SQLite سبک که با بستن اپ پاک نمی‌شود)
- **مترجم رایگان پیام‌ها و کل چت** بدون نیاز به تلگرام پرمیوم
- **پشتیبانی از ۱۰ اکانت همزمان** بدون پرمیوم
- **حذف تبلیغات کانال‌ها**، **نمایش آیدی عددی و DC با کپی لمسی**، **پرش به اولین پیام چت**، و **حذف یکجای همه پیام‌های خودت در گروه**
- **فونت وزیرمتن (Vazirmatn)** با خوانایی عالی برای فارسی و انگلیسی + **رابط کاربری کاملاً چندزبانه**
- **بهینه‌سازی شدید حجم و باتری:** سقف کش پیش‌فرض ۳۰۰ مگابایت، حذف کپی تکراری کتابخانه‌های نیتیو پس از نصب، لود تنبل اکانت‌ها و آپلود پایدار روی VPN و پروکسی.

---

<div align="center">
  <sub>Built on top of Telegram for Android (GPLv2).</sub>
</div>
