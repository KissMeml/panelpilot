import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';

class FirewallPage extends StatefulWidget {
  const FirewallPage({super.key});

  @override
  State<FirewallPage> createState() => _FirewallPageState();
}

class _FirewallPageState extends State<FirewallPage> {
  FirewallBaseData? _base;
  List<FirewallRule> _rules = const [];
  bool _loading = true;
  bool _operating = false;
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
      final base = await api.loadFirewallBase();
      final rules = base.isActive ? await api.loadFirewallRules(base) : <FirewallRule>[];
      if (!mounted) return;
      setState(() {
        _base = base;
        _rules = rules;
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

  Future<void> _toggle(bool start) async {
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.operateFirewall(start);
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(start ? '防火墙已启动' : '防火墙已停止')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('操作失败：$e')),
      );
    }
  }

  List<String> _parsePorts(String input) {
    final tokens = input
        .split(RegExp(r'[,，;；\s]+'))
        .map((e) => e.trim())
        .where((e) => e.isNotEmpty);
    final result = <String>[];
    for (final token in tokens) {
      final match = RegExp(r'^(\d+)(?:[:-](\d+))?$').firstMatch(token);
      if (match == null) {
        throw FormatException('端口格式不正确：$token');
      }
      final start = int.parse(match.group(1)!);
      final end = match.group(2) == null ? start : int.parse(match.group(2)!);
      if (start < 1 || start > 65535 || end < start || end > 65535) {
        throw FormatException('端口需在 1-65535 范围内：$token');
      }
      final normalized = start == end ? '$start' : '$start-$end';
      if (!result.contains(normalized)) result.add(normalized);
    }
    if (result.isEmpty) {
      throw const FormatException('请输入至少一个端口');
    }
    return result;
  }

  Future<void> _addRule() async {
    final base = _base;
    if (base == null || !base.isActive) return;
    final portController = TextEditingController();
    final sourceController = TextEditingController();
    final descController = TextEditingController();
    String protocol = 'tcp';
    String action = 'accept';
    String familyChoice = 'auto';
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setDialogState) => AlertDialog(
          title: const Text('添加防火墙规则'),
          content: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                TextField(
                  controller: portController,
                  decoration: const InputDecoration(
                    labelText: '端口',
                    hintText: '例如 8080、8000-8010，多端口用逗号分隔',
                    border: kMiuixInputBorder,
                  ),
                ),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: DropdownButtonFormField<String>(
                        initialValue: protocol,
                        decoration: const InputDecoration(
                          labelText: '协议',
                          border: kMiuixInputBorder,
                          isDense: true,
                        ),
                        items: const [
                          DropdownMenuItem(value: 'tcp', child: Text('TCP')),
                          DropdownMenuItem(value: 'udp', child: Text('UDP')),
                        ],
                        onChanged: (value) {
                          if (value != null) {
                            setDialogState(() => protocol = value);
                          }
                        },
                      ),
                    ),
                    const SizedBox(width: 10),
                    Expanded(
                      child: DropdownButtonFormField<String>(
                        initialValue: action,
                        decoration: const InputDecoration(
                          labelText: '动作',
                          border: kMiuixInputBorder,
                          isDense: true,
                        ),
                        items: const [
                          DropdownMenuItem(value: 'accept', child: Text('允许')),
                          DropdownMenuItem(value: 'drop', child: Text('拒绝')),
                        ],
                        onChanged: (value) {
                          if (value != null) {
                            setDialogState(() => action = value);
                          }
                        },
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                DropdownButtonFormField<String>(
                  initialValue: familyChoice,
                  decoration: const InputDecoration(
                    labelText: '地址族',
                    helperText: '自动会按来源 IP 判断；firewalld/ufw 由系统统一处理',
                    border: kMiuixInputBorder,
                    isDense: true,
                  ),
                  items: const [
                    DropdownMenuItem(value: 'auto', child: Text('自动')),
                    DropdownMenuItem(value: 'ipv4', child: Text('IPv4')),
                    DropdownMenuItem(value: 'ipv6', child: Text('IPv6')),
                  ],
                  onChanged: (value) {
                    if (value != null) {
                      setDialogState(() => familyChoice = value);
                    }
                  },
                ),
                const SizedBox(height: 12),
                TextField(
                  controller: sourceController,
                  decoration: const InputDecoration(
                    labelText: '来源 IP（可选）',
                    hintText: '留空表示所有来源，支持 CIDR',
                    border: kMiuixInputBorder,
                  ),
                ),
                const SizedBox(height: 12),
                TextField(
                  controller: descController,
                  decoration: const InputDecoration(
                    labelText: '备注（可选）',
                    border: kMiuixInputBorder,
                  ),
                ),
              ],
            ),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.of(context).pop(false),
              child: const Text('取消'),
            ),
            FilledButton(
              onPressed: () => Navigator.of(context).pop(true),
              child: const Text('添加'),
            ),
          ],
        ),
      ),
    );
    final port = portController.text.trim();
    final source = sourceController.text.trim();
    final description = descController.text.trim();
    portController.dispose();
    sourceController.dispose();
    descController.dispose();
    if (result != true || !mounted) return;
    final List<String> ports;
    try {
      ports = _parsePorts(port);
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(e.toString().replaceFirst('FormatException: ', ''))),
      );
      return;
    }
    if (source.isNotEmpty) {
      if (familyChoice == 'ipv6' && !source.contains(':')) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('已选择 IPv6，但来源地址不是 IPv6')),
        );
        return;
      }
      if (familyChoice == 'ipv4' && source.contains(':')) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('已选择 IPv4，但来源地址是 IPv6')),
        );
        return;
      }
    }
    try {
      final api = context.read<AppState>().api!;
      await api.createFirewallRule(
        base: base,
        ports: ports,
        protocol: protocol,
        sourceAddress: source,
        action: action,
        description: description,
        family: familyChoice,
      );
      if (!mounted) return;
      final familyLabel = familyChoice == 'ipv4'
          ? 'IPv4'
          : familyChoice == 'ipv6'
              ? 'IPv6'
              : base.backend == 'firewalld' || base.backend == 'ufw'
                  ? 'IPv4/IPv6'
                  : '自动地址族';
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            '已提交：$familyLabel $protocol/${ports.join(', ')} $action',
          ),
        ),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('添加失败：$e')),
      );
    }
  }

  Future<void> _deleteRule(FirewallRule rule) async {
    final label = rule.destinationPort.isEmpty
        ? rule.protocol
        : '${rule.protocol}/${rule.destinationPort}';
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除规则'),
        content: Text('确定删除规则「$label」吗？'),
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
      await api.deleteFirewallRule(rule);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('规则已删除')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  String _actionLabel(String action) {
    switch (action) {
      case 'accept':
        return '允许';
      case 'drop':
        return '拒绝';
      case 'reject':
        return '拒绝';
      default:
        return action;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final base = _base;
    return Scaffold(
      appBar: AppBar(
        title: const Text('防火墙'),
        actions: [
          IconButton(
            tooltip: '刷新',
            onPressed: _loading ? null : _load,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      floatingActionButton: base != null && base.isActive
          ? FloatingActionButton(
              onPressed: _addRule,
              tooltip: '添加规则',
              child: const Icon(Icons.add),
            )
          : null,
      body: _loading && base == null
          ? const MiuixListSkeleton()
          : _error != null && base == null
              ? ErrorView(message: _error!, onRetry: _load)
              : RefreshIndicator(
                  onRefresh: _load,
                  child: ListView(
                    physics: const AlwaysScrollableScrollPhysics(),
                    padding: const EdgeInsets.fromLTRB(16, 4, 16, 28),
                    children: [
                      if (base != null)
                        MiuixGlass(
                          padding: const EdgeInsets.all(16),
                          borderRadius: BorderRadius.circular(28),
                          child: Row(
                            children: [
                              MiuixIconBadge(
                                icon: base.isActive
                                    ? Icons.shield_rounded
                                    : Icons.shield_outlined,
                                size: 50,
                                gradient: base.isActive,
                              ),
                              const SizedBox(width: 14),
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(
                                      base.backend.isEmpty
                                          ? '防火墙'
                                          : '防火墙 · ${base.backend}',
                                      style: const TextStyle(
                                        fontSize: 16,
                                        fontWeight: FontWeight.w800,
                                        color: MiuixColors.ink,
                                      ),
                                    ),
                                    const SizedBox(height: 4),
                                    Text(
                                      base.isActive ? '已启动' : '未启动',
                                      style: TextStyle(
                                        color: base.isActive
                                            ? MiuixColors.mint
                                            : MiuixColors.inkSoft,
                                        fontSize: 12.5,
                                        fontWeight: FontWeight.w600,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                              if (_operating)
                                const MiuixSpinner(size: 20, strokeWidth: 2)
                              else
                                Switch(
                                  value: base.isActive,
                                  onChanged: (value) => _toggle(value),
                                ),
                            ],
                          ),
                        ),
                      const SizedBox(height: 18),
                      if (_error != null)
                        Padding(
                          padding: const EdgeInsets.only(bottom: 8),
                          child: Text(
                            _error!,
                            style: TextStyle(color: theme.colorScheme.error),
                          ),
                        ),
                      if (base != null && base.isActive)
                        const MiuixSectionTitle(title: '规则列表'),
                      if (base != null && !base.isActive)
                        Padding(
                          padding: const EdgeInsets.symmetric(vertical: 32),
                          child: Center(
                            child: Text(
                              '防火墙未启动，启动后可以管理规则',
                              style: theme.textTheme.bodyMedium?.copyWith(
                                color: theme.colorScheme.onSurfaceVariant,
                              ),
                            ),
                          ),
                        )
                      else if (_rules.isEmpty)
                        Padding(
                          padding: const EdgeInsets.symmetric(vertical: 32),
                          child: Center(
                            child: Text(
                              '暂无防火墙规则',
                              style: theme.textTheme.bodyMedium?.copyWith(
                                color: theme.colorScheme.onSurfaceVariant,
                              ),
                            ),
                          ),
                        )
                      else
                        for (final rule in _rules)
                          Card(
                            margin: const EdgeInsets.only(bottom: 10),
                            child: Padding(
                              padding: const EdgeInsets.all(12),
                              child: Row(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Container(
                                    width: 38,
                                    height: 38,
                                    decoration: BoxDecoration(
                                      color: (rule.isAllow
                                              ? MiuixColors.mint
                                              : MiuixColors.danger)
                                          .withValues(alpha: 0.13),
                                      borderRadius: BorderRadius.circular(13),
                                    ),
                                    child: Icon(
                                      rule.isAllow
                                          ? Icons.check_rounded
                                          : Icons.block_rounded,
                                      size: 19,
                                      color: rule.isAllow
                                          ? MiuixColors.mint
                                          : MiuixColors.danger,
                                    ),
                                  ),
                                  const SizedBox(width: 10),
                                  Expanded(
                                    child: Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Row(
                                          children: [
                                            Container(
                                              padding:
                                                  const EdgeInsets.symmetric(
                                                horizontal: 8,
                                                vertical: 2,
                                              ),
                                              decoration: BoxDecoration(
                                                color: (rule.isAllow
                                                        ? MiuixColors.mint
                                                        : MiuixColors.danger)
                                                    .withValues(alpha: 0.14),
                                                borderRadius:
                                                    BorderRadius.circular(20),
                                              ),
                                              child: Text(
                                                _actionLabel(rule.action),
                                                style: theme
                                                    .textTheme.labelSmall
                                                    ?.copyWith(
                                                  color: rule.isAllow
                                                      ? MiuixColors.mint
                                                      : MiuixColors.danger,
                                                  fontWeight: FontWeight.w700,
                                                ),
                                              ),
                                            ),
                                            const SizedBox(width: 8),
                                            Expanded(
                                              child: Text(
                                                [
                                                  if (rule.protocol.isNotEmpty)
                                                    rule.protocol.toUpperCase(),
                                                  if (rule.destinationPort
                                                      .isNotEmpty)
                                                    '端口 ${rule.destinationPort}',
                                                ].join(' · '),
                                                style: const TextStyle(
                                                  fontWeight: FontWeight.w700,
                                                  fontSize: 13.5,
                                                  color: MiuixColors.ink,
                                                ),
                                              ),
                                            ),
                                          ],
                                        ),
                                        if (rule.sourceAddress.isNotEmpty)
                                          Padding(
                                            padding:
                                                const EdgeInsets.only(top: 6),
                                            child: Text(
                                              '来源 ${rule.sourceAddress}',
                                              style: const TextStyle(
                                                color: MiuixColors.inkSoft,
                                                fontSize: 12,
                                              ),
                                            ),
                                          ),
                                        if (rule.description.isNotEmpty)
                                          Padding(
                                            padding:
                                                const EdgeInsets.only(top: 3),
                                            child: Text(
                                              rule.description,
                                              style: const TextStyle(
                                                color: MiuixColors.inkSoft,
                                                fontSize: 12,
                                              ),
                                            ),
                                          ),
                                        if (rule.protected || rule.isWhitelist)
                                          Padding(
                                            padding:
                                                const EdgeInsets.only(top: 6),
                                            child: Text(
                                              rule.isWhitelist
                                                  ? '面板端口白名单规则'
                                                  : '系统保护规则',
                                              style: const TextStyle(
                                                color: MiuixColors.inkSoft,
                                                fontSize: 11,
                                              ),
                                            ),
                                          ),
                                      ],
                                    ),
                                  ),
                                  if (rule.canDelete)
                                    IconButton(
                                      tooltip: '删除',
                                      icon: const Icon(
                                        Icons.delete_outline_rounded,
                                        size: 20,
                                      ),
                                      onPressed: () => _deleteRule(rule),
                                    )
                                  else
                                    Padding(
                                      padding: const EdgeInsets.all(8),
                                      child: Icon(
                                        Icons.lock_outline_rounded,
                                        size: 18,
                                        color:
                                            theme.colorScheme.onSurfaceVariant,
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
