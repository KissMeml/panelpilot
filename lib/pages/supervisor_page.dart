import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';

class SupervisorPage extends StatefulWidget {
  const SupervisorPage({super.key});

  @override
  State<SupervisorPage> createState() => _SupervisorPageState();
}

class _SupervisorPageState extends State<SupervisorPage> {
  SupervisorStatus? _status;
  List<SupervisorProcessItem> _processes = const [];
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
      final status = await api.loadSupervisorStatus();
      final processes = await api.loadSupervisorProcesses();
      if (!mounted) return;
      setState(() {
        _status = status;
        _processes = processes;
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

  Future<void> _operateSupervisor(String operate) async {
    final label = operate == 'start'
        ? '启动'
        : operate == 'stop'
            ? '停止'
            : '重启';
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.operateSupervisor(operate);
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Supervisor $label已提交')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('$label失败：$e')),
      );
    }
  }

  Future<void> _operateProcess(SupervisorProcessItem item, String operate) async {
    final label = operate == 'start'
        ? '启动'
        : operate == 'stop'
            ? '停止'
            : operate == 'restart'
                ? '重启'
                : '删除';
    if (operate == 'delete') {
      final confirmed = await showDialog<bool>(
        context: context,
        builder: (context) => AlertDialog(
          title: const Text('删除进程'),
          content: Text(
            '确定删除 Supervisor 进程「${item.name}」吗？\n'
            '会同时删除它的配置和日志文件。',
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
    }
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.operateSupervisorProcess(operate: operate, name: item.name);
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('${item.name}：$label已提交')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('$label失败：$e')),
      );
    }
  }

  Future<void> _edit([SupervisorProcessItem? item]) async {
    final changed = await Navigator.of(context).push<bool>(
      MaterialPageRoute(
        builder: (_) => SupervisorEditPage(item: item),
      ),
    );
    if (changed == true && mounted) _load();
  }

