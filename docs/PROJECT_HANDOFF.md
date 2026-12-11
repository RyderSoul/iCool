# iCool 跨设备项目交接与真机调试台账

- **项目**：`RyderSoul/iCool`
- **最后更新**：`2026-12-11`

---

## 1. 项目基线与双端入口

| 项目维度 | 基线信息 |
| --- | --- |
| 仓库地址 | `https://github.com/RyderSoul/iCool`（Public，AGPL-3.0） |
| 上游基线 | `bggRGjQaUbCoE/c001apk-compose` @ `d44c471` |
| 已发布版本 | `v1.0.0`（commit `47b7593`） |
| Release 页面 | `https://github.com/RyderSoul/iCool/releases/tag/v1.0.0` |
| 直链 APK（5.48 MB，R8 压缩优化） | `https://github.com/RyderSoul/iCool/releases/download/v1.0.0/c001apk-compose_47b7593.74.apk` |

### 本地设备状态

- **Mac mini**：
  - 正式独立项目目录：`/Users/ryder/Code/iCool`（已注册为 AiHub-T3 独立项目 `iCool`，与 `AiHub-T3`、`flclash`、`AIInterviewAssistant` 平级）。
  - `gh 2.107.0` 已永久登录 `RyderSoul`。
  - 本地 Android SDK / Gradle / JDK 17 缓存已清空腾回空间。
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

### 已验证结果

- **Mac mini 本地构建**：`assembleDebug` + `assembleRelease`（含 `lintVitalRelease` / R8）**PASS**。
- **云端 CI**：GitHub Actions `main` 与 `v1.0.0` 云端编译 **PASS**。
- **真机实测状态**：真机实际渲染与手势体验**尚未实测**（待 MacBook 端验收）。

---

## 3. MacBook 真机调试验收清单（Next Steps）

- [ ] 安装 `v1.0.0` Release APK 到安卓真机（或 MacBook 本地编译 Debug 包 `adb install`），确认冷启动与基本浏览无崩溃。
- [ ] 视觉逐页走查（建议用 `adb exec-out screencap -p` 截屏给 AI 联合精修）：
  - [ ] 浅色 / 深色 / 纯黑 OLED 三套模式切换（确认 `LinkText`、状态栏图标、卡片边框对比度）。
  - [ ] 底部悬浮双瓣 Liquid Glass Dock 在首页、应用、话题、消息、设置页底部滚动无遮挡、无误触。
  - [ ] 首页胶囊频道切换、动态流九宫格圆角与角标、转发/热评引用块层次。
  - [ ] 动态详情页常驻毛玻璃底栏（评论/点赞/收藏/分享）与分段评论排序交互。
  - [ ] 全屏看图器手势（双指缩放、平移边界与翻页冲突、双击放大、下拉关闭、原图/保存/分享）。
  - [ ] 个人主页渐变封面顶栏可读性、消息中心分组卡、设置页 20 套主题色与弹窗。
- [ ] 账号登录态实测：登录、发帖、评论回复（`ReplyActivity`）、点赞/收藏/屏蔽、通知未读角标。
- [ ] （可选）配置自有正式签名 Keystore 到 GitHub Secrets（`KEYSTORE_BASE64` 等），确保后续版本支持无损覆盖安装。

---

## 4. 双端交接规范与 `ai_hub` 登记信息

- **双端交接规范**：每次在 MacBook 或 Mac mini 完成一轮实质改动后，更新本文件的「已完成交付与已验证结果」与「MacBook 真机调试验收清单（Next Steps）」并随代码推至 `origin/main`。
- **`ai_hub` 独立项目建档建议**：
  - `project_id`: `icool`
  - 待用户在 `ai_hub` 策略中同时授权给 `macmini` 与 `macbook` 后，即可纳入共享知识服务。
