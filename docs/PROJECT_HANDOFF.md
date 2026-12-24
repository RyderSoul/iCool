# iCool 跨设备项目交接与真机调试台账

- **项目**：`RyderSoul/iCool`
- **最后更新**：`2026-12-24`

---

## 1. 项目基线与双端入口

| 项目维度 | 基线信息 |
| --- | --- |
| 仓库地址 | `https://github.com/RyderSoul/iCool`（Public，AGPL-3.0） |
| 上游基线 | `bggRGjQaUbCoE/c001apk-compose` @ `d44c471` |
| 应用包名 | `com.rydersoul.icool`（自 `v1.2.0` 起与上游 `com.example.c001apk.compose` 彻底独立） |
| 已发布版本 | `v1.2.3`（前序版本 `v1.2.2` @ `71862e0`、`v1.2.1` @ `d2c1322`、`v1.2.0` @ `8771a14`、`v1.1.0` @ `b26dfd6`、`v1.0.0` @ `47b7593`） |
| Release 页面 | `https://github.com/RyderSoul/iCool/releases/tag/v1.2.3` |
| 直链 APK（**4.67 MiB**，正式签名 + R8 资源与代码深度裁剪） | `https://github.com/RyderSoul/iCool/releases/download/v1.2.3/iCool-v1.2.3.apk` |
| 正式签名配置 | 已配置独立永久 Keystore 至 GitHub Secrets（`KEYSTORE_BASE64` 等，本地备份于 `~/.config/icool/icool-release.jks`，不入库），支持 `v1.2.0+` 永久无损覆盖更新 |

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

### 2026-12-23 `v1.2.0` 极致轻量化、独立包名、自动更新、精简 2 栏 Dock 与新图标（多模型 Swarm：Neon + Opus + Astra + Carbon）

