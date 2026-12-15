import 'dart:io';

import 'package:file_picker/file_picker.dart';
import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';
import 'package:open_filex/open_filex.dart';
import 'package:path_provider/path_provider.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';
import 'file_editor_page.dart';
import 'recycle_bin_page.dart';

class FilesPage extends StatefulWidget {
  const FilesPage({super.key});

  @override
  State<FilesPage> createState() => _FilesPageState();
}

class _FilesPageState extends State<FilesPage> {
  String _path = '/';
  String _search = '';
  List<FileEntry> _items = const [];
  String? _error;
  bool _loading = true;
  bool _uploading = false;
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
      final listing = await api.loadFiles(path: _path, search: _search);
      if (!mounted) return;
      final items = [...listing.items]..sort((a, b) {
          if (a.isDir != b.isDir) return a.isDir ? -1 : 1;
          return a.name.toLowerCase().compareTo(b.name.toLowerCase());
        });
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

  String _parentPath() {
    if (_path == '/' || _path.isEmpty) return '/';
    final index = _path.lastIndexOf('/');
    if (index <= 0) return '/';
    return _path.substring(0, index);
  }

  String _joinPath(String name) {
    if (_path == '/') return '/$name';
    return '$_path/$name';
  }

  Future<void> _openDir(FileEntry entry) async {
    setState(() {
      _path = entry.path;
      _search = '';
      _searchController.clear();
    });
    _load();
  }

  Future<void> _goParent() async {
    setState(() {
      _path = _parentPath();
      _search = '';
      _searchController.clear();
    });
    _load();
  }

