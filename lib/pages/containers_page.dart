import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';
import 'images_page.dart';
import 'container_detail_page.dart';

class ContainersPage extends StatefulWidget {
  const ContainersPage({super.key});

  @override
  State<ContainersPage> createState() => _ContainersPageState();
}

class _ContainersPageState extends State<ContainersPage> {
  List<ContainerItem> _items = const [];
  String? _error;
  bool _loading = true;
  String _stateFilter = 'all';
  String _keyword = '';
  final _searchController = TextEditingController();

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api;
      if (api == null) return;
      final items = await api.loadContainers(
        name: _keyword,
        state: _stateFilter,
      );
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

  Future<void> _operate(ContainerItem item, String operation) async {
    final label = _operationLabel(operation);
    if (operation == 'remove') {
      final confirmed = await showDialog<bool>(
        context: context,
        builder: (context) => AlertDialog(
          title: const Text('删除容器'),
          content: Text('确定删除容器「${item.name}」吗？此操作不可恢复。'),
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
      if (confirmed != true) return;
    }
    if (!mounted) return;
    try {
      final api = context.read<AppState>().api!;
      await api.operateContainer([item.name], operation);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('${item.name}：$label成功')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('$label失败：$e')),
      );
    }
  }

  String _operationLabel(String op) {
    switch (op) {
      case 'start':
        return '启动';
      case 'stop':
        return '停止';
      case 'restart':
        return '重启';
      case 'remove':
        return '删除';
      default:
        return op;
    }
  }

  Color _stateColor(BuildContext context, String state) {
    switch (state) {
      case 'running':
        return Colors.green;
      case 'paused':
        return Colors.orange;
      case 'restarting':
      case 'created':
        return Colors.blue;
      default:
        return Theme.of(context).colorScheme.outline;
    }
  }

