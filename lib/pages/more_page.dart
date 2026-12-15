import 'package:material_ui/material_ui.dart';

import '../ui/widgets.dart';
import 'account_page.dart';
import 'app_store_page.dart';
import 'backups_page.dart';
import 'cronjobs_page.dart';
import 'databases_page.dart';
import 'firewall_page.dart';
import 'hosts_page.dart';
import 'monitor_page.dart';
import 'runtimes_page.dart';
import 'settings_page.dart';
import 'ssh_config_page.dart';
import 'supervisor_page.dart';
import 'terminal_page.dart';

class MorePage extends StatelessWidget {
  const MorePage({super.key});

  void _push(BuildContext context, Widget page) {
    Navigator.of(context).push(
      MaterialPageRoute(builder: (_) => page),
    );
  }

  Widget _tile({
    required BuildContext context,
    required IconData icon,
    required String title,
    required String subtitle,
    required VoidCallback onTap,
    bool gradient = false,
  }) {
    final theme = Theme.of(context);
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(20),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
        child: Row(
          children: [
            MiuixIconBadge(icon: icon, size: 42, gradient: gradient),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    title,
                    style: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                      fontSize: 15,
                    ),
                  ),
                  const SizedBox(height: 2),
                  Text(
                    subtitle,
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: MiuixColors.inkSoft,
                    ),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ],
              ),
            ),
            const Icon(
              Icons.chevron_right_rounded,
              color: MiuixColors.inkSoft,
              size: 22,
            ),
          ],
        ),
      ),
    );
  }

  Widget _group(BuildContext context, List<Widget> tiles) {
    final children = <Widget>[];
    for (var i = 0; i < tiles.length; i++) {
      children.add(tiles[i]);
      if (i != tiles.length - 1) {
        children.add(
          const Padding(
            padding: EdgeInsets.only(left: 66, right: 12),
            child: Divider(height: 1),
          ),
        );
      }
    }
    return MiuixCard(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Column(children: children),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 4, 16, 24),
      children: [
        MiuixGlass(
          padding: const EdgeInsets.all(18),
          borderRadius: BorderRadius.circular(28),
          gradient: const LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xFF4C8DFF), Color(0xFF2F6BEB), Color(0xFF2358D8)],
          ),
          child: Row(
            children: [
              Container(
                width: 52,
                height: 52,
                decoration: BoxDecoration(
                  color: Colors.white.withValues(alpha: 0.2),
                  borderRadius: BorderRadius.circular(18),
                  border: Border.all(
                    color: Colors.white.withValues(alpha: 0.45),
                  ),
                ),
                child: const Icon(
                  Icons.auto_awesome_rounded,
                  color: Colors.white,
                  size: 28,
                ),
              ),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text(
                      'PanelPilot',
                      style: TextStyle(
                        color: Colors.white,
                        fontSize: 19,
                        fontWeight: FontWeight.w800,
                        letterSpacing: 0.2,
                      ),
                    ),
                    const SizedBox(height: 3),
                    Text(
                      '1Panel 移动管理台 · 非官方开源客户端',
                      style: TextStyle(
                        color: Colors.white.withValues(alpha: 0.86),
                        fontSize: 12,
                      ),
                    ),
                  ],
                ),
              ),
              const Icon(
                Icons.blur_on_rounded,
                color: Colors.white,
                size: 26,
              ),
            ],
          ),
        ),
        const SizedBox(height: 18),
        const MiuixSectionTitle(title: '常用'),
        _group(context, [
          _tile(
            context: context,
            icon: Icons.apps_rounded,
            title: '应用商店',
            subtitle: '浏览、安装和管理应用',
            gradient: true,
            onTap: () => _push(
              context,
              Scaffold(
                appBar: AppBar(title: const Text('应用商店')),
                body: const SafeArea(child: AppStorePage()),
              ),
            ),
          ),
          _tile(
            context: context,
            icon: Icons.storage_rounded,
            title: '数据库',
            subtitle: 'MySQL / PostgreSQL 数据库管理',
            onTap: () => _push(context, const DatabasesPage()),
          ),
          _tile(
            context: context,
            icon: Icons.memory_rounded,
            title: '运行环境',
            subtitle: 'PHP / Node / Java / Go / Python / .NET',
            onTap: () => _push(context, const RuntimesPage()),
          ),
          _tile(
            context: context,
            icon: Icons.show_chart_rounded,
            title: '系统监控',
            subtitle: 'CPU、内存、网络、磁盘 I/O 曲线',
            onTap: () => _push(context, const MonitorPage()),
          ),
        ]),
        const SizedBox(height: 18),
        const MiuixSectionTitle(title: '运维与安全'),
        _group(context, [
          _tile(
            context: context,
            icon: Icons.settings_suggest_rounded,
            title: 'Supervisor 进程',
            subtitle: '进程守护配置、启停与日志',
            onTap: () => _push(context, const SupervisorPage()),
          ),
          _tile(
            context: context,
            icon: Icons.schedule_rounded,
            title: '计划任务',
            subtitle: 'Shell 脚本、启停、执行记录',
            onTap: () => _push(context, const CronjobsPage()),
          ),
          _tile(
            context: context,
            icon: Icons.backup_rounded,
            title: '备份管理',
            subtitle: '备份账号与备份记录',
            onTap: () => _push(context, const BackupsPage()),
          ),
          _tile(
            context: context,
            icon: Icons.security_rounded,
            title: '防火墙',
            subtitle: '状态开关与端口规则',
            onTap: () => _push(context, const FirewallPage()),
          ),
          _tile(
            context: context,
            icon: Icons.terminal_rounded,
            title: 'SSH 配置',
            subtitle: 'SSH 服务启停、端口与登录方式',
            onTap: () => _push(context, const SshConfigPage()),
          ),
          _tile(
            context: context,
            icon: Icons.dns_rounded,
            title: '主机 SSH',
            subtitle: '保存主机、测试连接与 SSH 终端',
            onTap: () => _push(context, const HostsPage()),
          ),
        ]),
        const SizedBox(height: 18),
        const MiuixSectionTitle(title: '系统'),
        _group(context, [
          _tile(
            context: context,
            icon: Icons.people_alt_rounded,
            title: '用户与权限',
            subtitle: '当前账号、密码与资源分组',
            onTap: () => _push(context, const AccountPage()),
          ),
          _tile(
            context: context,
            icon: Icons.code_rounded,
            title: '本机终端',
            subtitle: '打开面板所在服务器的终端',
            onTap: () => _push(context, TerminalPage.local()),
          ),
          _tile(
            context: context,
            icon: Icons.settings_rounded,
            title: '设置',
            subtitle: '面板配置、连接测试、关于',
            onTap: () => _push(
              context,
              Scaffold(
                appBar: AppBar(title: const Text('设置')),
                body: const SafeArea(child: SettingsPage()),
              ),
            ),
          ),
        ]),
        const SizedBox(height: 24),
        Center(
          child: Text(
            'PanelPilot 1.0.0 · 独立开源项目',
            style: theme.textTheme.bodySmall?.copyWith(
              color: MiuixColors.inkSoft.withValues(alpha: 0.7),
            ),
          ),
        ),
      ],
    );
  }
}
