import 'dart:async';
import 'dart:math' as math;

import 'package:fl_chart/fl_chart.dart';
import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';

class MonitorPage extends StatefulWidget {
  const MonitorPage({super.key});

  @override
  State<MonitorPage> createState() => _MonitorPageState();
}

class _MonitorPageState extends State<MonitorPage> {
  int _rangeIndex = 1;
  static const _ranges = [
    ('1 小时', Duration(hours: 1)),
    ('6 小时', Duration(hours: 6)),
    ('24 小时', Duration(hours: 24)),
    ('7 天', Duration(days: 7)),
  ];

  List<MonitorPoint> _points = const [];
  bool _loading = true;
  bool _autoRefresh = true;
  Timer? _timer;
  String? _error;

  @override
  void initState() {
    super.initState();
    _load();
    _startAutoRefresh();
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  void _startAutoRefresh() {
    _timer?.cancel();
    if (!_autoRefresh) return;
    _timer = Timer.periodic(const Duration(seconds: 30), (_) {
      if (mounted && !_loading) _load(silent: true);
    });
  }

  void _toggleAutoRefresh() {
    setState(() => _autoRefresh = !_autoRefresh);
    _startAutoRefresh();
    if (_autoRefresh) _load(silent: true);
  }

  Future<void> _load({bool silent = false}) async {
    if (!silent) {
      setState(() {
        _loading = true;
        _error = null;
      });
    }
    try {
      final api = context.read<AppState>().api!;
      final end = DateTime.now();
      final start = end.subtract(_ranges[_rangeIndex].$2);
      final points = await api.loadMonitor(start: start, end: end);
      if (!mounted) return;
      setState(() {
        _points = points;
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
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: const Text('系统监控'),
        actions: [
          IconButton(
            tooltip: _autoRefresh ? '关闭自动刷新（每 30 秒）' : '开启自动刷新（每 30 秒）',
            onPressed: _toggleAutoRefresh,
            icon: Icon(
              _autoRefresh ? Icons.sync : Icons.sync_disabled,
              color: _autoRefresh ? theme.colorScheme.primary : null,
            ),
          ),
          IconButton(
            tooltip: '刷新',
            onPressed: _loading ? null : _load,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(12, 8, 12, 4),
            child: SegmentedButton<int>(
              showSelectedIcon: false,
              segments: [
                for (var i = 0; i < _ranges.length; i++)
                  ButtonSegment(value: i, label: Text(_ranges[i].$1)),
              ],
              selected: {_rangeIndex},
              onSelectionChanged: (value) {
                setState(() => _rangeIndex = value.first);
                _load();
              },
            ),
          ),
          Expanded(
            child: _loading && _points.isEmpty
                ? const Center(child: CircularProgressIndicator())
                : _error != null && _points.isEmpty
                    ? ErrorView(message: _error!, onRetry: _load)
                    : _points.isEmpty
                        ? Center(
                            child: Padding(
                              padding: const EdgeInsets.all(24),
                              child: Text(
                                '这段区间没有监控数据。\n请确认 1Panel 已开启监控并且已积累数据。',
                                textAlign: TextAlign.center,
                                style: theme.textTheme.bodyMedium?.copyWith(
                                  color: theme.colorScheme.onSurfaceVariant,
                                ),
                              ),
                            ),
                          )
                        : RefreshIndicator(
                            onRefresh: _load,
                            child: ListView(
                              physics: const AlwaysScrollableScrollPhysics(),
                              padding: const EdgeInsets.all(12),
                              children: [
                                Padding(
                                  padding: const EdgeInsets.only(bottom: 8),
                                  child: Text(
                                    _autoRefresh
                                        ? '每 30 秒自动刷新'
                                        : '自动刷新已关闭',
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: theme.colorScheme.onSurfaceVariant,
                                    ),
                                  ),
                                ),
                                _buildPercentCard(
                                  title: 'CPU 与内存',
                                  firstValue: _points.last.cpu,
                                  secondValue: _points.last.memory,
                                  firstSpots: _spots(
                                    (p) => p.cpu,
                                    clampMax: 100,
                                  ),
                                  secondSpots: _spots(
                                    (p) => p.memory,
                                    clampMax: 100,
                                  ),
                                  firstLabel: 'CPU',
                                  secondLabel: '内存',
                                  firstColor: Colors.blue,
                                  secondColor: Colors.teal,
                                  format: (v) => '${v.toStringAsFixed(1)}%',
                                  maxY: 100,
                                ),
                                const SizedBox(height: 12),
                                _buildRateCard(
                                  title: '网络',
                                  firstValue: _points.last.netUp,
                                  secondValue: _points.last.netDown,
                                  firstSpots: _spots((p) => p.netUp),
                                  secondSpots: _spots((p) => p.netDown),
                                  firstLabel: '上行',
                                  secondLabel: '下行',
                                  firstColor: Colors.orange,
                                  secondColor: Colors.green,
                                ),
                                const SizedBox(height: 12),
                                _buildRateCard(
                                  title: '磁盘 I/O',
                                  firstValue: _points.last.ioRead,
                                  secondValue: _points.last.ioWrite,
                                  firstSpots: _spots((p) => p.ioRead),
                                  secondSpots: _spots((p) => p.ioWrite),
                                  firstLabel: '读',
                                  secondLabel: '写',
                                  firstColor: Colors.purple,
                                  secondColor: Colors.redAccent,
                                ),
                                const SizedBox(height: 12),
                                _ChartCard(
                                  title: '系统负载',
                                  startTime: _points.first.time,
                                  spotsList: [
                                    _Series(
                                      label: '1 分钟',
                                      color: Colors.indigo,
                                      spots: _spots((p) => p.load1),
                                      valueText:
                                          _points.last.load1.toStringAsFixed(2),
                                    ),
                                    _Series(
                                      label: '5 分钟',
                                      color: Colors.lightBlue,
                                      spots: _spots((p) => p.load5),
                                      valueText:
                                          _points.last.load5.toStringAsFixed(2),
                                    ),
                                    _Series(
                                      label: '15 分钟',
                                      color: Colors.cyan,
                                      spots: _spots((p) => p.load15),
                                      valueText: _points.last.load15
                                          .toStringAsFixed(2),
                                    ),
                                  ],
                                  formatY: (v) => v.toStringAsFixed(1),
                                ),
                              ],
                            ),
                          ),
          ),
        ],
      ),
    );
  }

  List<FlSpot> _spots(double Function(MonitorPoint) selector,
      {double? clampMax}) {
    final first = _points.first.time;
    return [
      for (final p in _points)
        FlSpot(
          p.time.difference(first).inSeconds / 60.0,
          clampMax == null
              ? selector(p)
              : selector(p).clamp(0, clampMax).toDouble(),
        ),
    ];
  }

  Widget _buildPercentCard({
    required String title,
    required double firstValue,
    required double secondValue,
    required List<FlSpot> firstSpots,
    required List<FlSpot> secondSpots,
    required String firstLabel,
    required String secondLabel,
    required Color firstColor,
    required Color secondColor,
    required String Function(double) format,
    double? maxY,
  }) {
    return _ChartCard(
      title: title,
      startTime: _points.first.time,
      spotsList: [
        _Series(
          label: firstLabel,
          color: firstColor,
          spots: firstSpots,
          valueText: format(firstValue),
        ),
        _Series(
          label: secondLabel,
          color: secondColor,
          spots: secondSpots,
          valueText: format(secondValue),
        ),
      ],
      maxY: maxY,
      minY: 0,
      formatY: (v) => v.toStringAsFixed(0),
    );
  }

  Widget _buildRateCard({
    required String title,
    required double firstValue,
    required double secondValue,
    required List<FlSpot> firstSpots,
    required List<FlSpot> secondSpots,
    required String firstLabel,
    required String secondLabel,
    required Color firstColor,
    required Color secondColor,
  }) {
    return _ChartCard(
      title: title,
      startTime: _points.first.time,
      spotsList: [
        _Series(
          label: firstLabel,
          color: firstColor,
          spots: firstSpots,
          valueText: '${formatBytes(firstValue)}/s',
        ),
        _Series(
          label: secondLabel,
          color: secondColor,
          spots: secondSpots,
          valueText: '${formatBytes(secondValue)}/s',
        ),
      ],
      minY: 0,
      formatY: (v) => formatBytes(v),
    );
  }
}

class _Series {
  final String label;
  final Color color;
  final List<FlSpot> spots;
  final String valueText;

