# iCool

基于上游开源项目 [`bggRGjQaUbCoE/c001apk-compose`](https://github.com/bggRGjQaUbCoE/c001apk-compose) 二次改造的第三方酷安 Jetpack Compose 客户端，全面重构为 **iOS 26 / Liquid Glass** 风格界面（视觉风格参考 [`KevinChen222/WeiloX`](https://github.com/KevinChen222/WeiloX)）。

## 主要视觉与功能改动

- **iOS 26 / Liquid Glass 统一设计系统**：提供浅色、深色与纯黑 OLED 三套分层色板，统一 0.5dp 发丝分隔线、24dp 分组圆角卡片、28dp 彩色圆角方块图标、`tnum` 等宽数字以及 `34sp → 11sp` 字体层级。
- **悬浮双瓣毛玻璃底部 Dock 与平板适配**：左侧三 Tab 胶囊 + 右侧独立圆形搜索按钮，支持平板双栏布局自适应。
- **全页面重构与体验统一**：
  - 首页品牌顶栏 + Spotlight 搜索条 + 中文胶囊频道栏。
  - 动态流 16dp 统一栅格与 iOS 分段评论排序，详情页底部常驻毛玻璃评论 / 点赞 / 收藏 / 分享栏。
  - 个人主页渐变封面与四列数据统计，消息中心与设置页采用经典 iOS 分组列表，全量界面与菜单去除中英混杂。
- **原生全屏看图器与稳定性修复**：使用原生 Jetpack Compose + Coil 实现的全屏缩放看图器替换原仓库缺失的 `mojito` 私有模块（支持双指缩放、双击放大、下拉关闭、原图切换、GIF 动图、保存与分享），并修复若干深色模式切换刷新及运行时边界问题。

## 云端构建与获取 APK（GitHub Actions）

- **自动构建**：推送代码到 `main` 分支，或在仓库 **Actions** 页面手动触发 `Build Android APK` 工作流，构建完成后即可在工作流产物（Artifacts）中下载 Release APK。
- **自动发版**：推送 `v*` 标签（如 `v1.0.0`）将自动创建 GitHub Release 并附带编译好的 APK。
- **签名配置（可选）**：如需使用正式签名，可在仓库 **Settings → Secrets and variables → Actions** 中配置以下 Secrets：
  - `KEYSTORE_BASE64`
  - `KEYSTORE_PASSWORD`
  - `KEY_ALIAS`
  - `KEY_PASSWORD`
  - 未配置上述 Secrets 时将自动回退为调试签名，零配置即可编通。

## 本地构建

- **环境要求**：JDK 17、Android SDK 35
- **编译 Release APK**：

```sh
sh ./gradlew assembleRelease
```

## 开源协议与致谢

- 本项目延续上游 **AGPL-3.0** 开源协议，详见 [LICENSE](./LICENSE)。
- 感谢上游项目 [`bggRGjQaUbCoE/c001apk-compose`](https://github.com/bggRGjQaUbCoE/c001apk-compose) 及其作者的开源贡献。
- 界面视觉风格参考 [`KevinChen222/WeiloX`](https://github.com/KevinChen222/WeiloX)。
