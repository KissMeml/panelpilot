import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';
import 'ssh_keys_logs_page.dart';

class SshConfigPage extends StatefulWidget {
  const SshConfigPage({super.key});

  @override
  State<SshConfigPage> createState() => _SshConfigPageState();
}

class _SshConfigPageState extends State<SshConfigPage> {
  SshInfo? _info;
  bool _loading = true;
  bool _operating = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final info = await api.loadSshInfo();
      if (!mounted) return;
      setState(() {
        _info = info;
        _loading = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _error = e.toString();
        _loading = false;
      });
    }
  }

  Future<void> _operate(String operation) async {
    final label = operation == 'start'
        ? '启动'
        : operation == 'stop'
            ? '停止'
            : operation == 'restart'
                ? '重启'
                : operation == 'enable'
                    ? '开启自启'
                    : '关闭自启';
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.operateSsh(operation);
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('$label已提交')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('$label失败：$e')),
      );
    }
  }

  Future<bool> _confirm(String title, String content) async {
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(title),
        content: Text(content),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('确定'),
          ),
        ],
      ),
    );
    return result == true;
  }

  Future<void> _update(
    String key,
    String value, {
    required String title,
    required String content,
  }) async {
    if (!await _confirm(title, content) || !mounted) return;
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.updateSshSetting(key, value);
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('配置已更新')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('更新失败：$e')),
      );
    }
  }

  Future<void> _editPort() async {
    final info = _info;
    if (info == null) return;
    final controller = TextEditingController(text: info.port);
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('修改 SSH 端口'),
        content: TextField(
          controller: controller,
          keyboardType: TextInputType.number,
          decoration: const InputDecoration(
            labelText: '端口',
            helperText: '多个端口可用逗号分隔，范围 1-65535',
            border: OutlineInputBorder(),
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('保存'),
          ),
        ],
      ),
    );
    final value = controller.text.trim();
    controller.dispose();
    if (result != true || !mounted) return;
    if (value.isEmpty) return;
    for (final part in value.split(',')) {
      final port = int.tryParse(part.trim());
      if (port == null || port < 1 || port > 65535) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('端口需为 1-65535 的数字')),
        );
        return;
      }
    }
    await _update(
      'Port',
      value,
      title: '修改 SSH 端口',
      content: '修改后需要用新端口重新连接 SSH，并确认防火墙已放行新端口。确定继续吗？',
    );
  }

  Future<void> _editRootLogin() async {
    final info = _info;
    if (info == null) return;
    const options = [
      ('yes', '允许 root 密码和密钥登录'),
      ('no', '禁止 root 登录'),
      ('without-password', '仅允许 root 使用密钥登录'),
      ('forced-commands-only', '仅允许 root 执行指定命令'),
    ];
    final value = await showDialog<String>(
      context: context,
      builder: (context) => SimpleDialog(
        title: const Text('Root 登录方式'),
        children: [
          RadioGroup<String>(
            groupValue: info.permitRootLogin,
            onChanged: (value) => Navigator.of(context).pop(value),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                for (final option in options)
                  RadioListTile<String>(
                    value: option.$1,
                    title: Text(option.$2),
                  ),
              ],
            ),
          ),
        ],
      ),
    );
    if (value == null || value == info.permitRootLogin || !mounted) return;
    await _update(
      'PermitRootLogin',
      value,
      title: '修改 root 登录方式',
      content: '确定将 PermitRootLogin 设置为 $value 吗？',
    );
  }

  Future<void> _toggleSetting(
    String key,
    String current,
    bool value,
    String title,
  ) async {
    final newValue = value ? 'yes' : 'no';
    if (newValue == current) return;
    await _update(
      key,
      newValue,
      title: title,
      content: '确定将 $key 设置为 $newValue 吗？更改后可能影响后续 SSH 登录方式。',
    );
  }

  String _rootLoginLabel(String value) {
    switch (value) {
      case 'yes':
        return '允许';
      case 'no':
        return '禁止';
      case 'without-password':
        return '仅密钥';
      case 'forced-commands-only':
        return '仅指定命令';
      default:
        return value.isEmpty ? '-' : value;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final info = _info;
    return Scaffold(
      appBar: AppBar(
        title: const Text('SSH 配置'),
        actions: [
          IconButton(
            tooltip: 'SSH 密钥与登录日志',
            onPressed: () {
              Navigator.of(context).push(
                MaterialPageRoute(
                  builder: (_) => const SshKeysLogsPage(),
                ),
              );
            },
            icon: const Icon(Icons.key),
          ),
          IconButton(
            tooltip: '刷新',
            onPressed: _loading ? null : _load,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      body: _loading && info == null
          ? const Center(child: CircularProgressIndicator())
          : _error != null && info == null
              ? ErrorView(message: _error!, onRetry: _load)
              : RefreshIndicator(
                  onRefresh: _load,
                  child: ListView(
                    physics: const AlwaysScrollableScrollPhysics(),
                    padding: const EdgeInsets.all(12),
                    children: [
                      if (_operating)
                        const Padding(
                          padding: EdgeInsets.only(bottom: 8),
                          child: LinearProgressIndicator(),
                        ),
                      if (info != null) ...[
                        Card(
                          margin: const EdgeInsets.only(bottom: 12),
                          child: Padding(
                            padding: const EdgeInsets.all(12),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  children: [
                                    Icon(
                                      Icons.terminal,
                                      color: info.isActive
                                          ? Colors.green
                                          : theme.colorScheme.outline,
                                    ),
                                    const SizedBox(width: 10),
                                    Expanded(
                                      child: Column(
                                        crossAxisAlignment:
                                            CrossAxisAlignment.start,
                                        children: [
                                          Text(
                                            info.isActive
                                                ? 'SSH 服务运行中'
                                                : 'SSH 服务未运行',
                                            style: theme.textTheme.titleSmall
                                                ?.copyWith(
                                              fontWeight: FontWeight.w600,
                                            ),
                                          ),
                                          if (info.currentUser.isNotEmpty)
                                            Text(
                                              '当前用户 ${info.currentUser}',
                                              style: theme.textTheme.bodySmall
                                                  ?.copyWith(
                                                color: theme.colorScheme
                                                    .onSurfaceVariant,
                                              ),
                                            ),
                                        ],
                                      ),
                                    ),
                                  ],
                                ),
                                if (info.message.isNotEmpty) ...[
                                  const SizedBox(height: 6),
                                  Text(
                                    info.message,
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: theme.colorScheme.error,
                                    ),
                                  ),
                                ],
                                const SizedBox(height: 10),
                                Wrap(
                                  spacing: 8,
                                  runSpacing: 8,
                                  children: [
                                    FilledButton.icon(
                                      onPressed: _operating
                                          ? null
                                          : () => _operate(
                                              info.isActive
                                                  ? 'stop'
                                                  : 'start',
                                            ),
                                      icon: Icon(
                                        info.isActive
                                            ? Icons.stop
                                            : Icons.play_arrow,
                                      ),
                                      label: Text(
                                        info.isActive ? '停止' : '启动',
                                      ),
                                    ),
                                    OutlinedButton.icon(
                                      onPressed: _operating
                                          ? null
                                          : () => _operate('restart'),
                                      icon: const Icon(Icons.restart_alt),
                                      label: const Text('重启'),
                                    ),
                                  ],
                                ),
                              ],
                            ),
                          ),
                        ),
                        Card(
                          margin: const EdgeInsets.only(bottom: 12),
                          child: SwitchListTile(
                            secondary: const Icon(Icons.power_settings_new),
                            title: const Text('开机自启'),
                            subtitle: const Text('系统启动时自动启动 SSH 服务'),
                            value: info.autoStart,
                            onChanged: _operating
                                ? null
                                : (value) =>
                                    _operate(value ? 'enable' : 'disable'),
                          ),
                        ),
                        Card(
                          margin: EdgeInsets.zero,
                          child: Column(
                            children: [
                              ListTile(
                                leading: const Icon(Icons.settings_ethernet),
                                title: const Text('端口'),
                                subtitle: const Text('修改后需要重新连接 SSH'),
                                trailing: Row(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    Text(info.port),
                                    const SizedBox(width: 4),
                                    const Icon(Icons.chevron_right),
                                  ],
                                ),
                                onTap: _operating ? null : _editPort,
                              ),
                              const Divider(height: 1),
                              ListTile(
                                leading: const Icon(Icons.admin_panel_settings_outlined),
                                title: const Text('Root 登录'),
                                trailing: Row(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    Text(
                                      _rootLoginLabel(info.permitRootLogin),
                                    ),
                                    const SizedBox(width: 4),
                                    const Icon(Icons.chevron_right),
                                  ],
                                ),
                                onTap: _operating ? null : _editRootLogin,
                              ),
                              const Divider(height: 1),
                              SwitchListTile(
                                secondary: const Icon(Icons.password),
                                title: const Text('密码登录'),
                                subtitle: const Text('PasswordAuthentication'),
                                value: info.passwordAuthentication == 'yes',
                                onChanged: _operating
                                    ? null
                                    : (value) => _toggleSetting(
                                          'PasswordAuthentication',
                                          info.passwordAuthentication,
                                          value,
                                          '密码登录',
                                        ),
                              ),
                              const Divider(height: 1),
                              SwitchListTile(
                                secondary: const Icon(Icons.key),
                                title: const Text('密钥登录'),
                                subtitle: const Text('PubkeyAuthentication'),
                                value: info.pubkeyAuthentication == 'yes',
                                onChanged: _operating
                                    ? null
                                    : (value) => _toggleSetting(
                                          'PubkeyAuthentication',
                                          info.pubkeyAuthentication,
                                          value,
                                          '密钥登录',
                                        ),
                              ),
                              const Divider(height: 1),
                              SwitchListTile(
                                secondary: const Icon(Icons.dns_outlined),
                                title: const Text('反向 DNS 解析'),
                                subtitle: const Text('UseDNS'),
                                value: info.useDNS == 'yes',
                                onChanged: _operating
                                    ? null
                                    : (value) => _toggleSetting(
                                          'UseDNS',
                                          info.useDNS,
                                          value,
                                          'UseDNS',
                                        ),
                              ),
                              if (info.listenAddress.isNotEmpty) ...[
                                const Divider(height: 1),
                                ListTile(
                                  leading: const Icon(Icons.lan_outlined),
                                  title: const Text('监听地址'),
                                  subtitle: Text(info.listenAddress),
                                ),
                              ],
                            ],
                          ),
                        ),
                        const SizedBox(height: 12),
                        Padding(
                          padding: const EdgeInsets.symmetric(horizontal: 8),
                          child: Text(
                            '提示：修改端口或关闭密码登录前，请确认已有可用的密钥登录方式；'
                            '修改端口后记得在防火墙放行新端口。',
                            style: theme.textTheme.bodySmall?.copyWith(
                              color: theme.colorScheme.onSurfaceVariant,
                            ),
                          ),
                        ),
                      ],
                    ],
                  ),
                ),
    );
  }
}