  Future<void> _create({required bool isDir}) async {
    final name = await _askName(
      title: isDir ? '新建文件夹' : '新建文件',
      hint: isDir ? '文件夹名称' : '文件名，例如 app.log',
    );
    if (name == null || !mounted) return;
    try {
      final api = context.read<AppState>().api!;
      await api.createFile(path: _joinPath(name), isDir: isDir);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(isDir ? '文件夹已创建' : '文件已创建')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('创建失败：$e')),
      );
    }
  }

  Future<void> _rename(FileEntry entry) async {
    final name = await _askName(
      title: '重命名',
      hint: '新名称',
      initial: entry.name,
    );
    if (name == null || name == entry.name) return;
    if (!mounted) return;
    try {
      final api = context.read<AppState>().api!;
      await api.renameFile(entry.path, _joinPath(name));
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('已重命名')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('重命名失败：$e')),
      );
    }
  }

  Future<void> _delete(FileEntry entry) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除'),
        content: Text(
          '确定删除「${entry.name}」吗？'
          '${entry.isDir ? '\n文件夹内的内容会一起删除。' : ''}',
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
    try {
      final api = context.read<AppState>().api!;
      await api.deleteFile(entry.path, isDir: entry.isDir);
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

  Future<String?> _askName({
    required String title,
    required String hint,
    String initial = '',
  }) async {
    final controller = TextEditingController(text: initial);
    final result = await showDialog<String>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(title),
        content: TextField(
          controller: controller,
          autofocus: true,
          decoration: InputDecoration(
            hintText: hint,
            border: const OutlineInputBorder(),
          ),
          onSubmitted: (value) {
            if (value.trim().isNotEmpty) {
              Navigator.of(context).pop(value.trim());
            }
          },
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () {
              final value = controller.text.trim();
              if (value.isNotEmpty) Navigator.of(context).pop(value);
            },
            child: const Text('确定'),
          ),
        ],
      ),
    );
    controller.dispose();
    return result;
  }

  Future<void> _upload() async {
    final files = await FilePicker.pickFiles();
    if (files.isEmpty || !mounted) return;
    setState(() => _uploading = true);
    try {
      final api = context.read<AppState>().api!;
      final paths = <String>[];
      final tempDir = await getTemporaryDirectory();
      for (final file in files) {
        if (file.path != null && file.path!.isNotEmpty) {
          paths.add(file.path!);
        } else {
          final tempFile = File('${tempDir.path}/${file.name}');
          await tempFile.writeAsBytes(await file.xFile.readAsBytes());
          paths.add(tempFile.path);
        }
      }
      if (paths.isEmpty) {
        throw Exception('没有可上传的文件');
      }
      await api.uploadFiles(paths, _path);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('已上传 ${paths.length} 个文件到 $_path')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('上传失败：$e')),
      );
    } finally {
      if (mounted) setState(() => _uploading = false);
    }
  }

  Future<void> _download(FileEntry entry) async {
    final api = context.read<AppState>().api!;
    showDialog<void>(
      context: context,
      barrierDismissible: false,
      builder: (context) => AlertDialog(
        content: Row(
          children: [
            const SizedBox(
              width: 20,
              height: 20,
              child: CircularProgressIndicator(strokeWidth: 2),
            ),
            const SizedBox(width: 16),
            Expanded(child: Text('正在下载 ${entry.name}…')),
          ],
        ),
      ),
    );
    try {
      final dir = await getTemporaryDirectory();
      final tempPath = '${dir.path}/${entry.name}';
      await api.downloadFile(entry.path, tempPath);
      const channel = MethodChannel('com.panelpilot/downloads');
      final saved = await channel.invokeMapMethod<String, dynamic>(
        'saveToDownloads',
        {
          'tempPath': tempPath,
          'fileName': entry.name,
          'mimeType': _mimeTypeFor(entry.name),
        },
      );
      if (!mounted) return;
      Navigator.of(context).pop();
      final savedName = saved?['name']?.toString() ?? entry.name;
      final savedUri = saved?['uri']?.toString();
      if (savedUri != null && savedUri.isNotEmpty) {
        try {
          await OpenFilex.open(savedUri);
        } catch (_) {}
      }
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('已保存到手机下载目录：Download/$savedName'),
        ),
      );
    } catch (e) {
      if (!mounted) return;
      Navigator.of(context).pop();
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('下载失败：$e')),
      );
    }
  }

  String _mimeTypeFor(String name) {
    final index = name.lastIndexOf('.');
    final ext = index == -1 ? '' : name.substring(index + 1).toLowerCase();
    switch (ext) {
      case 'txt':
      case 'log':
      case 'md':
      case 'conf':
        return 'text/plain';
      case 'json':
        return 'application/json';
      case 'xml':
        return 'application/xml';
      case 'pdf':
        return 'application/pdf';
      case 'png':
        return 'image/png';
      case 'jpg':
      case 'jpeg':
        return 'image/jpeg';
      case 'gif':
        return 'image/gif';
      case 'webp':
        return 'image/webp';
      case 'svg':
        return 'image/svg+xml';
      case 'zip':
        return 'application/zip';
      case 'gz':
        return 'application/gzip';
      case 'tar':
        return 'application/x-tar';
      case 'mp4':
        return 'video/mp4';
      case 'mp3':
        return 'audio/mpeg';
      default:
        return 'application/octet-stream';
    }
  }

  Future<void> _openFile(FileEntry entry) async {
    await Navigator.of(context).push(
      MaterialPageRoute(
        builder: (_) => FileEditorPage(path: entry.path, name: entry.name),
      ),
    );
    if (mounted) _load();
  }

  IconData _iconFor(FileEntry entry) {
    if (entry.isDir) return Icons.folder;
    final ext = entry.extension.toLowerCase();
    switch (ext) {
      case 'jpg':
      case 'jpeg':
      case 'png':
      case 'gif':
      case 'webp':
      case 'svg':
        return Icons.image;
      case 'zip':
      case 'tar':
      case 'gz':
      case '7z':
      case 'rar':
        return Icons.archive;
      case 'sh':
      case 'conf':
      case 'json':
      case 'yaml':
      case 'yml':
      case 'log':
      case 'txt':
      case 'md':
        return Icons.description;
      default:
        return Icons.insert_drive_file;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(8, 8, 12, 4),
          child: Row(
            children: [
              IconButton(
                tooltip: '上一级',
                onPressed: _path == '/' ? null : _goParent,
                icon: const Icon(Icons.arrow_upward),
              ),
              Expanded(
                child: Container(
                  height: 38,
                  padding: const EdgeInsets.symmetric(horizontal: 10),
                  alignment: Alignment.centerLeft,
                  decoration: BoxDecoration(
                    color: theme.colorScheme.surfaceContainerHighest,
                    borderRadius: BorderRadius.circular(8),
                  ),
                  child: Text(
                    _path,
                    style: theme.textTheme.bodySmall?.copyWith(
                      fontFamily: 'monospace',
                    ),
                    overflow: TextOverflow.ellipsis,
                  ),
                ),
              ),
              IconButton(
                tooltip: '回收站',
                onPressed: () async {
                  await Navigator.of(context).push(
                    MaterialPageRoute(
                      builder: (_) => const RecycleBinPage(),
                    ),
                  );
                  if (mounted) _load();
                },
                icon: const Icon(Icons.restore_from_trash),
              ),
              IconButton(
                tooltip: '刷新',
                onPressed: _load,
                icon: const Icon(Icons.refresh),
              ),
              if (_uploading)
                const Padding(
                  padding: EdgeInsets.symmetric(horizontal: 12),
                  child: SizedBox(
                    width: 18,
                    height: 18,
                    child: CircularProgressIndicator(strokeWidth: 2),
                  ),
                )
              else
                IconButton(
                  tooltip: '上传文件',
                  onPressed: _upload,
                  icon: const Icon(Icons.upload_file),
                ),
              PopupMenuButton<String>(
                tooltip: '新建',
                icon: const Icon(Icons.add),
                onSelected: (value) =>
                    _create(isDir: value == 'folder'),
                itemBuilder: (context) => const [
                  PopupMenuItem(value: 'folder', child: Text('新建文件夹')),
                  PopupMenuItem(value: 'file', child: Text('新建文件')),
                ],
              ),
            ],
          ),
        ),
        Padding(
          padding: const EdgeInsets.fromLTRB(12, 0, 12, 4),
          child: TextField(
            controller: _searchController,
            textInputAction: TextInputAction.search,
            decoration: InputDecoration(
              hintText: '在当前目录搜索',
              prefixIcon: const Icon(Icons.search),
              isDense: true,
              border: const OutlineInputBorder(),
              suffixIcon: _search.isEmpty
                  ? null
                  : IconButton(
                      icon: const Icon(Icons.clear),
                      onPressed: () {
                        _searchController.clear();
                        setState(() => _search = '');
                        _load();
                      },
                    ),
            ),
            onSubmitted: (value) {
              setState(() => _search = value.trim());
              _load();
            },
          ),
        ),
        Expanded(
          child: _loading && _items.isEmpty
              ? const Center(child: CircularProgressIndicator())
              : _error != null && _items.isEmpty
                  ? ErrorView(message: _error!, onRetry: _load)
                  : RefreshIndicator(
                      onRefresh: _load,
                      child: _items.isEmpty
                          ? ListView(
                              physics: const AlwaysScrollableScrollPhysics(),
                              children: [
                                SizedBox(
                                  height: MediaQuery.of(context).size.height * 0.5,
                                  child: Center(
                                    child: Text(
                                      _search.isEmpty ? '目录为空' : '没有匹配的文件',
                                      style: theme.textTheme.bodyMedium?.copyWith(
                                        color:
                                            theme.colorScheme.onSurfaceVariant,
                                      ),
                                    ),
                                  ),
                                ),
                              ],
                            )
                          : ListView.builder(
                              physics: const AlwaysScrollableScrollPhysics(),
                              itemCount: _items.length,
                              itemBuilder: (context, index) {
                                final entry = _items[index];
                                return ListTile(
                                  dense: true,
                                  leading: Icon(
                                    _iconFor(entry),
                                    color: entry.isDir
                                        ? theme.colorScheme.primary
                                        : theme.colorScheme.onSurfaceVariant,
                                  ),
                                  title: Text(
                                    entry.name,
                                    overflow: TextOverflow.ellipsis,
                                  ),
                                  subtitle: entry.isDir
                                      ? null
                                      : Text(
                                          [
                                            if (entry.size > 0)
                                              formatBytes(entry.size),
                                            if (entry.mode.isNotEmpty)
                                              entry.mode,
                                          ].join(' · '),
                                          style: theme.textTheme.bodySmall,
                                        ),
                                  trailing: PopupMenuButton<String>(
                                    icon: const Icon(Icons.more_vert, size: 20),
                                    onSelected: (value) {
                                      switch (value) {
                                        case 'download':
                                          _download(entry);
                                          break;
                                        case 'rename':
                                          _rename(entry);
                                          break;
                                        case 'delete':
                                          _delete(entry);
                                          break;
                                      }
                                    },
                                    itemBuilder: (context) => [
                                      if (!entry.isDir)
                                        const PopupMenuItem(
                                          value: 'download',
                                          child: Text('下载'),
                                        ),
                                      const PopupMenuItem(
                                        value: 'rename',
                                        child: Text('重命名'),
                                      ),
                                      const PopupMenuItem(
                                        value: 'delete',
                                        child: Text('删除'),
                                      ),
                                    ],
                                  ),
                                  onTap: () => entry.isDir
                                      ? _openDir(entry)
                                      : _openFile(entry),
                                );
                              },
                            ),
                    ),
        ),
      ],
    );
  }
}
