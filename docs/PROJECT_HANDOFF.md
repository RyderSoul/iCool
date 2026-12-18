# iCool 跨设备项目交接与真机调试台账

- **项目**：`RyderSoul/iCool`
- **最后更新**：`2026-12-19`

---

## 1. 项目基线与双端入口

| 项目维度 | 基线信息 |
| --- | --- |
| 仓库地址 | `https://github.com/RyderSoul/iCool`（Public，AGPL-3.0） |
| 上游基线 | `bggRGjQaUbCoE/c001apk-compose` @ `d44c471` |
| 已发布版本 | `v1.1.0`（前序版本 `v1.0.0` @ `47b7593`） |
| Release 页面 | `https://github.com/RyderSoul/iCool/releases/tag/v1.1.0` |
| 直链 APK（5.48 MB，R8 压缩优化） | `https://github.com/RyderSoul/iCool/releases/download/v1.0.0/c001apk-compose_47b7593.74.apk` |

### 本地设备状态

- **Mac mini**：
  - 正式独立项目目录：`/Users/ryder/Code/iCool`（已注册为 AiHub-T3 独立项目 `iCool`，与 `AiHub-T3`、`flclash`、`AIInterviewAssistant` 平级）。
  - `gh 2.107.0` 已永久登录 `RyderSoul`。
  - 已补齐本地 Android SDK 35（`/Users/ryder/Library/Android/sdk`，含 Build-Tools 34/35、Emulator 37.3.10、`system-images;android-35;google_apis;arm64-v8a`）与可复用 AVD `iCool_API35_arm64`（1080×2400 420dpi，4GB RAM，host GPU）。本地未写入 `local.properties`，构建时通过 `ANDROID_HOME=/Users/ryder/Library/Android/sdk` 注入。
- **MacBook**：
  - 推荐同路径克隆并在 AiHub-T3 中注册为独立项目 `iCool`，接手真机调试与 UI 细节精修：
    ```bash
    mkdir -p ~/Code && git clone https://github.com/RyderSoul/iCool.git ~/Code/iCool
    cd ~/Code/iCool && git remote add upstream https://github.com/bggRGjQaUbCoE/c001apk-compose.git
    ```

---

## 2. 已完成交付与已验证结果

### 已完成交付

- **全量 88 文件重构为 iOS 26 / Liquid Glass 风格**（参考 `KevinChen222/WeiloX`）：
  - 核心设计系统：`IosDesignSystem.kt`
  - 导航与底栏：双瓣悬浮毛玻璃底栏 Dock
  - 首页：顶栏 / Spotlight 搜索条 / 中文胶囊频道
  - 动态流：16dp 栅格与分段排序
  - 详情页：常驻底部毛玻璃操作栏
  - 个人主页：渐变封面与四列统计
  - 消息中心与设置页：iOS 分组圆角方块卡
  - 文案规范：全量界面与菜单去中英混杂
- **原生全屏看图器替代**：
  - 新增原生 Compose + Coil 全屏看图器（`ImageViewerActivity.kt`），替代原仓库缺失的私有 `mojito` 模块。
  - 支持双指缩放、双击、下拉关闭、GIF 播放、原图切换、保存与分享。
- **独立审计并修复 7 项隐藏风险**：
  1. `LinkText` / `NineImageView` / `ImageView` 暗黑切换状态刷新问题
  2. `PaletteStyle` 越界
  3. 图片尺寸解析除零
  4. `FeedViewModel` 中 `messageRawOutput` 空指针
  5. `ArticleItem` 索引偏移
  6. 平板双栏重开同贴卡加载
  7. 网格整除丢项

### 2026-12-19 `v1.1.0` 多模型联合重构、UI 深度打磨与成品验收（基于 `ff06afa`）

- **渲染与流畅度重构**：
  - `LocalUserPreferences` 改 `compositionLocalOf` + `@Immutable UserPreferencesCompat`，消除全树重组风暴。
  - `RoundedImageView` 取消每帧 `saveLayer()` 改硬件 `ViewOutlineProvider`；`NineGridImageView` 复用子 View、支持 `+N` 上限 9 格、GPU 压暗滤镜；`LinkText` 补纯文本 Compose 快路径与 `LocalDensity` 像素对齐；`CoilLoader` 移除深浅色缓存污染键与 CPU 滤镜；`CarouselCard` 预加载降为 1 页。
  - 新增三档 **液态玻璃效果**（`GlassEffectMode`：轻量模糊 `HazeInputScale.Auto` ~1/9 着色开销 / 精致实时模糊 `Fixed(0.62f)` / 纯半透明关闭 Haze 节点，`UserPreferences.proto` 字段 #42）；`SplitFloatingGlassDock` 与 `ImageViewerActivity` 动画读值下沉至 layout/draw 阶段。
