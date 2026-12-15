import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/miuix.dart';

class BackupsPage extends StatefulWidget {
  const BackupsPage({super.key});

  @override
  State<BackupsPage> createState() => _BackupsPageState();
}

class _BackupsPageState extends State<BackupsPage> {
  List<BackupAccountItem> _accounts = const [];
  bool _loadingAccounts = true;
  String? _accountsError;
  String _localDir = '';

  String _recordType = '';
  List<BackupRecordItem> _records = const [];
  bool _loadingRecords = true;
  String? _recordsError;
  bool _operating = false;

  static const _recordTypes = [
    ('', '全部'),
    ('website', '网站'),
    ('app', '应用'),
    ('mysql', 'MySQL'),
    ('postgresql', 'PostgreSQL'),
    ('redis', 'Redis'),
    ('mongodb', 'MongoDB'),
    ('container', '容器'),
    ('compose', 'Compose'),
  ];

  @override
  void initState() {
    super.initState();
    _loadAccounts();
    _loadRecords();
  }

  Future<void> _loadAccounts() async {
    setState(() {
      _loadingAccounts = true;
      _accountsError = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final accounts = await api.loadBackupAccounts();
      String localDir = '';
      try {
        localDir = await api.loadLocalBackupDir();
      } catch (_) {}
      if (!mounted) return;
      setState(() {
        _accounts = accounts;
        _localDir = localDir;
        _loadingAccounts = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _accountsError = e.toString();
        _loadingAccounts = false;
      });
    }
  }

  Future<void> _loadRecords() async {
    setState(() {
      _loadingRecords = true;
      _recordsError = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final records = await api.loadBackupRecords(type: _recordType);
      if (!mounted) return;
      setState(() {
        _records = records;
        _loadingRecords = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _recordsError = e.toString();
        _loadingRecords = false;
      });
    }
  }

  Future<void> _deleteRecord(BackupRecordItem item) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除备份记录'),
        content: Text(
          '确定删除「${item.fileName}」的备份记录吗？\n'
          '仅删除记录，不会删除备份文件本身。',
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
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.deleteBackupRecords([item.id]);
      if (!mounted) return;
      setState(() => _operating = false);
      _loadRecords();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  Future<void> _download(BackupRecordItem item) async {
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      final url = await api.downloadBackupRecord(item);
      if (!mounted) return;
      setState(() => _operating = false);
      if (url.isEmpty) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('没有获取到下载地址')),
        );
        return;
      }
      await showDialog<void>(
        context: context,
        builder: (context) => AlertDialog(
          title: const Text('备份下载地址'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              SelectableText(
                url,
                style: const TextStyle(fontSize: 12),
              ),
              const SizedBox(height: 8),
              const Text(
                '有效期通常较短，请复制后尽快下载。',
                style: TextStyle(fontSize: 12),
              ),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.of(context).pop(),
              child: const Text('关闭'),
            ),
            FilledButton(
              onPressed: () {
                Clipboard.setData(ClipboardData(text: url));
                Navigator.of(context).pop();
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('下载地址已复制')),
                );
              },
              child: const Text('复制'),
            ),
          ],
        ),
      );
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('获取下载地址失败：$e')),
      );
    }
  }

  Color _statusColor(BuildContext context, String status) {
    switch (status) {
      case 'Success':
        return Colors.green;
      case 'Failed':
      case 'Error':
        return Colors.red;
      case 'Waiting':
      case 'Uploading':
        return Colors.blue;
      default:
        return Theme.of(context).colorScheme.outline;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('备份管理'),
          actions: [
            IconButton(
              tooltip: '刷新',
              onPressed: () {
                _loadAccounts();
                _loadRecords();
              },
              icon: const Icon(Icons.refresh),
            ),
          ],
          bottom: const TabBar(
            tabs: [
              Tab(text: '备份账号'),
              Tab(text: '备份记录'),
            ],
          ),
        ),
        body: TabBarView(
          children: [
            _buildAccounts(theme),
            _buildRecords(theme),
          ],
        ),
      ),
    );
  }

  Widget _buildAccounts(ThemeData theme) {
    if (_loadingAccounts && _accounts.isEmpty) {
      return const MiuixListSkeleton();
    }
    if (_accountsError != null && _accounts.isEmpty) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(_accountsError!, textAlign: TextAlign.center),
              const SizedBox(height: 12),
              FilledButton.tonal(
                onPressed: _loadAccounts,
                child: const Text('重试'),
              ),
            ],
          ),
        ),
      );
    }
    return RefreshIndicator(
      onRefresh: _loadAccounts,
      child: ListView(
        physics: const AlwaysScrollableScrollPhysics(),
        padding: const EdgeInsets.all(12),
        children: [
          if (_localDir.isNotEmpty)
            Card(
              margin: const EdgeInsets.only(bottom: 12),
              child: ListTile(
                leading: const MiuixIconBadge(
                  icon: Icons.folder_rounded,
                  size: 40,
                ),
                title: const Text('本地备份目录'),
                subtitle: Text(_localDir),
              ),
            ),
          if (_accounts.isEmpty)
            Padding(
              padding: const EdgeInsets.symmetric(vertical: 32),
              child: Center(
                child: Text(
                  '还没有备份账号',
                  style: theme.textTheme.bodyMedium?.copyWith(
                    color: theme.colorScheme.onSurfaceVariant,
                  ),
                ),
              ),
            )
          else
            for (final account in _accounts)
              Card(
                margin: const EdgeInsets.only(bottom: 10),
                child: ListTile(
                  leading: MiuixIconBadge(
                    icon: account.type.toUpperCase() == 'LOCAL'
                        ? Icons.folder_rounded
                        : Icons.cloud_outlined,
                    size: 40,
                  ),
                  title: Text(account.name),
                  subtitle: Text(
                    [
                      account.typeLabel,
                      if (account.bucket.isNotEmpty) account.bucket,
                      if (account.backupPath.isNotEmpty) account.backupPath,
                    ].join(' · '),
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                  ),
                  trailing: account.isPublic
                      ? const Chip(
                          label: Text('公共'),
                          visualDensity: VisualDensity.compact,
                        )
                      : null,
                ),
              ),
        ],
      ),
    );
  }

  Widget _buildRecords(ThemeData theme) {
    return Column(
      children: [
        SizedBox(
          height: 46,
          child: ListView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
            children: [
              for (final entry in _recordTypes)
                Padding(
                  padding: const EdgeInsets.only(right: 8),
                  child: ChoiceChip(
                    label: Text(entry.$2),
                    selected: _recordType == entry.$1,
                    onSelected: (_) {
                      setState(() => _recordType = entry.$1);
                      _loadRecords();
                    },
                  ),
                ),
            ],
          ),
        ),
        Expanded(
          child: _loadingRecords && _records.isEmpty
              ? const MiuixListSkeleton()
              : _recordsError != null && _records.isEmpty
                  ? Center(
                      child: Padding(
                        padding: const EdgeInsets.all(24),
                        child: Text(
                          _recordsError!,
                          textAlign: TextAlign.center,
                        ),
                      ),
                    )
                  : RefreshIndicator(
                      onRefresh: _loadRecords,
                      child: _records.isEmpty
                          ? ListView(
                              physics: const AlwaysScrollableScrollPhysics(),
                              children: [
                                SizedBox(
                                  height:
                                      MediaQuery.of(context).size.height * 0.5,
                                  child: Center(
                                    child: Text(
                                      '还没有备份记录',
                                      style: theme.textTheme.bodyMedium
                                          ?.copyWith(
                                        color: theme.colorScheme
                                            .onSurfaceVariant,
                                      ),
                                    ),
                                  ),
                                ),
                              ],
                            )
                          : ListView.builder(
                              physics: const AlwaysScrollableScrollPhysics(),
                              padding:
                                  const EdgeInsets.fromLTRB(12, 4, 12, 16),
                              itemCount: _records.length,
                              itemBuilder: (context, index) {
                                final record = _records[index];
                                final color = _statusColor(
                                  context,
                                  record.status,
                                );
                                return Card(
                                  margin: const EdgeInsets.only(bottom: 10),
                                  child: Padding(
                                    padding: const EdgeInsets.all(12),
                                    child: Row(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Container(
                                          width: 38,
                                          height: 38,
                                          decoration: BoxDecoration(
                                            color: color.withValues(alpha: 0.13),
                                            borderRadius:
                                                BorderRadius.circular(13),
                                          ),
                                          child: Icon(
                                            Icons.inventory_2_outlined,
                                            size: 19,
                                            color: color,
                                          ),
                                        ),
                                        const SizedBox(width: 10),
                                        Expanded(
                                          child: Column(
                                            crossAxisAlignment:
                                                CrossAxisAlignment.start,
                                            children: [
                                              Text(
                                                record.fileName,
                                                style: theme
                                                    .textTheme.titleSmall
                                                    ?.copyWith(
                                                  fontWeight: FontWeight.w600,
                                                ),
                                                maxLines: 2,
                                                overflow:
                                                    TextOverflow.ellipsis,
                                              ),
                                              const SizedBox(height: 3),
                                              Text(
                                                [
                                                  if (record.accountName
                                                      .isNotEmpty)
                                                    record.accountName,
                                                  if (record.createdAt.isNotEmpty)
                                                    record.createdAt,
                                                ].join(' · '),
                                                style: theme
                                                    .textTheme.bodySmall
                                                    ?.copyWith(
                                                  color: theme.colorScheme
                                                      .onSurfaceVariant,
                                                ),
                                              ),
                                              if (record.description
                                                  .isNotEmpty)
                                                Text(
                                                  record.description,
                                                  style: theme
                                                      .textTheme.bodySmall,
                                                  maxLines: 2,
                                                  overflow:
                                                      TextOverflow.ellipsis,
                                                ),
                                              if (record.message.isNotEmpty)
                                                Text(
                                                  record.message,
                                                  style: theme
                                                      .textTheme.bodySmall
                                                      ?.copyWith(
                                                    color: record.status ==
                                                            'Failed'
                                                        ? theme.colorScheme.error
                                                        : theme.colorScheme
                                                            .onSurfaceVariant,
                                                  ),
                                                  maxLines: 2,
                                                  overflow:
                                                      TextOverflow.ellipsis,
                                                ),
                                            ],
                                          ),
                                        ),
                                        PopupMenuButton<String>(
                                          icon: const Icon(Icons.more_vert,
                                              size: 20),
                                          onSelected: (value) {
                                            if (value == 'download') {
                                              _download(record);
                                            } else {
                                              _deleteRecord(record);
                                            }
                                          },
                                          itemBuilder: (context) => const [
                                            PopupMenuItem(
                                              value: 'download',
                                              child: Text('获取下载地址'),
                                            ),
                                            PopupMenuItem(
                                              value: 'delete',
                                              child: Text('删除记录'),
                                            ),
                                          ],
                                        ),
                                      ],
                                    ),
                                  ),
                                );
                              },
                            ),
                    ),
        ),
        if (_operating)
          const LinearProgressIndicator(minHeight: 2),
      ],
    );
  }
}
