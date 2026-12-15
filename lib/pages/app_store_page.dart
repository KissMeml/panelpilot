import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';
import 'app_detail_page.dart';

class AppStorePage extends StatefulWidget {
  const AppStorePage({super.key});

  @override
  State<AppStorePage> createState() => _AppStorePageState();
}

class _AppStorePageState extends State<AppStorePage> {
  int _tab = 0;
  String _keyword = '';
  final _searchController = TextEditingController();

  List<AppStoreItem> _storeItems = const [];
  List<AppInstalledItem> _installedItems = const [];
  bool _loadingStore = true;
  bool _loadingInstalled = true;
  String? _storeError;
  String? _installedError;

  @override
  void initState() {
    super.initState();
    _loadStore();
    _loadInstalled();
  }

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  Future<void> _loadStore() async {
    setState(() {
      _loadingStore = true;
      _storeError = null;
    });
    try {
      final api = context.read<AppState>().api;
      if (api == null) return;
      final items = await api.loadAppStore(name: _keyword);
      if (!mounted) return;
      setState(() {
        _storeItems = items;
        _loadingStore = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _storeError = e.toString();
        _loadingStore = false;
      });
    }
  }

  Future<void> _loadInstalled() async {
    setState(() {
      _loadingInstalled = true;
      _installedError = null;
    });
    try {
      final api = context.read<AppState>().api;
      if (api == null) return;
      final items = await api.loadInstalledApps(name: _keyword);
      if (!mounted) return;
      setState(() {
        _installedItems = items;
        _loadingInstalled = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _installedError = e.toString();
        _loadingInstalled = false;
      });
    }
  }

  Future<void> _refreshCurrent() async {
    if (_tab == 0) {
      await _loadStore();
    } else {
      await _loadInstalled();
    }
  }

