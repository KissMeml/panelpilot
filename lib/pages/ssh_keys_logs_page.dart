import 'dart:convert';

import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';
import 'package:path_provider/path_provider.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';

class SshKeysLogsPage extends StatefulWidget {
  const SshKeysLogsPage({super.key});

  @override
  State<SshKeysLogsPage> createState() => _SshKeysLogsPageState();
}

class _SshKeysLogsPageState extends State<SshKeysLogsPage> {
  List<SshCertItem> _certs = const [];
  bool _loadingCerts = true;
  String? _certsError;

  List<SshLogItem> _logs = const [];
  bool _loadingLogs = true;
  String? _logsError;
  String _logStatus = 'All';
  String _logKeyword = '';
  bool _operating = false;

  @override
  void initState() {
    super.initState();
    _loadCerts();
    _loadLogs();
  }

  Future<void> _loadCerts() async {
    setState(() {
      _loadingCerts = true;
      _certsError = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final certs = await api.loadSshCerts();
      if (!mounted) return;
      setState(() {
        _certs = certs;
        _loadingCerts = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _certsError = e.toString();
        _loadingCerts = false;
      });
    }
  }

  Future<void> _loadLogs() async {
    setState(() {
      _loadingLogs = true;
      _logsError = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final logs = await api.loadSshLogs(
        info: _logKeyword,
        status: _logStatus,
      );
      if (!mounted) return;
      setState(() {
        _logs = logs;
        _loadingLogs = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _logsError = e.toString();
        _loadingLogs = false;
      });
    }
  }

  Future<void> _syncCerts() async {
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.syncSshCerts();
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('已同步服务器 SSH 密钥')),
      );
      _loadCerts();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('同步失败：$e')),
      );
    }
  }

  Future<void> _addCert() async {
    final nameController = TextEditingController();
    final passController = TextEditingController();
    final privateController = TextEditingController();
    final publicController = TextEditingController();
    final descController = TextEditingController();
    String mode = 'generate';
    String algorithm = 'ed25519';
    final saved = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setDialogState) => AlertDialog(
          title: const Text('新建 SSH 密钥'),
          content: SizedBox(
            width: double.maxFinite,
            child: SingleChildScrollView(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  TextField(
                    controller: nameController,
                    decoration: const InputDecoration(
                      labelText: '名称',
                      border: OutlineInputBorder(),
                    ),
                  ),
                  const SizedBox(height: 10),
                  SegmentedButton<String>(
                    showSelectedIcon: false,
                    segments: const [
                      ButtonSegment(value: 'generate', label: Text('生成')),
                      ButtonSegment(value: 'input', label: Text('导入')),
                    ],
                    selected: {mode},
                    onSelectionChanged: (value) =>
                        setDialogState(() => mode = value.first),
                  ),
                  const SizedBox(height: 10),
                  if (mode == 'generate') ...[
                    DropdownButtonFormField<String>(
                      initialValue: algorithm,
                      decoration: const InputDecoration(
                        labelText: '算法',
                        border: OutlineInputBorder(),
                        isDense: true,
                      ),
                      items: const [
                        DropdownMenuItem(
                          value: 'ed25519',
                          child: Text('ED25519'),
                        ),
                        DropdownMenuItem(
                          value: 'ecdsa',
                          child: Text('ECDSA'),
                        ),
                        DropdownMenuItem(value: 'rsa', child: Text('RSA')),
                        DropdownMenuItem(value: 'dsa', child: Text('DSA')),
                      ],
                      onChanged: (value) {
                        if (value != null) {
                          setDialogState(() => algorithm = value);
                        }
                      },
                    ),
                    const SizedBox(height: 10),
                    TextField(
                      controller: passController,
                      obscureText: true,
                      decoration: const InputDecoration(
                        labelText: '私钥口令（可选）',
                        border: OutlineInputBorder(),
                      ),
                    ),
                  ] else ...[
                    TextField(
                      controller: privateController,
                      maxLines: 4,
                      minLines: 3,
                      style: const TextStyle(
                        fontFamily: 'monospace',
                        fontSize: 11,
                      ),
                      decoration: const InputDecoration(
                        labelText: '私钥',
                        alignLabelWithHint: true,
                        border: OutlineInputBorder(),
                      ),
                    ),
                    const SizedBox(height: 10),
                    TextField(
                      controller: publicController,
                      maxLines: 3,
                      minLines: 2,
                      style: const TextStyle(
                        fontFamily: 'monospace',
                        fontSize: 11,
                      ),
                      decoration: const InputDecoration(
                        labelText: '公钥',
                        alignLabelWithHint: true,
                        border: OutlineInputBorder(),
                      ),
                    ),
                    const SizedBox(height: 10),
                    TextField(
                      controller: passController,
                      obscureText: true,
                      decoration: const InputDecoration(
                        labelText: '私钥口令（可选）',
                        border: OutlineInputBorder(),
                      ),
                    ),
                  ],
                  const SizedBox(height: 10),
                  TextField(
                    controller: descController,
                    decoration: const InputDecoration(
                      labelText: '备注（可选）',
                      border: OutlineInputBorder(),
                    ),
                  ),
                ],
              ),
            ),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.of(context).pop(false),
              child: const Text('取消'),
            ),
            FilledButton(
              onPressed: () => Navigator.of(context).pop(true),
              child: const Text('保存'),
            ),
          ],
        ),
      ),
    );
    final name = nameController.text.trim();
    final passPhrase = passController.text;
    final privateKey = privateController.text.trim();
    final publicKey = publicController.text.trim();
    final description = descController.text.trim();
    nameController.dispose();
    passController.dispose();
    privateController.dispose();
    publicController.dispose();
    descController.dispose();
    if (saved != true || !mounted) return;
    if (name.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('名称不能为空')),
      );
      return;
    }
    if (mode == 'input' && (privateKey.isEmpty || publicKey.isEmpty)) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('导入密钥需要填写私钥和公钥')),
      );
      return;
    }
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.createSshCert(
        name: name,
        mode: mode,
        encryptionMode: mode == 'generate' ? algorithm : '',
        passPhrase: passPhrase,
        privateKey: privateKey,
        publicKey: publicKey,
        description: description,
      );
      if (!mounted) return;
      setState(() => _operating = false);
      _loadCerts();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('保存失败：$e')),
      );
    }
  }

  String _decode(String value) {
    if (value.isEmpty) return '';
    try {
      return utf8.decode(base64Decode(value));
    } catch (_) {
      return value;
    }
  }

  Future<void> _editCert(SshCertItem cert) async {
    final nameController = TextEditingController(text: cert.name);
    final privateController =
        TextEditingController(text: _decode(cert.privateKey));
    final publicController =
        TextEditingController(text: _decode(cert.publicKey));
    var pass = _decode(cert.passPhrase);
    if (pass == '<UN-SET>') pass = '';
    final passController = TextEditingController(text: pass);
    final descController = TextEditingController(text: cert.description);
    final saved = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('编辑密钥 · ${cert.name}'),
        content: SizedBox(
          width: double.maxFinite,
          child: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                TextField(
                  controller: nameController,
                  decoration: const InputDecoration(
                    labelText: '名称',
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 10),
                TextField(
                  controller: privateController,
                  maxLines: 4,
                  minLines: 3,
                  style:
                      const TextStyle(fontFamily: 'monospace', fontSize: 11),
                  decoration: const InputDecoration(
                    labelText: '私钥',
                    alignLabelWithHint: true,
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 10),
                TextField(
                  controller: publicController,
                  maxLines: 3,
                  minLines: 2,
                  style:
                      const TextStyle(fontFamily: 'monospace', fontSize: 11),
                  decoration: const InputDecoration(
                    labelText: '公钥',
                    alignLabelWithHint: true,
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 10),
                TextField(
                  controller: passController,
                  obscureText: true,
                  decoration: const InputDecoration(
                    labelText: '私钥口令（可选）',
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 10),
                TextField(
                  controller: descController,
                  decoration: const InputDecoration(
                    labelText: '备注（可选）',
                    border: OutlineInputBorder(),
                  ),
                ),
              ],
            ),
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('保存'),
          ),
        ],
      ),
    );
    final name = nameController.text.trim();
    final privateKey = privateController.text.trim();
    final publicKey = publicController.text.trim();
    final passPhrase = passController.text;
    final description = descController.text.trim();
    nameController.dispose();
    privateController.dispose();
    publicController.dispose();
    passController.dispose();
    descController.dispose();
    if (saved != true || !mounted) return;
    if (name.isEmpty || privateKey.isEmpty || publicKey.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('名称、私钥和公钥不能为空')),
      );
      return;
    }
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.updateSshCert(
        id: cert.id,
        name: name,
        passPhrase: passPhrase,
        privateKey: privateKey,
        publicKey: publicKey,
        description: description,
      );
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('密钥已更新')),
      );
      _loadCerts();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('保存失败：$e')),
      );
    }
  }

  Future<void> _deleteCert(SshCertItem cert) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除 SSH 密钥'),
        content: Text('确定删除密钥「${cert.name}」吗？'),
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
      await api.deleteSshCerts([cert.id]);
      if (!mounted) return;
      setState(() => _operating = false);
      _loadCerts();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  Future<void> _exportLogs() async {
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      final remotePath = await api.exportSshLogs(
        info: _logKeyword,
        status: _logStatus,
      );
      if (remotePath.isEmpty) {
        throw Exception('没有可导出的日志');
      }
      final fileName = remotePath.split('/').last;
      final tempDir = await getTemporaryDirectory();
      final tempPath = '${tempDir.path}/$fileName';
      await api.downloadFile(remotePath, tempPath);
      var savedName = fileName;
      try {
        const channel = MethodChannel('com.panelpilot/downloads');
        final saved = await channel.invokeMapMethod<String, dynamic>(
          'saveToDownloads',
          {
            'tempPath': tempPath,
            'fileName': fileName,
            'mimeType': 'text/csv',
          },
        );
        savedName = saved?['name']?.toString() ?? fileName;
      } catch (_) {}
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('日志已导出到 Download/$savedName')),
      );
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('导出失败：$e')),
      );
    }
  }

  Future<void> _cleanLogs() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('清理登录日志'),
        content: const Text('确定清理所有 SSH 登录日志吗？'),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('清理'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.cleanSshLogs();
      if (!mounted) return;
      setState(() => _operating = false);
      _loadLogs();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('清理失败：$e')),
      );
    }
  }

  Color _logColor(BuildContext context, String status) {
    if (status == 'Success') return Colors.green;
    if (status == 'Failed') return Colors.red;
    return Theme.of(context).colorScheme.outline;
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('SSH 密钥与日志'),
          bottom: const TabBar(
            tabs: [
              Tab(text: '密钥'),
              Tab(text: '登录日志'),
            ],
          ),
        ),
        body: TabBarView(
          children: [
            _buildCerts(theme),
            _buildLogs(theme),
          ],
        ),
      ),
    );
  }

  Widget _buildCerts(ThemeData theme) {
    return Column(
      children: [
        if (_operating) const LinearProgressIndicator(minHeight: 2),
        Padding(
          padding: const EdgeInsets.fromLTRB(12, 8, 12, 4),
          child: Row(
            children: [
              Expanded(
                child: Text(
                  '共 ${_certs.length} 个密钥',
                  style: theme.textTheme.titleSmall
                      ?.copyWith(fontWeight: FontWeight.w600),
                ),
              ),
              TextButton.icon(
                onPressed: _operating ? null : _syncCerts,
                icon: const Icon(Icons.sync, size: 18),
                label: const Text('同步'),
              ),
              TextButton.icon(
                onPressed: _operating ? null : _addCert,
                icon: const Icon(Icons.add, size: 18),
                label: const Text('新建'),
              ),
            ],
          ),
        ),
        Expanded(
          child: _loadingCerts && _certs.isEmpty
              ? const Center(child: CircularProgressIndicator())
              : _certsError != null && _certs.isEmpty
                  ? Center(
                      child: Padding(
                        padding: const EdgeInsets.all(24),
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Text(_certsError!, textAlign: TextAlign.center),
                            const SizedBox(height: 12),
                            FilledButton.tonal(
                              onPressed: _loadCerts,
                              child: const Text('重试'),
                            ),
                          ],
                        ),
                      ),
                    )
                  : RefreshIndicator(
                      onRefresh: _loadCerts,
                      child: _certs.isEmpty
                          ? ListView(
                              physics: const AlwaysScrollableScrollPhysics(),
                              children: [
                                SizedBox(
                                  height:
                                      MediaQuery.of(context).size.height * 0.5,
                                  child: Center(
                                    child: Text(
                                      '还没有 SSH 密钥',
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
                              itemCount: _certs.length,
                              itemBuilder: (context, index) {
                                final cert = _certs[index];
                                return Card(
                                  margin: const EdgeInsets.only(bottom: 8),
                                  child: ListTile(
                                    leading: const Icon(Icons.key),
                                    title: Text(cert.name),
                                    subtitle: Text(
                                      [
                                        if (cert.encryptionMode.isNotEmpty)
                                          cert.encryptionMode.toUpperCase(),
                                        if (cert.description.isNotEmpty)
                                          cert.description,
                                        if (cert.createdAt.isNotEmpty)
                                          cert.createdAt,
                                      ].join(' · '),
                                    ),
                                    trailing: Row(
                                      mainAxisSize: MainAxisSize.min,
                                      children: [
                                        IconButton(
                                          tooltip: '编辑',
                                          icon: const Icon(Icons.edit_outlined),
                                          onPressed: _operating
                                              ? null
                                              : () => _editCert(cert),
                                        ),
                                        IconButton(
                                          tooltip: '删除',
                                          icon: const Icon(Icons.delete_outline),
                                          onPressed: _operating
                                              ? null
                                              : () => _deleteCert(cert),
                                        ),
                                      ],
                                    ),
                                  ),
                                );
                              },
                            ),
                    ),
        ),
      ],
    );
  }

  Widget _buildLogs(ThemeData theme) {
    return Column(
      children: [
        if (_operating) const LinearProgressIndicator(minHeight: 2),
        Padding(
          padding: const EdgeInsets.fromLTRB(12, 8, 12, 4),
          child: Row(
            children: [
              Expanded(
                child: TextField(
                  decoration: const InputDecoration(
                    hintText: '搜索用户 / IP',
                    prefixIcon: Icon(Icons.search),
                    isDense: true,
                    border: OutlineInputBorder(),
                  ),
                  onSubmitted: (value) {
                    setState(() => _logKeyword = value.trim());
                    _loadLogs();
                  },
                ),
              ),
              IconButton(
                tooltip: '刷新',
                onPressed: _loadingLogs ? null : _loadLogs,
                icon: const Icon(Icons.refresh),
              ),
              IconButton(
                tooltip: '导出日志',
                onPressed: _operating ? null : _exportLogs,
                icon: const Icon(Icons.file_download_outlined),
              ),
              IconButton(
                tooltip: '清理日志',
                onPressed: _operating ? null : _cleanLogs,
                icon: const Icon(Icons.delete_sweep_outlined),
              ),
            ],
          ),
        ),
        SizedBox(
          height: 44,
          child: ListView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.symmetric(horizontal: 12),
            children: [
              for (final entry in const [
                ('All', '全部'),
                ('Success', '成功'),
                ('Failed', '失败'),
              ])
                Padding(
                  padding: const EdgeInsets.only(right: 8),
                  child: ChoiceChip(
                    label: Text(entry.$2),
                    selected: _logStatus == entry.$1,
                    onSelected: (_) {
                      setState(() => _logStatus = entry.$1);
                      _loadLogs();
                    },
                  ),
                ),
            ],
          ),
        ),
        Expanded(
          child: _loadingLogs && _logs.isEmpty
              ? const Center(child: CircularProgressIndicator())
              : _logsError != null && _logs.isEmpty
                  ? Center(
                      child: Padding(
                        padding: const EdgeInsets.all(24),
                        child: Text(_logsError!, textAlign: TextAlign.center),
                      ),
                    )
                  : RefreshIndicator(
                      onRefresh: _loadLogs,
                      child: _logs.isEmpty
                          ? ListView(
                              physics: const AlwaysScrollableScrollPhysics(),
                              children: [
                                SizedBox(
                                  height:
                                      MediaQuery.of(context).size.height * 0.4,
                                  child: Center(
                                    child: Text(
                                      '暂无登录日志',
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
                              itemCount: _logs.length,
                              itemBuilder: (context, index) {
                                final log = _logs[index];
                                final color =
                                    _logColor(context, log.status);
                                return Card(
                                  margin: const EdgeInsets.only(bottom: 8),
                                  child: Padding(
                                    padding: const EdgeInsets.all(12),
                                    child: Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Row(
                                          children: [
                                            Expanded(
                                              child: Text(
                                                '${log.user}@${log.address}${log.port.isNotEmpty ? ':${log.port}' : ''}',
                                                style: theme
                                                    .textTheme.titleSmall
                                                    ?.copyWith(
                                                  fontWeight: FontWeight.w600,
                                                ),
                                              ),
                                            ),
                                            Container(
                                              padding:
                                                  const EdgeInsets.symmetric(
                                                horizontal: 8,
                                                vertical: 2,
                                              ),
                                              decoration: BoxDecoration(
                                                color: color.withValues(
                                                    alpha: 0.15),
                                                borderRadius:
                                                    BorderRadius.circular(20),
                                              ),
                                              child: Text(
                                                log.status,
                                                style: theme
                                                    .textTheme.labelSmall
                                                    ?.copyWith(color: color),
                                              ),
                                            ),
                                          ],
                                        ),
                                        const SizedBox(height: 4),
                                        Text(
                                          [
                                            if (log.date.isNotEmpty) log.date,
                                            if (log.authMode.isNotEmpty)
                                              log.authMode,
                                            if (log.area.isNotEmpty) log.area,
                                          ].join(' · '),
                                          style: theme.textTheme.bodySmall
                                              ?.copyWith(
                                            color: theme.colorScheme
                                                .onSurfaceVariant,
                                          ),
                                        ),
                                        if (log.message.isNotEmpty)
                                          Padding(
                                            padding:
                                                const EdgeInsets.only(top: 4),
                                            child: Text(
                                              log.message,
                                              style: theme.textTheme.bodySmall,
                                            ),
                                          ),
                                      ],
                                    ),
                                  ),
                                );
                              },
                            ),
                    ),
        ),
      ],
    );
  }
}
