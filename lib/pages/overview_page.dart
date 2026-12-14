import 'dart:async';

import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';

class OverviewPage extends StatefulWidget {
  const OverviewPage({super.key});

  @override
  State<OverviewPage> createState() => _OverviewPageState();
}

class _OverviewPageState extends State<OverviewPage> {
  DashboardData? _data;
  String? _error;
  bool _loading = true;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _load();
    _timer = Timer.periodic(const Duration(seconds: 5), (_) {
      if (mounted && !_loading) _load(silent: true);
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  Future<void> _load({bool silent = false}) async {
    if (!silent) {
      setState(() {
        _loading = true;
        _error = null;
      });
    }
    try {
      final api = context.read<AppState>().api;
      if (api == null) return;
      final data = await api.loadDashboard();
      if (!mounted) return;
      setState(() {
        _data = data;
        _error = null;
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

  @override
  Widget build(BuildContext context) {
    if (_loading && _data == null) {
      return const Center(child: CircularProgressIndicator());
    }
    if (_error != null && _data == null) {
      return ErrorView(message: _error!, onRetry: _load);
    }
    final data = _data!;
    final theme = Theme.of(context);
    return RefreshIndicator(
      onRefresh: () => _load(),
      child: ListView(
        physics: const AlwaysScrollableScrollPhysics(),
        padding: const EdgeInsets.all(12),
        children: [
          if (_error != null)
            Padding(
              padding: const EdgeInsets.only(bottom: 8),
              child: Text(
                '刷新失败：$_error',
                style: TextStyle(color: theme.colorScheme.error),
              ),
            ),
          Card(
            margin: EdgeInsets.zero,
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Row(
                children: [
                  Icon(Icons.computer_rounded,
                      size: 36, color: theme.colorScheme.primary),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          data.hostname.isEmpty ? '面板主机' : data.hostname,
                          style: theme.textTheme.titleMedium?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          [
                            if (data.prettyDistro.isNotEmpty) data.prettyDistro,
                            if (data.kernelVersion.isNotEmpty)
                              'Kernel ${data.kernelVersion}',
                            if (data.kernelArch.isNotEmpty) data.kernelArch,
                          ].join(' · '),
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: theme.colorScheme.onSurfaceVariant,
                          ),
                        ),
                        if (data.ipV4Addr.isNotEmpty)
                          Text(
                            'IP ${data.ipV4Addr}',
                            style: theme.textTheme.bodySmall?.copyWith(
                              color: theme.colorScheme.onSurfaceVariant,
                            ),
                          ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 12),
          GridView.count(
            crossAxisCount: 2,
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            mainAxisSpacing: 10,
            crossAxisSpacing: 10,
            childAspectRatio: 1.35,
            children: [
              StatCard(
                title: 'CPU',
                value: formatPercent(data.cpuUsedPercent),
                subtitle: '${data.cpuCores} 核 · 负载 ${data.load1.toStringAsFixed(2)}',
                icon: Icons.memory,
                progress: data.cpuUsedPercent / 100,
                progressColor: data.cpuUsedPercent > 85
                    ? Colors.red
                    : theme.colorScheme.primary,
              ),
              StatCard(
                title: '内存',
                value: formatPercent(data.memoryUsedPercent),
                subtitle:
                    '${formatBytes(data.memoryUsed)} / ${formatBytes(data.memoryTotal)}',
                icon: Icons.developer_board,
                progress: data.memoryUsedPercent / 100,
                progressColor: data.memoryUsedPercent > 85
                    ? Colors.red
                    : theme.colorScheme.tertiary,
              ),
              StatCard(
                title: '交换分区',
                value: formatPercent(data.swapMemoryUsedPercent),
                subtitle:
                    '${formatBytes(data.swapMemoryUsed)} / ${formatBytes(data.swapMemoryTotal)}',
                icon: Icons.swap_horiz,
                progress: data.swapMemoryUsedPercent / 100,
              ),
              StatCard(
                title: '运行时间',
                value: data.timeSinceUptime.isEmpty
                    ? _formatUptime(data.uptime)
                    : data.timeSinceUptime,
                subtitle: '进程 ${data.procs}',
                icon: Icons.schedule,
              ),
            ],
          ),
          const SizedBox(height: 12),
          Card(
            margin: EdgeInsets.zero,
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '资源计数',
                    style: theme.textTheme.titleSmall
                        ?.copyWith(fontWeight: FontWeight.w600),
                  ),
                  const SizedBox(height: 12),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceAround,
                    children: [
                      _MiniStat(label: '网站', value: data.websiteNumber),
                      _MiniStat(label: '数据库', value: data.databaseNumber),
                      _MiniStat(label: '计划任务', value: data.cronjobNumber),
                      _MiniStat(label: '应用', value: data.appInstalledNumber),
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
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '网络与磁盘 I/O',
                    style: theme.textTheme.titleSmall
                        ?.copyWith(fontWeight: FontWeight.w600),
                  ),
                  const SizedBox(height: 10),
                  _InfoRow(
                    label: '发送',
                    value: formatBytes(data.netBytesSent),
                  ),
                  _InfoRow(
                    label: '接收',
                    value: formatBytes(data.netBytesRecv),
                  ),
                  _InfoRow(
                    label: '读',
                    value: formatBytes(data.ioReadBytes),
                  ),
                  _InfoRow(
                    label: '写',
                    value: formatBytes(data.ioWriteBytes),
                  ),
                ],
              ),
            ),
          ),
          if (data.disks.isNotEmpty) ...[
            const SizedBox(height: 12),
            Card(
              margin: EdgeInsets.zero,
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      '磁盘',
                      style: theme.textTheme.titleSmall
                          ?.copyWith(fontWeight: FontWeight.w600),
                    ),
                    const SizedBox(height: 8),
                    for (final disk in data.disks) ...[
                      Padding(
                        padding: const EdgeInsets.symmetric(vertical: 6),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Row(
                              children: [
                                Expanded(
                                  child: Text(
                                    disk.path.isEmpty ? disk.type : disk.path,
                                    style: theme.textTheme.bodyMedium,
                                  ),
                                ),
                                Text(
                                  '${formatBytes(disk.used)} / ${formatBytes(disk.total)}'
                                  ' · ${formatPercent(disk.usedPercent)}',
                                  style: theme.textTheme.bodySmall?.copyWith(
                                    color: theme.colorScheme.onSurfaceVariant,
                                  ),
                                ),
                              ],
                            ),
                            const SizedBox(height: 6),
                            ClipRRect(
                              borderRadius: BorderRadius.circular(4),
                              child: LinearProgressIndicator(
                                value: (disk.usedPercent / 100).clamp(0.0, 1.0),
                                minHeight: 6,
                                backgroundColor:
                                    theme.colorScheme.surfaceContainerHighest,
                                color: disk.usedPercent > 90
                                    ? Colors.red
                                    : theme.colorScheme.primary,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ],
                ),
              ),
            ),
          ],
          const SizedBox(height: 8),
          Center(
            child: Text(
              '每 5 秒自动刷新，下拉可手动刷新',
              style: theme.textTheme.bodySmall?.copyWith(
                color: theme.colorScheme.onSurfaceVariant,
              ),
            ),
          ),
        ],
      ),
    );
  }

  String _formatUptime(int seconds) {
    if (seconds <= 0) return '-';
    final days = seconds ~/ 86400;
    final hours = (seconds % 86400) ~/ 3600;
    final minutes = (seconds % 3600) ~/ 60;
    if (days > 0) return '$days 天 $hours 小时';
    if (hours > 0) return '$hours 小时 $minutes 分';
    return '$minutes 分钟';
  }
}

class _MiniStat extends StatelessWidget {
  final String label;
  final int value;

  const _MiniStat({required this.label, required this.value});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Column(
      children: [
        Text(
          '$value',
          style: theme.textTheme.titleLarge
              ?.copyWith(fontWeight: FontWeight.w700),
        ),
        const SizedBox(height: 2),
        Text(
          label,
          style: theme.textTheme.bodySmall?.copyWith(
            color: theme.colorScheme.onSurfaceVariant,
          ),
        ),
      ],
    );
  }
}

class _InfoRow extends StatelessWidget {
  final String label;
  final String value;

  const _InfoRow({required this.label, required this.value});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 3),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(label, style: theme.textTheme.bodyMedium),
          Text(value, style: theme.textTheme.bodyMedium),
        ],
      ),
    );
  }
}