  String _stateLabel(String state) {
    switch (state) {
      case 'running':
        return '运行中';
      case 'exited':
        return '已停止';
      case 'paused':
        return '已暂停';
      case 'restarting':
        return '重启中';
      case 'created':
        return '已创建';
      case 'dead':
        return '异常';
      case 'removing':
        return '删除中';
      default:
        return state;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(12, 4, 12, 0),
          child: Row(
            children: [
              Expanded(
                child: Text(
                  '共 ${_items.length} 个容器',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: theme.colorScheme.onSurfaceVariant,
                  ),
                ),
              ),
              TextButton.icon(
                onPressed: () async {
                  await Navigator.of(context).push(
                    MaterialPageRoute(
                      builder: (_) => const ImagesPage(),
                    ),
                  );
                  if (mounted) _load();
                },
                icon: const Icon(Icons.layers_outlined, size: 18),
                label: const Text('镜像管理'),
              ),
            ],
          ),
        ),
        Padding(
          padding: const EdgeInsets.fromLTRB(12, 8, 12, 4),
          child: TextField(
            controller: _searchController,
            textInputAction: TextInputAction.search,
            decoration: InputDecoration(
              hintText: '搜索容器名称',
              prefixIcon: const Icon(Icons.search),
              isDense: true,
              border: kMiuixInputBorder,
              suffixIcon: _keyword.isEmpty
                  ? null
                  : IconButton(
                      icon: const Icon(Icons.clear),
                      onPressed: () {
                        _searchController.clear();
                        setState(() => _keyword = '');
                        _load();
                      },
                    ),
            ),
            onSubmitted: (value) {
              setState(() => _keyword = value.trim());
              _load();
            },
          ),
        ),
        SizedBox(
          height: 44,
          child: ListView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.symmetric(horizontal: 12),
            children: [
              for (final entry in const [
                ('all', '全部'),
                ('running', '运行中'),
                ('exited', '已停止'),
                ('paused', '已暂停'),
              ])
                Padding(
                  padding: const EdgeInsets.only(right: 8),
                  child: ChoiceChip(
                    label: Text(entry.$2),
                    selected: _stateFilter == entry.$1,
                    onSelected: (_) {
                      setState(() => _stateFilter = entry.$1);
                      _load();
                    },
                  ),
                ),
            ],
          ),
        ),
        Expanded(
          child: _loading && _items.isEmpty
              ? const MiuixListSkeleton()
              : _error != null && _items.isEmpty
                  ? ErrorView(message: _error!, onRetry: _load)
                  : RefreshIndicator(
                      onRefresh: _load,
                      child: _items.isEmpty
                          ? ListView(
                              physics: const AlwaysScrollableScrollPhysics(),
                              children: [
                                SizedBox(
                                  height: MediaQuery.of(context).size.height * 0.5,
                                  child: Center(
                                    child: Text(
                                      '没有找到容器',
                                      style: theme.textTheme.bodyMedium?.copyWith(
                                        color:
                                            theme.colorScheme.onSurfaceVariant,
                                      ),
                                    ),
                                  ),
                                ),
                              ],
                            )
                          : ListView.builder(
                              physics: const AlwaysScrollableScrollPhysics(),
                              padding: const EdgeInsets.fromLTRB(12, 4, 12, 16),
                              itemCount: _items.length,
                              itemBuilder: (context, index) {
                                final item = _items[index];
                                final color = _stateColor(context, item.state);
                                return Card(
                                  margin: const EdgeInsets.only(bottom: 10),
                                  child: InkWell(
                                    borderRadius: BorderRadius.circular(12),
                                    onTap: () async {
                                      await Navigator.of(context).push(
                                        MaterialPageRoute(
                                          builder: (_) =>
                                              ContainerDetailPage(item: item),
                                        ),
                                      );
                                      _load();
                                    },
                                    child: Padding(
                                      padding: const EdgeInsets.all(12),
                                      child: Row(
                                        crossAxisAlignment:
                                            CrossAxisAlignment.start,
                                        children: [
                                          Container(
                                            width: 40,
                                            height: 40,
                                            decoration: BoxDecoration(
                                              color: color.withValues(alpha: 0.12),
                                              borderRadius:
                                                  BorderRadius.circular(13),
                                            ),
                                            child: Icon(
                                              Icons.widgets_rounded,
                                              size: 20,
                                              color: color,
                                            ),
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
                                                  item.imageName,
                                                  style: theme
                                                      .textTheme.bodySmall
                                                      ?.copyWith(
                                                    color: theme
                                                        .colorScheme
                                                        .onSurfaceVariant,
                                                  ),
                                                  maxLines: 2,
                                                  overflow:
                                                      TextOverflow.ellipsis,
                                                ),
                                                if (item.ports.isNotEmpty) ...[
                                                  const SizedBox(height: 3),
                                                  Text(
                                                    item.ports.join(', '),
                                                    style: theme
                                                        .textTheme.bodySmall
                                                        ?.copyWith(
                                                      color: theme
                                                          .colorScheme
                                                          .primary,
                                                    ),
                                                    maxLines: 2,
                                                    overflow:
                                                        TextOverflow.ellipsis,
                                                  ),
                                                ],
                                              ],
                                            ),
                                          ),
                                          Column(
                                            crossAxisAlignment:
                                                CrossAxisAlignment.end,
                                            children: [
                                              Container(
                                                padding:
                                                    const EdgeInsets.symmetric(
                                                  horizontal: 8,
                                                  vertical: 2,
                                                ),
                                                decoration: BoxDecoration(
                                                  color: color.withValues(
                                                      alpha: 0.15),
                                                  borderRadius:
                                                      BorderRadius.circular(20),
                                                ),
                                                child: Text(
                                                  _stateLabel(item.state),
                                                  style: theme
                                                      .textTheme.labelSmall
                                                      ?.copyWith(color: color),
                                                ),
                                              ),
                                              const SizedBox(height: 4),
                                              PopupMenuButton<String>(
                                                padding: EdgeInsets.zero,
                                                icon: const Icon(
                                                    Icons.more_vert,
                                                    size: 20),
                                                onSelected: (op) =>
                                                    _operate(item, op),
                                                itemBuilder: (context) => [
                                                  if (!item.isRunning)
                                                    const PopupMenuItem(
                                                      value: 'start',
                                                      child: Text('启动'),
                                                    )
                                                  else
                                                    const PopupMenuItem(
                                                      value: 'stop',
                                                      child: Text('停止'),
                                                    ),
                                                  const PopupMenuItem(
                                                    value: 'restart',
                                                    child: Text('重启'),
                                                  ),
                                                  const PopupMenuItem(
                                                    value: 'remove',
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
    );
  }
}
