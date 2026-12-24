<div align="center">

# iCool

**iOS 26 / Liquid Glass 风格重构的第三方酷安 Jetpack Compose 客户端**

*A third-party Coolapk client for Android, reimagined with Jetpack Compose and an iOS 26 / Liquid Glass aesthetic.*

<p>
  <a href="https://github.com/RyderSoul/iCool/actions/workflows/build.yml"><img src="https://img.shields.io/github/actions/workflow/status/RyderSoul/iCool/build.yml?branch=main&style=flat-square&logo=githubactions&label=Build" alt="Build" /></a>
  <a href="https://github.com/RyderSoul/iCool/releases"><img src="https://img.shields.io/github/v/release/RyderSoul/iCool?style=flat-square&logo=github&label=Release&color=0F9D58" alt="Release" /></a>
  <a href="./LICENSE"><img src="https://img.shields.io/github/license/RyderSoul/iCool?style=flat-square&color=007AFF" alt="License: AGPL-3.0" /></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%E2%80%9335)-30D158?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+ (API 24-35)" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Kotlin%202.0-AF52DE?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose / Kotlin 2.0" />
  <img src="https://img.shields.io/badge/Package-com.rydersoul.icool-1C1C1E?style=flat-square" alt="Package com.rydersoul.icool" />
</p>

<p>
  <strong><a href="#简体中文">简体中文</a></strong>
  &nbsp;·&nbsp;
  <strong><a href="#english">English</a></strong>
</p>

<p>
  <a href="https://github.com/RyderSoul/iCool/releases"><strong>Download Latest APK / 下载最新 Release APK</strong></a>
  &nbsp;|&nbsp;
  <a href="https://github.com/RyderSoul/iCool/actions"><strong>GitHub Actions Artifacts / 构建产物</strong></a>
</p>

</div>

---

## 简体中文

<p>
  <a href="#特性亮点">特性亮点</a> ·
  <a href="#设计体系">设计体系</a> ·
  <a href="#下载与更新">下载与更新</a> ·
  <a href="#云端构建">云端构建</a> ·
  <a href="#本地开发">本地开发</a> ·
  <a href="#致谢与协议">致谢与协议</a>
</p>

