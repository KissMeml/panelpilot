import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';
import 'website_detail_page.dart';

class WebsitesPage extends StatefulWidget {
  const WebsitesPage({super.key});

  @override
  State<WebsitesPage> createState() => _WebsitesPageState();
}

class _WebsitesPageState extends State<WebsitesPage> {
  List<WebsiteItem> _items = const [];
  String? _error;
  bool _loading = true;
  String _typeFilter = '';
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
      final items = await api.loadWebsites(name: _keyword, type: _typeFilter);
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

  Future<void> _operate(WebsiteItem item, String operate) async {
    if (operate == 'delete') {
      final confirmed = await showDialog<bool>(
        context: context,
        builder: (context) => AlertDialog(
          title: const Text('删除网站'),
          content: Text(
            '确定删除网站「${item.primaryDomain}」吗？\n'
            '仅删除网站配置，关联应用、数据库和备份不会一并删除。',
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
      if (operate == 'delete') {
        await api.deleteWebsite(item.id);
      } else {
        await api.operateWebsite(item.id, operate);
      }
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            '${item.primaryDomain}：${operate == 'start' ? '启动' : operate == 'stop' ? '停止' : '删除'}成功',
          ),
        ),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('操作失败：$e')),
      );
    }
  }

  Color _statusColor(BuildContext context, String status) {
    if (status == 'running') return Colors.green;
    if (status == 'stopped') return Colors.orange;
    return Theme.of(context).colorScheme.outline;
  }

  String _statusLabel(String status) {
    switch (status) {
      case 'running':
        return '运行中';
      case 'stopped':
        return '已停止';
      default:
        return status;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(12, 8, 12, 4),
          child: TextField(
            controller: _searchController,
            textInputAction: TextInputAction.search,
            decoration: InputDecoration(
              hintText: '搜索域名 / 别名',
              prefixIcon: const Icon(Icons.search),
              isDense: true,
              border: const OutlineInputBorder(),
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
                ('', '全部'),
                ('static', '静态'),
                ('proxy', '反向代理'),
                ('runtime', '运行环境'),
                ('stream', 'TCP/UDP'),
              ])
                Padding(
                  padding: const EdgeInsets.only(right: 8),
                  child: ChoiceChip(
                    label: Text(entry.$2),
                    selected: _typeFilter == entry.$1,
                    onSelected: (_) {
                      setState(() => _typeFilter = entry.$1);
                      _load();
                    },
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
                                  height: MediaQuery.of(context).size.height * 0.5,
                                  child: Center(
                                    child: Text(
                                      '没有找到网站',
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
                                final statusColor =
                                    _statusColor(context, item.status);
                                return Card(
                                  margin: const EdgeInsets.only(bottom: 10),
                                  child: InkWell(
                                    borderRadius: BorderRadius.circular(12),
                                    onTap: () async {
                                      await Navigator.of(context).push(
                                        MaterialPageRoute(
                                          builder: (_) => WebsiteDetailPage(
                                            item: item,
                                          ),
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
                                          Padding(
                                            padding: const EdgeInsets.only(top: 3),
                                            child: Icon(
                                              item.type == 'proxy'
                                                  ? Icons.swap_horiz
                                                  : item.type == 'static'
                                                      ? Icons.html
                                                      : item.type == 'stream'
                                                          ? Icons.lan
                                                          : Icons.language,
                                              size: 22,
                                              color: theme.colorScheme.primary,
                                            ),
                                          ),
                                          const SizedBox(width: 10),
                                          Expanded(
                                            child: Column(
                                              crossAxisAlignment:
                                                  CrossAxisAlignment.start,
                                              children: [
                                                Text(
                                                  item.primaryDomain.isEmpty
                                                      ? item.alias
                                                      : item.primaryDomain,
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
                                                    if (item.alias.isNotEmpty)
                                                      item.alias,
                                                    if (item.protocol.isNotEmpty)
                                                      item.protocol.toUpperCase(),
                                                  ].join(' · '),
                                                  style: theme
                                                      .textTheme.bodySmall
                                                      ?.copyWith(
                                                    color: theme.colorScheme
                                                        .onSurfaceVariant,
                                                  ),
                                                ),
                                                if (item.remark.isNotEmpty) ...[
                                                  const SizedBox(height: 2),
                                                  Text(
                                                    item.remark,
                                                    style: theme
                                                        .textTheme.bodySmall
                                                        ?.copyWith(
                                                      color: theme.colorScheme
                                                          .onSurfaceVariant,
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
                                                  color: statusColor.withValues(
                                                      alpha: 0.15),
                                                  borderRadius:
                                                      BorderRadius.circular(20),
                                                ),
                                                child: Text(
                                                  _statusLabel(item.status),
                                                  style: theme
                                                      .textTheme.labelSmall
                                                      ?.copyWith(
                                                          color: statusColor),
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
                                                  if (item.isRunning)
                                                    const PopupMenuItem(
                                                      value: 'stop',
                                                      child: Text('停止'),
                                                    )
                                                  else
                                                    const PopupMenuItem(
                                                      value: 'start',
                                                      child: Text('启动'),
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
    );
  }
}
