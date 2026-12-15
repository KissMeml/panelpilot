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
      return const MiuixLoadingView(label: '正在读取面板信息…');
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
        padding: const EdgeInsets.fromLTRB(16, 4, 16, 24),
        children: [
          if (_error != null)
            Padding(
              padding: const EdgeInsets.only(bottom: 8),
              child: Text(
                '刷新失败：$_error',
                style: TextStyle(color: theme.colorScheme.error),
              ),
            ),
          MiuixGlass(
            padding: const EdgeInsets.all(18),
            borderRadius: BorderRadius.circular(28),
            gradient: const LinearGradient(
              begin: Alignment.topLeft,
              end: Alignment.bottomRight,
              colors: [
                Color(0xFF4C8FFF),
                Color(0xFF2F6BEB),
                Color(0xFF2358D8),
              ],
            ),
            child: Row(
              children: [
                Container(
                  width: 56,
                  height: 56,
                  decoration: BoxDecoration(
                    color: Colors.white.withValues(alpha: 0.2),
                    borderRadius: BorderRadius.circular(18),
                    border: Border.all(
                      color: Colors.white.withValues(alpha: 0.45),
                    ),
                  ),
                  child: const Icon(
                    Icons.dns_rounded,
                    size: 30,
                    color: Colors.white,
                  ),
                ),
                const SizedBox(width: 14),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        data.hostname.isEmpty ? '面板主机' : data.hostname,
                        style: const TextStyle(
                          color: Colors.white,
                          fontSize: 18,
                          fontWeight: FontWeight.w800,
                        ),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        [
                          if (data.prettyDistro.isNotEmpty) data.prettyDistro,
                          if (data.kernelVersion.isNotEmpty)
                            'Kernel ${data.kernelVersion}',
                        ].join(' · '),
                        style: TextStyle(
                          color: Colors.white.withValues(alpha: 0.86),
                          fontSize: 12,
                        ),
                        maxLines: 2,
                        overflow: TextOverflow.ellipsis,
                      ),
                      if (data.ipV4Addr.isNotEmpty) ...[
                        const SizedBox(height: 8),
                        Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 10,
                            vertical: 4,
                          ),
                          decoration: BoxDecoration(
                            color: Colors.white.withValues(alpha: 0.18),
                            borderRadius: BorderRadius.circular(999),
                          ),
                          child: Text(
                            'IP ${data.ipV4Addr}',
                            style: const TextStyle(
                              color: Colors.white,
                              fontSize: 11,
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ),
                      ],
                    ],
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 18),
          const MiuixSectionTitle(title: '实时状态'),
          Row(
            children: [
              Expanded(
                child: SizedBox(
                  height: 164,
                  child: StatCard(
                    title: 'CPU',
                    value: formatPercent(data.cpuUsedPercent),
                    subtitle:
                        '${data.cpuCores} 核 · 负载 ${data.load1.toStringAsFixed(2)}',
                    icon: Icons.memory_rounded,
                    progress: data.cpuUsedPercent / 100,
                    progressColor: data.cpuUsedPercent > 85
                        ? MiuixColors.danger
                        : MiuixColors.blue,
                  ),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: SizedBox(
                  height: 164,
                  child: StatCard(
                    title: '内存',
                    value: formatPercent(data.memoryUsedPercent),
                    subtitle:
                        '${formatBytes(data.memoryUsed)} / ${formatBytes(data.memoryTotal)}',
                    icon: Icons.developer_board_rounded,
                    progress: data.memoryUsedPercent / 100,
                    progressColor: data.memoryUsedPercent > 85
                        ? MiuixColors.danger
                        : MiuixColors.mint,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                child: SizedBox(
                  height: 164,
                  child: StatCard(
                    title: '交换分区',
                    value: formatPercent(data.swapMemoryUsedPercent),
                    subtitle:
                        '${formatBytes(data.swapMemoryUsed)} / ${formatBytes(data.swapMemoryTotal)}',
                    icon: Icons.swap_horiz_rounded,
                    progress: data.swapMemoryUsedPercent / 100,
                    progressColor: MiuixColors.blueLight,
                  ),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: SizedBox(
                  height: 164,
                  child: StatCard(
                    title: '运行时间',
                    value: data.timeSinceUptime.isEmpty
                        ? _formatUptime(data.uptime)
                        : data.timeSinceUptime,
                    subtitle: '进程 ${data.procs}',
                    icon: Icons.schedule_rounded,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 18),
          const MiuixSectionTitle(title: '资源计数'),
          MiuixCard(
            padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 16),
            child: Row(
              children: [
                _MiniStat(
                  icon: Icons.language_rounded,
                  label: '网站',
                  value: data.websiteNumber,
                ),
                _MiniStat(
                  icon: Icons.storage_rounded,
                  label: '数据库',
                  value: data.databaseNumber,
                ),
                _MiniStat(
                  icon: Icons.schedule_rounded,
                  label: '计划任务',
                  value: data.cronjobNumber,
                ),
                _MiniStat(
                  icon: Icons.apps_rounded,
                  label: '应用',
                  value: data.appInstalledNumber,
                ),
              ],
            ),
          ),
          const SizedBox(height: 18),
          const MiuixSectionTitle(title: '网络与磁盘 I/O'),
          Row(
            children: [
              Expanded(
                child: MiuixCard(
                  padding: const EdgeInsets.all(14),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Row(
                        children: [
                          MiuixIconBadge(
                            icon: Icons.swap_vert_rounded,
                            size: 28,
                          ),
                          SizedBox(width: 8),
                          Text(
                            '网络',
                            style: TextStyle(
                              fontWeight: FontWeight.w700,
                              fontSize: 13,
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 12),
                      _IoRow(
                        label: '发送',
                        value: formatBytes(data.netBytesSent),
                      ),
                      _IoRow(
                        label: '接收',
                        value: formatBytes(data.netBytesRecv),
                      ),
                    ],
                  ),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: MiuixCard(
                  padding: const EdgeInsets.all(14),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Row(
                        children: [
                          MiuixIconBadge(
                            icon: Icons.storage_rounded,
                            size: 28,
                          ),
                          SizedBox(width: 8),
                          Text(
                            '磁盘 I/O',
                            style: TextStyle(
                              fontWeight: FontWeight.w700,
                              fontSize: 13,
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 12),
                      _IoRow(
                        label: '读',
                        value: formatBytes(data.ioReadBytes),
                      ),
                      _IoRow(
                        label: '写',
                        value: formatBytes(data.ioWriteBytes),
                      ),
                    ],
                  ),
                ),
              ),
            ],
          ),
          if (data.disks.isNotEmpty) ...[
            const SizedBox(height: 18),
            const MiuixSectionTitle(title: '磁盘'),
            MiuixCard(
              padding: const EdgeInsets.all(16),
              child: Column(
                children: [
                  for (var i = 0; i < data.disks.length; i++) ...[
                    if (i > 0)
                      const Padding(
                        padding: EdgeInsets.symmetric(vertical: 12),
                        child: Divider(height: 1),
                      ),
                    _DiskRow(disk: data.disks[i]),
                  ],
                ],
              ),
            ),
          ],
          const SizedBox(height: 18),
          Center(
            child: Text(
              '每 5 秒自动刷新 · 下拉可手动刷新',
              style: theme.textTheme.bodySmall?.copyWith(
                color: MiuixColors.inkSoft.withValues(alpha: 0.75),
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
  final IconData icon;
  final String label;
  final int value;

  const _MiniStat({
    required this.icon,
    required this.label,
    required this.value,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Expanded(
      child: Column(
        children: [
          MiuixIconBadge(icon: icon, size: 34),
          const SizedBox(height: 8),
          Text(
            '$value',
            style: theme.textTheme.titleLarge?.copyWith(
              fontWeight: FontWeight.w800,
              fontSize: 20,
            ),
          ),
          const SizedBox(height: 2),
          Text(
            label,
            style: theme.textTheme.bodySmall?.copyWith(
              color: MiuixColors.inkSoft,
              fontSize: 11.5,
            ),
          ),
        ],
      ),
    );
  }
}

class _IoRow extends StatelessWidget {
  final String label;
  final String value;

  const _IoRow({required this.label, required this.value});

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            label,
            style: const TextStyle(
              color: MiuixColors.inkSoft,
              fontSize: 12.5,
            ),
          ),
          Text(
            value,
            style: const TextStyle(
              color: MiuixColors.ink,
              fontWeight: FontWeight.w700,
              fontSize: 12.5,
            ),
          ),
        ],
      ),
    );
  }
}

class _DiskRow extends StatelessWidget {
  final DiskData disk;

  const _DiskRow({required this.disk});

  @override
  Widget build(BuildContext context) {
    final danger = disk.usedPercent > 90;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            const Icon(
              Icons.save_outlined,
              size: 16,
              color: MiuixColors.blue,
            ),
            const SizedBox(width: 6),
            Expanded(
              child: Text(
                disk.path.isEmpty ? disk.type : disk.path,
                style: const TextStyle(
                  fontWeight: FontWeight.w600,
                  fontSize: 13.5,
                ),
              ),
            ),
            Text(
              formatPercent(disk.usedPercent),
              style: TextStyle(
                color: danger ? MiuixColors.danger : MiuixColors.blueDeep,
                fontWeight: FontWeight.w700,
                fontSize: 12.5,
              ),
            ),
          ],
        ),
        const SizedBox(height: 8),
        ClipRRect(
          borderRadius: BorderRadius.circular(8),
          child: SizedBox(
            height: 8,
            child: Stack(
              children: [
                Container(color: const Color(0xFFE4EDFF)),
                FractionallySizedBox(
                  widthFactor: (disk.usedPercent / 100).clamp(0.0, 1.0),
                  child: Container(
                    decoration: BoxDecoration(
                      gradient: LinearGradient(
                        colors: danger
                            ? const [Color(0xFFFFA0AB), MiuixColors.danger]
                            : const [
                                Color(0xFF7DB1FF),
                                MiuixColors.blue,
                              ],
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 6),
        Text(
          '${formatBytes(disk.used)} / ${formatBytes(disk.total)}',
          style: const TextStyle(
            color: MiuixColors.inkSoft,
            fontSize: 11.5,
          ),
        ),
      ],
    );
  }
}