  Future<void> _operate(AppInstalledItem item, String operate) async {
    final label = operate == 'start'
        ? '启动'
        : operate == 'stop'
            ? '停止'
            : operate == 'restart'
                ? '重启'
                : '删除';
    if (operate == 'delete') {
      final confirmed = await showDialog<bool>(
        context: context,
        builder: (context) => AlertDialog(
          title: const Text('删除应用'),
          content: Text(
            '确定删除应用「${item.name}」吗？\n'
            '仅删除应用及容器，数据库和备份默认保留。',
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
      if (confirmed != true) return;
      if (!mounted) return;
    }
    try {
      final api = context.read<AppState>().api!;
      await api.operateInstalledApp(item.id, operate);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('${item.name}：$label已提交')),
      );
      _loadInstalled();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('$label失败：$e')),
      );
    }
  }

  Color _statusColor(BuildContext context, String status) {
    switch (status.toLowerCase()) {
      case 'running':
        return Colors.green;
      case 'stopped':
        return Colors.orange;
      case 'failed':
      case 'error':
        return Colors.red;
      case 'installing':
      case 'rebuilding':
      case 'upgrading':
      case 'uninstalling':
        return Colors.blue;
      default:
        return Theme.of(context).colorScheme.outline;
    }
  }

  String _statusLabel(String status) {
    switch (status.toLowerCase()) {
      case 'running':
        return '运行中';
      case 'stopped':
        return '已停止';
      case 'installing':
        return '安装中';
      case 'uninstalling':
        return '卸载中';
      case 'upgrading':
        return '升级中';
      case 'rebuilding':
        return '重建中';
      case 'failed':
      case 'error':
        return '失败';
      default:
        return status;
    }
  }

  Widget _appIcon(String icon, {double size = 40}) {
    final fallback = Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        gradient: const LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: [Color(0xFFE6F0FF), Color(0xFFD7E7FF)],
        ),
        borderRadius: BorderRadius.circular(16),
      ),
      child: const Icon(
        Icons.apps_rounded,
        color: MiuixColors.blue,
      ),
    );
    if (icon.isEmpty || !icon.startsWith('http')) return fallback;
    return ClipRRect(
      borderRadius: BorderRadius.circular(16),
      child: Image.network(
        icon,
        width: size,
        height: size,
        fit: BoxFit.cover,
        errorBuilder: (_, _, _) => fallback,
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(12, 8, 12, 4),
          child: SegmentedButton<int>(
            showSelectedIcon: false,
            segments: const [
              ButtonSegment(value: 0, label: Text('应用商店')),
              ButtonSegment(value: 1, label: Text('已安装')),
            ],
            selected: {_tab},
            onSelectionChanged: (value) {
              setState(() => _tab = value.first);
              _refreshCurrent();
            },
          ),
        ),
        Padding(
          padding: const EdgeInsets.fromLTRB(12, 4, 12, 4),
          child: TextField(
            controller: _searchController,
            textInputAction: TextInputAction.search,
            decoration: InputDecoration(
              hintText: _tab == 0 ? '搜索应用名称' : '搜索已安装应用',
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
                        _refreshCurrent();
                      },
                    ),
            ),
            onSubmitted: (value) {
              setState(() => _keyword = value.trim());
              _refreshCurrent();
            },
          ),
        ),
        Expanded(
          child: _tab == 0 ? _buildStore(theme) : _buildInstalled(theme),
        ),
      ],
    );
  }

  Widget _buildStore(ThemeData theme) {
    if (_loadingStore && _storeItems.isEmpty) {
      return const MiuixListSkeleton();
    }
    if (_storeError != null && _storeItems.isEmpty) {
      return ErrorView(message: _storeError!, onRetry: _loadStore);
    }
    return RefreshIndicator(
      onRefresh: _loadStore,
      child: _storeItems.isEmpty
          ? ListView(
              physics: const AlwaysScrollableScrollPhysics(),
              children: [
                SizedBox(
                  height: MediaQuery.of(context).size.height * 0.5,
                  child: Center(
                    child: Text(
                      '没有找到应用',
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
              padding: const EdgeInsets.fromLTRB(12, 4, 12, 16),
              itemCount: _storeItems.length,
              itemBuilder: (context, index) {
                final item = _storeItems[index];
                return Card(
                  margin: const EdgeInsets.only(bottom: 10),
                  child: InkWell(
                    borderRadius: BorderRadius.circular(12),
                    onTap: () async {
                      await Navigator.of(context).push(
                        MaterialPageRoute(
                          builder: (_) => AppDetailPage(item: item),
                        ),
                      );
                      _loadStore();
                      _loadInstalled();
                    },
                    child: Padding(
                      padding: const EdgeInsets.all(12),
                      child: Row(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          _appIcon(item.icon),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  children: [
                                    Expanded(
                                      child: Text(
                                        item.name,
                                        style: theme.textTheme.titleSmall
                                            ?.copyWith(
                                          fontWeight: FontWeight.w600,
                                        ),
                                      ),
                                    ),
                                    if (item.installed)
                                      Container(
                                        padding: const EdgeInsets.symmetric(
                                          horizontal: 8,
                                          vertical: 2,
                                        ),
                                        decoration: BoxDecoration(
                                          color: Colors.green
                                              .withValues(alpha: 0.15),
                                          borderRadius:
                                              BorderRadius.circular(20),
                                        ),
                                        child: Text(
                                          '已安装',
                                          style: theme.textTheme.labelSmall
                                              ?.copyWith(color: Colors.green),
                                        ),
                                      ),
                                  ],
                                ),
                                const SizedBox(height: 4),
                                Text(
                                  item.description,
                                  maxLines: 2,
                                  overflow: TextOverflow.ellipsis,
                                  style: theme.textTheme.bodySmall?.copyWith(
                                    color: theme.colorScheme.onSurfaceVariant,
                                  ),
                                ),
                                if (item.tags.isNotEmpty) ...[
                                  const SizedBox(height: 6),
                                  Text(
                                    item.tags.join(' · '),
                                    style: theme.textTheme.labelSmall?.copyWith(
                                      color: theme.colorScheme.primary,
                                    ),
                                  ),
                                ],
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                );
              },
            ),
    );
  }

  Widget _buildInstalled(ThemeData theme) {
    if (_loadingInstalled && _installedItems.isEmpty) {
      return const MiuixListSkeleton();
    }
    if (_installedError != null && _installedItems.isEmpty) {
      return ErrorView(message: _installedError!, onRetry: _loadInstalled);
    }
    return RefreshIndicator(
      onRefresh: _loadInstalled,
      child: _installedItems.isEmpty
          ? ListView(
              physics: const AlwaysScrollableScrollPhysics(),
              children: [
                SizedBox(
                  height: MediaQuery.of(context).size.height * 0.5,
                  child: Center(
                    child: Text(
                      '还没有已安装的应用',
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
              padding: const EdgeInsets.fromLTRB(12, 4, 12, 16),
              itemCount: _installedItems.length,
              itemBuilder: (context, index) {
                final item = _installedItems[index];
                final statusColor = _statusColor(context, item.status);
                return Card(
                  margin: const EdgeInsets.only(bottom: 10),
                  child: Padding(
                    padding: const EdgeInsets.all(12),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Expanded(
                              child: Text(
                                item.appName.isEmpty
                                    ? item.name
                                    : item.appName,
                                style: theme.textTheme.titleSmall?.copyWith(
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                            ),
                            Container(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 8,
                                vertical: 2,
                              ),
                              decoration: BoxDecoration(
                                color: statusColor.withValues(alpha: 0.15),
                                borderRadius: BorderRadius.circular(20),
                              ),
                              child: Text(
                                _statusLabel(item.status),
                                style: theme.textTheme.labelSmall
                                    ?.copyWith(color: statusColor),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 4),
                        Text(
                          [
                            '实例 ${item.name}',
                            if (item.version.isNotEmpty) 'v${item.version}',
                            if (item.httpPort > 0) '端口 ${item.httpPort}',
                          ].join(' · '),
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: theme.colorScheme.onSurfaceVariant,
                          ),
                        ),
                        if (item.canUpdate) ...[
                          const SizedBox(height: 4),
                          Text(
                            '有可用更新',
                            style: theme.textTheme.labelSmall
                                ?.copyWith(color: Colors.blue),
                          ),
                        ],
                        if (item.message.isNotEmpty &&
                            !item.isRunning &&
                            item.status.toLowerCase() != 'stopped') ...[
                          const SizedBox(height: 4),
                          Text(
                            item.message,
                            maxLines: 2,
                            overflow: TextOverflow.ellipsis,
                            style: theme.textTheme.bodySmall
                                ?.copyWith(color: theme.colorScheme.error),
                          ),
                        ],
                        const SizedBox(height: 8),
                        Wrap(
                          spacing: 8,
                          runSpacing: 6,
                          children: [
                            OutlinedButton.icon(
                              onPressed: () => _operate(
                                item,
                                item.isRunning ? 'stop' : 'start',
                              ),
                              icon: Icon(
                                item.isRunning ? Icons.stop : Icons.play_arrow,
                                size: 18,
                              ),
                              label: Text(item.isRunning ? '停止' : '启动'),
                            ),
                            OutlinedButton.icon(
                              onPressed: () => _operate(item, 'restart'),
                              icon: const Icon(Icons.restart_alt, size: 18),
                              label: const Text('重启'),
                            ),
                            if (item.canUpdate)
                              OutlinedButton.icon(
                                onPressed: () => _operate(item, 'upgrade'),
                                icon: const Icon(Icons.system_update_alt,
                                    size: 18),
                                label: const Text('升级'),
                              ),
                            OutlinedButton.icon(
                              onPressed: () => _operate(item, 'delete'),
                              icon: const Icon(Icons.delete_outline, size: 18),
                              label: const Text('删除'),
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                );
              },
            ),
    );
  }
}