- **自有包名、语义化版本与正式签名体系**：
  - `applicationId` 切换为 `com.rydersoul.icool`（保留内部 `namespace` 零风险兼容既有源码），`versionName` 改为语义化版本 `1.2.0`，Release 产物名统一为 `iCool-v1.2.0.apk`。
  - 生成永久正式 Release Keystore（本地权限 `600` 备份于 `~/.config/icool/`，不入库）并写入 GitHub Secrets（`KEYSTORE_BASE64` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD`）；CI 对 `v*` 标签构建强制校验正式签名，杜绝临时签名导致覆盖升级失败。
  - 修复 `AppListViewModel` 与 `ExampleInstrumentedTest` 旧包名硬编码。
- **GitHub Releases 应用内自动更新**：
  - 新增 `GithubRelease`、`AppVersionComparator`、`AppUpdateManager`、`AppUpdateDialogHost`，支持启动静默检测（6 小时节流、忽略版本同步消除红点）、设置/关于页手动检查、应用内进度条下载、HTTPS 域名白名单与 APK 包名/版本完整性核验、`FileProvider` 拉起系统安装器（Android 8+ 未知来源权限引导）及浏览器兜底。
  - 新增 `AppVersionComparatorTest`（16 项 JVM 单测覆盖版本比较、预发布、旧 hash 升级、APK 筛选与 Gson 反序列化）。
- **主页与设置页极致精简**：
  - 底部悬浮液态玻璃 Dock 精简为「首页 + 消息」2 栏（收紧胶囊宽度至 `160–196dp`、`beyondViewportPageCount = 0` 消除冷启动离屏构建），设置移出底栏并改为首页与消息页右上角 `36dp` 圆形齿轮入口（平板端仅保留 `NavigationRail` 入口不重复显示）。
  - 首页 7 频道收紧间距至 `12dp`，标准手机屏幕不再半裁切「酷图」；`SettingsScreen` 收敛为独立二级页，将低频的 `SZLM ID` 与「本地应用更新检测」收纳进「高级与设备参数」，移除冗余说明文案。
- **热点渲染重构 & 极致轻量化瘦身（APK 5.5 MiB → 4.65 MiB，-15.5%）**：
  - **纯 Compose 重写列表热路径**：`ImageView.kt` 与 `NineImageView.kt` 彻底移除 `AndroidView` 桥接，改用原生 Compose `coil.compose.AsyncImage` + 单层自定义 `Layout` 与 GPU `ColorFilter`，同时删除 4 个废弃自定义 View（`RoundedImageView`、`NineGridImageView`、`BadgedImageView`、`BadgeDrawable`）；聊天图片 Cookie 严格限制仅发送至 Coolapk HTTPS 可信域。
  - **玻璃与内存优化**：`IosDesignSystem` 合并阴影与裁切图层、跳过 API < 31 无效 Haze 节点；合并全局 5 个独立 OkHttp 连接池为 1 套共享 `@BaseHttpClient` 并改 Coil 为延迟 `ImageLoaderFactory`；`OssUploadUtil` 日志仅 Debug 开启。
  - **体积深度瘦身**：解除 `proguard-rules.pro` 中 `-keepclassmembers class **.R$*` 对 `isShrinkResources` 的阻塞，启用 `resourceConfigurations += listOf("zh", "zh-rCN")`；151 张表情 PNG 全量无损转 WebP（省 `324.8 KB`）；移除 5 个零引用依赖（`wasabeef`、`adaptive-navigation-suite`、`constraintlayout-compose`、`accompanist-drawablepainter`、`lifecycle-livedata-ktx`）及 2 个废弃 Room 数据库与 22 个冗余文件。
- **酷安基因新图标（方案 B）**：
  - 替换为极简翠绿渐变六棱白标 `C` + 菱形微光点全套自适应前/背景图标、5 套 `mipmap`、关于页图标与 Android 13+ 单色主题矢量图标。

### 2026-12-24 `v1.2.1` 图标圆润精修（B3 流体超椭圆 `C` + 圆珠点）

- **纯透明前景 SDF 重绘新图标（B3）**：基于用户选定的 **B3 · 流体超椭圆 `C` + 圆珠点**，通过高精度 SDF 渲染输出零绿边纯透明自适应前景、无损顺滑翠绿渐变背景、5 套 `mipmap`、关于页图标与 Android 13+ 单色主题矢量图标。
- **自动更新实测里程碑**：与 `v1.2.0` 共享 `com.rydersoul.icool` 包名与同一永久正式签名证书，支持 `v1.2.0` 客户端内直接检测并一键覆盖升级到 `v1.2.1`。

### 2026-12-24 `v1.2.2` 会话 `SESSID` 持久化与官方人机验证闭环

- **修复已登录请求漏带与未持久化 `SESSID`**：
  - 新增 `SessionCookieStore.kt`，将酷安服务端签发的 `SESSID` 持久化至本地 `SharedPreferences`，并在 `C001Application` 启动时初始化恢复。
  - 修复 `AddCookiesInterceptor.kt` 登录态不发送 `SESSID` 的问题，统一拼接 `SESSID` + 登录 Cookie 并实时回写响应头 `Set-Cookie` 中的新 `SESSID`；同步接入 `MainViewModel`、`MessageViewModel`、`LoginViewModel` 与内置 `WebView`（`.coolapk.com` Cookie 双向同步，仅在退出登录或登录失效时清空）。
- **动态与评论区官方验证码可见交互闭环**：
  - 修复 `ReplyViewModel.kt` 验证码图片参数拼写错误（`w=270=` → `w=270`），并在 `LoadingState`、`FooterState`、`NetworkRepo`、`BaseViewModel` 中识别 `err_request_captcha_v2` 等验证码风控错误。
  - 新增 iOS 26 风格可见弹窗 `CaptchaVerificationDialog.kt`（加载官方 `/v6/account/captchaImage`、手动输入并提交 `/v6/account/requestValidate`、刷新图形码、跳转登录或切换内置网页验证），接入 `FeedScreen`（动态正文、评论首屏、评论分页底栏及楼中楼回复）并在 `MainNavigation.kt` 提供直达 `WebView` 的 `onOpenWebPage` 避免回环路由。
  - 保留「高级与设备参数」中的 `SZLM ID` 手动配置入口；顺手将 `FeedScreen` 毛玻璃判定对齐为 `usesNativeBlur`。
- **单测补齐**：新增 `SessionCookieAndCaptchaTest.kt`（5 项 JVM 测试覆盖 `SESSID` 归一化、Header 拼接、响应提取与验证码错误识别），全量单测增至 **16 类 / 74 用例全绿**。

### 2026-12-24 `v1.2.3` 易盾 V2 人机验证、Android 15 丝滑回复与全应用 iOS 26 空间比例重构（Carbon + Astra + Opus + Neon）

- **网易易盾 V2 交互式人机验证与会话复用**：
  - 新增 `CaptchaV2Challenge`、`CaptchaV2Coordinator`、`CaptchaV2Interceptor` 与 iOS 26 风格 `CaptchaV2Activity`：遇到 `err_request_captcha_v2` 时拉起官方易盾交互式验证页，通过受限 `WebMessageListener` 回传一次性凭证并严格最多重放一次原请求。
  - 支持会话级 `validate` Cookie 复用与并发刷新去重，对齐验证载荷、加强 `SessionCookieStore` 持久化与脱敏诊断日志，修复 `HeaderSanitizer` 非空参数传递及 `CaptchaV2Coordinator` 主线程 `Handler` 懒加载。
- **帖子详情顶栏/底部胶囊对齐与 Android 15 Edge-to-Edge 回复面板**：
  - 修复 `FeedScreen` 顶栏折叠作者头垂直对齐与行高紧贴；修复底部右侧毛玻璃胶囊内层 `Row` 缺少 `fillMaxHeight()` 导致的约 `5dp` 整体上偏，并统一 `46dp` 固定等宽操作槽位避免点赞数变化引起左右胶囊比例抖动。
  - `ReplyActivity` 与 `SmoothInputLayout` 接入 `WindowInsetsAnimationCompat` 逐帧同步软键盘与表情面板高度，修复 Android 15 Edge-to-Edge 下输入法切换跳变；新增顶部拖拽条（Grabber）、收紧标题栏与无边框 `surfaceElevated` 输入框、字数统计并入复选框行并收紧配图缩略图高度。
- **全应用 iOS 26 空间比例与信息密度重构（Carbon + Astra + Opus 三模型联合）**：
  - **共享紧凑令牌**：`IosDesignSystem.kt` 与 `Type.kt` 引入 `4pt` 间距网格、`IosDimens`（`NavBarHeight 50dp`、`DockHeight 52dp`、`ToolbarHeight 48dp`、`AvatarS 32dp`、`AvatarFeed 36dp`、`GroupedRowIconInset 54dp`）及 `IosTextSize`，浅色 / 深色 / 纯黑 OLED 三套主题全量对齐。
  - **首页、悬浮 Dock 与动态流**：首页顶栏收紧至 `42dp`、7 频道改为等宽 `Row` 彻底消除高字号下「酷图」裁切；双瓣悬浮 Dock 收紧至 `52dp`（同步更新 `LocalBottomBarHeight = 70dp` 与 `74dp` 底部渐隐遮罩）；卡片流内外留白收紧为 `12+12dp`，`NineImageView` 增加单竖图限高、`20:9` 细长截屏裁剪防留白及双图 `1:0.84` 比例；修复关注页筛选栏双重留白并收紧关注圈子条。
  - **帖子详情、评论区与次级页**：详情正文移除重复点赞/评论操作行仅留紧凑 IP 属地；`FeedReplyCard` 重构为全宽「悬垂头」布局消除 `~60dp` 左侧死区空白槽；`FeedReplySortCard` 收紧至 `40dp` 与同心圆角分段控制；消息中心合并并前置「互动通知」、个人主页补齐 `PullToRefreshBox` 右侧 `WindowInsets` 并完整保留 `item("userInfo")=0` 沉浸封面、设置页修复 `SwitchListItem` 双触控过高（`72dp → 48dp`）并消除小屏双行折行。
- **中英双语文档与 Release 说明**：
  - 全面重写 `README.md` 为中英双语版本（覆盖 `com.rydersoul.icool`、2 栏悬浮 Dock、三档液态玻璃、v1.2.3 紧凑空间令牌、纯 Compose 管线、V2 易盾验证、Android 15 回复面板与 GitHub Releases 自动更新），并备妥中英双语 `v1.2.3` Release Notes。
- **真机与构建验收（2026-12-24）**：
  - **JVM 单元测试**：**16 类 / 81 用例全绿**（0 失败 / 0 错误 / 0 跳过）。
  - **Mac mini 正式签名 Release 构建**：R8 + 资源裁剪一次通过，产物 `4,896,206 bytes`（`4.67 MiB`，`CN=iCool` 正式签名）。
  - **vivo V2405A 真机（Android 15，`1260×2800` @ `525 dpi`，有效视口 `384×853 dp`）实包覆盖安装与实机走查通过**：覆盖验证易盾 V2 人机验证与会话复用、Android 15 Edge-to-Edge 回复面板、详情顶栏与底部胶囊对齐及全应用紧凑比例重构，已获用户确认正式发布 `v1.2.3`。

### 已验证结果（2026-12-23 `v1.2.0` 复核）

- **JVM 单元测试**：`testDebugUnitTest --rerun` **15 类 / 69 用例全绿**（0 失败 / 0 错误 / 0 跳过，新增 `AppVersionComparatorTest` 16 项）。
- **Mac mini 本地正式签名构建**：`assembleRelease -PAPP_VERSION_NAME=1.2.0`（含 `lintVitalRelease` + R8 + 资源裁剪）**PASS**，产物 `iCool-v1.2.0.apk` 体积 **`4,875,086 bytes`（`4.65 MiB`）**，`apksigner verify` v2/v3 正式证书签名有效，`aapt2` 验证 `package='com.rydersoul.icool'` / `versionName='1.2.0'`。
- **Android 15 arm64 模拟器（AVD `iCool_API35_arm64`）R8 Release 实包验收**：
  - 安装 `com.rydersoul.icool` 正常冷启动、加载真实酷安首页动态、纯 Compose 头像与图文渲染正常、7 频道完整无裁切、2 栏 Dock 切换与齿轮进入设置/关于页全流程正常，新图标（方案 B）在关于页清晰呈现，`logcat` **0 Crash / 0 ANR / 0 R8 异常**。
- **多模型交叉联合打磨**：由 Gemini 4 Neon（协调与主干集成）+ Claude Opus 5.5（纯 Compose 渲染与原生模糊）+ GPT-6.3 Astra（自动更新安全并发与单测）+ Gemini 4 Carbon（极致轻量化与三主题 UI 审计）联合完成。

---

## 3. 后续真机账号态抽检与发版清单（Next Steps）

- [x] 包名独立为 `com.rydersoul.icool`、配置永久正式签名 Keystore 至 GitHub Secrets、落地应用内 GitHub Releases 自动更新与新图标（方案 B）。
- [x] 完成热点渲染纯 Compose 化与极致轻量化瘦身（Release APK 降至 `4.65 MiB`），69 项单测与 Android 15 模拟器 R8 实包零崩溃验收通过。
- [x] 推送 `v1.2.0` / `v1.2.1` 至 `origin/main` 并打标签触发 GitHub Release 自动发版。
- [x] 完成 `v1.2.2` 会话 `SESSID` 持久化与动态/评论区官方人机验证弹窗及内置网页直达闭环（74 项单测与正式签名构建全绿）。
- [x] 真机实测（vivo V2405A / Android 15，`384×853 dp`）并完成 `v1.2.3` 易盾 V2 交互式验证 + 会话复用、Android 15 Edge-to-Edge 丝滑回复面板、详情顶栏/底部胶囊精修、全应用 iOS 26 空间比例重构与中英双语 `README.md` / Release Notes（16 类 / 81 用例全绿，正式发布就绪）。
- [ ] （可选下一阶段极简瘦身）用轻量正则替代 `jsoup`（~450 KB）、精简 Aliyun OSS SDK 与合并 6 个小 SQLite 数据库。

---

## 4. 双端交接规范与 `ai_hub` 登记信息

- **双端交接规范**：每次在 MacBook 或 Mac mini 完成一轮实质改动后，更新本文件的「已完成交付与已验证结果」与「MacBook 真机调试验收清单（Next Steps）」并随代码推至 `origin/main`。
- **`ai_hub` 独立项目建档建议**：
  - `project_id`: `icool`
  - 待用户在 `ai_hub` 策略中同时授权给 `macmini` 与 `macbook` 后，即可纳入共享知识服务。
