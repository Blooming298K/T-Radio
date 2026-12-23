<p align="center">
  <a href="https://github.com/Blooming298K/T-Radio/blob/main/icon-preview.png"><img src="https://raw.githubusercontent.com/Blooming298K/T-Radio/main/icon-rounded.png" width="128" alt="T Radio app icon (rounded corners)"/></a>
</p>

<h1 align="center">T Radio</h1>

<p align="center"><b>基于Smartisan OS风格UI打造的网络收音机</b></p>

<p align="center">
<a href="https://github.com/Blooming298K/T-Radio/releases"><img src="https://img.shields.io/badge/Release-2.0.4-4A61D0?logo=github&logoColor=white" alt="Release 2.0.4"/></a>
<a href="https://developer.android.com/about/versions"><img src="https://img.shields.io/badge/Android-11–17-3DDC84?logo=android&logoColor=white" alt="Android 11 to 17"/></a>
<a href="https://kotlinlang.org"><img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.2.10"/></a>
<a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Compose-BOM%202026.09.00-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/></a>
<a href="https://developer.android.com/build/releases/gradle-plugin"><img src="https://img.shields.io/badge/AGP-9.5.1-34A853?logo=androidstudio&logoColor=white" alt="Android Gradle Plugin 9.5.1"/></a>
<a href="https://gradle.org"><img src="https://img.shields.io/badge/Gradle-9.6.0-02303A?logo=gradle&logoColor=white" alt="Gradle 9.6.0"/></a>
<a href="https://developer.android.com/media/media3"><img src="https://img.shields.io/badge/Media3-1.9.4-00BFA5?logo=androidauto&logoColor=white" alt="Media3 1.9.4"/></a>
<a href="#-语言"><img src="https://img.shields.io/badge/Languages-3-FF9800?logo=googletranslate&logoColor=white" alt="3 languages"/></a>
<a href="https://github.com/Blooming298K/T-Radio/blob/main/LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow?logo=opensourceinitiative&logoColor=white" alt="MIT license"/></a>
</p>

<p align="center">
<a href="https://github.com/lemonteaau/smartisan-ui-skill"><img src="https://img.shields.io/badge/UI-Smartisan%20UI%20Kit-5E80D0?logo=data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0iI2ZmZiIgZD0iTTQgM2gxNnY0aC02djE0aC00VjdINHoiLz48L3N2Zz4%3D&logoColor=white" alt="Smartisan UI Kit"/></a>
<a href="https://www.deepseek.com"><img src="https://img.shields.io/badge/Harness-DeepSeek-5786FE?logo=deepseek&logoColor=white" alt="DeepSeek Harness"/></a>
<a href="https://qwen.ai"><img src="https://img.shields.io/badge/AI-Qwen4--Max-6950EF?logo=qwen&logoColor=white" alt="Qwen4-Max"/></a>
</p>

<p align="center"><a href="README.md">English</a> · <b>简体中文</b></p>

---

