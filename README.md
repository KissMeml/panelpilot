# PanelPilot

[![Build APK](https://github.com/KissMeml/panelpilot/actions/workflows/build.yml/badge.svg)](https://github.com/KissMeml/panelpilot/actions/workflows/build.yml)
[![Website](https://img.shields.io/badge/website-online-3482FF)](https://kissmeml.github.io/panelpilot/)
[![Download APK](https://img.shields.io/badge/download-APK-3482FF)](https://github.com/KissMeml/panelpilot/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84)](https://developer.android.com/)

PanelPilot 是一个面向 **1Panel v2** 的非官方原生 Android 管理客户端，使用 Kotlin + Jetpack Compose 编写，界面基于官方 MIUI X 组件库 Miuix，通过 1Panel 公开 API 管理服务器上的网站、容器、文件、应用、数据库与运维配置。

官方网站：[https://kissmeml.github.io/panelpilot/](https://kissmeml.github.io/panelpilot/)（功能预览、下载指引与常见问题，源码位于 `docs/`，由 GitHub Pages 托管）。

> **声明**：本项目是独立的第三方开源项目，与 FIT2CLOUD 飞致云及 1Panel 官方无任何关联，不包含 1Panel 的源代码、前端资源、Logo 或商标素材。1Panel 本身采用 GPL-3.0 许可证，与本项目相互独立。

## 下载与更新

- 最新 APK：[Releases 下载页](https://github.com/KissMeml/panelpilot/releases/latest)（发布标签固定为 `latest`，提供 `panelpilot-android.apk` 与 `latest.json`）
- 应用内更新：在「更多 → 检查更新」检查新版本，可后台下载；首次安装若提示「安装未知应用」，按引导授权后返回再点安装即可
- 版本记录见 [CHANGELOG.md](CHANGELOG.md)，应用内更新弹窗会同步展示对应版本的更新内容

## 功能

- **多面板管理**：保存多个 1Panel 面板配置，支持切换、编辑名称/地址/API Key、删除；连接前自动验证，API Key 仅保存在本机 DataStore，备份关闭（`allowBackup=false`）
- **请求安全**：所有 API 请求使用 HMAC-SHA256 签名（`1Panel-Token` / `1Panel-Timestamp` / `1Panel-Signature-Version`）；应用图标重定向到 CDN 时不转发签名头
- **概览**：主机信息、CPU/内存/交换分区/运行时间、资源计数、网络与磁盘 I/O、磁盘占用；前台每 5 秒刷新，退到后台暂停轮询
- **网站**：列表搜索与类型/运行状态筛选、启停、删除、详情页；访问/错误日志支持自动刷新（每 5 秒，可关闭）与 ANSI 彩色展示
- **容器**：列表搜索、状态筛选、启停/重启、容器日志 SSE 实时查看（暂停/继续滚动与 ANSI 彩色）
- **容器镜像**：列表搜索、使用中/未使用筛选、拉取、删除
- **文件**：目录浏览与上一级、搜索防抖、新建文件/文件夹、重命名、删除、文本查看与编辑、未保存修改提醒、多文件上传、下载到系统 Download、回收站查看/还原/清空
- **应用商店**：应用列表与已安装列表搜索、详情与多版本选择、按默认参数安装、1Panel 自带应用图标（内存 LRU + 磁盘缓存、并发去重）、已安装应用启停/重启/升级/删除
- **数据库**：MySQL/MariaDB 与 PostgreSQL 连接切换、数据库列表、新建、改密、删除
- **系统监控**：CPU/内存、负载、网络、磁盘 I/O 曲线，1 小时 / 6 小时 / 24 小时 / 7 天切换，30 秒自动刷新
- **运行环境**：PHP/Node/Java/Go/Python/.NET 列表与类型/状态筛选、启停/重启、同步、删除；Node 模块安装/更新/卸载；PHP 扩展安装/卸载
- **Supervisor**：服务状态与启停/重启、进程列表、新建/编辑/删除、进程启停/重启、标准/错误输出日志、服务与进程配置文件编辑
- **计划任务**：列表按启用/禁用筛选、新建/编辑任务、启停、立即执行、删除、执行记录与记录日志
- **备份管理**：备份账号与本地备份目录、备份记录按类型/结果筛选与搜索、获取下载地址、删除记录
- **防火墙**：状态启停、规则按允许/拒绝筛选、添加端口/端口段/多端口规则（IPv4/IPv6/自动）、删除自建规则
- **SSH 配置**：服务启停/重启、端口、Root 登录方式、密码/密钥登录、UseDNS；SSH 密钥生成/导入/编辑/删除；登录日志筛选/导出/清理
- **主机 SSH**：主机列表搜索、添加/编辑/删除、连接测试、打开 SSH 终端
- **用户与权限**：当前账号信息、修改用户名与密码、密码更新前 base64 编码、资源分组新建/删除
- **终端**：本机与主机 SSH 交互式终端（WebSocket），支持心跳、断线重连、4410 会话自动续期、ANSI 彩色输出
- **交互细节**：Miuix 官方浅色主题、KSU 风格居中悬浮液态玻璃底部导航（实时背景模糊、拖动拉伸与触感反馈）、全新 P 徽标应用图标与启动动画、系统返回键/手势适配、列表搜索防抖与旧请求丢弃

## 说明与限制

- 1Panel 社区版为单用户面板，多用户与角色权限属于专业版/企业版功能
- 应用安装使用所选版本的默认参数，暂不支持动态参数表单
- 需要面板开启「API 接口」并生成 API Key，同时把手机出口 IP 加入白名单（或临时放行）
- 当前固定使用 Miuix 官方浅色主题，暂未适配深色模式
- 支持 Android 7.0（API 24）及以上；`compileSdk = 37` 为 Miuix 0.9.0 的要求

## 技术栈

- Kotlin 2.4.20 + Jetpack Compose（BOM 2026.03.00）
- Miuix 0.9.0（`top.yukonga.miuix.kmp:miuix-ui`）
- OkHttp 4.12 + kotlinx.serialization + coroutines
- DataStore Preferences + ViewModel + StateFlow
- AGP 8.13.2 / Gradle 8.14.3

## 构建

安装 JDK 17 与 Android SDK（Platform 37），在 Android Studio 中打开项目，或执行：

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

Release APK 输出在 `app/build/outputs/apk/release/`。仓库通过 GitHub Actions（`.github/workflows/build.yml`）在推送到 `main` 时构建并发布滚动 `latest` Release，同时生成 `latest.json` 与更新说明。

### 签名配置

Release 版本使用固定签名，避免跨版本覆盖安装时出现签名冲突。仓库不包含密钥文件，通过环境变量或本地属性提供：

- GitHub Actions：配置仓库 Secrets `KEYSTORE_BASE64`（keystore 的 Base64）、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`
- 本地构建：在项目根目录创建 `.signing/keystore.properties`（已在 `.gitignore` 中忽略），格式示例：

```properties
KEYSTORE_FILE=.signing/panelpilot-release.jks
KEYSTORE_PASSWORD=你的仓库密码
KEY_ALIAS=panelpilot
KEY_PASSWORD=你的密钥密码
```

`KEYSTORE_FILE` 为相对项目根目录的路径（也可以写绝对路径）。

Secrets 未配置或不完整时（例如 Fork 仓库的 PR 构建）会回退为 debug 签名。

## 项目结构

```text
app/src/main/kotlin/com/panelpilot/android/
├── MainActivity.kt          应用入口与启动动画切换
├── data/                    API 客户端、签名、模型、配置存储、更新与下载
└── ui/
    ├── AppViewModel.kt      首页目录/容器状态、设置验证与更新状态
    ├── components/          Miuix 组件封装、玻璃底栏、启动页与 Logo
    ├── theme/               Miuix 官方主题接入
    └── screens/             各功能页面与 ANSI 日志解析
```

## 参与贡献

- 欢迎通过 Issue 反馈问题或提出功能建议，提交 PR 前请确认可以正常构建
- 改动版本时请同步更新 `app/build.gradle.kts` 中的 `versionCode` / `versionName` 与 `CHANGELOG.md`
- 旧版 Flutter 实现保留在 `flutter-legacy` 分支，不再维护

## 许可证

本项目以 [MIT License](LICENSE) 开源。
