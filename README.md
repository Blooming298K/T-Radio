<p align="center">
  <a href="https://github.com/Blooming298K/T-Radio/blob/main/icon-preview.png"><img src="https://raw.githubusercontent.com/Blooming298K/T-Radio/main/icon-rounded.png" width="128" alt="T Radio app icon (rounded corners)"/></a>
</p>

<h1 align="center">T Radio</h1>

<p align="center"><b>An internet radio based on Smartisan OS UI Style</b></p>

<p align="center">
<a href="https://github.com/Blooming298K/T-Radio/releases"><img src="https://img.shields.io/badge/Release-2.0.4-4A61D0?logo=github&logoColor=white" alt="Release 2.0.4"/></a>
<a href="https://developer.android.com/about/versions"><img src="https://img.shields.io/badge/Android-11–17-3DDC84?logo=android&logoColor=white" alt="Android 11 to 17"/></a>
<a href="https://kotlinlang.org"><img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.2.10"/></a>
<a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Compose-BOM%202026.09.00-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/></a>
<a href="https://developer.android.com/build/releases/gradle-plugin"><img src="https://img.shields.io/badge/AGP-9.5.1-34A853?logo=androidstudio&logoColor=white" alt="Android Gradle Plugin 9.5.1"/></a>
<a href="https://gradle.org"><img src="https://img.shields.io/badge/Gradle-9.6.0-02303A?logo=gradle&logoColor=white" alt="Gradle 9.6.0"/></a>
<a href="https://developer.android.com/media/media3"><img src="https://img.shields.io/badge/Media3-1.9.4-00BFA5?logo=androidauto&logoColor=white" alt="Media3 1.9.4"/></a>
<a href="#-languages"><img src="https://img.shields.io/badge/Languages-3-FF9800?logo=googletranslate&logoColor=white" alt="3 languages"/></a>
<a href="https://github.com/Blooming298K/T-Radio/blob/main/LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow?logo=opensourceinitiative&logoColor=white" alt="MIT license"/></a>
</p>

<p align="center">
<a href="https://github.com/lemonteaau/smartisan-ui-skill"><img src="https://img.shields.io/badge/UI-Smartisan%20UI%20Kit-5E80D0?logo=data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0iI2ZmZiIgZD0iTTQgM2gxNnY0aC02djE0aC00VjdINHoiLz48L3N2Zz4%3D&logoColor=white" alt="Smartisan UI Kit"/></a>
<a href="https://www.deepseek.com"><img src="https://img.shields.io/badge/Harness-DeepSeek-5786FE?logo=deepseek&logoColor=white" alt="DeepSeek Harness"/></a>
<a href="https://qwen.ai"><img src="https://img.shields.io/badge/AI-Qwen4--Max-6950EF?logo=qwen&logoColor=white" alt="Qwen4-Max"/></a>
</p>

<p align="center"><b>English</b> · <a href="README.zh-CN.md">简体中文</a></p>

---

