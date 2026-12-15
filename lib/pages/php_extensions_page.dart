import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';

class PhpExtensionsPage extends StatefulWidget {
  final RuntimeItem runtime;

  const PhpExtensionsPage({super.key, required this.runtime});

  @override
  State<PhpExtensionsPage> createState() => _PhpExtensionsPageState();
}

class _PhpExtensionsPageState extends State<PhpExtensionsPage> {
  PhpExtensionsData? _data;
  String _keyword = '';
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
      final data = await api.loadPhpExtensions(widget.runtime.id);
      if (!mounted) return;
      setState(() {
        _data = data;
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

  Future<void> _operate(PhpSupportExtension ext, bool install) async {
    final action = install ? '安装' : '卸载';
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('$action扩展'),
        content: Text(
          install
              ? '确定安装 PHP 扩展「${ext.name}」吗？安装过程可能需要一些时间。'
              : '确定卸载 PHP 扩展「${ext.name}」吗？',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('确定'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.operatePhpExtension(
        runtimeId: widget.runtime.id,
        name: ext.name,
        install: install,
      );
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('$action${ext.name} 已提交')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('$action失败：$e')),
      );
    }
  }

  List<PhpSupportExtension> get _filtered {
    final all = _data?.supportExtensions ?? const <PhpSupportExtension>[];
    if (_keyword.isEmpty) return all;
    final lower = _keyword.toLowerCase();
    return all
        .where(
          (e) =>
              e.name.toLowerCase().contains(lower) ||
              e.description.toLowerCase().contains(lower),
        )
        .toList();
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final loaded = _data?.extensions ?? const <String>[];
    return Scaffold(
      appBar: AppBar(
        title: Text('PHP 扩展 · ${widget.runtime.name}'),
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
          if (_operating) const LinearProgressIndicator(minHeight: 2),
          Expanded(
            child: _loading && _data == null
                ? const Center(child: CircularProgressIndicator())
                : _error != null && _data == null
                    ? ErrorView(message: _error!, onRetry: _load)
                    : RefreshIndicator(
                        onRefresh: _load,
                        child: ListView(
                          physics: const AlwaysScrollableScrollPhysics(),
                          padding: const EdgeInsets.all(12),
                          children: [
                            Card(
                              margin: const EdgeInsets.only(bottom: 12),
                              child: Padding(
                                padding: const EdgeInsets.all(12),
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(
                                      '已加载扩展（${loaded.length}）',
                                      style: theme.textTheme.titleSmall
                                          ?.copyWith(
                                        fontWeight: FontWeight.w600,
                                      ),
                                    ),
                                    const SizedBox(height: 8),
                                    if (loaded.isEmpty)
                                      Text(
                                        '暂无已加载扩展',
                                        style: theme.textTheme.bodySmall
                                            ?.copyWith(
                                          color: theme
                                              .colorScheme.onSurfaceVariant,
                                        ),
                                      )
                                    else
                                      Wrap(
                                        spacing: 6,
                                        runSpacing: 6,
                                        children: [
                                          for (final name in loaded)
                                            Chip(
                                              label: Text(
                                                name,
                                                style: const TextStyle(
                                                    fontSize: 11),
                                              ),
                                              visualDensity:
                                                  VisualDensity.compact,
                                              materialTapTargetSize:
                                                  MaterialTapTargetSize
                                                      .shrinkWrap,
                                            ),
                                        ],
                                      ),
                                  ],
                                ),
                              ),
                            ),
                            TextField(
                              decoration: const InputDecoration(
                                hintText: '搜索可安装扩展',
                                prefixIcon: Icon(Icons.search),
                                isDense: true,
                                border: OutlineInputBorder(),
                              ),
                              onChanged: (value) =>
                                  setState(() => _keyword = value.trim()),
                            ),
                            const SizedBox(height: 12),
                            if (_filtered.isEmpty)
                              Padding(
                                padding:
                                    const EdgeInsets.symmetric(vertical: 32),
                                child: Center(
                                  child: Text(
                                    '没有匹配的扩展',
                                    style: theme.textTheme.bodyMedium
                                        ?.copyWith(
                                      color:
                                          theme.colorScheme.onSurfaceVariant,
                                    ),
                                  ),
                                ),
                              )
                            else
                              for (final ext in _filtered)
                                Card(
                                  margin: const EdgeInsets.only(bottom: 10),
                                  child: Padding(
                                    padding: const EdgeInsets.all(12),
                                    child: Row(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Expanded(
                                          child: Column(
                                            crossAxisAlignment:
                                                CrossAxisAlignment.start,
                                            children: [
                                              Row(
                                                children: [
                                                  Flexible(
                                                    child: Text(
                                                      ext.name,
                                                      style: theme
                                                          .textTheme.titleSmall
                                                          ?.copyWith(
                                                        fontWeight:
                                                            FontWeight.w600,
                                                      ),
                                                    ),
                                                  ),
                                                  const SizedBox(width: 8),
                                                  if (ext.installed)
                                                    Container(
                                                      padding:
                                                          const EdgeInsets
                                                              .symmetric(
                                                        horizontal: 6,
                                                        vertical: 1,
                                                      ),
                                                      decoration: BoxDecoration(
                                                        color: Colors.green
                                                            .withValues(
                                                                alpha: 0.15),
                                                        borderRadius:
                                                            BorderRadius
                                                                .circular(20),
                                                      ),
                                                      child: Text(
                                                        '已安装',
                                                        style: theme.textTheme
                                                            .labelSmall
                                                            ?.copyWith(
                                                          color: Colors.green,
                                                          fontSize: 10,
                                                        ),
                                                      ),
                                                    ),
                                                ],
                                              ),
                                              if (ext.description.isNotEmpty)
                                                Padding(
                                                  padding:
                                                      const EdgeInsets.only(
                                                          top: 4),
                                                  child: Text(
                                                    ext.description,
                                                    style: theme
                                                        .textTheme.bodySmall
                                                        ?.copyWith(
                                                      color: theme.colorScheme
                                                          .onSurfaceVariant,
                                                    ),
                                                  ),
                                                ),
                                            ],
                                          ),
                                        ),
                                        const SizedBox(width: 8),
                                        ext.installed
                                            ? OutlinedButton(
                                                onPressed: _operating
                                                    ? null
                                                    : () => _operate(
                                                        ext, false),
                                                child: const Text('卸载'),
                                              )
                                            : FilledButton.tonal(
                                                onPressed: _operating
                                                    ? null
                                                    : () =>
                                                        _operate(ext, true),
                                                child: const Text('安装'),
                                              ),
                                      ],
                                    ),
                                  ),
                                ),
                          ],
                        ),
                      ),
          ),
        ],
      ),
    );
  }
}
