import 'dart:math';

import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';

class DatabasesPage extends StatefulWidget {
  const DatabasesPage({super.key});

  @override
  State<DatabasesPage> createState() => _DatabasesPageState();
}

class _DatabasesPageState extends State<DatabasesPage> {
  String _engine = 'mysql';
  List<DbConnection> _connections = const [];
  DbConnection? _selected;
  List<DatabaseEntry> _entries = const [];
  bool _loading = true;
  bool _showPasswords = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _loadConnections();
  }

  String get _engines =>
      _engine == 'postgresql' ? 'postgresql,postgresql-cluster' : 'mysql,mariadb,mysql-cluster';

  Future<void> _loadConnections() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final connections = await api.loadDbConnections(_engines);
      if (!mounted) return;
      final local = connections.where((c) => c.from == 'local').toList();
      final pool = local.isNotEmpty ? local : connections;
      final selected = pool.isNotEmpty ? pool.first : null;
      setState(() {
        _connections = connections;
        _selected = selected;
        _loading = false;
      });
      if (selected != null) {
        await _loadDatabases();
      }
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _error = e.toString();
        _loading = false;
      });
    }
  }

  Future<void> _loadDatabases() async {
    final connection = _selected;
    if (connection == null) return;
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final entries = await api.loadDatabases(
        engine: _engine,
        database: connection.database,
      );
      if (!mounted) return;
      setState(() {
        _entries = entries;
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

  String _randomPassword() {
    const chars =
        'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
    final random = Random.secure();
    return List.generate(16, (_) => chars[random.nextInt(chars.length)])
        .join();
  }

  Future<void> _create() async {
    final connection = _selected;
    if (connection == null) return;
    final nameController = TextEditingController();
    final passwordController = TextEditingController(text: _randomPassword());
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('新建 ${_engine == 'postgresql' ? 'PostgreSQL' : 'MySQL'} 数据库'),
        content: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                controller: nameController,
                decoration: const InputDecoration(
                  labelText: '数据库名',
                  border: kMiuixInputBorder,
                ),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: passwordController,
                decoration: const InputDecoration(
                  labelText: '用户密码',
                  border: kMiuixInputBorder,
                ),
              ),
              const SizedBox(height: 8),
              Text(
                '将自动创建同名用户，仅允许本地访问。',
                style: Theme.of(context).textTheme.bodySmall,
              ),
            ],
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('创建'),
          ),
        ],
      ),
    );
    final name = nameController.text.trim();
    final password = passwordController.text;
    nameController.dispose();
    passwordController.dispose();
    if (result != true || name.isEmpty || password.isEmpty || !mounted) return;
    try {
      final api = context.read<AppState>().api!;
      await api.createDatabase(
        engine: _engine,
        connection: connection,
        name: name,
        password: password,
      );
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('数据库 $name 创建成功')),
      );
      _loadDatabases();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('创建失败：$e')),
      );
    }
  }

  Future<void> _changePassword(DatabaseEntry entry) async {
    final connection = _selected;
    if (connection == null) return;
    final controller = TextEditingController(text: _randomPassword());
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('修改 ${entry.name} 的密码'),
        content: TextField(
          controller: controller,
          decoration: const InputDecoration(
            labelText: '新密码',
            border: kMiuixInputBorder,
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('修改'),
          ),
        ],
      ),
    );
    final password = controller.text;
    controller.dispose();
    if (result != true || password.isEmpty || !mounted) return;
    try {
      final api = context.read<AppState>().api!;
      await api.changeDatabasePassword(
        engine: _engine,
        connection: connection,
        id: entry.id,
        password: password,
      );
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('密码已修改')),
      );
      _loadDatabases();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('修改失败：$e')),
      );
    }
  }

  Future<void> _delete(DatabaseEntry entry) async {
    final connection = _selected;
    if (connection == null) return;
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除数据库'),
        content: Text(
          '确定删除数据库「${entry.name}」吗？\n'
          '仅删除数据库，备份文件默认保留。',
        ),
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
      await api.deleteDatabase(
        engine: _engine,
        connection: connection,
        id: entry.id,
      );
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('数据库已删除')),
      );
      _loadDatabases();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  void _copy(String label, String value) {
    if (value.isEmpty) return;
    Clipboard.setData(ClipboardData(text: value));
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text('已复制 $label')),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final connection = _selected;
    return Scaffold(
      appBar: AppBar(
        title: const Text('数据库'),
        actions: [
          IconButton(
            tooltip: _showPasswords ? '隐藏密码' : '显示密码',
            onPressed: () =>
                setState(() => _showPasswords = !_showPasswords),
            icon: Icon(
              _showPasswords ? Icons.visibility_off : Icons.visibility,
            ),
          ),
          IconButton(
            tooltip: '刷新',
            onPressed: _loadConnections,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      floatingActionButton: connection == null
          ? null
          : FloatingActionButton(
              onPressed: _create,
              tooltip: '新建数据库',
              child: const Icon(Icons.add),
            ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(12, 8, 12, 0),
            child: SegmentedButton<String>(
              showSelectedIcon: false,
              segments: const [
                ButtonSegment(value: 'mysql', label: Text('MySQL / MariaDB')),
                ButtonSegment(value: 'postgresql', label: Text('PostgreSQL')),
              ],
              selected: {_engine},
              onSelectionChanged: (value) {
                setState(() {
                  _engine = value.first;
                  _entries = const [];
                  _selected = null;
                });
                _loadConnections();
              },
            ),
          ),
          if (_connections.isNotEmpty)
            Padding(
              padding: const EdgeInsets.fromLTRB(12, 8, 12, 0),
              child: DropdownButtonFormField<DbConnection>(
                initialValue: connection,
                isExpanded: true,
                decoration: const InputDecoration(
                  labelText: '数据库实例',
                  border: kMiuixInputBorder,
                  isDense: true,
                ),
                items: _connections
                    .map(
                      (item) => DropdownMenuItem(
                        value: item,
                        child: Text(
                          '${item.database} · ${item.type}'
                          '${item.from == 'remote' ? '（远程）' : ''}',
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                    )
                    .toList(),
                onChanged: (value) {
                  setState(() => _selected = value);
                  _loadDatabases();
                },
              ),
            ),
          Expanded(
            child: _loading && _entries.isEmpty
                ? const MiuixListSkeleton()
                : _error != null && _entries.isEmpty
                    ? ErrorView(message: _error!, onRetry: _loadConnections)
                    : connection == null
                        ? Center(
                            child: Padding(
                              padding: const EdgeInsets.all(24),
                              child: Text(
                                '没有找到 ${_engine == 'postgresql' ? 'PostgreSQL' : 'MySQL'} 实例，'
                                '可以先去应用商店安装。',
                                textAlign: TextAlign.center,
                                style: theme.textTheme.bodyMedium?.copyWith(
                                  color: theme.colorScheme.onSurfaceVariant,
                                ),
                              ),
                            ),
                          )
                        : RefreshIndicator(
                            onRefresh: _loadDatabases,
                            child: _entries.isEmpty
                                ? ListView(
                                    physics:
                                        const AlwaysScrollableScrollPhysics(),
                                    children: [
                                      SizedBox(
                                        height: MediaQuery.of(context)
                                                .size
                                                .height *
                                            0.5,
                                        child: Center(
                                          child: Text(
                                            '还没有数据库',
                                            style: theme.textTheme.bodyMedium
                                                ?.copyWith(
                                              color: theme.colorScheme
                                                  .onSurfaceVariant,
                                            ),
                                          ),
                                        ),
                                      ),
                                    ],
                                  )
                                : ListView.builder(
                                    physics:
                                        const AlwaysScrollableScrollPhysics(),
                                    padding: const EdgeInsets.fromLTRB(
                                        16, 4, 16, 24),
                                    itemCount: _entries.length,
                                    itemBuilder: (context, index) {
                                      final entry = _entries[index];
                                      return Card(
                                        margin:
                                            const EdgeInsets.only(bottom: 10),
                                        child: Padding(
                                          padding: const EdgeInsets.all(12),
                                          child: Column(
                                            crossAxisAlignment:
                                                CrossAxisAlignment.start,
                                            children: [
                                              Row(
                                                children: [
                                                  const MiuixIconBadge(
                                                    icon: Icons.storage_rounded,
                                                    size: 40,
                                                  ),
                                                  const SizedBox(width: 10),
                                                  Expanded(
                                                    child: Text(
                                                      entry.name,
                                                      style: theme
                                                          .textTheme.titleSmall
                                                          ?.copyWith(
                                                        fontWeight:
                                                            FontWeight.w600,
                                                      ),
                                                    ),
                                                  ),
                                                  if (entry.from == 'remote')
                                                    Chip(
                                                      label: const Text('远程'),
                                                      visualDensity:
                                                          VisualDensity.compact,
                                                    ),
                                                  PopupMenuButton<String>(
                                                    icon: const Icon(
                                                        Icons.more_vert,
                                                        size: 20),
                                                    onSelected: (value) {
                                                      if (value ==
                                                          'password') {
                                                        _changePassword(entry);
                                                      } else {
                                                        _delete(entry);
                                                      }
                                                    },
                                                    itemBuilder: (context) =>
                                                        const [
                                                      PopupMenuItem(
                                                        value: 'password',
                                                        child: Text('修改密码'),
                                                      ),
                                                      PopupMenuItem(
                                                        value: 'delete',
                                                        child: Text('删除'),
                                                      ),
                                                    ],
                                                  ),
                                                ],
                                              ),
                                              const SizedBox(height: 4),
                                              InkWell(
                                                onTap: () => _copy(
                                                  '用户名',
                                                  entry.username,
                                                ),
                                                child: Text(
                                                  '用户：${entry.username.isEmpty ? '-' : entry.username}',
                                                  style:
                                                      theme.textTheme.bodySmall,
                                                ),
                                              ),
                                              InkWell(
                                                onTap: () => _copy(
                                                  '密码',
                                                  entry.password,
                                                ),
                                                child: Text(
                                                  '密码：${entry.password.isEmpty ? '-' : _showPasswords ? entry.password : '********'}',
                                                  style:
                                                      theme.textTheme.bodySmall,
                                                ),
                                              ),
                                              if (entry.format.isNotEmpty)
                                                Text(
                                                  '格式：${entry.format}',
                                                  style:
                                                      theme.textTheme.bodySmall,
                                                ),
                                              if (entry.description.isNotEmpty)
                                                Text(
                                                  entry.description,
                                                  style: theme.textTheme.bodySmall
                                                      ?.copyWith(
                                                    color: theme.colorScheme
                                                        .onSurfaceVariant,
                                                  ),
                                                ),
                                            ],
                                          ),
                                        ),
                                      );
                                    },
                                  ),
                          ),
          ),
        ],
      ),
    );
  }
}