  const _Series({
    required this.label,
    required this.color,
    required this.spots,
    required this.valueText,
  });
}

class _ChartCard extends StatelessWidget {
  final String title;
  final DateTime startTime;
  final List<_Series> spotsList;
  final double? maxY;
  final double minY;
  final String Function(double) formatY;

  const _ChartCard({
    required this.title,
    required this.startTime,
    required this.spotsList,
    required this.formatY,
    this.maxY,
    this.minY = 0,
  });

  double get _xMax {
    double maxX = 0;
    for (final series in spotsList) {
      for (final spot in series.spots) {
        if (spot.x > maxX) maxX = spot.x;
      }
    }
    return maxX <= 0 ? 60 : maxX;
  }

  double get _yMax {
    if (maxY != null) return maxY!;
    double maxValue = 0;
    for (final series in spotsList) {
      for (final spot in series.spots) {
        if (spot.y > maxValue) maxValue = spot.y;
      }
    }
    if (maxValue <= 0) return 1;
    final exp = math.pow(10, (math.log(maxValue) / math.ln10).floor()).toDouble();
    return ((maxValue / exp).ceil() * exp) * 1.1;
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final xInterval = _xMax / 3;
    final yMax = _yMax;
    final yInterval = yMax / 4 <= 0 ? 1.0 : yMax / 4;
    return Card(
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
                    title,
                    style: theme.textTheme.titleSmall
                        ?.copyWith(fontWeight: FontWeight.w600),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 6),
            Wrap(
              spacing: 12,
              runSpacing: 4,
              children: [
                for (final series in spotsList)
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Container(
                        width: 8,
                        height: 8,
                        decoration: BoxDecoration(
                          color: series.color,
                          shape: BoxShape.circle,
                        ),
                      ),
                      const SizedBox(width: 4),
                      Text(
                        '${series.label} ${series.valueText}',
                        style: theme.textTheme.bodySmall,
                      ),
                    ],
                  ),
              ],
            ),
            const SizedBox(height: 12),
            SizedBox(
              height: 190,
              child: LineChart(
                LineChartData(
                  minX: 0,
                  maxX: _xMax,
                  minY: minY,
                  maxY: yMax,
                  gridData: FlGridData(
                    show: true,
                    drawVerticalLine: false,
                    horizontalInterval: yInterval,
                    getDrawingHorizontalLine: (_) => FlLine(
                      color: theme.colorScheme.outlineVariant
                          .withValues(alpha: 0.5),
                      strokeWidth: 1,
                    ),
                  ),
                  borderData: FlBorderData(show: false),
                  titlesData: FlTitlesData(
                    topTitles: const AxisTitles(
                      sideTitles: SideTitles(showTitles: false),
                    ),
                    rightTitles: const AxisTitles(
                      sideTitles: SideTitles(showTitles: false),
                    ),
                    leftTitles: AxisTitles(
                      sideTitles: SideTitles(
                        showTitles: true,
                        reservedSize: 46,
                        interval: yInterval,
                        getTitlesWidget: (value, meta) => Padding(
                          padding: const EdgeInsets.only(right: 4),
                          child: Text(
                            formatY(value),
                            style: theme.textTheme.labelSmall,
                            textAlign: TextAlign.right,
                          ),
                        ),
                      ),
                    ),
                    bottomTitles: AxisTitles(
                      sideTitles: SideTitles(
                        showTitles: true,
                        reservedSize: 24,
                        interval: xInterval,
                        getTitlesWidget: (value, meta) {
                          final time =
                              startTime.add(Duration(minutes: value.round()));
                          final text =
                              '${time.hour.toString().padLeft(2, '0')}:${time.minute.toString().padLeft(2, '0')}';
                          return Padding(
                            padding: const EdgeInsets.only(top: 4),
                            child: Text(
                              text,
                              style: theme.textTheme.labelSmall,
                            ),
                          );
                        },
                      ),
                    ),
                  ),
                  lineBarsData: [
                    for (final series in spotsList)
                      LineChartBarData(
                        spots: series.spots,
                        isCurved: true,
                        preventCurveOverShooting: true,
                        color: series.color,
                        barWidth: 2,
                        isStrokeCapRound: true,
                        dotData: const FlDotData(show: false),
                        belowBarData: BarAreaData(
                          show: spotsList.length == 1,
                          color: series.color.withValues(alpha: 0.12),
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