T Radio is a skeuomorphic internet radio for Android, hand-built with Jetpack Compose.
It recreates the feel of a physical FM receiver — paper tuner dial, LED frequency digits,
a perforated metal speaker dome and two machined knobs — while streaming real online
stations over HLS / m3u8. Every surface, shadow and hairline follows the
[Smartisan UI Skill](https://github.com/lemonteaau/smartisan-ui-skill) design specification.

## ✨ Features

- **Skeuomorphic tuner** — cream paper dial (soft glows + paper grain + noise), LED frequency
  digits (bundled *Digital Numbers* font, subset to `0–9` and `.`, 2.2 KB), bitmap **FM** plaque,
  87–108 MHz scale with 43 half-MHz ticks, and a red needle that glides across the dial
  (580 ms easing) as you change station; recessed glass shadow and highlight.
- **Speaker dome** — 16 full-width capsule metal slats with a regular perforation mesh,
  strictly centred between dial and knobs at any aspect ratio.
- **Two machined knobs** — play/pause (grey dot ↔ orange dot) and volume (green dot, drag to
  change system media volume, clamped at both ends); white sphere lighting, metal ring and a
  uniform 13 dp ring drop-shadow; side-by-side on 18:9+ screens, stacked beside the dome on
  16:9-class screens, always aligned to the third slat of the dome.
- **Transport bar** — favourite / previous / next / sleep-timer keys with a countdown badge,
  edge-to-edge into the navigation bar, haptic feedback (except volume & timer).
- **Station list** — favourites / all sections sorted by frequency, star marks, pencil edit,
  current-row highlight; swipe right 92 dp to delete (one row open at a time); long-press for
  multi-select with batch delete.
- **Add / edit station** — name, frequency (87–108 hint) and m3u8 URL in recessed input wells;
  saving never jumps or auto-plays.
- **Sleep timer** — hour / minute / second wheels with snap, live "end at HH:MM" hint,
  auto-pause at zero, cancellable anytime.
- **Sheets & theme dialog** — Smartisan-spec bottom sheets and a spec-exact theme dialog
  (follow system / light / dark) with frozen-palette exit transition; dark mode uses the
  *SmartisanMusic-Revived* night palette while the radio face keeps its skeuomorphic blue.
- **Smartisan toasts** — cream gradient pill with hairline border, exactly per the UI skill.
- **Playback engine** — Media3 ExoPlayer + HLS in a foreground service with a MediaSession
  media notification (prev / play-pause / next); load-failure and timeout toasts.
- **Persistence** — stations, current station, volume, timer end and autoplay switch survive
  cold starts; built-in station updates migrate non-destructively (user edits never touched).
- **31 preset stations** — real HLS / mp3 streams (88.9–106.6 MHz), see `data/Station.kt`.
- **Vector adaptive icon** — solid-colour body (no gradient banding under dark icon tinting),
  monochrome layer for Android 13+ themed icons, tinted notification silhouette; design
  sources and generators live in `icon-src/`.

## 📦 Build & download

| Requirement | Version |
| --- | --- |
| JDK | 17+ |
| Android SDK | compileSdk / targetSdk **37** (Android 17), minSdk **30** (Android 11) |
| Gradle | 9.6.0 (wrapper bundled — `./gradlew`) |
| Kotlin / AGP | 2.2.10 / 9.5.1 |

```bash
./gradlew assembleRelease        # Windows: gradlew.bat assembleRelease
# → app/build/outputs/apk/release/T-Radio-2.0.4-release.apk
```

Artifacts are named `T-Radio-<versionName>-<buildType>.apk`. Release builds run R8
(minify + resource shrink); the bundled bitmap font is subsetted (9.38 MB → 4.69 MB).
Latest verified build: **2.0.4** (versionCode 20261208), 6,604,856 bytes,
SHA-256 `3386F62E2C47403007058E5BC313DB5C4EB7F293A80433A778FD50577D404017`.
Prebuilt APKs are attached to [Releases](https://github.com/Blooming298K/T-Radio/releases).

> **Dev note:** use the `debug` variant for on-emulator screenshots — the release build's
> first frame crashes on this machine's emulator GPU backend; release is verified for
> build / signing / install / version only. Debug manifest differences:
> `app/src/debug/AndroidManifest.xml`.

## 🔐 Signing

`signingConfigs.release` reads four keys from `gradle.properties` (keep them **out** of git);
when the keystore is absent the build falls back to debug signing, so a fresh clone always builds:

```properties
TRADIO_STORE_FILE=tradio-release.jks
TRADIO_STORE_PASSWORD=********
TRADIO_KEY_ALIAS=tradio
TRADIO_KEY_PASSWORD=********
```

The shipped keystore is a self-signed certificate for local install testing and is gitignored.

## 🗂 Project structure

```
app/src/main/java/com/blooming298k/tradio/
├─ MainActivity.kt          # single Activity, edge-to-edge, notification permission
├─ RadioViewModel.kt        # single source of truth: stations / playback / volume / timer / nav
├─ data/
│  ├─ Station.kt            # model + 31 built-in stations + JSON serialization
│  └─ StationStore.kt       # SharedPreferences persistence, non-destructive migration
├─ playback/
│  ├─ RadioEngine.kt        # ExoPlayer singleton (HLS, buffering / error / state callbacks)
│  ├─ PlaybackCommands.kt   # notification → ViewModel command bridge
│  └─ PlaybackService.kt    # foreground service + MediaSessionCompat + MediaStyle notification
└─ ui/
   ├─ AppRoot.kt            # layered vertical transitions, sheet layer, toast host, status-bar icons
   ├─ HomeScreen.kt         # home layout: app bar / dial / dome / knobs / transport (two ratio branches)
   ├─ TunerScreen.kt        # fully custom-drawn dial (paper, digits, FM plaque, scale, needle)
   ├─ SpeakerDome.kt        # 16 capsule slats + perforation tile shader
   ├─ Knobs.kt              # knob faces, metal rings, dots, volume drag
   ├─ ListScreen.kt         # station list: sections, swipe-delete, multi-select
   ├─ AddScreen.kt          # add / edit station form
   ├─ Sheets.kt             # bottom sheets: more / timer / about / theme dialog
   ├─ RadioIcons.kt         # all vector icons (star / skip / pencil / clock / × / ✓ …)
   ├─ Squircle.kt           # G2 continuous-corner shape
   └─ Theme.kt              # palette + fonts + night palette + LocalNight
```

`icon-src/` holds the icon design sources: `icon_master.svg` (1024 master),
`icon_foreground.svg` / `icon_background.svg` (adaptive layers),
`icon_notification.svg` / `icon_notification_color.svg`, plus `mk_icon_vec.py`
(SVG + preview) and `mk_vd.py` (Android VectorDrawable) generators.

## 🌐 Languages

| Locale | Directory | Notes |
| --- | --- | --- |
| 简体中文 (default) | `res/values` | mainland wording |
| 繁體中文（港） | `res/values-zh-rHK` | HK wording (網絡 / 淺色 / 深色 / 關於應用程式) |
| English | `res/values-en` | More / Autoplay / Radio Channel List / Timer / About App … |

Declared in `res/xml/locales_config.xml`; Android 13+ supports per-app language switching.
Built-in station names are content proper nouns and stay untranslated.

## 🙏 Credits

- [Smartisan UI Skill](https://github.com/lemonteaau/smartisan-ui-skill) — the design
  specification every sheet, dialog, toast and hairline in this app follows.
- **Digital Numbers Font** — LED frequency digits (subsetted to digits + dot).
- **Terrarum Sans Bitmap** — FM plaque and on-dial station names.
- Preset radio streams belong to their respective broadcasters.

## 📄 License

The original code is released under the **MIT License** — see [LICENSE](LICENSE).
Copyright (c) 2026 Peter Lai (Blooming298K). Third-party components listed in Credits retain
their own licenses.

## ⚠️ Disclaimer

1. This project is not affiliated with, endorsed by, or connected to ByteDance, Smartisan
   Technology, or any rights holders of related products. It is an unofficial, fan-made
   recreation of the software.
2. The built-in station m3u8 stream URLs were obtained through public channels; their
   copyrights belong to the broadcasting organizations that own the respective stations.
---

<p align="center"><sub>Package <code>com.blooming298k.tradio</code> · Android 11–17 · MIT © 2026 Peter Lai (Blooming298K)</sub></p>
