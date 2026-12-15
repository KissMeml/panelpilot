import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';
import 'cronjob_records_page.dart';

class CronjobsPage extends StatefulWidget {
  const CronjobsPage({super.key});

  @override
  State<CronjobsPage> createState() => _CronjobsPageState();
}

class _CronjobsPageState extends State<CronjobsPage> {
  List<CronjobItem> _items = const [];
  bool _loading = true;
  String? _error;
  String _keyword = '';
  final _searchController = TextEditingController();

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api;
      if (api == null) return;
      final items = await api.loadCronjobs(info: _keyword);
      if (!mounted) return;
      setState(() {
        _items = items;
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

  Future<void> _openEditor([CronjobItem? item]) async {
    final changed = await Navigator.of(context).push<bool>(
      MaterialPageRoute(
        builder: (_) => CronjobEditPage(item: item),
      ),
    );
    if (changed == true && mounted) _load();
  }

  Future<void> _toggle(CronjobItem item, bool enabled) async {
    try {
      final api = context.read<AppState>().api!;
      await api.setCronjobStatus(item.id, enabled);
      if (!mounted) return;
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('状态修改失败：$e')),
      );
    }
  }

  Future<void> _runOnce(CronjobItem item) async {
    try {
      final api = context.read<AppState>().api!;
      await api.runCronjobOnce(item.id);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('${item.name}：已触发执行')),
      );
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('执行失败：$e')),
      );
    }
  }

  Future<void> _delete(CronjobItem item) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除计划任务'),
        content: Text('确定删除「${item.name}」吗？'),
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
      await api.deleteCronjobs([item.id]);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('已删除')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  Future<void> _openRecords(CronjobItem item) async {
    await Navigator.of(context).push(
      MaterialPageRoute(
        builder: (_) => CronjobRecordsPage(item: item),
      ),
    );
    if (mounted) _load();
  }

  Color _recordColor(BuildContext context, String status) {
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

  String _recordLabel(String status) {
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
        return status.isEmpty ? '未执行' : status;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: const Text('计划任务'),
        actions: [
          IconButton(
            tooltip: '刷新',
            onPressed: _load,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () => _openEditor(),
        tooltip: '新建计划任务',
        child: const Icon(Icons.add),
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(12, 8, 12, 4),
            child: TextField(
              controller: _searchController,
              textInputAction: TextInputAction.search,
              decoration: InputDecoration(
                hintText: '搜索计划任务',
                prefixIcon: const Icon(Icons.search),
                isDense: true,
                border: kMiuixInputBorder,
                suffixIcon: _keyword.isEmpty
                    ? null
                    : IconButton(
                        icon: const Icon(Icons.clear),
                        onPressed: () {
                          _searchController.clear();
                          setState(() => _keyword = '');
                          _load();
                        },
                      ),
              ),
              onSubmitted: (value) {
                setState(() => _keyword = value.trim());
                _load();
              },
            ),
          ),
          Expanded(
            child: _loading && _items.isEmpty
                ? const MiuixListSkeleton()
                : _error != null && _items.isEmpty
                    ? ErrorView(message: _error!, onRetry: _load)
                    : RefreshIndicator(
                        onRefresh: _load,
                        child: _items.isEmpty
                            ? ListView(
                                physics: const AlwaysScrollableScrollPhysics(),
                                children: [
                                  SizedBox(
                                    height: MediaQuery.of(context).size.height *
                                        0.5,
                                    child: Center(
                                      child: Text(
                                        '还没有计划任务',
                                        style: theme.textTheme.bodyMedium
                                            ?.copyWith(
                                          color: theme
                                              .colorScheme.onSurfaceVariant,
                                        ),
                                      ),
                                    ),
                                  ),
                                ],
                              )
                            : ListView.builder(
                                physics: const AlwaysScrollableScrollPhysics(),
                                padding:
                                    const EdgeInsets.fromLTRB(16, 4, 16, 28),
                                itemCount: _items.length,
                                itemBuilder: (context, index) {
                                  final item = _items[index];
                                  final recordColor = _recordColor(
                                    context,
                                    item.lastRecordStatus,
                                  );
                                  return Card(
                                    margin: const EdgeInsets.only(bottom: 10),
                                    child: InkWell(
                                      borderRadius: BorderRadius.circular(12),
                                      onTap: () => _openRecords(item),
                                      child: Padding(
                                        padding: const EdgeInsets.all(14),
                                        child: Column(
                                          crossAxisAlignment:
                                              CrossAxisAlignment.start,
                                          children: [
                                            Row(
                                              children: [
                                                const MiuixIconBadge(
                                                  icon: Icons.schedule_rounded,
                                                  size: 40,
                                                ),
                                                const SizedBox(width: 10),
                                                Expanded(
                                                  child: Text(
                                                    item.name,
                                                    style: theme
                                                        .textTheme.titleSmall
                                                        ?.copyWith(
                                                      fontWeight:
                                                          FontWeight.w600,
                                                    ),
                                                  ),
                                                ),
                                                Switch(
                                                  value: item.isEnabled,
                                                  onChanged: (value) =>
                                                      _toggle(item, value),
                                                ),
                                                PopupMenuButton<String>(
                                                  icon: const Icon(
                                                      Icons.more_vert,
                                                      size: 20),
                                                  onSelected: (value) {
                                                    switch (value) {
                                                      case 'run':
                                                        _runOnce(item);
                                                        break;
                                                      case 'edit':
                                                        _openEditor(item);
                                                        break;
                                                      case 'delete':
                                                        _delete(item);
                                                        break;
                                                    }
                                                  },
                                                  itemBuilder: (context) =>
                                                      const [
                                                    PopupMenuItem(
                                                      value: 'run',
                                                      child: Text('立即执行'),
                                                    ),
                                                    PopupMenuItem(
                                                      value: 'edit',
                                                      child: Text('编辑'),
                                                    ),
                                                    PopupMenuItem(
                                                      value: 'delete',
                                                      child: Text('删除'),
                                                    ),
                                                  ],
                                                ),
                                              ],
                                            ),
                                            Wrap(
                                              spacing: 8,
                                              runSpacing: 4,
                                              crossAxisAlignment:
                                                  WrapCrossAlignment.center,
                                              children: [
                                                Container(
                                                  padding: const EdgeInsets
                                                      .symmetric(
                                                    horizontal: 8,
                                                    vertical: 2,
                                                  ),
                                                  decoration: BoxDecoration(
                                                    color: theme
                                                        .colorScheme
                                                        .primaryContainer,
                                                    borderRadius:
                                                        BorderRadius.circular(
                                                            20),
                                                  ),
                                                  child: Text(
                                                    item.typeLabel,
                                                    style: theme
                                                        .textTheme.labelSmall
                                                        ?.copyWith(
                                                      color: theme.colorScheme
                                                          .onPrimaryContainer,
                                                    ),
                                                  ),
                                                ),
                                                Text(
                                                  item.spec,
                                                  style: theme
                                                      .textTheme.bodySmall
                                                      ?.copyWith(
                                                    fontFamily: 'monospace',
                                                  ),
                                                ),
                                              ],
                                            ),
                                            const SizedBox(height: 6),
                                            Row(
                                              children: [
                                                if (item.lastRecordStatus
                                                    .isNotEmpty) ...[
                                                  Icon(
                                                    Icons.circle,
                                                    size: 8,
                                                    color: recordColor,
                                                  ),
                                                  const SizedBox(width: 4),
                                                  Text(
                                                    '上次：${_recordLabel(item.lastRecordStatus)}',
                                                    style: theme
                                                        .textTheme.bodySmall
                                                        ?.copyWith(
                                                      color: recordColor,
                                                    ),
                                                  ),
                                                  if (item.lastRecordTime
                                                      .isNotEmpty) ...[
                                                    const SizedBox(width: 8),
                                                    Expanded(
                                                      child: Text(
                                                        item.lastRecordTime,
                                                        overflow: TextOverflow
                                                            .ellipsis,
                                                        style: theme
                                                            .textTheme.bodySmall
                                                            ?.copyWith(
                                                          color: theme
                                                              .colorScheme
                                                              .onSurfaceVariant,
                                                        ),
                                                      ),
                                                    ),
                                                  ],
                                                ] else
                                                  Text(
                                                    item.isEnabled
                                                        ? '已启用，尚未执行'
                                                        : '已禁用',
                                                    style: theme
                                                        .textTheme.bodySmall
                                                        ?.copyWith(
                                                      color: theme.colorScheme
                                                          .onSurfaceVariant,
                                                    ),
                                                  ),
                                              ],
                                            ),
                                          ],
                                        ),
                                      ),
                                    ),
                                  );
                                },
                              ),
                      ),
          ),
        ],
      ),
    );
  }
}

