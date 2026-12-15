import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';
import 'node_modules_page.dart';
import 'php_extensions_page.dart';

class RuntimesPage extends StatefulWidget {
  const RuntimesPage({super.key});

  @override
  State<RuntimesPage> createState() => _RuntimesPageState();
}

class _RuntimesPageState extends State<RuntimesPage> {
  String _type = '';
  List<RuntimeItem> _items = const [];
  bool _loading = true;
  bool _operating = false;
  String? _error;

  static const _types = [
    ('', '全部'),
    ('php', 'PHP'),
    ('node', 'Node.js'),
    ('java', 'Java'),
    ('go', 'Go'),
    ('python', 'Python'),
    ('dotnet', '.NET'),
  ];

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
      final items = await api.loadRuntimes(type: _type);
      if (!mounted) return;
      setState(() {
        _items = items;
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

  Future<void> _sync() async {
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.syncRuntimes();
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('运行环境状态已同步')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('同步失败：$e')),
      );
    }
  }

  Future<void> _operate(RuntimeItem item, String operate) async {
    final label = operate == 'up'
        ? '启动'
        : operate == 'down'
            ? '停止'
            : '重启';
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.operateRuntime(item.id, operate);
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('${item.name}：$label已提交')),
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

  Future<void> _delete(RuntimeItem item) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除运行环境'),
        content: Text(
          '确定删除「${item.name}」吗？\n'
          '会删除运行环境及其容器，代码目录和镜像默认保留。',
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
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.deleteRuntime(item.id);
      if (!mounted) return;
      setState(() => _operating = false);
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  void _showDetail(RuntimeItem item) {
    showDialog<void>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(item.name),
        content: SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisSize: MainAxisSize.min,
            children: [
              _detailRow('类型', '${item.typeLabel} ${item.version}'),
              _detailRow('状态', item.status),
              if (item.image.isNotEmpty) _detailRow('镜像', item.image),
              if (item.container.isNotEmpty)
                _detailRow('容器', item.container),
              if (item.codeDir.isNotEmpty) _detailRow('代码目录', item.codeDir),
              if (item.port.isNotEmpty) _detailRow('端口', item.port),
              if (item.remark.isNotEmpty) _detailRow('备注', item.remark),
            ],
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(),
            child: const Text('关闭'),
          ),
        ],
      ),
    );
  }

  Widget _detailRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 64,
            child: Text(
              label,
              style: const TextStyle(
                fontSize: 12,
                color: Colors.grey,
              ),
            ),
          ),
          Expanded(
            child: SelectableText(
              value,
              style: const TextStyle(fontSize: 12),
            ),
          ),
        ],
      ),
    );
  }

  Color _statusColor(BuildContext context, String status) {
    switch (status) {
      case 'Running':
        return Colors.green;
      case 'Stopped':
        return Colors.orange;
      case 'Error':
      case 'InstallErr':
      case 'UpErr':
      case 'StartErr':
        return Colors.red;
      case 'Building':
      case 'Starting':
      case 'ReCreating':
        return Colors.blue;
      default:
        return Theme.of(context).colorScheme.outline;
    }
  }

  String _statusLabel(String status) {
    switch (status) {
      case 'Running':
        return '运行中';
      case 'Stopped':
        return '已停止';
      case 'Building':
        return '构建中';
      case 'Starting':
        return '启动中';
      case 'ReCreating':
        return '重建中';
      case 'Error':
        return '异常';
      default:
        return status;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: const Text('运行环境'),
        actions: [
          IconButton(
            tooltip: '同步状态',
            onPressed: _operating ? null : _sync,
            icon: const Icon(Icons.sync),
          ),
          IconButton(
            tooltip: '刷新',
            onPressed: _loading ? null : _load,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      body: Column(
        children: [
          SizedBox(
            height: 46,
            child: ListView(
              scrollDirection: Axis.horizontal,
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
              children: [
                for (final entry in _types)
                  Padding(
                    padding: const EdgeInsets.only(right: 8),
                    child: ChoiceChip(
                      label: Text(entry.$2),
                      selected: _type == entry.$1,
                      onSelected: (_) {
                        setState(() => _type = entry.$1);
                        _load();
                      },
                    ),
                  ),
              ],
            ),
          ),
          if (_operating) const LinearProgressIndicator(minHeight: 2),
          Expanded(
            child: _loading && _items.isEmpty
                ? const Center(child: CircularProgressIndicator())
                : _error != null && _items.isEmpty
                    ? ErrorView(message: _error!, onRetry: _load)
                    : RefreshIndicator(
                        onRefresh: _load,
                        child: _items.isEmpty
                            ? ListView(
                                physics: const AlwaysScrollableScrollPhysics(),
                                children: [
                                  SizedBox(
                                    height: MediaQuery.of(context).size.height *
                                        0.5,
                                    child: Center(
                                      child: Text(
                                        '还没有运行环境',
                                        style: theme.textTheme.bodyMedium
                                            ?.copyWith(
                                          color: theme
                                              .colorScheme.onSurfaceVariant,
                                        ),
                                      ),
                                    ),
                                  ),
                                ],
                              )
                            : ListView.builder(
                                physics: const AlwaysScrollableScrollPhysics(),
                                padding: const EdgeInsets.all(12),
                                itemCount: _items.length,
                                itemBuilder: (context, index) {
                                  final item = _items[index];
                                  final color =
                                      _statusColor(context, item.status);
                                  return Card(
                                    margin: const EdgeInsets.only(bottom: 10),
                                    child: InkWell(
                                      borderRadius: BorderRadius.circular(12),
                                      onTap: () => _showDetail(item),
                                      child: Padding(
                                        padding: const EdgeInsets.all(12),
                                        child: Row(
                                          crossAxisAlignment:
                                              CrossAxisAlignment.start,
                                          children: [
                                            Icon(
                                              Icons.memory,
                                              color: theme.colorScheme.primary,
                                            ),
                                            const SizedBox(width: 10),
                                            Expanded(
                                              child: Column(
                                                crossAxisAlignment:
                                                    CrossAxisAlignment.start,
                                                children: [
                                                  Text(
                                                    item.name,
                                                    style: theme
                                                        .textTheme.titleSmall
                                                        ?.copyWith(
                                                      fontWeight:
                                                          FontWeight.w600,
                                                    ),
                                                  ),
                                                  const SizedBox(height: 3),
                                                  Text(
                                                    [
                                                      item.typeLabel,
                                                      if (item.version.isNotEmpty)
                                                        item.version,
                                                      if (item.port.isNotEmpty)
                                                        '端口 ${item.port}',
                                                    ].join(' · '),
                                                    style: theme
                                                        .textTheme.bodySmall,
                                                  ),
                                                  if (item.codeDir.isNotEmpty)
                                                    Text(
                                                      item.codeDir,
                                                      maxLines: 1,
                                                      overflow:
                                                          TextOverflow.ellipsis,
                                                      style: theme
                                                          .textTheme.bodySmall
                                                          ?.copyWith(
                                                        color: theme
                                                            .colorScheme
                                                            .onSurfaceVariant,
                                                      ),
                                                    ),
                                                  if (item.remark.isNotEmpty)
                                                    Text(
                                                      item.remark,
                                                      maxLines: 2,
                                                      overflow:
                                                          TextOverflow.ellipsis,
                                                      style: theme
                                                          .textTheme.bodySmall
                                                          ?.copyWith(
                                                        color: theme
                                                            .colorScheme
                                                            .onSurfaceVariant,
                                                      ),
                                                    ),
                                                ],
                                              ),
                                            ),
                                            Column(
                                              crossAxisAlignment:
                                                  CrossAxisAlignment.end,
                                              children: [
                                                Container(
                                                  padding: const EdgeInsets
                                                      .symmetric(
                                                    horizontal: 8,
                                                    vertical: 2,
                                                  ),
                                                  decoration: BoxDecoration(
                                                    color: color.withValues(
                                                        alpha: 0.15),
                                                    borderRadius:
                                                        BorderRadius.circular(
                                                            20),
                                                  ),
                                                  child: Text(
                                                    _statusLabel(item.status),
                                                    style: theme
                                                        .textTheme.labelSmall
                                                        ?.copyWith(color: color),
                                                  ),
                                                ),
                                                PopupMenuButton<String>(
                                                  icon: const Icon(
                                                      Icons.more_vert,
                                                      size: 20),
                                                  onSelected: (value) {
                                                    switch (value) {
                                                      case 'up':
                                                      case 'down':
                                                        _operate(item, value);
                                                        break;
                                                      case 'restart':
                                                        _operate(
                                                            item, 'restart');
                                                        break;
                                                      case 'modules':
                                                        Navigator.of(context)
                                                            .push(
                                                          MaterialPageRoute(
                                                            builder: (_) =>
                                                                NodeModulesPage(
                                                              runtime: item,
                                                            ),
                                                          ),
                                                        );
                                                        break;
                                                      case 'extensions':
                                                        Navigator.of(context)
                                                            .push(
                                                          MaterialPageRoute(
                                                            builder: (_) =>
                                                                PhpExtensionsPage(
                                                              runtime: item,
                                                            ),
                                                          ),
                                                        );
                                                        break;
                                                      case 'delete':
                                                        _delete(item);
                                                        break;
                                                    }
                                                  },
                                                  itemBuilder: (context) => [
                                                    if (item.isRunning)
                                                      const PopupMenuItem(
                                                        value: 'down',
                                                        child: Text('停止'),
                                                      )
                                                    else
                                                      const PopupMenuItem(
                                                        value: 'up',
                                                        child: Text('启动'),
                                                      ),
                                                    const PopupMenuItem(
                                                      value: 'restart',
                                                      child: Text('重启'),
                                                    ),
                                                    if (item.type == 'node')
                                                      const PopupMenuItem(
                                                        value: 'modules',
                                                        child: Text('Node 模块'),
                                                      ),
                                                    if (item.type == 'php')
                                                      const PopupMenuItem(
                                                        value: 'extensions',
                                                        child: Text('PHP 扩展'),
                                                      ),
                                                    const PopupMenuItem(
                                                      value: 'delete',
                                                      child: Text('删除'),
                                                    ),
                                                  ],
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
          ),
        ],
      ),
    );
  }
}