  void _openLogs(SupervisorProcessItem item) {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (_) => SupervisorLogPage(process: item),
      ),
    );
  }

  Color _processColor(BuildContext context, String status) {
    switch (status.toUpperCase()) {
      case 'RUNNING':
        return Colors.green;
      case 'STOPPED':
      case 'EXITED':
        return Colors.orange;
      case 'FATAL':
      case 'BACKOFF':
        return Colors.red;
      case 'STARTING':
      case 'RETRY':
        return Colors.blue;
      default:
        return Theme.of(context).colorScheme.outline;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final status = _status;
    return Scaffold(
      appBar: AppBar(
        title: const Text('Supervisor 进程'),
        actions: [
          IconButton(
            tooltip: '刷新',
            onPressed: _loading ? null : _load,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _operating ? null : () => _edit(),
        tooltip: '添加进程',
        child: const Icon(Icons.add),
      ),
      body: _loading && status == null
          ? const Center(child: CircularProgressIndicator())
          : _error != null && status == null
              ? ErrorView(message: _error!, onRetry: _load)
              : RefreshIndicator(
                  onRefresh: _load,
                  child: ListView(
                    physics: const AlwaysScrollableScrollPhysics(),
                    padding: const EdgeInsets.fromLTRB(12, 8, 12, 88),
                    children: [
                      if (_operating) const LinearProgressIndicator(),
                      if (status != null)
                        Card(
                          margin: const EdgeInsets.only(bottom: 12),
                          child: Padding(
                            padding: const EdgeInsets.all(12),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  children: [
                                    Icon(
                                      Icons.settings_suggest_outlined,
                                      color: status.isRunning
                                          ? Colors.green
                                          : theme.colorScheme.outline,
                                    ),
                                    const SizedBox(width: 10),
                                    Expanded(
                                      child: Column(
                                        crossAxisAlignment:
                                            CrossAxisAlignment.start,
                                        children: [
                                          Text(
                                            status.isExist
                                                ? 'Supervisor'
                                                : 'Supervisor 未安装',
                                            style: theme.textTheme.titleSmall
                                                ?.copyWith(
                                              fontWeight: FontWeight.w600,
                                            ),
                                          ),
                                          Text(
                                            [
                                              if (status.version.isNotEmpty)
                                                'v${status.version}',
                                              if (status.status.isNotEmpty)
                                                status.status,
                                            ].join(' · '),
                                            style: theme.textTheme.bodySmall
                                                ?.copyWith(
                                              color: theme.colorScheme
                                                  .onSurfaceVariant,
                                            ),
                                          ),
                                        ],
                                      ),
                                    ),
                                    PopupMenuButton<String>(
                                      tooltip: '服务操作',
                                      icon: const Icon(Icons.more_vert),
                                      onSelected: _operateSupervisor,
                                      itemBuilder: (context) => const [
                                        PopupMenuItem(
                                          value: 'start',
                                          child: Text('启动服务'),
                                        ),
                                        PopupMenuItem(
                                          value: 'stop',
                                          child: Text('停止服务'),
                                        ),
                                        PopupMenuItem(
                                          value: 'restart',
                                          child: Text('重启服务'),
                                        ),
                                      ],
                                    ),
                                  ],
                                ),
                                if (status.msg.isNotEmpty) ...[
                                  const SizedBox(height: 6),
                                  Text(
                                    status.msg,
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: theme.colorScheme.error,
                                    ),
                                  ),
                                ],
                                if (status.configPath.isNotEmpty) ...[
                                  const SizedBox(height: 4),
                                  Text(
                                    status.configPath,
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: theme.colorScheme.onSurfaceVariant,
                                    ),
                                  ),
                                ],
                              ],
                            ),
                          ),
                        ),
                      if (_error != null)
                        Padding(
                          padding: const EdgeInsets.only(bottom: 8),
                          child: Text(
                            _error!,
                            style: TextStyle(color: theme.colorScheme.error),
                          ),
                        ),
                      if (_processes.isEmpty)
                        Padding(
                          padding: const EdgeInsets.symmetric(vertical: 32),
                          child: Center(
                            child: Text(
                              '还没有 Supervisor 进程',
                              style: theme.textTheme.bodyMedium?.copyWith(
                                color: theme.colorScheme.onSurfaceVariant,
                              ),
                            ),
                          ),
                        )
                      else
                        for (final item in _processes)
                          Card(
                            margin: const EdgeInsets.only(bottom: 10),
                            child: Padding(
                              padding: const EdgeInsets.all(12),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Row(
                                    children: [
                                      Expanded(
                                        child: Text(
                                          item.name,
                                          style: theme.textTheme.titleSmall
                                              ?.copyWith(
                                            fontWeight: FontWeight.w600,
                                          ),
                                        ),
                                      ),
                                      PopupMenuButton<String>(
                                        icon: const Icon(Icons.more_vert,
                                            size: 20),
                                        onSelected: (value) {
                                          switch (value) {
                                            case 'start':
                                            case 'stop':
                                            case 'restart':
                                              _operateProcess(item, value);
                                              break;
                                            case 'edit':
                                              _edit(item);
                                              break;
                                            case 'logs':
                                              _openLogs(item);
                                              break;
                                            case 'delete':
                                              _operateProcess(item, 'delete');
                                              break;
                                          }
                                        },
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
                                            value: 'restart',
                                            child: Text('重启'),
                                          ),
                                          const PopupMenuItem(
                                            value: 'logs',
                                            child: Text('查看日志'),
                                          ),
                                          const PopupMenuItem(
                                            value: 'edit',
                                            child: Text('编辑'),
                                          ),
                                          const PopupMenuItem(
                                            value: 'delete',
                                            child: Text('删除'),
                                          ),
                                        ],
                                      ),
                                    ],
                                  ),
                                  const SizedBox(height: 2),
                                  Text(
                                    item.command,
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      fontFamily: 'monospace',
                                    ),
                                  ),
                                  const SizedBox(height: 2),
                                  Text(
                                    [
                                      '用户 ${item.user}',
                                      '目录 ${item.dir}',
                                      '进程数 ${item.numprocs}',
                                    ].join(' · '),
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: theme.colorScheme.onSurfaceVariant,
                                    ),
                                  ),
                                  if (item.statuses.isNotEmpty) ...[
                                    const SizedBox(height: 8),
                                    Wrap(
                                      spacing: 6,
                                      runSpacing: 6,
                                      children: [
                                        for (final s in item.statuses)
                                          Container(
                                            padding: const EdgeInsets.symmetric(
                                              horizontal: 8,
                                              vertical: 2,
                                            ),
                                            decoration: BoxDecoration(
                                              color: _processColor(
                                                context,
                                                s.status,
                                              ).withValues(alpha: 0.15),
                                              borderRadius:
                                                  BorderRadius.circular(20),
                                            ),
                                            child: Text(
                                              '${s.name}: ${s.status}'
                                              '${s.pid.isNotEmpty ? ' (${s.pid})' : ''}',
                                              style: theme
                                                  .textTheme.labelSmall
                                                  ?.copyWith(
                                                color: _processColor(
                                                  context,
                                                  s.status,
                                                ),
                                              ),
                                            ),
                                          ),
                                      ],
                                    ),
                                  ],
                                  if (item.msg.isNotEmpty) ...[
                                    const SizedBox(height: 6),
                                    Text(
                                      item.msg,
                                      style: theme.textTheme.bodySmall
                                          ?.copyWith(
                                        color: theme.colorScheme.error,
                                      ),
                                    ),
                                  ],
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

class SupervisorEditPage extends StatefulWidget {
  final SupervisorProcessItem? item;

  const SupervisorEditPage({super.key, this.item});

  @override
  State<SupervisorEditPage> createState() => _SupervisorEditPageState();
}

class _SupervisorEditPageState extends State<SupervisorEditPage> {
  late final TextEditingController _nameController;
  late final TextEditingController _commandController;
  late final TextEditingController _dirController;
  late final TextEditingController _userController;
  late final TextEditingController _numprocsController;
  late final TextEditingController _environmentController;
  String _autoRestart = 'true';
  String _autoStart = 'true';
  bool _saving = false;
  String? _error;

  bool get _isEdit => widget.item != null;

  @override
  void initState() {
    super.initState();
    final item = widget.item;
    _nameController = TextEditingController(text: item?.name ?? '');
    _commandController = TextEditingController(text: item?.command ?? '');
    _dirController = TextEditingController(text: item?.dir ?? '/root');
    _userController = TextEditingController(text: item?.user ?? 'root');
    _numprocsController = TextEditingController(text: item?.numprocs ?? '1');
    _environmentController =
        TextEditingController(text: item?.environment ?? '');
    _autoRestart = item?.autoRestart.isNotEmpty == true
        ? item!.autoRestart
        : 'true';
    _autoStart =
        item?.autoStart.isNotEmpty == true ? item!.autoStart : 'true';
  }

  @override
  void dispose() {
    _nameController.dispose();
    _commandController.dispose();
    _dirController.dispose();
    _userController.dispose();
    _numprocsController.dispose();
    _environmentController.dispose();
    super.dispose();
  }

  Future<void> _save() async {
    final name = _nameController.text.trim();
    final command = _commandController.text.trim();
    final dir = _dirController.text.trim();
    final user = _userController.text.trim();
    final numprocs = _numprocsController.text.trim();
    if (name.isEmpty ||
        command.isEmpty ||
        dir.isEmpty ||
        user.isEmpty ||
        (int.tryParse(numprocs) ?? 0) < 1) {
      setState(() => _error = '名称、命令、目录、用户必填，进程数需为正整数');
      return;
    }
    setState(() {
      _saving = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api!;
      await api.operateSupervisorProcess(
        operate: _isEdit ? 'update' : 'create',
        name: name,
        command: command,
        user: user,
        dir: dir,
        numprocs: numprocs,
        autoRestart: _autoRestart,
        autoStart: _autoStart,
        environment: _environmentController.text.trim(),
      );
      if (!mounted) return;
      Navigator.of(context).pop(true);
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _saving = false;
        _error = e.toString();
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    const boolOptions = [
      DropdownMenuItem(value: 'true', child: Text('自动')),
      DropdownMenuItem(value: 'false', child: Text('不自动')),
    ];
    return Scaffold(
      appBar: AppBar(
        title: Text(_isEdit ? '编辑进程' : '添加进程'),
        actions: [
          TextButton(
            onPressed: _saving ? null : _save,
            child: Text(_saving ? '保存中…' : '保存'),
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.all(12),
        children: [
          TextField(
            controller: _nameController,
            enabled: !_isEdit,
            decoration: const InputDecoration(
              labelText: '进程名称',
              hintText: '只能包含字母、数字、下划线等，不能带路径',
              border: OutlineInputBorder(),
            ),
          ),
          const SizedBox(height: 12),
          TextField(
            controller: _commandController,
            decoration: const InputDecoration(
              labelText: '启动命令',
              hintText: '例如 /usr/bin/python3 /root/app.py',
              border: OutlineInputBorder(),
            ),
          ),
          const SizedBox(height: 12),
          TextField(
            controller: _dirController,
            decoration: const InputDecoration(
              labelText: '工作目录',
              border: OutlineInputBorder(),
            ),
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                child: TextField(
                  controller: _userController,
                  decoration: const InputDecoration(
                    labelText: '运行用户',
                    border: OutlineInputBorder(),
                  ),
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: TextField(
                  controller: _numprocsController,
                  keyboardType: TextInputType.number,
                  decoration: const InputDecoration(
                    labelText: '进程数',
                    border: OutlineInputBorder(),
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                child: DropdownButtonFormField<String>(
                  initialValue: _autoStart,
                  decoration: const InputDecoration(
                    labelText: '自动启动',
                    border: OutlineInputBorder(),
                    isDense: true,
                  ),
                  items: boolOptions,
                  onChanged: (value) {
                    if (value != null) setState(() => _autoStart = value);
                  },
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: DropdownButtonFormField<String>(
                  initialValue: _autoRestart,
                  decoration: const InputDecoration(
                    labelText: '自动重启',
                    border: OutlineInputBorder(),
                    isDense: true,
                  ),
                  items: const [
                    DropdownMenuItem(value: 'true', child: Text('自动')),
                    DropdownMenuItem(value: 'false', child: Text('不自动')),
                    DropdownMenuItem(
                      value: 'unexpected',
                      child: Text('异常退出时'),
                    ),
                  ],
                  onChanged: (value) {
                    if (value != null) setState(() => _autoRestart = value);
                  },
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          TextField(
            controller: _environmentController,
            decoration: const InputDecoration(
              labelText: '环境变量（可选）',
              hintText: 'KEY="value",OTHER="value"',
              border: OutlineInputBorder(),
            ),
          ),
          if (_error != null) ...[
            const SizedBox(height: 12),
            Container(
              padding: const EdgeInsets.all(12),
              decoration: BoxDecoration(
                color: theme.colorScheme.errorContainer,
                borderRadius: BorderRadius.circular(8),
              ),
              child: Text(
                _error!,
                style: TextStyle(color: theme.colorScheme.onErrorContainer),
              ),
            ),
          ],
        ],
      ),
    );
  }
}

class SupervisorLogPage extends StatefulWidget {
  final SupervisorProcessItem process;

  const SupervisorLogPage({super.key, required this.process});

  @override
  State<SupervisorLogPage> createState() => _SupervisorLogPageState();
}

class _SupervisorLogPageState extends State<SupervisorLogPage> {
  String _file = 'out.log';
  String _content = '';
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
      final content =
          await api.loadSupervisorProcessFile(widget.process.name, _file);
      if (!mounted) return;
      setState(() {
        _content = content;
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
        title: Text('日志 · ${widget.process.name}'),
        actions: [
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
            child: SegmentedButton<String>(
              showSelectedIcon: false,
              segments: const [
                ButtonSegment(value: 'out.log', label: Text('标准输出')),
                ButtonSegment(value: 'err.log', label: Text('错误输出')),
              ],
              selected: {_file},
              onSelectionChanged: (value) {
                setState(() => _file = value.first);
                _load();
              },
            ),
          ),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : _error != null
                    ? Center(
                        child: Padding(
                          padding: const EdgeInsets.all(24),
                          child: Text(_error!, textAlign: TextAlign.center),
                        ),
                      )
                    : Padding(
                        padding: const EdgeInsets.all(12),
                        child: Container(
                          width: double.infinity,
                          padding: const EdgeInsets.all(12),
                          decoration: BoxDecoration(
                            color: const Color(0xFF1E1E1E),
                            borderRadius: BorderRadius.circular(8),
                          ),
                          child: SingleChildScrollView(
                            child: SelectableText(
                              _content.isEmpty ? '暂无日志' : _content,
                              style: TextStyle(
                                fontFamily: 'monospace',
                                fontSize: 12,
                                color: theme.brightness == Brightness.dark
                                    ? const Color(0xFFCCCCCC)
                                    : const Color(0xFFCCCCCC),
                              ),
                            ),
                          ),
                        ),
                      ),
          ),
        ],
      ),
    );
  }
}
