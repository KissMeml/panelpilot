import 'dart:math';

import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/miuix.dart';

class AppDetailPage extends StatefulWidget {
  final AppStoreItem item;

  const AppDetailPage({super.key, required this.item});

  @override
  State<AppDetailPage> createState() => _AppDetailPageState();
}

class _AppDetailPageState extends State<AppDetailPage> {
  bool _loading = true;
  bool _installing = false;
  String? _error;
  Map<String, dynamic> _appInfo = const {};
  List<String> _versions = const [];
  String? _selectedVersion;
  AppDetailData? _detail;
  bool _loadingDetail = false;

  @override
  void initState() {
    super.initState();
    _loadInfo();
  }

  Future<void> _loadInfo() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final info = await api.loadAppByKey(widget.item.key);
      final rawVersions = info['versions'];
      final versions = rawVersions is List
          ? rawVersions.map((e) => e.toString()).toList()
          : <String>[];
      if (!mounted) return;
      setState(() {
        _appInfo = info;
        _versions = versions;
        _selectedVersion = versions.isNotEmpty ? versions.first : null;
        _loading = false;
      });
      if (_selectedVersion != null) {
        _loadDetail(_selectedVersion!);
      }
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _error = e.toString();
        _loading = false;
      });
    }
  }

  Future<void> _loadDetail(String version) async {
    setState(() {
      _loadingDetail = true;
      _detail = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final type = _appInfo['type']?.toString().isNotEmpty == true
          ? _appInfo['type'].toString()
          : widget.item.type;
      final detail = await api.loadAppDetail(
        appId: widget.item.id,
        version: version,
        type: type.isEmpty ? 'website' : type,
      );
      if (!mounted) return;
      setState(() {
        _detail = detail;
        _loadingDetail = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _loadingDetail = false;
        _error = '加载版本详情失败：$e';
      });
    }
  }

  String _randomPassword() {
    const chars =
        'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
    final random = Random.secure();
    return List.generate(16, (_) => chars[random.nextInt(chars.length)])
        .join();
  }

  Map<String, dynamic> _buildDefaultParams(AppDetailData detail) {
    final result = <String, dynamic>{};
    final fields = detail.params['formFields'];
    if (fields is! List) return result;
    for (final field in fields) {
      if (field is! Map) continue;
      final map = Map<String, dynamic>.from(field);
      final envKey = map['envKey']?.toString();
      if (envKey == null || envKey.isEmpty) continue;
      dynamic value = map['default'];
      final type = map['type']?.toString() ?? '';
      if (value == null || value.toString().isEmpty) {
        if (type == 'password') {
          value = _randomPassword();
        } else if (type == 'select' || type == 'service') {
          final values = map['values'];
          if (values is List && values.isNotEmpty) {
            final first = values.first;
            if (first is Map) {
              value = first['value'];
            } else {
              value = first.toString();
            }
          }
        }
      }
      if (value is Map && value.containsKey('value')) {
        value = value['value'];
      }
      if (value != null) {
        result[envKey] = value;
      }
    }
    return result;
  }

  Future<void> _install() async {
    final detail = _detail;
    if (detail == null) return;
    final nameController = TextEditingController(text: widget.item.key);
    final appName = await showDialog<String>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('安装应用'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text('实例名称（用于容器名和安装目录）'),
            const SizedBox(height: 8),
            TextField(
              controller: nameController,
              autofocus: true,
              decoration: const InputDecoration(
                border: kMiuixInputBorder,
                isDense: true,
              ),
            ),
            const SizedBox(height: 10),
            const Text(
              '将使用版本默认参数安装，端口和密码等会自动生成默认值。',
              style: TextStyle(fontSize: 12),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(nameController.text.trim()),
            child: const Text('安装'),
          ),
        ],
      ),
    );
    nameController.dispose();
    if (appName == null || appName.isEmpty || !mounted) return;

    setState(() => _installing = true);
    final params = _buildDefaultParams(detail);
    try {
      final api = context.read<AppState>().api!;
      await api.installApp(
        appDetailId: detail.id,
        name: appName,
        params: params,
      );
      if (!mounted) return;
      setState(() => _installing = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('应用 $appName 安装任务已提交')),
      );
      Navigator.of(context).pop();
    } catch (e) {
      if (!mounted) return;
      setState(() => _installing = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('安装失败：$e')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final item = widget.item;
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(title: Text(item.name)),
      body: _loading
          ? const MiuixLoadingView()
          : _error != null && _appInfo.isEmpty
              ? Center(
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(_error!, textAlign: TextAlign.center),
                        const SizedBox(height: 12),
                        FilledButton.tonal(
                          onPressed: _loadInfo,
                          child: const Text('重试'),
                        ),
                      ],
                    ),
                  ),
                )
              : ListView(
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
                                Expanded(
                                  child: Text(
                                    item.name,
                                    style: theme.textTheme.titleMedium
                                        ?.copyWith(fontWeight: FontWeight.w700),
                                  ),
                                ),
                                if (item.installed)
                                  Container(
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 8,
                                      vertical: 2,
                                    ),
                                    decoration: BoxDecoration(
                                      color: Colors.green.withValues(alpha: 0.15),
                                      borderRadius: BorderRadius.circular(20),
                                    ),
                                    child: Text(
                                      '已安装',
                                      style: theme.textTheme.labelSmall
                                          ?.copyWith(color: Colors.green),
                                    ),
                                  ),
                              ],
                            ),
                            const SizedBox(height: 6),
                            Text(
                              item.description,
                              style: theme.textTheme.bodyMedium?.copyWith(
                                color: theme.colorScheme.onSurfaceVariant,
                              ),
                            ),
                            const SizedBox(height: 10),
                            if (item.tags.isNotEmpty)
                              Text(
                                item.tags.join(' · '),
                                style: theme.textTheme.labelSmall
                                    ?.copyWith(color: theme.colorScheme.primary),
                              ),
                            const SizedBox(height: 10),
                            if (_versions.isNotEmpty)
                              Row(
                                children: [
                                  Text('版本',
                                      style: theme.textTheme.bodySmall),
                                  const SizedBox(width: 10),
                                  DropdownButton<String>(
                                    value: _selectedVersion,
                                    isDense: true,
                                    items: _versions
                                        .map((v) => DropdownMenuItem(
                                              value: v,
                                              child: Text(v),
                                            ))
                                        .toList(),
                                    onChanged: (value) {
                                      if (value == null) return;
                                      setState(() => _selectedVersion = value);
                                      _loadDetail(value);
                                    },
                                  ),
                                ],
                              ),
                            if (_loadingDetail)
                              const Padding(
                                padding: EdgeInsets.only(top: 12),
                                child: LinearProgressIndicator(),
                              )
                            else if (_detail != null) ...[
                              const SizedBox(height: 10),
                              if (_detail!.image.isNotEmpty)
                                Text(
                                  '镜像：${_detail!.image}',
                                  style: theme.textTheme.bodySmall?.copyWith(
                                    color: theme.colorScheme.onSurfaceVariant,
                                  ),
                                ),
                              if (_detail!.memoryRequired > 0)
                                Text(
                                  '内存需求：${_detail!.memoryRequired} MB',
                                  style: theme.textTheme.bodySmall?.copyWith(
                                    color: theme.colorScheme.onSurfaceVariant,
                                  ),
                                ),
                              if (_detail!.architectures.isNotEmpty)
                                Text(
                                  '架构：${_detail!.architectures}',
                                  style: theme.textTheme.bodySmall?.copyWith(
                                    color: theme.colorScheme.onSurfaceVariant,
                                  ),
                                ),
                            ],
                            if (_error != null) ...[
                              const SizedBox(height: 8),
                              Text(
                                _error!,
                                style: theme.textTheme.bodySmall
                                    ?.copyWith(color: theme.colorScheme.error),
                              ),
                            ],
                            const SizedBox(height: 14),
                            FilledButton.icon(
                              onPressed: _installing || _detail == null
                                  ? null
                                  : _install,
                              icon: _installing
                                  ? const SizedBox(
                                      width: 16,
                                      height: 16,
                                      child: MiuixSpinner(
                                        size: 16,
                                        strokeWidth: 2,
                                        color: Colors.white,
                                      ),
                                    )
                                  : const Icon(Icons.download),
                              label: Text(_installing ? '安装中…' : '安装（默认参数）'),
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
