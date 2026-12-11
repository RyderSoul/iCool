# iCool 项目协作与架构规范

本文件为 **`RyderSoul/iCool`** 的项目级 AI 协作与跨设备会话入口，适用于 MacBook 与 Mac mini 双端开发会话。未在本文件特别说明的通用协作原则，统一沿用工作区上层与全局约定。

---

## 1. 项目定位与仓库映射

- **项目仓库**：`https://github.com/RyderSoul/iCool`（`origin`）
- **上游基线**：`https://github.com/bggRGjQaUbCoE/c001apk-compose`（`upstream`，基线提交 `d44c471`）
- **开源协议**：**AGPL-3.0**（必须保留根目录 [`LICENSE`](LICENSE) 及相关版权声明）
- **重构目标**：将第三方酷安 Jetpack Compose 客户端彻底打磨为 **iOS 26 / Liquid Glass** 体验（视觉语言与悬浮交互参考 `KevinChen222/WeiloX`），兼顾浅色、深色与纯黑 OLED 三套表面层级。

---

## 2. 双端协同与状态真源（MacBook ↔ Mac mini）

- **代码真源**：以 Git `origin/main` 为唯一代码真源。每次开启新会话，先执行 `git pull --ff-only` 同步最新代码并核对 `git status`，禁止在陈旧基线上直接修改。
- **状态交接文档**：[`docs/PROJECT_HANDOFF.md`](docs/PROJECT_HANDOFF.md) 记录已确认的架构决策、实机调试清单与下一步计划。每次完成实质调试、问题修复或版本发布后，同步更新该文档并推送至 `main`。
- **共享知识服务（`ai_hub`，可选）**：若当前设备身份已获授 `icool` 项目权限，按 `project-context` 技能读取与发布项目状态；未获授权限时仅作只读或跳过，严禁越权写回。
- **两端建议分工（可按需随时调整）**：
  - **MacBook**：负责真机 USB / 无线 `adb` 调试、实机截屏走查、交互手感验证与像素级 UI 精修。
  - **Mac mini / GitHub Actions**：负责云端 Release 构建、标签发版（`v*`）、大范围代码审查与基线维护。

---

## 3. iOS 26 设计系统与关键架构红线（改 UI 必读）

修改任何界面组件、主题配色或列表结构前，必须遵守以下架构约束：

1. **统一消费设计令牌**：
   - 所有新组件与配色必须消费 `ui/theme/IosDesignSystem.kt` 提供的令牌与基础件：
     - 令牌：`LocalIosColors`、`LocalBottomBarHeight`、`IosRadii`、`IosSpacing`
     - 组件：`IosHairlineDivider`、`IosGroupedCard`、`IosGlassSurface`、`IosGlassIconButton`、`IosSquircleIcon`、`IosTagPill`
   - 严禁在业务组件中硬编码散落色值，严禁恢复 Material 2 / Material 3 粗分隔线。

2. **底部悬浮 Dock 预留机制**：
   - 必须保持 `MainScreen.kt` 中的 `LocalBottomBarHeight` 底部高度注入与消费机制，确保列表尾项、底部操作栏及 FAB 不会被悬浮双瓣 Liquid Glass Dock 遮挡。

3. **动态详情页索引耦合与平板适配**：
   - 必须保持 `FeedScreen.kt` 中固定索引项 `item("header")=0`、`item("feed")=1`、`item("sort")=2` 与 `FeedViewModel.itemSize` 的精确耦合（含 `ArticleItem.kt` 内条件项同步），防止置顶/加载状态偏移或滚动异常。
   - 必须保持平板双栏布局下的非对称 `WindowInsets` 处理，避免内容贴边或被系统栏裁切。

4. **个人主页沉浸封面留白**：
   - 必须保持 `UserScreen.kt` 中 `item("userInfo")=0` 的首项约定及顶部沉浸式封面留白逻辑，避免破坏下拉回弹与信息头对齐。

5. **`AndroidView` 主题实时刷新**：
   - 任何基于 `AndroidView` 的封装组件（如 `LinkText`、`NineImageView`、`ImageView`），必须将文字颜色、字号与数据绑定更新逻辑放入 `update` 回调块中，确保在浅色 / 深色 / 纯黑 OLED 模式切换时即时生效，不残留旧色值。

6. **主题偏好与色板索引对齐**：
   - 必须保持 `UserPreferences.proto` 中 `ThemeType` 枚举编号（含 `index == 19` 对应的自定义色）与 `Constants.seedColors`（共 19 项预设种子色）严格对齐，避免反序列化错位或主题崩溃。

7. **原生全屏看图器**：
   - 大图预览统一使用原生 Compose 实现的 `ui/viewer/ImageViewerActivity.kt` 与 `util/ImageShowUtil.kt`，禁止重新引入上游缺失的私有 `mojito` 模块或相关依赖。

---

## 4. 调试、构建与发版规范

### 本地环境与构建

- **编译环境**：本地构建需配置 **JDK 17** 与 **Android SDK 35**。
- **构建命令**：
  - Debug 包：`sh ./gradlew assembleDebug`
  - Release 包：`sh ./gradlew assembleRelease`
- **纯真机调试**：若仅从云端下载 APK 安装到真机验证，仅需安装 `adb`（`brew install --cask android-platform-tools`），无需配置完整 Android 编译链；若设备已装旧签名包，安装前需先卸载旧版。

### 云端 CI/CD（GitHub Actions）

- **常规构建**：推送提交至 `main` 分支（或手动触发 `workflow_dispatch`，可选勾选 `build_debug`），将触发 [`.github/workflows/build.yml`](.github/workflows/build.yml)（工作流名称 `Build Android APK`），产出于 Artifacts（`iCool-release-apk`，可选 `iCool-debug-apk`）。
- **自动发版**：推送 `v*` 格式标签（如 `v1.0.0`）将自动构建并创建 GitHub Release，附带 Release APK 与自动生成的发布说明。
- **跳过构建**：仅修改文档（如 `README.md`、`AGENTS.md`、`docs/`）时，可在提交信息末尾附带 `[skip ci]` 以避免触发冗余构建。

### 安全与提交红线

- **严禁提交敏感文件**：绝不将 `local.properties`、`*.jks`、`*.keystore` 或任何签名密钥、账号凭据纳入版本控制。
- **操作边界**：未经用户明确授权，不得执行 `git commit`、`git push`、强制覆盖历史或其他破坏性操作。