T Radio 是一款拟物风网络收音机安卓应用（Kotlin + Jetpack Compose 手工打造）。
主页复刻真实收音机的手感：米色纸面调谐屏、LED 频率数字、穿孔金属扬声器穹顶与两颗机加工旋钮，
同时通过 HLS / m3u8 播放真实在线电台。每一处表面、阴影与发丝线都遵循
[Smartisan UI Skill](https://github.com/lemonteaau/smartisan-ui-skill) 设计规范。

## ✨ 功能特性

- **拟物调谐屏** — 米色纸面刻度盘（柔光 + 纸纹 + 噪点）、LED 频率数字（内置 *Digital Numbers*
  字体，子集化仅留 `0–9` 与 `.`，2.2 KB）、点阵 **FM** 标牌、87–108 MHz 刻度含 43 根半兆刻度线、
  换台时红色指示线以 580 ms 缓动滑过刻度盘；内凹玻璃阴影与高光。
- **扬声器穹顶** — 16 根满宽胶囊金属栅条 + 规则穿孔网，任何屏幕比例下都严格居中于刻度盘与旋钮之间。
- **两颗机加工旋钮** — 播放/暂停（灰点 ↔ 橙点）与音量（绿点，拖动调节系统媒体音量，两端限位）；
  白色球面光照、金属环与统一 13 dp 环形投影；18:9+ 屏幕横排、16:9 类屏幕竖排于穹顶侧，
  始终对齐穹顶第三根栅条。
- **底部运输栏** — 喜爱 / 上一台 / 下一台 / 定时关闭四键带倒计时徽标，延伸至导航栏 edge-to-edge，
  触觉反馈（音量与定时除外）。
- **电台列表** — 喜爱 / 全部两段按频率排序、星标、铅笔编辑、当前台高亮；右滑 92 dp 删除
  （同时只开一行）；长按多选批量删除。
- **添加 / 编辑电台** — 名称、频率（87–108 提示）与 m3u8 链接置于内凹输入井；保存不跳页、不自动播放。
- **定时关闭** — 时 / 分 / 秒滚轮带吸附、实时「HH:MM 结束」提示、归零自动暂停、随时可取消。
- **底部面板与主题 dialog** — 符合 Smartisan 规范的 bottom sheet 与逐像素还原的主题 dialog
  （跟随系统 / 浅色 / 深色），退场过渡冻结配色；暗色采用 *SmartisanMusic-Revived* 夜色调色板，
  收音机面板保持拟物蓝。
- **Smartisan toast** — 米色渐变胶囊 + 发丝描边，完全按 UI skill 实现。
- **播放引擎** — Media3 ExoPlayer + HLS，前台服务 + MediaSession 媒体通知（上一首 / 播放暂停 / 下一首）；
  加载失败与超时 toast。
- **持久化** — 电台、当前台、音量、定时终点与自动播放开关冷启动后保留；内置电台更新非破坏性迁移
  （绝不覆盖用户编辑）。
- **31 个预置电台** — 真实 HLS / mp3 流（88.9–106.6 MHz），见 `data/Station.kt`。
- **矢量自适应图标** — 纯色机身（暗色图标着色下无渐变断层）、Android 13+ 主题图标单色层、
  通知着色剪影；设计源文件与生成器在 `icon-src/`。

## 📦 构建与下载

| 依赖 | 版本 |
| --- | --- |
| JDK | 17+ |
| Android SDK | compileSdk / targetSdk **37**（Android 17），minSdk **30**（Android 11） |
| Gradle | 9.6.0（已带 wrapper — `./gradlew`） |
| Kotlin / AGP | 2.2.10 / 9.5.1 |

```bash
./gradlew assembleRelease        # Windows：gradlew.bat assembleRelease
# → app/build/outputs/apk/release/T-Radio-2.0.4-release.apk
```

产物命名 `T-Radio-<versionName>-<buildType>.apk`。Release 走 R8（混淆 + 资源压缩）；
内置点阵字体已子集化（9.38 MB → 4.69 MB）。最新验证包：**2.0.4**（versionCode 20261208），
6,604,856 字节，SHA-256 `3386F62E2C47403007058E5BC313DB5C4EB7F293A80433A778FD50577D404017`。
预编译 APK 附于 [Releases](https://github.com/Blooming298K/T-Radio/releases)。

> **开发提示：** 模拟器截图请用 `debug` 变体 —— 本机模拟器 GPU 后端下 release 首帧会崩溃；
> release 仅验证构建 / 签名 / 安装 / 版本。debug 清单差异见 `app/src/debug/AndroidManifest.xml`。

## 🔐 签名

`signingConfigs.release` 从 `gradle.properties` 读四个键（**不要**入库）；缺 keystore 时回退
debug 签名，故新克隆始终可构建：

```properties
TRADIO_STORE_FILE=tradio-release.jks
TRADIO_STORE_PASSWORD=********
TRADIO_KEY_ALIAS=tradio
TRADIO_KEY_PASSWORD=********
```

随附 keystore 为自签证书，仅供本机安装测试，已被 gitignore。

## 🗂 目录结构

```
app/src/main/java/com/blooming298k/tradio/
├─ MainActivity.kt          # 单 Activity、edge-to-edge、通知权限
├─ RadioViewModel.kt        # 唯一事实源：电台 / 播放 / 音量 / 定时 / 导航
├─ data/
│  ├─ Station.kt            # 模型 + 31 个内置电台 + JSON 序列化
│  └─ StationStore.kt       # SharedPreferences 持久化、非破坏性迁移
├─ playback/
│  ├─ RadioEngine.kt        # ExoPlayer 单例（HLS、缓冲 / 错误 / 状态回调）
│  ├─ PlaybackCommands.kt   # 通知 → ViewModel 命令桥
│  └─ PlaybackService.kt    # 前台服务 + MediaSessionCompat + MediaStyle 通知
└─ ui/
   ├─ AppRoot.kt            # 分层纵向过渡、sheet 层、toast 宿主、状态栏图标
   ├─ HomeScreen.kt         # 主页布局：顶栏 / 刻度盘 / 穹顶 / 旋钮 / 运输栏（双比例分支）
   ├─ TunerScreen.kt        # 全自绘刻度盘（纸面、数字、FM 标牌、刻度、指针）
   ├─ SpeakerDome.kt        # 16 根胶囊栅条 + 穿孔瓦片着色器
   ├─ Knobs.kt              # 旋钮面、金属环、圆点、音量拖动
   ├─ ListScreen.kt         # 电台列表：分段、滑删、多选
   ├─ AddScreen.kt          # 添加 / 编辑电台表单
   ├─ Sheets.kt             # 底部面板：更多 / 定时 / 关于 / 主题 dialog
   ├─ RadioIcons.kt         # 全部矢量图标（星 / 跳曲 / 铅笔 / 时钟 / × / ✓ …）
   ├─ Squircle.kt           # G2 连续圆角形状
   └─ Theme.kt              # 调色板 + 字体 + 夜色板 + LocalNight
```

`icon-src/` 存放图标设计源：`icon_master.svg`（1024 母版）、
`icon_foreground.svg` / `icon_background.svg`（自适应分层）、
`icon_notification.svg` / `icon_notification_color.svg`，以及 `mk_icon_vec.py`
（SVG + 预览）与 `mk_vd.py`（Android VectorDrawable）生成器。

## 🌐 语言

| 语言 | 目录 | 说明 |
| --- | --- | --- |
| 简体中文（默认） | `res/values` | 大陆措辞 |
| 繁體中文（港） | `res/values-zh-rHK` | 港式措辞（網絡 / 淺色 / 深色 / 關於應用程式） |
| English | `res/values-en` | More / Autoplay / Radio Channel List / Timer / About App … |

在 `res/xml/locales_config.xml` 声明；Android 13+ 支持按应用切换语言。
内置电台名为内容专有名词，不翻译。

## 🙏 致谢

- [Smartisan UI Skill](https://github.com/lemonteaau/smartisan-ui-skill) — 本应用每个 sheet、
  dialog、toast 与发丝线遵循的设计规范。
- **Digital Numbers Font** — LED 频率数字（子集化为数字 + 点）。
- **Terrarum Sans Bitmap** — FM 标牌与刻度盘台名。
- 预置电台流版权归各广播方所有。

## 📄 许可证

原创代码以 **MIT 许可证** 发布 — 见 [LICENSE](LICENSE)。
Copyright (c) 2026 Peter Lai (Blooming298K)。致谢中列出的第三方组件保留各自许可证。

## ⚠️ 免责声明

1. 本项目与字节跳动、锤子科技及相关产品的任何权利方无关，仅为非官方爱好者复刻的软件。
2. 本项目软件内置的电台 m3u8 链接经公开渠道获取，其版权归属方为电台所属的广播机构。
---

<p align="center"><sub>Package <code>com.blooming298k.tradio</code> · Android 11–17 · MIT © 2026 Peter Lai (Blooming298K)</sub></p>
