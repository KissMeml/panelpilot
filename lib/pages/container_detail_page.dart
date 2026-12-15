import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';
import 'terminal_page.dart';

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

  Color get _stateColor {
    switch (_state) {
      case 'running':
        return MiuixColors.mint;
      case 'paused':
        return MiuixColors.amber;
      case 'restarting':
      case 'created':
        return MiuixColors.blue;
      default:
        return MiuixColors.inkSoft;
    }
  }

  String get _stateLabel {
    switch (_state) {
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
      default:
        return _state;
    }
  }

  @override
  Widget build(BuildContext context) {
    final item = widget.item;
    final stateColor = _stateColor;
    return Scaffold(
      backgroundColor: Colors.transparent,
      appBar: AppBar(
        title: Text(
          item.name,
          overflow: TextOverflow.ellipsis,
        ),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 16),
            child: MiuixGlassButton(
              tooltip: '刷新日志',
              icon: Icons.refresh_rounded,
              onPressed: _loadLogs,
            ),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: _loadLogs,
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
                  Container(
                    width: 54,
                    height: 54,
                    decoration: BoxDecoration(
                      color: stateColor.withValues(alpha: 0.14),
                      borderRadius: BorderRadius.circular(18),
                    ),
                    child: Icon(
                      Icons.widgets_rounded,
                      size: 27,
                      color: stateColor,
                    ),
                  ),
                  const SizedBox(width: 14),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          item.name,
                          style: const TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.w800,
                            color: MiuixColors.ink,
                          ),
                        ),
                        const SizedBox(height: 4),
                        Text(
                          item.imageName,
                          style: const TextStyle(
                            color: MiuixColors.inkSoft,
                            fontSize: 12.5,
                          ),
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                        ),
                        const SizedBox(height: 10),
                        Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 10,
                            vertical: 4,
                          ),
                          decoration: BoxDecoration(
                            color: stateColor.withValues(alpha: 0.14),
                            borderRadius: BorderRadius.circular(999),
                          ),
                          child: Text(
                            _stateLabel,
                            style: TextStyle(
                              color: stateColor,
                              fontSize: 11.5,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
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
                  width: 46,
                  height: 46,
                  child: OutlinedButton(
                    style: OutlinedButton.styleFrom(
                      padding: EdgeInsets.zero,
                      shape: const CircleBorder(),
                    ),
                    onPressed:
                        _operating ? null : () => _operate('restart'),
                    child: const Icon(Icons.restart_alt_rounded),
                  ),
                ),
                const SizedBox(width: 10),
                SizedBox(
                  height: 46,
                  child: OutlinedButton.icon(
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
                    icon: const Icon(Icons.terminal_rounded),
                    label: const Text('终端'),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 18),
            const MiuixSectionTitle(title: '容器信息'),
            MiuixCard(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
              child: Column(
                children: [
                  MiuixInfoRow(
                    label: '容器 ID',
                    value: item.containerID,
                    mono: true,
                    icon: Icons.fingerprint_rounded,
                  ),
                  const Divider(height: 1),
                  MiuixInfoRow(
                    label: '状态',
                    value: _stateLabel,
                    icon: Icons.circle_outlined,
                  ),
                  if (item.createTime.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '创建时间',
                      value: item.createTime,
                      icon: Icons.schedule_rounded,
                    ),
                  ],
                  if (item.ports.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '端口',
                      value: item.ports.join('\n'),
                      mono: true,
                      icon: Icons.lan_rounded,
                    ),
                  ],
                  if (item.network.isNotEmpty) ...[
                    const Divider(height: 1),
                    MiuixInfoRow(
                      label: '网络',
                      value: item.network.join(', '),
                      icon: Icons.hub_rounded,
                    ),
                  ],
                ],
              ),
            ),
            const SizedBox(height: 18),
            MiuixSectionTitle(
              title: '最近日志',
              action: TextButton.icon(
                onPressed: _loadingLogs ? null : _loadLogs,
                icon: const Icon(Icons.refresh_rounded, size: 16),
                label: const Text('刷新'),
              ),
            ),
            MiuixCard(
              padding: const EdgeInsets.all(12),
              child: _loadingLogs
                  ? const MiuixLogSkeleton(lines: 8)
                  : _logError != null
                      ? Padding(
                          padding: const EdgeInsets.all(12),
                          child: Text(
                            _logError!,
                            style: const TextStyle(color: MiuixColors.danger),
                          ),
                        )
                      : MiuixLogPanel(text: _logs, maxHeight: 420),
            ),
          ],
        ),
      ),
    );
  }
}