**iCool**（包名 `com.rydersoul.icool`）基于上游开源项目 [`bggRGjQaUbCoE/c001apk-compose`](https://github.com/bggRGjQaUbCoE/c001apk-compose) 深度重构，融合 [`KevinChen222/WeiloX`](https://github.com/KevinChen222/WeiloX) 的液态玻璃与悬浮交互语言，从底层渲染热路径到空间比例全面打磨为 **iOS 26 / Liquid Glass** 体验，并兼顾浅色、深色与纯黑 OLED 三套视觉层级。

### 特性亮点

| 模块 | 核心特性与打磨 |
| :--- | :--- |
| **悬浮液态玻璃导航** | 精简双瓣悬浮 Liquid Glass Dock（左侧「首页 / 消息」2 栏胶囊 + 右侧独立圆形搜索键，52dp 紧凑高度），设置收拢至顶栏右上角圆形按钮，平板端自动适配双栏布局与 `NavigationRail`。提供**轻量模糊 / 实时模糊 / 纯半透明**三档玻璃模式（Android 12+ 原生 GPU `RenderEffect` 模糊，低版本零开销回退）。 |
| **空间比例与信息密度** | 建立紧凑 4pt 空间令牌与 `50dp` iOS 导航栏体系：首页 7 频道等宽排布消除高字号裁切；动态流收紧内外双层边距并优化单竖图/长截屏/双图展示比例；评论区采用**全宽悬垂头**布局消除左侧空白槽，详情页移除冗余操作行并与底部悬浮毛玻璃胶囊精准对齐；消息、个人主页与设置页同步精简冗余留白。 |
| **纯 Compose 媒体管线与看图器** | 动态流头像、单图与九宫格彻底移除 `AndroidView` 桥接，改用纯 Compose `AsyncImage` 与单层自定义布局；内置原生 Compose + Coil 全屏看图器（双指缩放、双击放大、下拉关闭、GIF 播放、原图切换、保存与分享），无上游缺失的私有 `mojito` 依赖。 |
| **会话持久与官方人机验证** | 本地持久化 `SESSID` 并与内置 `WebView` 双向同步；接入网易易盾 V2 交互式人机验证弹窗（单次安全重放 + 会话级 `validate` Cookie 复用），同时保留官方图形码与内置网页兜底，保障登录态浏览与评论区连贯可用。 |
| **Android 15 丝滑回复面板** | 基于 `WindowInsetsAnimationCompat` 实现 Android 15 Edge-to-Edge 下软键盘与表情面板逐帧同步跟手切换；顶部拖拽指示条、无边框填充输入区与行内字数统计兼顾浅色 / 深色 / 纯黑 OLED 三套主题。 |
| **应用内自动更新与独立签名** | 独立包名 `com.rydersoul.icool` 搭配永久正式签名，集成 GitHub Releases 应用内更新（启动节流静默检测、设置/关于页手动检查、应用内进度下载、HTTPS 域白名单与 APK 包名/版本校验及系统安装器一键覆盖升级）。 |
| **极致轻量与全量汉化** | 启用 R8 代码混淆、资源深度裁剪、共享 OkHttp 连接池与 151 张表情无损转 WebP，正式签名 APK 仅 **约 4.7 MB**；内置 20 套中文主题色与彻底去中英混杂的原生中文交互文案。 |

### 设计体系

面向 **iOS 26 / Liquid Glass** 的统一设计令牌（`ui/theme/IosDesignSystem.kt` 与 `ui/theme/Type.kt`），兼顾日间通透质感与夜间 OLED 对比度。

#### 色彩层级

| 表面层级 | 浅色 Light | 深色 Dark | 纯黑 OLED | 用途说明 |
| :--- | :--- | :--- | :--- | :--- |
| **分组背景** (`bgGrouped`) | `#F2F2F7` | `#0E0E10` | `#000000` | 页面分组底色与底层画布 |
| **卡片表面** (`surfaceCard`) | `#FFFFFF` | `#1C1C1E` | `#0C0C0E` | 分组卡片、动态流与详情主体容器 |
| **浮起容器** (`surfaceElevated`) | `#F2F2F7` | `#2C2C2E` | `#16161A` | 搜索条、填充输入框、次级面板 |
| **品牌强调色** (`accentGreen`) | `#0F9D58` | `#30D158` | `#30D158` | 选中态、品牌高亮与核心主操作 |

#### 几何、维度与排版令牌

- **空间网格**：基于 `4pt` 步进（`2 / 4 / 6 / 8 / 12 / 16 / 20dp`），卡片流外边距 `12dp`、全宽正文/评论边距 `16dp`、发丝分隔线 `0.5dp`。
- **核心组件尺寸**：紧凑 iOS 导航栏 `50dp`、底部双瓣悬浮 Dock `52dp`、详情底部毛玻璃胶囊 `48dp`、分组列表图标缩进 `54dp`。
- **连续圆角与排版**：媒体 `12dp`、搜索/输入框 `12–14dp`、卡片 `18dp`、分组卡 `24dp`、底部弹窗 `32dp`；建立 `34sp → 11sp` 字体尺度并启用 `tnum` 等宽数字，通过 `IosTextSize` 统一 Compose 与 `LinkText` 渲染节奏。

### 下载与更新

> [!TIP]
> - 前往 [**Releases**](https://github.com/RyderSoul/iCool/releases) 下载最新正式签名 APK（`iCool-v*.apk`，约 **4.7 MB**，Android 7.0+ / API 24 及以上），或前往 [**Actions**](https://github.com/RyderSoul/iCool/actions) 获取每次提交的最新构建产物。
> - **无损升级与签名说明**：自 `v1.2.0` 起应用包名独立为 `com.rydersoul.icool` 并使用永久正式签名，已安装 `v1.2.0+` 的设备可直接通过应用内自动更新一键覆盖升级；若此前安装过上游原版或其他签名版本，请**先卸载旧版**后再安装。

### 云端构建

仓库已集成 GitHub Actions 自动化构建工作流（[`.github/workflows/build.yml`](.github/workflows/build.yml) · `Build Android APK`）：

- **常规构建**：推送至 `main` 分支、发起 PR 或在 **Actions** 页面手动触发 `workflow_dispatch`（可选勾选 `build_debug`），即可在 Artifacts 中获取 `iCool-release-apk`（及可选 `iCool-debug-apk`）。
- **自动发版**：推送 `v*` 标签（如 `v1.2.3`）将使用正式签名构建并自动发布 GitHub Release。

<details>
<summary>配置正式 Release 签名 Secrets</summary>

常规分支与手动构建在未配置 Secrets 时会自动回退为调试签名；推送 `v*` 正式发版标签时工作流会强制校验正式签名 Secrets，以确保应用内自动更新签名一致。请在仓库 **Settings → Secrets and variables → Actions** 中配置：

- `KEYSTORE_BASE64` — Base64 编码后的 `.jks` / `.keystore` 文件内容
- `KEYSTORE_PASSWORD` — Keystore 密码
- `KEY_ALIAS` — 密钥别名
- `KEY_PASSWORD` — 密钥密码

</details>

### 本地开发

- **编译环境**：`JDK 17`、`Android SDK 35`（`minSdk 24` / `targetSdk 35`）
- **常用命令**：

```sh
# 构建 Release APK（已开启 R8 压缩与资源裁剪）
sh ./gradlew assembleRelease

# 构建 Debug APK
sh ./gradlew assembleDebug

# 运行 JVM 单元测试
sh ./gradlew testDebugUnitTest
```

### 致谢与协议

- **开源协议**：本项目延续上游 **AGPL-3.0** 开源协议，详见 [LICENSE](./LICENSE)。
- **上游项目**：感谢 [`bggRGjQaUbCoE/c001apk-compose`](https://github.com/bggRGjQaUbCoE/c001apk-compose) 及其作者奠定的开源基线。
- **视觉参考**：iOS 26 / Liquid Glass 视觉语言与悬浮交互灵感参考自 [`KevinChen222/WeiloX`](https://github.com/KevinChen222/WeiloX)。

---

## English

<p>
  <a href="#highlights">Highlights</a> ·
  <a href="#design-system">Design System</a> ·
  <a href="#download--updates">Download &amp; Updates</a> ·
  <a href="#cloud-ci--releases">Cloud CI &amp; Releases</a> ·
  <a href="#local-development">Local Development</a> ·
  <a href="#credits--license">Credits &amp; License</a>
</p>

**iCool** (package `com.rydersoul.icool`) is a ground-up redesign and engineering overhaul of [`bggRGjQaUbCoE/c001apk-compose`](https://github.com/bggRGjQaUbCoE/c001apk-compose). Inspired by the floating glass interactions of [`KevinChen222/WeiloX`](https://github.com/KevinChen222/WeiloX), iCool brings a cohesive **iOS 26 / Liquid Glass** experience to Coolapk on Android—pairing crisp Light, Dark, and Pure Black OLED tiers with a lightweight pure-Compose rendering pipeline.

### Highlights

| Area | What's New & Improved |
| :--- | :--- |
| **Floating Liquid Glass Navigation** | Compact `52dp` split floating Liquid Glass Dock (2-tab **Home / Messages** capsule + standalone circular search orb), Settings tucked cleanly into a top-right circular button, and adaptive dual-pane + `NavigationRail` layouts on tablets. Supports **Lightweight Blur / Realtime Blur / Translucent Off** glass modes (native GPU `RenderEffect` blur on Android 12+, zero-overhead fallback below API 31). |
| **iOS 26 Proportions & Spatial Density** | Unified `4pt` spacing grid and compact `50dp` iOS-style navigation bars tuned for high-density phones: equal-width 7-channel Home bar with zero right-edge clipping; tightened card gutters (`12dp` outer / `12dp` inner) and smarter portrait/tall-screenshot/2-photo aspect bounds; **full-bleed hanging-header** comments that eliminate the dead left avatar gutter; duplicate detail action rows removed and bottom glass capsules pixel-aligned; streamlined Message, Profile, and Settings rows. |
| **Pure Compose Media & Native Viewer** | Feed avatars, single images, and 9-image grids run purely on Compose `AsyncImage` and a single-pass custom `Layout` with zero `AndroidView` wrappers. Includes a built-in Compose + Coil full-screen image viewer (pinch-to-zoom, double-tap, pull-to-dismiss, GIF playback, original image toggle, save & share) replacing the missing private `mojito` module upstream. |
| **Session Persistence & Interactive V2 Captcha** | Persists Coolapk `SESSID` cookies across cold starts with bidirectional in-app `WebView` sync. Intercepts `err_request_captcha_v2` challenges with a themed NetEase Yidun interactive verification screen, single-replay retry, and session-scoped `validate` cookie reuse—backed by classic graphic captcha and in-app web fallbacks. |
| **Android 15 Edge-to-Edge Reply Sheet** | Smooth frame-by-frame IME & emoji-panel glide via `WindowInsetsAnimationCompat` on Android 15 edge-to-edge windows, featuring a top grabber pill, clean borderless `surfaceElevated` input field, inline character counter, and full 3-theme parity. |
| **In-App GitHub Releases Auto-Update** | Ships under its own package ID (`com.rydersoul.icool`) with a permanent release signing key. Includes throttled startup update checks, manual checks in Settings/About, in-app progress downloads, HTTPS domain allowlisting, APK package/version integrity verification, and seamless `FileProvider` installs. |
| **Lean Footprint & Polished Localization** | R8 code shrinking, resource shrinking, shared OkHttp connection pooling, and 151 lossless WebP emoji assets keep the signed Release APK at **~4.7 MB**, alongside 20 curated accent themes and clean Chinese UI copy without mixed-language leftovers. |

### Design System

Built around centralized design tokens in `ui/theme/IosDesignSystem.kt` and `ui/theme/Type.kt` to balance daytime clarity with true Pure Black OLED contrast.

#### Surface & Accent Palette

| Surface Tier | Light | Dark | Pure Black OLED | Usage |
| :--- | :--- | :--- | :--- | :--- |
| **Grouped Background** (`bgGrouped`) | `#F2F2F7` | `#0E0E10` | `#000000` | Grouped screen canvas & section backdrops |
| **Card Surface** (`surfaceCard`) | `#FFFFFF` | `#1C1C1E` | `#0C0C0E` | Grouped cards, feed items & detail containers |
| **Elevated Surface** (`surfaceElevated`) | `#F2F2F7` | `#2C2C2E` | `#16161A` | Search bars, filled fields & nested surfaces |
| **Brand Accent** (`accentGreen`) | `#0F9D58` | `#30D158` | `#30D158` | Active states, primary actions & highlights |

#### Geometry, Dimensions & Typography

- **Spacing Grid**: `4pt` rhythm (`2 / 4 / 6 / 8 / 12 / 16 / 20dp`), `12dp` card-list outer gutter, `16dp` full-bleed text/comment padding, and crisp `0.5dp` hairline dividers.
- **Component Dimensions**: `50dp` iOS-style navigation bars, `52dp` split floating dock, `48dp` detail glass toolbar capsules, and `54dp` grouped-row icon divider insets.
- **Radii & Type Scale**: Continuous rounded hierarchy (`12dp` media/fields, `18dp` cards, `24dp` grouped cards, `32dp` sheets), a `34sp → 11sp` typography ramp with tabular numerals (`tnum`), and shared `IosTextSize` tokens keeping Compose text and `LinkText` in lockstep.

### Download & Updates

> [!TIP]
> - Grab the latest signed Release APK (`iCool-v*.apk`, **~4.7 MB**, Android 7.0+ / API 24+) from [**Releases**](https://github.com/RyderSoul/iCool/releases), or pick up per-commit builds from [**Actions**](https://github.com/RyderSoul/iCool/actions).
> - **Signing & Upgrades**: Since `v1.2.0`, iCool uses the standalone package `com.rydersoul.icool` and a permanent release keystore, allowing direct in-place upgrades via in-app auto-update. If you previously installed the upstream app or a differently signed build, **uninstall it first** before installing iCool.

### Cloud CI & Releases

Automated via GitHub Actions ([`.github/workflows/build.yml`](.github/workflows/build.yml) · `Build Android APK`):

- **Continuous Builds**: Pushes to `main`, pull requests, and manual `workflow_dispatch` runs (with optional `build_debug`) build and upload `iCool-release-apk` (and optional `iCool-debug-apk`) as workflow artifacts.
- **Tagged Releases**: Pushing any `v*` tag (e.g. `v1.2.3`) builds a release-signed APK and publishes a GitHub Release automatically.

<details>
<summary>Configuring Release Signing Secrets</summary>

Branch and manual builds automatically fall back to debug signing when secrets are unset. Tagged `v*` releases require release signing secrets so in-app auto-updates maintain signature continuity. Configure these under **Settings → Secrets and variables → Actions**:

- `KEYSTORE_BASE64` — Base64-encoded `.jks` / `.keystore` file
- `KEYSTORE_PASSWORD` — Keystore password
- `KEY_ALIAS` — Signing key alias
- `KEY_PASSWORD` — Signing key password

</details>

### Local Development

- **Requirements**: `JDK 17`, `Android SDK 35` (`minSdk 24` / `targetSdk 35`)
- **Commands**:

```sh
# Build Release APK (R8 minification + resource shrinking enabled)
sh ./gradlew assembleRelease

# Build Debug APK
sh ./gradlew assembleDebug

# Run JVM unit tests
sh ./gradlew testDebugUnitTest
```

### Credits & License

- **License**: Distributed under the **AGPL-3.0** license, continuing the upstream license terms. See [LICENSE](./LICENSE).
- **Upstream**: Built upon [`bggRGjQaUbCoE/c001apk-compose`](https://github.com/bggRGjQaUbCoE/c001apk-compose) — heartfelt thanks to the original author and contributors.
- **Design Inspiration**: iOS 26 / Liquid Glass visual language and floating dock interactions inspired by [`KevinChen222/WeiloX`](https://github.com/KevinChen222/WeiloX).
