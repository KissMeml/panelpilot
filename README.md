# PanelPilot

PanelPilot 是一个面向移动端的开源 1Panel 管理客户端，使用 Flutter 编写，通过 1Panel 官方公开的 HTTP / WebSocket API 与面板通信。

> **声明**：本项目是独立的第三方开源项目，与 FIT2CLOUD 飞致云及 1Panel 官方无任何关联，未获得官方背书，也不包含 1Panel 的源代码、前端资源、Logo 或商标素材。"1Panel" 仅用于客观说明本客户端所兼容的面板软件。项目名称与图标均为独立设计。

## 已实现功能（最小可用版）

- 面板配置：保存面板地址与 API Key，自动测试连接
- HMAC-SHA256 请求签名（`1Panel-Token` / `1Panel-Timestamp` / `1Panel-Signature-Version`）
- 概览仪表盘：CPU、内存、交换分区、负载、运行时间、网络与磁盘 I/O、磁盘用量、资源计数，5 秒自动刷新
- 系统监控图表：CPU/内存、系统负载、网络上下行、磁盘读写曲线，支持 1 小时/6 小时/24 小时/7 天切换，每 30 秒自动刷新（可关闭）
- 网站：列表、搜索、类型筛选、启动/停止、删除、详情与访问/错误日志
- 容器：列表、搜索、状态筛选、启动/停止/重启/删除、详情与最近日志
- 文件：目录浏览、当前目录搜索、新建文件/文件夹、重命名、删除、文本查看与编辑保存、多文件上传、文件下载（保存到系统 Download 目录）、回收站列表/还原/清空
- 应用商店：应用列表与搜索、应用详情与版本选择、默认参数安装、已安装应用启停/重启/升级/删除
- 计划任务：列表与搜索、新建/编辑 Shell 任务（Cron 表达式）、启用/禁用、立即执行、删除、执行记录与日志查看
- 数据库：MySQL/MariaDB、PostgreSQL 实例切换，数据库列表、新建、修改密码、删除
- 防火墙：状态查看与启停、规则列表、添加端口/端口段（如 8000-8010）/多端口规则、IPv4/IPv6/自动地址族、来源 IP、删除自建规则
- 用户与权限：当前账号信息、修改用户名与密码、资源分组（网站/脚本/命令/主机/计划任务）增删改
- 主机 SSH：主机列表、添加/编辑/删除（密码/私钥/免密）、连接测试、SSH WebSocket 终端
- 备份管理：备份账号列表、本地备份目录、备份记录按类型筛选、获取下载地址、删除记录
- 运行环境：PHP/Node/Java/Go/Python/.NET 列表与类型筛选、启动/停止/重启、状态同步、删除、详情
- Node 模块：Node 运行环境的模块列表、安装（npm/yarn）、更新、卸载
- PHP 扩展：已加载扩展、可安装扩展搜索、安装与卸载
- Supervisor：服务状态与启停、进程列表、新建/编辑/删除、启动/停止/重启、标准输出与错误日志
- SSH 配置：SSH 服务启停/重启/开机自启、端口、Root 登录方式、密码/密钥登录、UseDNS、监听地址
- SSH 密钥与日志：密钥列表、生成/导入密钥、编辑、删除、同步；登录日志按状态筛选、搜索、导出 CSV、清理
- 终端：本机终端、容器终端（WebSocket），支持会话重连、4410 自动续期、心跳、窗口大小同步、常用快捷键栏

## 使用方式

1. 在 1Panel 面板中生成 API Key：v2.2.1 及以上在左下角「用户信息 → API 接口」，旧版本在「面板设置 → API 接口」。
2. 启用 API 接口，并把手机所在网络 IP 加入白名单（如临时测试可填 `0.0.0.0/0`；注意安全风险），设置合适的 Key 有效期。
3. 打开 App，填入面板地址（例如 `http://1.2.3.4:12345`）和 API Key，点击「验证并保存」。

> HTTP 明文连接仅适合内网或测试环境，公网建议为面板配置 HTTPS 并通过域名访问。

## 技术栈

- Flutter / Dart
- `provider` 状态管理
- `http` + `crypto`（HMAC-SHA256 签名）
- `shared_preferences` 本地保存配置
- `xterm` 终端渲染

## 开发与构建

```bash
flutter pub get
flutter analyze
flutter test
flutter build apk --debug
```

APK 输出在 `build/app/outputs/flutter-apk/`。

## 接口兼容性

- 基于 1Panel v2 API（`/api/v2/...`），参考官方 API 文档与 Swagger：<https://docs.fit2cloud.com/1panel/dev_manual/api_manual>
- 终端 WebSocket 协议：`/api/v2/hosts/terminal/local`、`/hosts/terminal/ssh`、`/hosts/terminal/container`

## 许可证

本项目以 [MIT License](LICENSE) 开源。

本项目不包含任何 1Panel 源代码或资源。1Panel 本身采用 GPL-3.0 许可证，与本项目相互独立。