class CronjobEditPage extends StatefulWidget {
  final CronjobItem? item;

  const CronjobEditPage({super.key, this.item});

  @override
  State<CronjobEditPage> createState() => _CronjobEditPageState();
}

class _CronjobEditPageState extends State<CronjobEditPage> {
  late final TextEditingController _nameController;
  late final TextEditingController _specController;
  late final TextEditingController _scriptController;
  bool _saving = false;
  String? _error;

  bool get _isEdit => widget.item != null;

  @override
  void initState() {
    super.initState();
    final item = widget.item;
    _nameController = TextEditingController(text: item?.name ?? '');
    _specController = TextEditingController(
      text: item?.spec.isNotEmpty == true ? item!.spec : '0 3 * * *',
    );
    _scriptController = TextEditingController(text: item?.script ?? '');
  }

  @override
  void dispose() {
    _nameController.dispose();
    _specController.dispose();
    _scriptController.dispose();
    super.dispose();
  }

  Future<void> _save() async {
    final name = _nameController.text.trim();
    final spec = _specController.text.trim();
    final script = _scriptController.text;
    if (name.isEmpty || spec.isEmpty) {
      setState(() => _error = '名称和 Cron 表达式不能为空');
      return;
    }
    if (!_isEdit && script.trim().isEmpty) {
      setState(() => _error = '脚本内容不能为空');
      return;
    }
    setState(() {
      _saving = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api!;
      if (_isEdit) {
        final item = widget.item!;
        await api.updateCronjob(
          id: item.id,
          name: name,
          spec: spec,
          script: item.type == 'shell' ? script : item.script,
          type: item.type,
        );
      } else {
        await api.createCronjob(name: name, spec: spec, script: script);
      }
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
    final isShell = !_isEdit || widget.item!.type == 'shell';
    return Scaffold(
      appBar: AppBar(
        title: Text(_isEdit ? '编辑计划任务' : '新建计划任务'),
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
            decoration: const InputDecoration(
              labelText: '任务名称',
              border: kMiuixInputBorder,
            ),
          ),
          const SizedBox(height: 12),
          TextField(
            controller: _specController,
            decoration: const InputDecoration(
              labelText: 'Cron 表达式',
              hintText: '分 时 日 月 周，例如 0 3 * * *',
              helperText: '5 段格式或 @every 10m；每天 3 点：0 3 * * *',
              border: kMiuixInputBorder,
            ),
          ),
          const SizedBox(height: 12),
          if (!isShell)
            Padding(
              padding: const EdgeInsets.only(bottom: 12),
              child: Text(
                '该任务类型为「${widget.item?.typeLabel}」，仅支持修改名称和 Cron 表达式。',
                style: theme.textTheme.bodySmall?.copyWith(
                  color: theme.colorScheme.onSurfaceVariant,
                ),
              ),
            ),
          if (isShell)
            TextField(
              controller: _scriptController,
              maxLines: 12,
              minLines: 8,
              style: const TextStyle(fontFamily: 'monospace', fontSize: 13),
              decoration: const InputDecoration(
                labelText: 'Shell 脚本',
                hintText: '#!/bin/bash\necho hello',
                alignLabelWithHint: true,
                border: kMiuixInputBorder,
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
