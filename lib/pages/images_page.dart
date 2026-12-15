import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';
import '../ui/widgets.dart';

class ImagesPage extends StatefulWidget {
  const ImagesPage({super.key});

  @override
  State<ImagesPage> createState() => _ImagesPageState();
}

class _ImagesPageState extends State<ImagesPage> {
  List<ImageItem> _images = const [];
  bool _loading = true;
  bool _operating = false;
  String? _error;
  String _keyword = '';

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
      final images = await api.loadImages(name: _keyword);
      if (!mounted) return;
      setState(() {
        _images = images;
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

  Future<void> _pull() async {
    final controller = TextEditingController();
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('拉取镜像'),
        content: TextField(
          controller: controller,
          autofocus: true,
          decoration: const InputDecoration(
            labelText: '镜像名称',
            hintText: '例如 nginx:latest',
            border: OutlineInputBorder(),
          ),
          onSubmitted: (value) {
            if (value.trim().isNotEmpty) {
              Navigator.of(context).pop(true);
            }
          },
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('拉取'),
          ),
        ],
      ),
    );
    final name = controller.text.trim();
    controller.dispose();
    if (result != true || name.isEmpty || !mounted) return;
    setState(() => _operating = true);
    try {
      final api = context.read<AppState>().api!;
      await api.pullImage(name);
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('拉取任务已提交：$name，稍后刷新查看结果')),
      );
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('拉取失败：$e')),
      );
    }
  }

  Future<void> _remove(ImageItem image) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除镜像'),
        content: Text(
          '确定删除镜像「${image.displayName}」吗？\n'
          '被容器使用的镜像无法删除，需要先删除对应容器。',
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
      await api.removeImage(image);
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('删除任务已提交，稍后刷新查看结果')),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      setState(() => _operating = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  void _showDetail(ImageItem image) {
    showDialog<void>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(image.displayName),
        content: SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisSize: MainAxisSize.min,
            children: [
              _detailRow('ID', image.id),
              _detailRow('大小', formatBytes(image.size)),
              if (image.createdAt.isNotEmpty)
                _detailRow('创建时间', image.createdAt),
              _detailRow('使用中', image.isUsed ? '是' : '否'),
              if (image.tags.isNotEmpty)
                _detailRow('标签', image.tags.join('\n')),
              if (image.description.isNotEmpty)
                _detailRow('备注', image.description),
            ],
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(),
            child: const Text('关闭'),
          ),
        ],
      ),
    );
  }

  Widget _detailRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 64,
            child: Text(
              label,
              style: const TextStyle(fontSize: 12, color: Colors.grey),
            ),
          ),
          Expanded(
            child: SelectableText(
              value,
              style: const TextStyle(fontSize: 12),
            ),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: const Text('容器镜像'),
        actions: [
          IconButton(
            tooltip: '刷新',
            onPressed: _loading ? null : _load,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _operating ? null : _pull,
        tooltip: '拉取镜像',
        child: const Icon(Icons.download),
      ),
      body: Column(
        children: [
          if (_operating) const LinearProgressIndicator(minHeight: 2),
          Padding(
            padding: const EdgeInsets.fromLTRB(12, 8, 12, 4),
            child: TextField(
              decoration: const InputDecoration(
                hintText: '搜索镜像名称 / 标签',
                prefixIcon: Icon(Icons.search),
                isDense: true,
                border: OutlineInputBorder(),
              ),
              onSubmitted: (value) {
                setState(() => _keyword = value.trim());
                _load();
              },
            ),
          ),
          Expanded(
            child: _loading && _images.isEmpty
                ? const Center(child: CircularProgressIndicator())
                : _error != null && _images.isEmpty
                    ? ErrorView(message: _error!, onRetry: _load)
                    : RefreshIndicator(
                        onRefresh: _load,
                        child: _images.isEmpty
                            ? ListView(
                                physics: const AlwaysScrollableScrollPhysics(),
                                children: [
                                  SizedBox(
                                    height: MediaQuery.of(context).size.height *
                                        0.5,
                                    child: Center(
                                      child: Text(
                                        '没有找到镜像',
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
                                    const EdgeInsets.fromLTRB(12, 4, 12, 88),
                                itemCount: _images.length,
                                itemBuilder: (context, index) {
                                  final image = _images[index];
                                  return Card(
                                    margin: const EdgeInsets.only(bottom: 10),
                                    child: InkWell(
                                      borderRadius: BorderRadius.circular(12),
                                      onTap: () => _showDetail(image),
                                      child: Padding(
                                        padding: const EdgeInsets.all(12),
                                        child: Row(
                                          crossAxisAlignment:
                                              CrossAxisAlignment.start,
                                          children: [
                                            Icon(
                                              Icons.layers_outlined,
                                              color: theme.colorScheme.primary,
                                            ),
                                            const SizedBox(width: 10),
                                            Expanded(
                                              child: Column(
                                                crossAxisAlignment:
                                                    CrossAxisAlignment.start,
                                                children: [
                                                  Text(
                                                    image.displayName,
                                                    style: theme
                                                        .textTheme.titleSmall
                                                        ?.copyWith(
                                                      fontWeight:
                                                          FontWeight.w600,
                                                    ),
                                                  ),
                                                  const SizedBox(height: 3),
                                                  Text(
                                                    [
                                                      formatBytes(image.size),
                                                      if (image.createdAt
                                                          .isNotEmpty)
                                                        image.createdAt,
                                                    ].join(' · '),
                                                    style: theme
                                                        .textTheme.bodySmall
                                                        ?.copyWith(
                                                      color: theme.colorScheme
                                                          .onSurfaceVariant,
                                                    ),
                                                  ),
                                                  if (image.description
                                                      .isNotEmpty)
                                                    Text(
                                                      image.description,
                                                      maxLines: 2,
                                                      overflow:
                                                          TextOverflow.ellipsis,
                                                      style: theme
                                                          .textTheme.bodySmall
                                                          ?.copyWith(
                                                        color: theme
                                                            .colorScheme
                                                            .onSurfaceVariant,
                                                      ),
                                                    ),
                                                ],
                                              ),
                                            ),
                                            Column(
                                              crossAxisAlignment:
                                                  CrossAxisAlignment.end,
                                              children: [
                                                if (image.isUsed)
                                                  Container(
                                                    padding: const EdgeInsets
                                                        .symmetric(
                                                      horizontal: 8,
                                                      vertical: 2,
                                                    ),
                                                    decoration: BoxDecoration(
                                                      color: Colors.green
                                                          .withValues(alpha: 0.15),
                                                      borderRadius:
                                                          BorderRadius.circular(
                                                              20),
                                                    ),
                                                    child: Text(
                                                      '使用中',
                                                      style: theme
                                                          .textTheme.labelSmall
                                                          ?.copyWith(
                                                        color: Colors.green,
                                                      ),
                                                    ),
                                                  ),
                                                IconButton(
                                                  tooltip: '删除',
                                                  icon: const Icon(
                                                      Icons.delete_outline,
                                                      size: 20),
                                                  onPressed: _operating
                                                      ? null
                                                      : () => _remove(image),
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