- **核心 Bug / 并发 / R8 彻底清零**：
  - 修复酷安风控返回字符串 `"err_request_captcha_v2"` 导致的 `NumberFormatException`（8 个模型字段统一为 `String?` 并展示友好中文引导）。
  - 修复 `HeaderSanitizer.safeUserAgent` 防止参数页非法中文/换行 Header 导致 OkHttp 崩溃；修复 `FeedApiCompatibility` 私密动态 `status=-1` 兼容；修复 `AuthSessionCoordinator` 与条件原子 DataStore 杜绝登录/退出竞态；修复 `OssUploadUtil` 多图并发提前发布与同步调度异常；修复 `FeedViewModel` 历史 UID/收藏快照/楼中楼 `frid`；修复 `BaseViewModel` 忽略大小写屏蔽、空页重试与游标推进；修复 `ReplyViewModel` 防连点重复提交与删除图片残留 `pic`；加固 `app/proguard-rules.pro`（移除危险 Kotlin `Intrinsics` `-assumenosideeffects`、补齐 `TypeAdapterFactory` 与 `retrofit2.http.*` 规则）。
- **iOS 26 UI / 设置页 / 次级页全量精修**：
  - 重构 `SettingsScreen`、`ParamsScreen`、`AboutScreen`（20 色亮度自适应选择器、液态玻璃三档切换、滑块实时预览与显式中文按钮、iCool 仓库与上游致谢拆分、异步缓存统计清理）。
  - 全量 23 处组合期 `toastText` 副作用迁入 `LaunchedEffect`；7 个 Pager 透传 `isActive`；`UserScreen`/`CollectionScreen`/`HistoryScreen`/`AppUpdateScreen` 接入 `LocalBottomBarHeight`；`ReplyActivity`（+ XML）同步浅/深/纯黑 OLED 三主题与字号；`ChatEditText`/`CommentHelper` 在 `update` 块实时刷新主题色、字号与已有表情 Span；统一 `FeedReplyCard` 单枚置顶/楼主胶囊、话题 3 列等高网格与浅色 Dock 选中胶囊对比度。

### 已验证结果（2026-12-19 最终复核）

- **JVM 单元测试**：`testDebugUnitTest --rerun` **14 类 / 53 用例全绿**（0 失败 / 0 错误 / 0 跳过）。
- **Mac mini 本地构建**：`clean` 后重跑 `assembleDebug`（26.5 MiB）+ `assembleRelease`（含 `lintVitalRelease` + R8，**5.5 MiB**，`apksigner verify` v2 签名有效）**PASS**。
- **Android 15 arm64 模拟器（AVD `iCool_API35_arm64`）R8 Release 实包验收**：
  - 冷启动 **`100ms`**（较 Debug 基线 `984ms` 提速 **9.8x**），全流程三主题（浅色/深色/纯黑 OLED）走查 App PID `logcat` **0 Crash / 0 ANR / 0 R8 异常**。
  - `dumpsys gfxinfo` 滚动帧率（同脚本 5 下 + 4 上，基线 Debug → R8 Release + Haze `inputScale`）：轻量模糊 `4.78% → 3.85%`、精致实时模糊 `3.91% → 3.12%`、纯半透明 `3.11% (p99=32ms) → 1.99% (p50=16ms / p90=17ms / p95=17ms / p99=18ms)`。
- **多模型交叉复审**：由 Gemini 4 Neon + Gemini 4 Carbon + Claude Opus 5.5 + GPT-6.3 Astra（共五轮审查复核）联合验收通过。

---

## 3. 后续真机账号态抽检与发版清单（Next Steps）

- [x] 模拟器 R8 Release 实包安装、三主题（浅色/深色/纯黑 OLED）视觉逐页走查、Dock 避让、设置 20 色与滑块、风控友好提示、帧率与 `logcat` 零崩溃验收（已完成）。
- [x] 提交全部重构改动至 `origin/main` 并打 `v1.1.0` 标签触发 GitHub Release 自动打包发版。
- [ ] 真机登录态实测：酷安账号登录、真实发帖/私密动态（`status=-1`）、多图上传（`ReplyActivity`）、私信收发与退出重登。
- [ ] （可选）配置自有正式签名 Keystore 到 GitHub Secrets（`KEYSTORE_BASE64` 等），确保后续版本支持无损覆盖安装。

---

## 4. 双端交接规范与 `ai_hub` 登记信息

- **双端交接规范**：每次在 MacBook 或 Mac mini 完成一轮实质改动后，更新本文件的「已完成交付与已验证结果」与「MacBook 真机调试验收清单（Next Steps）」并随代码推至 `origin/main`。
- **`ai_hub` 独立项目建档建议**：
  - `project_id`: `icool`
  - 待用户在 `ai_hub` 策略中同时授权给 `macmini` 与 `macbook` 后，即可纳入共享知识服务。
