import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';

class CronjobRecordsPage extends StatefulWidget {
  final CronjobItem item;

  const CronjobRecordsPage({super.key, required this.item});

  @override
  State<CronjobRecordsPage> createState() => _CronjobRecordsPageState();
}

class _CronjobRecordsPageState extends State<CronjobRecordsPage> {
  List<CronjobRecord> _records = const [];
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
      final records = await api.loadCronjobRecords(widget.item.id);
      if (!mounted) return;
      setState(() {
        _records = records;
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

  Future<void> _showLog(CronjobRecord record) async {
    final api = context.read<AppState>().api!;
    await showDialog<void>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('执行日志'),
        content: SizedBox(
          width: double.maxFinite,
          height: 360,
          child: FutureBuilder<String>(
            future: api.loadCronjobRecordLog(record.id),
            builder: (context, snapshot) {
              if (snapshot.connectionState != ConnectionState.done) {
                return const Center(child: CircularProgressIndicator());
              }
              if (snapshot.hasError) {
                return Center(child: Text('读取失败：${snapshot.error}'));
              }
              final text = snapshot.data ?? '';
              return SingleChildScrollView(
                child: SelectableText(
                  text.isEmpty ? '暂无输出' : text,
                  style: const TextStyle(
                    fontFamily: 'monospace',
                    fontSize: 12,
                  ),
                ),
              );
            },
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

  Color _statusColor(BuildContext context, String status) {
    switch (status) {
      case 'Success':
        return Colors.green;
      case 'Failed':
      case 'Error':
        return Colors.red;
      case 'Executing':
      case 'Waiting':
        return Colors.blue;
      default:
        return Theme.of(context).colorScheme.outline;
    }
  }

  String _statusLabel(String status) {
    switch (status) {
      case 'Success':
        return '成功';
      case 'Failed':
      case 'Error':
        return '失败';
      case 'Executing':
        return '执行中';
      case 'Waiting':
        return '等待中';
      default:
        return status;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: Text('执行记录 · ${widget.item.name}'),
        actions: [
          IconButton(
            tooltip: '刷新',
            onPressed: _load,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      body: _loading && _records.isEmpty
          ? const Center(child: CircularProgressIndicator())
          : _error != null && _records.isEmpty
              ? Center(
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(_error!, textAlign: TextAlign.center),
                        const SizedBox(height: 12),
                        FilledButton.tonal(
                          onPressed: _load,
                          child: const Text('重试'),
                        ),
                      ],
                    ),
                  ),
                )
              : RefreshIndicator(
                  onRefresh: _load,
                  child: _records.isEmpty
                      ? ListView(
                          physics: const AlwaysScrollableScrollPhysics(),
                          children: [
                            SizedBox(
                              height: MediaQuery.of(context).size.height * 0.5,
                              child: Center(
                                child: Text(
                                  '暂无执行记录',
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
                          padding: const EdgeInsets.all(12),
                          itemCount: _records.length,
                          itemBuilder: (context, index) {
                            final record = _records[index];
                            final color =
                                _statusColor(context, record.status);
                            return Card(
                              margin: const EdgeInsets.only(bottom: 10),
                              child: ListTile(
                                leading: Icon(
                                  record.status == 'Success'
                                      ? Icons.check_circle
                                      : record.status == 'Failed' ||
                                              record.status == 'Error'
                                          ? Icons.error
                                          : Icons.schedule,
                                  color: color,
                                ),
                                title: Text(
                                  record.startTime.isEmpty
                                      ? '记录 #${record.id}'
                                      : record.startTime,
                                  style: theme.textTheme.bodyMedium,
                                ),
                                subtitle: Text(
                                  [
                                    _statusLabel(record.status),
                                    if (record.message.isNotEmpty)
                                      record.message,
                                    if (record.records.isNotEmpty)
                                      record.records,
                                  ].join(' · '),
                                  maxLines: 2,
                                  overflow: TextOverflow.ellipsis,
                                ),
                                trailing: const Icon(Icons.article_outlined),
                                onTap: () => _showLog(record),
                              ),
                            );
                          },
                        ),
                ),
    );
  }
}
