import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';

class WebsiteDetailPage extends StatefulWidget {
  final WebsiteItem item;

  const WebsiteDetailPage({super.key, required this.item});

  @override
  State<WebsiteDetailPage> createState() => _WebsiteDetailPageState();
}

class _WebsiteDetailPageState extends State<WebsiteDetailPage> {
  late String _status;
  bool _operating = false;
  String _logType = 'access.log';
  WebsiteLogResult? _log;
  bool _loadingLog = true;
  String? _logError;

  @override
  void initState() {
    super.initState();
    _status = widget.item.status;
    _loadLog();
  }

  bool get _running => _status == 'running';

  Future<void> _loadLog() async {
    setState(() {
      _loadingLog = true;
      _logError = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final result = await api.loadWebsiteLog(
        widget.item.id,
        logType: _logType,
      );
      if (!mounted) return;
      setState(() {
        _log = result;
        _loadingLog = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _logError = e.toString();
        _loadingLog = false;
      });
    }
  }

  Future<void> _operate(String operate) async {
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.operateWebsite(widget.item.id, operate);
      if (!mounted) return;
      setState(() {
        _operating = false;
        _status = operate == 'start' ? 'running' : 'stopped';
      });
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(operate == 'start' ? '已启动' : '已停止')),
      );
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('操作失败：$e')),
      );
    }
  }

  Future<void> _delete() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除网站'),
        content: Text(
          '确定删除网站「${widget.item.primaryDomain}」吗？\n'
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
    if (confirmed != true || !mounted) return;
    try {
      final api = context.read<AppState>().api!;
      await api.deleteWebsite(widget.item.id);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('网站已删除')),
      );
      Navigator.of(context).pop();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  IconData get _siteIcon {
    switch (widget.item.type) {
      case 'proxy':
        return Icons.swap_horiz_rounded;
      case 'static':
        return Icons.html_rounded;
      case 'stream':
        return Icons.lan_rounded;
      default:
        return Icons.language_rounded;
    }
  }

  @override
  Widget build(BuildContext context) {
    final item = widget.item;
    final statusColor = _running ? MiuixColors.mint : MiuixColors.amber;
    return Scaffold(
      backgroundColor: Colors.transparent,
      appBar: AppBar(
        title: Text(
          item.primaryDomain.isEmpty ? item.alias : item.primaryDomain,
          overflow: TextOverflow.ellipsis,
        ),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 8),
            child: MiuixGlassButton(
              tooltip: '删除网站',
              icon: Icons.delete_outline_rounded,
              onPressed: _delete,
            ),
          ),
          Padding(
            padding: const EdgeInsets.only(right: 16),
            child: MiuixGlassButton(
              tooltip: '刷新日志',
              icon: Icons.refresh_rounded,
              onPressed: _loadLog,
            ),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: _loadLog,
        child: ListView(
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.fromLTRB(16, 4, 16, 28),
          children: [
            MiuixGlass(
              padding: const EdgeInsets.all(18),
              borderRadius: BorderRadius.circular(28),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  MiuixIconBadge(icon: _siteIcon, size: 54, gradient: true),
                  const SizedBox(width: 14),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          item.alias.isEmpty ? item.primaryDomain : item.alias,
                          style: const TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.w800,
                            color: MiuixColors.ink,
                          ),
                        ),
                        const SizedBox(height: 4),
                        Text(
                          item.primaryDomain,
                          style: const TextStyle(
                            color: MiuixColors.inkSoft,
                            fontSize: 12.5,
                          ),
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                        ),
                        const SizedBox(height: 10),
                        Wrap(
                          spacing: 8,
                          runSpacing: 6,
                          children: [
                            _pill(
                              _running ? '运行中' : '已停止',
                              statusColor,
                            ),
                            _pill(
                              item.typeLabel,
                              MiuixColors.blue,
                            ),
                            if (item.protocol.isNotEmpty)
                              _pill(
                                item.protocol.toUpperCase(),
                                MiuixColors.blueDeep,
                              ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 18),
            Row(
              children: [
                Expanded(
                  child: SizedBox(
                    height: 46,
                    child: FilledButton.icon(
                      onPressed: _operating
                          ? null
                          : () => _operate(_running ? 'stop' : 'start'),
                      icon: _operating
                          ? const MiuixSpinner(
                              size: 16,
                              strokeWidth: 2,
                              color: Colors.white,
                            )
                          : Icon(
                              _running
                                  ? Icons.stop_rounded
                                  : Icons.play_arrow_rounded,
                            ),
                      label: Text(_running ? '停止' : '启动'),
                    ),
                  ),
                ),
                const SizedBox(width: 10),
                SizedBox(
                  height: 46,
                  child: OutlinedButton.icon(
                    onPressed: _loadingLog ? null : _loadLog,
                    icon: const Icon(Icons.refresh_rounded),
                    label: const Text('刷新日志'),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 18),
            const MiuixSectionTitle(title: '站点信息'),
            MiuixCard(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
              child: Column(
                children: [
                  MiuixInfoRow(
                    label: '主域名',
                    value: item.primaryDomain,
                    icon: Icons.public_rounded,
                  ),
                  const Divider(height: 1),
                  MiuixInfoRow(
                    label: '类型',
                    value: item.typeLabel,
                    icon: Icons.category_rounded,
                  ),
                  if (item.protocol.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '协议',
                      value: item.protocol.toUpperCase(),
                      icon: Icons.http_rounded,
                    ),
                  ],
                  if (item.sitePath.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '站点目录',
                      value: item.sitePath,
                      mono: true,
                      icon: Icons.folder_outlined,
                    ),
                  ],
                  if (item.appName.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '应用',
                      value: item.appName,
                      icon: Icons.apps_rounded,
                    ),
                  ],
                  if (item.runtimeName.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '运行环境',
                      value: item.runtimeName,
                      icon: Icons.memory_rounded,
                    ),
                  ],
                  if (item.sslStatus.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: 'SSL',
                      value: item.sslStatus,
                      icon: Icons.lock_outline_rounded,
                    ),
                  ],
                  if (item.createdAt.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '创建时间',
                      value: item.createdAt,
                      icon: Icons.schedule_rounded,
                    ),
                  ],
                  if (item.expireDate.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '到期时间',
                      value: item.expireDate,
                      icon: Icons.event_rounded,
                    ),
                  ],
                  if (item.remark.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '备注',
                      value: item.remark,
                      icon: Icons.notes_rounded,
                    ),
                  ],
                ],
              ),
            ),
            const SizedBox(height: 18),
            MiuixSectionTitle(
              title: '网站日志',
              action: SegmentedButton<String>(
                showSelectedIcon: false,
                style: const ButtonStyle(
                  visualDensity: VisualDensity.compact,
                  tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                ),
                segments: const [
                  ButtonSegment(value: 'access.log', label: Text('访问')),
                  ButtonSegment(value: 'error.log', label: Text('错误')),
                ],
                selected: {_logType},
                onSelectionChanged: (value) {
                  setState(() => _logType = value.first);
                  _loadLog();
                },
              ),
            ),
            MiuixCard(
              padding: const EdgeInsets.all(12),
              child: _buildLogBody(),
            ),
          ],
        ),
      ),
    );
  }

  Widget _pill(String text, Color color) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(
        color: color.withValues(alpha: 0.14),
        borderRadius: BorderRadius.circular(999),
      ),
      child: Text(
        text,
        style: TextStyle(
          color: color,
          fontSize: 11.5,
          fontWeight: FontWeight.w700,
        ),
      ),
    );
  }

  Widget _buildLogBody() {
    if (_loadingLog) return const MiuixLogSkeleton(lines: 8);
    if (_logError != null) {
      return Padding(
        padding: const EdgeInsets.all(12),
        child: Text(
          _logError!,
          style: const TextStyle(color: MiuixColors.danger),
        ),
      );
    }
    if (_log != null && !_log!.enable) {
      return const Padding(
        padding: EdgeInsets.symmetric(vertical: 28),
        child: Center(
          child: Text(
            '该日志未启用',
            style: TextStyle(color: MiuixColors.inkSoft),
          ),
        ),
      );
    }
    return MiuixLogPanel(
      text: _log?.content ?? '',
      maxHeight: 420,
    );
  }
}
