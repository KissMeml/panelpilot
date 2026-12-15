import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';
import 'terminal_page.dart';

class HostsPage extends StatefulWidget {
  const HostsPage({super.key});

  @override
  State<HostsPage> createState() => _HostsPageState();
}

class _HostsPageState extends State<HostsPage> {
  List<HostItem> _hosts = const [];
  bool _loading = true;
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
      final hosts = await api.loadHosts();
      if (!mounted) return;
      setState(() {
        _hosts = hosts;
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

  Future<void> _edit([HostItem? host]) async {
    final changed = await Navigator.of(context).push<bool>(
      MaterialPageRoute(
        builder: (_) => HostEditPage(host: host),
      ),
    );
    if (changed == true && mounted) _load();
  }

  Future<void> _test(HostItem host) async {
    try {
      final api = context.read<AppState>().api!;
      await api.testHostById(host.id);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('${host.name}：连接成功')),
      );
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('连接失败：$e')),
      );
    }
  }

  Future<void> _delete(HostItem host) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除主机'),
        content: Text('确定删除主机「${host.name}」吗？'),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('删除'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
    try {
      final api = context.read<AppState>().api!;
      await api.deleteHosts([host.id]);
      if (!mounted) return;
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  void _openTerminal(HostItem host) {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (_) => TerminalPage.ssh(
          hostId: host.id,
          title: '${host.name} · SSH',
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: const Text('主机 SSH'),
        actions: [
          IconButton(
            tooltip: '刷新',
            onPressed: _load,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () => _edit(),
        tooltip: '添加主机',
        child: const Icon(Icons.add),
      ),
      body: _loading && _hosts.isEmpty
          ? const Center(child: CircularProgressIndicator())
          : _error != null && _hosts.isEmpty
              ? ErrorView(message: _error!, onRetry: _load)
              : RefreshIndicator(
                  onRefresh: _load,
                  child: _hosts.isEmpty
                      ? ListView(
                          physics: const AlwaysScrollableScrollPhysics(),
                          children: [
                            SizedBox(
                              height: MediaQuery.of(context).size.height * 0.5,
                              child: Center(
                                child: Text(
                                  '还没有保存的主机',
                                  style: theme.textTheme.bodyMedium?.copyWith(
                                    color: theme.colorScheme.onSurfaceVariant,
                                  ),
                                ),
                              ),
                            ),
                          ],
                        )
                      : ListView.builder(
                          physics: const AlwaysScrollableScrollPhysics(),
                          padding: const EdgeInsets.fromLTRB(12, 8, 12, 88),
                          itemCount: _hosts.length,
                          itemBuilder: (context, index) {
                            final host = _hosts[index];
                            return Card(
                              margin: const EdgeInsets.only(bottom: 10),
                              child: InkWell(
                                borderRadius: BorderRadius.circular(12),
                                onTap: () => _openTerminal(host),
                                child: Padding(
                                  padding: const EdgeInsets.all(12),
                                  child: Row(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      Icon(
                                        Icons.dns_outlined,
                                        color: theme.colorScheme.primary,
                                      ),
                                      const SizedBox(width: 10),
                                      Expanded(
                                        child: Column(
                                          crossAxisAlignment:
                                              CrossAxisAlignment.start,
                                          children: [
                                            Text(
                                              host.name,
                                              style: theme.textTheme.titleSmall
                                                  ?.copyWith(
                                                fontWeight: FontWeight.w600,
                                              ),
                                            ),
                                            const SizedBox(height: 3),
                                            Text(
                                              '${host.user}@${host.addr}:${host.port}',
                                              style:
                                                  theme.textTheme.bodySmall,
                                            ),
                                            Text(
                                              host.authMode == 'key'
                                                  ? '密钥认证'
                                                  : host.authMode ==
                                                          'passwordless'
                                                      ? '免密登录'
                                                      : '密码认证',
                                              style: theme.textTheme.bodySmall
                                                  ?.copyWith(
                                                color: theme.colorScheme
                                                    .onSurfaceVariant,
                                              ),
                                            ),
                                            if (host.description.isNotEmpty)
                                              Text(
                                                host.description,
                                                maxLines: 2,
                                                overflow:
                                                    TextOverflow.ellipsis,
                                                style: theme
                                                    .textTheme.bodySmall
                                                    ?.copyWith(
                                                  color: theme.colorScheme
                                                      .onSurfaceVariant,
                                                ),
                                              ),
                                          ],
                                        ),
                                      ),
                                      PopupMenuButton<String>(
                                        icon: const Icon(Icons.more_vert,
                                            size: 20),
                                        onSelected: (value) {
                                          switch (value) {
                                            case 'terminal':
                                              _openTerminal(host);
                                              break;
                                            case 'test':
                                              _test(host);
                                              break;
                                            case 'edit':
                                              _edit(host);
                                              break;
                                            case 'delete':
                                              _delete(host);
                                              break;
                                          }
                                        },
                                        itemBuilder: (context) => const [
                                          PopupMenuItem(
                                            value: 'terminal',
                                            child: Text('打开终端'),
                                          ),
                                          PopupMenuItem(
                                            value: 'test',
                                            child: Text('测试连接'),
                                          ),
                                          PopupMenuItem(
                                            value: 'edit',
                                            child: Text('编辑'),
                                          ),
                                          PopupMenuItem(
                                            value: 'delete',
                                            child: Text('删除'),
                                          ),
                                        ],
                                      ),
                                    ],
                                  ),
                                ),
                              ),
                            );
                          },
                        ),
                ),
    );
  }
}

class HostEditPage extends StatefulWidget {
  final HostItem? host;

  const HostEditPage({super.key, this.host});

  @override
  State<HostEditPage> createState() => _HostEditPageState();
}

class _HostEditPageState extends State<HostEditPage> {
  late final TextEditingController _nameController;
  late final TextEditingController _addrController;
  late final TextEditingController _portController;
  late final TextEditingController _userController;
  late final TextEditingController _passwordController;
  late final TextEditingController _keyController;
  late final TextEditingController _passPhraseController;
  late final TextEditingController _descriptionController;
  String _authMode = 'password';
  bool _rememberPassword = true;
  bool _saving = false;
  bool _testing = false;
  String? _error;

  bool get _isEdit => widget.host != null;

  @override
  void initState() {
    super.initState();
    final host = widget.host;
    _nameController = TextEditingController(text: host?.name ?? '');
    _addrController = TextEditingController(text: host?.addr ?? '');
    _portController = TextEditingController(
      text: (host?.port ?? 22).toString(),
    );
    _userController = TextEditingController(text: host?.user ?? 'root');
    _passwordController = TextEditingController(text: host?.password ?? '');
    _keyController = TextEditingController(text: host?.privateKey ?? '');
    _passPhraseController =
        TextEditingController(text: host?.passPhrase ?? '');
    _descriptionController =
        TextEditingController(text: host?.description ?? '');
    _authMode = host?.authMode.isNotEmpty == true
        ? host!.authMode
        : 'password';
    _rememberPassword = host?.rememberPassword ?? true;
  }

  @override
  void dispose() {
    _nameController.dispose();
    _addrController.dispose();
    _portController.dispose();
    _userController.dispose();
    _passwordController.dispose();
    _keyController.dispose();
    _passPhraseController.dispose();
    _descriptionController.dispose();
    super.dispose();
  }

  int? _port() {
    final value = int.tryParse(_portController.text.trim());
    if (value == null || value < 1 || value > 65535) return null;
    return value;
  }

  bool _validate() {
    if (_nameController.text.trim().isEmpty ||
        _addrController.text.trim().isEmpty ||
        _userController.text.trim().isEmpty ||
        _port() == null) {
      setState(() => _error = '名称、地址、端口和用户名不能为空，端口需在 1-65535');
      return false;
    }
    if (_authMode == 'password' &&
        _passwordController.text.isEmpty &&
        !_isEdit) {
      setState(() => _error = '密码认证需要填写密码');
      return false;
    }
    if (_authMode == 'key' && _keyController.text.trim().isEmpty) {
      setState(() => _error = '密钥认证需要填写私钥');
      return false;
    }
    return true;
  }

  Future<void> _test() async {
    if (!_validate()) return;
    setState(() {
      _testing = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api!;
      await api.testHostByInfo(
        addr: _addrController.text.trim(),
        port: _port()!,
        user: _userController.text.trim(),
        authMode: _authMode,
        password: _passwordController.text,
        privateKey: _keyController.text,
        passPhrase: _passPhraseController.text,
      );
      if (!mounted) return;
      setState(() => _testing = false);
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('连接成功')),
      );
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _testing = false;
        _error = e.toString();
      });
    }
  }

  Future<void> _save() async {
    if (!_validate()) return;
    setState(() {
      _saving = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api!;
      await api.saveHost(
        id: widget.host?.id,
        name: _nameController.text.trim(),
        addr: _addrController.text.trim(),
        port: _port()!,
        user: _userController.text.trim(),
        authMode: _authMode,
        password: _passwordController.text,
        privateKey: _keyController.text,
        passPhrase: _passPhraseController.text,
        rememberPassword: _rememberPassword,
        description: _descriptionController.text.trim(),
      );
      if (!mounted) return;
      Navigator.of(context).pop(true);
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _saving = false;
        _error = e.toString();
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: Text(_isEdit ? '编辑主机' : '添加主机'),
        actions: [
          TextButton.icon(
            onPressed: (_saving || _testing) ? null : _test,
            icon: _testing
                ? const SizedBox(
                    width: 14,
                    height: 14,
                    child: CircularProgressIndicator(strokeWidth: 2),
                  )
                : const Icon(Icons.wifi_tethering, size: 18),
            label: const Text('测试'),
          ),
          TextButton(
            onPressed: _saving ? null : _save,
            child: Text(_saving ? '保存中…' : '保存'),
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.all(12),
        children: [
          TextField(
            controller: _nameController,
            decoration: const InputDecoration(
              labelText: '主机名称',
              border: OutlineInputBorder(),
            ),
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                flex: 3,
                child: TextField(
                  controller: _addrController,
                  decoration: const InputDecoration(
                    labelText: '地址',
                    hintText: 'IP 或域名',
                    border: OutlineInputBorder(),
                  ),
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: TextField(
                  controller: _portController,
                  keyboardType: TextInputType.number,
                  decoration: const InputDecoration(
                    labelText: '端口',
                    border: OutlineInputBorder(),
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          TextField(
            controller: _userController,
            decoration: const InputDecoration(
              labelText: '用户名',
              border: OutlineInputBorder(),
            ),
          ),
          const SizedBox(height: 12),
          DropdownButtonFormField<String>(
            initialValue: _authMode,
            decoration: const InputDecoration(
              labelText: '认证方式',
              border: OutlineInputBorder(),
              isDense: true,
            ),
            items: const [
              DropdownMenuItem(value: 'password', child: Text('密码')),
              DropdownMenuItem(value: 'key', child: Text('私钥')),
              DropdownMenuItem(value: 'passwordless', child: Text('免密')),
            ],
            onChanged: (value) {
              if (value != null) setState(() => _authMode = value);
            },
          ),
          const SizedBox(height: 12),
          if (_authMode == 'password')
            TextField(
              controller: _passwordController,
              obscureText: true,
              decoration: InputDecoration(
                labelText: '密码',
                helperText: _isEdit ? '留空表示不修改原密码（视面板版本而定）' : null,
                border: const OutlineInputBorder(),
              ),
            ),
          if (_authMode == 'key') ...[
            TextField(
              controller: _keyController,
              maxLines: 6,
              minLines: 4,
              style: const TextStyle(fontFamily: 'monospace', fontSize: 12),
              decoration: const InputDecoration(
                labelText: '私钥（PEM）',
                alignLabelWithHint: true,
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: _passPhraseController,
              obscureText: true,
              decoration: const InputDecoration(
                labelText: '私钥口令（可选）',
                border: OutlineInputBorder(),
              ),
            ),
          ],
          if (_authMode == 'password') ...[
            const SizedBox(height: 4),
            SwitchListTile(
              contentPadding: EdgeInsets.zero,
              title: const Text('记住密码'),
              value: _rememberPassword,
              onChanged: (value) =>
                  setState(() => _rememberPassword = value),
            ),
          ],
          const SizedBox(height: 4),
          TextField(
            controller: _descriptionController,
            decoration: const InputDecoration(
              labelText: '备注（可选）',
              border: OutlineInputBorder(),
            ),
          ),
          if (_error != null) ...[
            const SizedBox(height: 12),
            Container(
              padding: const EdgeInsets.all(12),
              decoration: BoxDecoration(
                color: theme.colorScheme.errorContainer,
                borderRadius: BorderRadius.circular(8),
              ),
              child: Text(
                _error!,
                style: TextStyle(color: theme.colorScheme.onErrorContainer),
              ),
            ),
          ],
        ],
      ),
    );
  }
}
