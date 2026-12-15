# PanelPilot Android

PanelPilot 的原生 Android 版本，使用 Kotlin + Jetpack Compose 编写，采用 MIUI X 蓝白配色，底部导航栏为液态玻璃胶囊设计，通过 1Panel 官方公开 API 与面板通信。

> **声明**：本项目是独立的第三方开源项目，与 FIT2CLOUD 飞致云及 1Panel 官方无任何关联，不包含 1Panel 的源代码、前端资源、Logo 或商标素材。

## 当前进度（MVP）

- 面板配置：面板地址 + API Key，使用 DataStore 本地保存，保存前自动测试连接
- 请求签名：HMAC-SHA256（`1Panel-Token` / `1Panel-Timestamp` / `1Panel-Signature-Version`）
- 概览：主机信息、CPU/内存/交换分区/运行时间、资源计数、网络与磁盘 I/O、磁盘占用，5 秒自动刷新
- 容器：列表、状态筛选、启动/停止/重启
- MIUI X 设计系统：蓝白配色、圆角卡片、图标徽章、渐变旋转加载动画、液态玻璃胶囊底部导航
- 更多页：已实现 / 规划中功能清单、面板地址展示、清除配置

## 规划中

网站、文件管理、应用商店、数据库、系统监控、运行环境、Supervisor、计划任务、备份管理、防火墙、SSH 配置与管理、主机 SSH、用户与权限、终端等，将按 Flutter 版本的功能逐步迁移。

## 技术栈

- Kotlin + Jetpack Compose（Material 3）
- OkHttp 5 + kotlinx.serialization
- DataStore Preferences
- ViewModel + StateFlow

## 构建

使用 Android Studio 打开项目，或执行：

```bash
./gradlew :app:assembleDebug
```

Release APK 输出在 `app/build/outputs/apk/release/`。仓库已配置 GitHub Actions（`.github/workflows/build.yml`）。

## 许可证

本项目以 [MIT License](LICENSE) 开源。

本项目不包含任何 1Panel 源代码或资源。1Panel 本身采用 GPL-3.0 许可证，与本项目相互独立。
