import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/miuix.dart';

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

  @override
  Widget build(BuildContext context) {
    final item = widget.item;
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: Text(
          item.primaryDomain.isEmpty ? item.alias : item.primaryDomain,
          overflow: TextOverflow.ellipsis,
        ),
        actions: [
          IconButton(
            tooltip: '刷新日志',
            onPressed: _loadLog,
            icon: const Icon(Icons.refresh),
          ),
          IconButton(
            tooltip: '删除网站',
            onPressed: _delete,
            icon: const Icon(Icons.delete_outline),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: _loadLog,
        child: ListView(
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.all(12),
          children: [
            Card(
              margin: EdgeInsets.zero,
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Icon(
                          Icons.language,
                          color: _running
                              ? Colors.green
                              : theme.colorScheme.outline,
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: Text(
                            item.alias.isEmpty ? item.primaryDomain : item.alias,
                            style: theme.textTheme.titleSmall,
                          ),
                        ),
                        Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 8,
                            vertical: 2,
                          ),
                          decoration: BoxDecoration(
                            color: (_running ? Colors.green : Colors.orange)
                                .withValues(alpha: 0.15),
                            borderRadius: BorderRadius.circular(20),
                          ),
                          child: Text(
                            _running ? '运行中' : '已停止',
                            style: theme.textTheme.labelSmall?.copyWith(
                              color: _running ? Colors.green : Colors.orange,
                            ),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    _Row(label: '主域名', value: item.primaryDomain),
                    _Row(label: '类型', value: item.typeLabel),
                    if (item.protocol.isNotEmpty)
                      _Row(label: '协议', value: item.protocol.toUpperCase()),
                    if (item.sitePath.isNotEmpty)
                      _Row(label: '站点目录', value: item.sitePath),
                    if (item.appName.isNotEmpty)
                      _Row(label: '应用', value: item.appName),
                    if (item.runtimeName.isNotEmpty)
                      _Row(label: '运行环境', value: item.runtimeName),
                    if (item.sslStatus.isNotEmpty)
                      _Row(label: 'SSL', value: item.sslStatus),
                    if (item.createdAt.isNotEmpty)
                      _Row(label: '创建时间', value: item.createdAt),
                    if (item.expireDate.isNotEmpty)
                      _Row(label: '到期时间', value: item.expireDate),
                    if (item.remark.isNotEmpty)
                      _Row(label: '备注', value: item.remark),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        FilledButton.icon(
                          onPressed: _operating
                              ? null
                              : () => _operate(_running ? 'stop' : 'start'),
                          icon: Icon(_running ? Icons.stop : Icons.play_arrow),
                          label: Text(_running ? '停止' : '启动'),
                        ),
                        OutlinedButton.icon(
                          onPressed: _loadingLog ? null : _loadLog,
                          icon: const Icon(Icons.refresh),
                          label: const Text('刷新日志'),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 12),
            Card(
              margin: EdgeInsets.zero,
              child: Padding(
                padding: const EdgeInsets.all(12),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Expanded(
                          child: Text(
                            '网站日志',
                            style: theme.textTheme.titleSmall
                                ?.copyWith(fontWeight: FontWeight.w600),
                          ),
                        ),
                        SegmentedButton<String>(
                          showSelectedIcon: false,
                          style: const ButtonStyle(
                            visualDensity: VisualDensity.compact,
                          ),
                          segments: const [
                            ButtonSegment(
                              value: 'access.log',
                              label: Text('访问'),
                            ),
                            ButtonSegment(
                              value: 'error.log',
                              label: Text('错误'),
                            ),
                          ],
                          selected: {_logType},
                          onSelectionChanged: (value) {
                            setState(() => _logType = value.first);
                            _loadLog();
                          },
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    if (_loadingLog)
                      const Padding(
                        padding: EdgeInsets.all(24),
                        child: Center(child: MiuixSpinner()),
                      )
                    else if (_logError != null)
                      Text(
                        _logError!,
                        style: TextStyle(color: theme.colorScheme.error),
                      )
                    else if (_log != null && !_log!.enable)
                      Padding(
                        padding: const EdgeInsets.symmetric(vertical: 20),
                        child: Center(
                          child: Text(
                            '该日志未启用',
                            style: theme.textTheme.bodyMedium?.copyWith(
                              color: theme.colorScheme.onSurfaceVariant,
                            ),
                          ),
                        ),
                      )
                    else
                      Container(
                        width: double.infinity,
                        constraints: const BoxConstraints(maxHeight: 420),
                        padding: const EdgeInsets.all(10),
                        decoration: BoxDecoration(
                          color: const Color(0xFF1E1E1E),
                          borderRadius: BorderRadius.circular(8),
                        ),
                        child: SingleChildScrollView(
                          child: SelectableText(
                            (_log?.content.isEmpty ?? true)
                                ? '暂无日志'
                                : _log!.content,
                            style: const TextStyle(
                              fontFamily: 'monospace',
                              fontSize: 12,
                              color: Color(0xFFCCCCCC),
                            ),
                          ),
                        ),
                      ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _Row extends StatelessWidget {
  final String label;
  final String value;

  const _Row({required this.label, required this.value});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.only(bottom: 6),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 72,
            child: Text(
              label,
              style: theme.textTheme.bodySmall?.copyWith(
                color: theme.colorScheme.onSurfaceVariant,
              ),
            ),
          ),
          Expanded(
            child: Text(value, style: theme.textTheme.bodySmall),
          ),
        ],
      ),
    );
  }
}
