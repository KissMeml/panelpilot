import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';

class RecycleBinPage extends StatefulWidget {
  const RecycleBinPage({super.key});

  @override
  State<RecycleBinPage> createState() => _RecycleBinPageState();
}

class _RecycleBinPageState extends State<RecycleBinPage> {
  List<RecycleBinItem> _items = const [];
  String _status = '';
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
      final status = await api.loadRecycleBinStatus();
      final items = await api.loadRecycleBin();
      if (!mounted) return;
      setState(() {
        _status = status;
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

  bool get _enabled =>
      _status.toLowerCase() == 'enable' || _status.toLowerCase() == 'enabled';

  Future<void> _restore(RecycleBinItem item) async {
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.restoreRecycleItem(item);
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('已还原：${item.name}')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('还原失败：$e')),
      );
    }
  }

  Future<void> _clear() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('清空回收站'),
        content: const Text('确定永久删除回收站里的所有文件吗？此操作不可恢复。'),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('清空'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.clearRecycleBin();
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('回收站已清空')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('清空失败：$e')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: const Text('回收站'),
        actions: [
          if (_items.isNotEmpty)
            IconButton(
              tooltip: '清空回收站',
              onPressed: _operating ? null : _clear,
              icon: const Icon(Icons.delete_sweep_outlined),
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
          Padding(
            padding: const EdgeInsets.fromLTRB(12, 8, 12, 0),
            child: Row(
              children: [
                Icon(
                  _enabled ? Icons.restore_from_trash : Icons.info_outline,
                  size: 18,
                  color: _enabled
                      ? theme.colorScheme.primary
                      : theme.colorScheme.outline,
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    _enabled
                        ? '回收站已开启，删除的文件会先进入这里'
                        : '回收站未开启，需在面板设置中开启文件回收站',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: theme.colorScheme.onSurfaceVariant,
                    ),
                  ),
                ),
              ],
            ),
          ),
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
                                        '回收站为空',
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
                                  return Card(
                                    margin: const EdgeInsets.only(bottom: 10),
                                    child: Padding(
                                      padding: const EdgeInsets.all(12),
                                      child: Row(
                                        crossAxisAlignment:
                                            CrossAxisAlignment.start,
                                        children: [
                                          Icon(
                                            item.isDir
                                                ? Icons.folder
                                                : Icons.insert_drive_file,
                                            color: item.isDir
                                                ? theme.colorScheme.primary
                                                : theme.colorScheme
                                                    .onSurfaceVariant,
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
                                                if (item.sourcePath.isNotEmpty)
                                                  Text(
                                                    item.sourcePath,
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
                                                const SizedBox(height: 4),
                                                Text(
                                                  [
                                                    if (item.size > 0)
                                                      formatBytes(item.size),
                                                    if (item.deleteTime
                                                        .isNotEmpty)
                                                      '删除于 ${item.deleteTime}',
                                                  ].join(' · '),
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
                                          IconButton(
                                            tooltip: '还原',
                                            onPressed: _operating
                                                ? null
                                                : () => _restore(item),
                                            icon: const Icon(
                                                Icons.restore_from_trash),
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
