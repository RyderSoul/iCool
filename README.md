<div align="center">

# iCool

**iOS 26 / Liquid Glass 风格重构的第三方酷安 Jetpack Compose 客户端**

<p>
  <a href="https://github.com/RyderSoul/iCool/actions/workflows/build.yml"><img src="https://img.shields.io/github/actions/workflow/status/RyderSoul/iCool/build.yml?branch=main&style=flat-square&logo=githubactions&label=Build" alt="Build" /></a>
  <a href="https://github.com/RyderSoul/iCool/releases"><img src="https://img.shields.io/github/v/release/RyderSoul/iCool?style=flat-square&logo=github&label=Release&color=0F9D58" alt="Release" /></a>
  <a href="./LICENSE"><img src="https://img.shields.io/github/license/RyderSoul/iCool?style=flat-square&color=007AFF" alt="License" /></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-30D158?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+ (API 24)" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Kotlin%202.0-AF52DE?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose / Kotlin 2.0" />
  <img src="https://img.shields.io/badge/Style-iOS%2026%20Liquid%20Glass-1C1C1E?style=flat-square&logo=apple&logoColor=white" alt="iOS 26 Liquid Glass" />
</p>

<p>
  <a href="#特性亮点">特性亮点</a> ·
  <a href="#设计体系">设计体系</a> ·
  <a href="#下载安装">下载安装</a> ·
  <a href="#云端构建">云端构建</a> ·
  <a href="#本地开发">本地开发</a> ·
  <a href="#致谢与协议">致谢与协议</a>
</p>

<p>
  <a href="https://github.com/RyderSoul/iCool/releases"><strong>下载最新 Release APK</strong></a>
  &nbsp;|&nbsp;
  <a href="https://github.com/RyderSoul/iCool/actions"><strong>查看 Actions 构建产物</strong></a>
</p>

</div>

---

## 特性亮点

基于上游开源项目 [`bggRGjQaUbCoE/c001apk-compose`](https://github.com/bggRGjQaUbCoE/c001apk-compose) 深度重构，结合 [`KevinChen222/WeiloX`](https://github.com/KevinChen222/WeiloX) 的视觉语言，将整套客户端界面与交互升级为统一的 **iOS 26 / Liquid Glass** 体验。

| 模块 | 原版痛点 | iCool 改造 |
| :--- | :--- | :--- |
| **导航底栏** | 传统固定底栏，大屏空间利用率低 | **WeiloX 悬浮双瓣 Liquid Glass Dock**（左侧三 Tab 胶囊 + 右侧独立圆形搜索键），支持平板双栏自适应 |
| **首页体验** | 顶栏与频道结构偏旧，搜索入口不够直观 | **品牌顶栏 + Spotlight 搜索条 + 中文胶囊频道栏**，层级清晰、触达直接 |
| **动态流与详情** | 卡片间距与操作区样式不统一 | **16dp 统一栅格**与 iOS 分段评论排序，详情页配备**底部常驻毛玻璃评论 / 点赞 / 收藏 / 分享栏** |
| **个人主页与消息中心** | 信息密度分散，列表分组缺乏统一规范 | **渐变封面四列统计** + 经典 iOS 分组列表（28dp 彩色圆角方块图标卡） |
| **设置页与全量汉化** | 设置项中英混杂，配色选择有限 | **五大 iOS 分组卡 + 20 套中文主题色**，全量菜单与界面彻底去除中英混杂 |
| **原生全屏看图器** | 原仓库缺失私有 `mojito` 模块导致构建与看图受限 | **Compose + Coil 原生全屏看图器**，支持双指缩放、双击放大、下拉关闭、GIF 动图、原图切换与保存分享 |
| **审计与稳定性** | 主题切换偶现刷新异常与边界崩溃 | 修复深色模式切换刷新、运行时边界及若干稳定性问题 |

## 设计体系

采用面向 **iOS 26 / Liquid Glass** 的分层色板与统一几何规范，兼顾日间通透感与夜间 OLED 对比度。

### 色彩层级

| 层级 | 浅色 Light | 深色 Dark | 纯黑 OLED | 用途说明 |
| :--- | :--- | :--- | :--- | :--- |
| **画布背景** | `#F2F2F7` | `#000000` | `#000000` | 页面底层画布与分组底色 |
| **卡片表面** | `#FFFFFF` | `#1C1C1E` | `#0C0C0E` | 分组卡片、Dock 胶囊与次级容器 |
| **品牌强调色** | `#0F9D58` | `#30D158` | `#30D158` | 主交互高亮、选中状态与关键操作 |

### 几何与排版令牌

- **发丝分隔线**：统一 `0.5dp` 细腻分割，保持分组边界轻量通透
- **容器圆角**：卡片与悬浮 Dock 采用 `18dp / 24dp` 连续圆角层级
- **数字与排版**：统计数据启用 `tnum` 等宽数字对齐；建立 `34sp → 11sp` 完整字体尺度阶梯

## 下载安装

> [!TIP]
> - 前往 [**Releases**](https://github.com/RyderSoul/iCool/releases) 下载最新正式发布的 Release APK（约 **5 MB**，已启用 R8 压缩优化），或前往 [**Actions**](https://github.com/RyderSoul/iCool/actions) 获取每次提交的最新构建产物。
> - **签名提示**：由于构建签名与上游版本不同，若设备已安装原版或其他签名版本，请**先卸载旧版**后再安装 iCool。

## 云端构建

仓库已集成 GitHub Actions 自动化构建工作流（`Build Android APK`）：

- **常规构建**：推送代码至 `main` 分支，或在仓库 **Actions** 页面手动触发工作流，完成后可在工作流 Artifacts 中下载 Release APK。
- **自动发版**：推送 `v*` 标签（如 `v1.0.0`）将自动创建 GitHub Release 并附带编译产物。

<details>
<summary>可选：配置正式 Release 签名 Secrets</summary>

未配置以下 Secrets 时，工作流将自动回退为调试签名，零配置即可完成构建。如需使用自有正式签名，请在仓库 **Settings → Secrets and variables → Actions** 中添加：

- `KEYSTORE_BASE64` — Base64 编码后的 `.jks` / `.keystore` 文件内容
- `KEYSTORE_PASSWORD` — Keystore 密码
- `KEY_ALIAS` — 密钥别名
- `KEY_PASSWORD` — 密钥密码

</details>

## 本地开发

- **环境要求**：`JDK 17`、`Android SDK 35`
- **构建 Release APK**：

```sh
sh ./gradlew assembleRelease
```

## 致谢与协议

- **开源协议**：本项目延续上游 **AGPL-3.0** 开源协议，详见 [LICENSE](./LICENSE)。
- **上游项目**：感谢 [`bggRGjQaUbCoE/c001apk-compose`](https://github.com/bggRGjQaUbCoE/c001apk-compose) 及其作者奠定的开源基础。
- **视觉参考**：界面设计与 Liquid Glass 交互灵感参考自 [`KevinChen222/WeiloX`](https://github.com/KevinChen222/WeiloX)。
