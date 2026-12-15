# PanelPilot Android

PanelPilot 的原生 Android 版本，使用 Kotlin + Jetpack Compose 编写，采用 MIUI X 官方默认浅色配色（主色 `#3482FF`、页面背景 `#F7F7F7`、白色卡片与灰色次级文字），底部导航栏为液态玻璃胶囊设计，通过 1Panel 官方公开 API 与面板通信。

> **声明**：本项目是独立的第三方开源项目，与 FIT2CLOUD 飞致云及 1Panel 官方无任何关联，不包含 1Panel 的源代码、前端资源、Logo 或商标素材。

## 界面预览

| 概览 | 网站 | 容器 |
| --- | --- | --- |
| ![概览](docs/screenshots/02_overview.png) | ![网站](docs/screenshots/03_websites.png) | ![容器](docs/screenshots/05_containers.png) |

| 文件 | 系统监控 | 防火墙 |
| --- | --- | --- |
| ![文件](docs/screenshots/06_files.png) | ![系统监控](docs/screenshots/08_monitor.png) | ![防火墙](docs/screenshots/09_firewall.png) |

更多截图见 [docs/screenshots](docs/screenshots)。

## 已实现功能

- 面板配置：面板地址 + API Key，使用 DataStore 本地保存，保存前自动测试连接
- 请求签名：HMAC-SHA256（`1Panel-Token` / `1Panel-Timestamp` / `1Panel-Signature-Version`）
- 概览：主机信息、CPU/内存/交换分区/运行时间、资源计数、网络与磁盘 I/O、磁盘占用，5 秒自动刷新
- 网站：列表、搜索、类型筛选、启动/停止、删除、详情与访问/错误日志
- 容器：列表、筛选、启动/停止/重启；镜像列表、拉取、删除
- 文件：目录浏览、当前目录搜索、新建文件/文件夹、重命名、删除、文本查看与编辑保存、多文件上传（系统文件选择器）、下载并保存到系统 Download 目录、回收站列表/还原/清空
- 应用商店：应用列表与搜索、详情、默认参数安装、已安装应用启停/重启/升级/删除
- 数据库：MySQL/MariaDB、PostgreSQL 实例切换，数据库列表、新建、修改密码、删除
- 系统监控：CPU/内存、网络、磁盘 I/O、系统负载曲线，1 小时/6 小时/24 小时/7 天切换，30 秒自动刷新
- 运行环境：PHP/Node/Java/Go/Python/.NET 列表与筛选、启停/重启、同步、删除；Node 模块安装/更新/卸载；PHP 扩展安装/卸载
- Supervisor：服务状态与启停、进程列表、新建/编辑/删除、启停/重启、标准输出/错误输出日志、服务与进程配置文件编辑
- 计划任务：列表、新建/编辑 Shell 任务、启停、立即执行、删除、执行记录与日志
- 备份管理：备份账号列表、本地备份目录、备份记录按类型筛选、获取下载地址、删除记录
- 防火墙：状态查看与启停、规则列表、添加端口/端口段/多端口规则（IPv4/IPv6/自动）、删除自建规则
- SSH 配置：服务启停/重启/开机自启、端口、Root 登录方式、密码/密钥登录、UseDNS
- SSH 密钥与登录日志：密钥列表、生成/导入/编辑/删除；登录日志按状态筛选、导出 CSV、清理
- 主机 SSH：主机列表、添加/编辑/删除、连接测试、SSH 终端
- 用户与权限：当前账号信息、修改用户名与密码、资源分组查看/新建/删除
- 终端：本机终端、容器/SSH 终端 WebSocket 会话，支持心跳、断线重连、4410 自动续期
- MIUI X 组件体系：接入官方 `top.yukonga.miuix.kmp:miuix-ui` 0.9.0，使用官方 MiuixTheme 配色、Card、Button、TextField、Switch、TabRow、BasicComponent、TopAppBar、FloatingNavigationBar、CircularProgressIndicator、WindowDialog 等组件

## 说明

- 1Panel 社区版为单用户面板，多用户与角色权限属于专业版/企业版功能
- 应用安装采用版本默认参数，复杂动态参数表单暂未实现

## 技术栈

- Kotlin + Jetpack Compose
- Miuix Compose UI 0.9.0（官方 MIUI X / HyperOS 组件库）
- OkHttp 4.12 + kotlinx.serialization
- DataStore Preferences
- ViewModel + StateFlow

## 构建

使用 Android Studio 打开项目，或执行：

```bash
./gradlew :app:assembleDebug
```

Release APK 输出在 `app/build/outputs/apk/release/`。项目使用 `compileSdk = 37`（Miuix 0.9.0 的要求），本地构建需要 Android SDK Platform 37；仓库已配置 GitHub Actions（`.github/workflows/build.yml`）。

### 签名配置

Release 版本使用固定签名，避免跨版本覆盖安装时出现签名冲突。仓库不包含密钥文件，密钥通过以下方式提供：

- GitHub Actions：配置仓库 Secrets `KEYSTORE_BASE64`（keystore 的 Base64）、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`
- 本地构建：在项目根目录创建 `.signing/keystore.properties`（已加入 `.gitignore`），包含 `KEYSTORE_FILE`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`

Secrets 未配置时（例如 Fork 仓库的 PR 构建）会回退为 debug 签名。

## 许可证

本项目以 [MIT License](LICENSE) 开源。

本项目不包含任何 1Panel 源代码或资源。1Panel 本身采用 GPL-3.0 许可证，与本项目相互独立。
