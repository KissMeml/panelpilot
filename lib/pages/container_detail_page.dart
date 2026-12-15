import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import 'terminal_page.dart';
import '../ui/miuix.dart';

class ContainerDetailPage extends StatefulWidget {
  final ContainerItem item;

  const ContainerDetailPage({super.key, required this.item});

  @override
  State<ContainerDetailPage> createState() => _ContainerDetailPageState();
}

class _ContainerDetailPageState extends State<ContainerDetailPage> {
  late String _state;
  String _logs = '';
  bool _loadingLogs = true;
  bool _operating = false;
  String? _logError;

  @override
  void initState() {
    super.initState();
    _state = widget.item.state;
    _loadLogs();
  }

  Future<void> _loadLogs() async {
    setState(() {
      _loadingLogs = true;
      _logError = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final text = await api.loadContainerLog(widget.item.name);
      if (!mounted) return;
      setState(() {
        _logs = text;
        _loadingLogs = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _logError = e.toString();
        _loadingLogs = false;
      });
    }
  }

  Future<void> _operate(String operation) async {
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.operateContainer([widget.item.name], operation);
      if (!mounted) return;
      setState(() {
        _operating = false;
        if (operation == 'start') _state = 'running';
        if (operation == 'stop') _state = 'exited';
        if (operation == 'restart') _state = 'running';
      });
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('操作「$operation」已执行')),
      );
      _loadLogs();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('操作失败：$e')),
      );
    }
  }

  bool get _running => _state == 'running';

  @override
  Widget build(BuildContext context) {
    final item = widget.item;
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: Text(item.name),
        actions: [
          IconButton(
            tooltip: '刷新日志',
            onPressed: _loadLogs,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: _loadLogs,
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
                          Icons.widgets_outlined,
                          color: _running ? Colors.green : theme.colorScheme.outline,
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: Text(
                            item.imageName,
                            style: theme.textTheme.titleSmall,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 10),
                    _Row(label: '容器 ID', value: item.containerID),
                    _Row(label: '状态', value: _state),
                    if (item.createTime.isNotEmpty)
                      _Row(label: '创建时间', value: item.createTime),
                    if (item.ports.isNotEmpty)
                      _Row(label: '端口', value: item.ports.join('\n')),
                    if (item.network.isNotEmpty)
                      _Row(label: '网络', value: item.network.join(', ')),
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
                          onPressed:
                              _operating ? null : () => _operate('restart'),
                          icon: const Icon(Icons.restart_alt),
                          label: const Text('重启'),
                        ),
                        OutlinedButton.icon(
                          onPressed: () {
                            Navigator.of(context).push(
                              MaterialPageRoute(
                                builder: (_) => TerminalPage.container(
                                  containerId: item.containerID,
                                  title: '${item.name} · 终端',
                                ),
                              ),
                            );
                          },
                          icon: const Icon(Icons.terminal),
                          label: const Text('终端'),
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
                    Text(
                      '日志（最近 200 行）',
                      style: theme.textTheme.titleSmall
                          ?.copyWith(fontWeight: FontWeight.w600),
                    ),
                    const SizedBox(height: 8),
                    if (_loadingLogs)
                      const Padding(
                        padding: EdgeInsets.all(24),
                        child: Center(child: MiuixSpinner()),
                      )
                    else if (_logError != null)
                      Text(
                        _logError!,
                        style: TextStyle(color: theme.colorScheme.error),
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
                            _logs.isEmpty ? '暂无日志' : _logs,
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
