import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models/models.dart';
import '../state/app_state.dart';

class AccountPage extends StatefulWidget {
  const AccountPage({super.key});

  @override
  State<AccountPage> createState() => _AccountPageState();
}

class _AccountPageState extends State<AccountPage> {
  UserAccount? _user;
  bool _loadingUser = true;
  String? _userError;

  String _groupType = 'website';
  List<GroupItem> _groups = const [];
  bool _loadingGroups = true;
  String? _groupsError;

  static const _groupTypes = [
    ('website', '网站'),
    ('script', '脚本'),
    ('command', '命令'),
    ('host', '主机'),
    ('cronjob', '计划任务'),
  ];

  @override
  void initState() {
    super.initState();
    _loadUser();
    _loadGroups();
  }

  Future<void> _loadUser() async {
    setState(() {
      _loadingUser = true;
      _userError = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final user = await api.loadCurrentUser();
      if (!mounted) return;
      setState(() {
        _user = user;
        _loadingUser = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _userError = e.toString();
        _loadingUser = false;
      });
    }
  }

  Future<void> _loadGroups() async {
    setState(() {
      _loadingGroups = true;
      _groupsError = null;
    });
    try {
      final api = context.read<AppState>().api!;
      final groups = await api.loadGroups(_groupType);
      if (!mounted) return;
      setState(() {
        _groups = groups;
        _loadingGroups = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _groupsError = e.toString();
        _loadingGroups = false;
      });
    }
  }

  Future<void> _editAccount() async {
    final user = _user;
    if (user == null) return;
    final nameController = TextEditingController(text: user.name);
    final oldPasswordController = TextEditingController();
    final newPasswordController = TextEditingController();
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('修改账号'),
        content: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                controller: nameController,
                decoration: const InputDecoration(
                  labelText: '用户名',
                  border: OutlineInputBorder(),
                ),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: oldPasswordController,
                obscureText: true,
                decoration: const InputDecoration(
                  labelText: '当前密码（改密码时必填）',
                  border: OutlineInputBorder(),
                ),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: newPasswordController,
                obscureText: true,
                decoration: const InputDecoration(
                  labelText: '新密码（不改留空）',
                  border: OutlineInputBorder(),
                ),
              ),
              const SizedBox(height: 8),
              Text(
                '至少 8 位，建议包含大小写字母、数字和符号。',
                style: Theme.of(context).textTheme.bodySmall,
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
            child: const Text('保存'),
          ),
        ],
      ),
    );
    final name = nameController.text.trim();
    final oldPassword = oldPasswordController.text;
    final newPassword = newPasswordController.text;
    nameController.dispose();
    oldPasswordController.dispose();
    newPasswordController.dispose();
    if (result != true || name.isEmpty || !mounted) return;
    if (newPassword.isNotEmpty && newPassword.length < 8) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('新密码至少 8 位')),
      );
      return;
    }
    try {
      final api = context.read<AppState>().api!;
      await api.updateCurrentUser(
        name: name,
        newPassword: newPassword,
        oldPassword: oldPassword,
      );
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('账号已更新')),
      );
      _loadUser();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('更新失败：$e')),
      );
    }
  }

  Future<void> _addGroup() async {
    final controller = TextEditingController();
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('新建分组'),
        content: TextField(
          controller: controller,
          autofocus: true,
          decoration: const InputDecoration(
            labelText: '分组名称',
            border: OutlineInputBorder(),
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: const Text('取消'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(true),
            child: const Text('创建'),
          ),
        ],
      ),
    );
    final name = controller.text.trim();
    controller.dispose();
    if (result != true || name.isEmpty || !mounted) return;
    try {
      final api = context.read<AppState>().api!;
      await api.createGroup(name: name, type: _groupType);
      if (!mounted) return;
      _loadGroups();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('创建失败：$e')),
      );
    }
  }

  Future<void> _editGroup(GroupItem group) async {
    final controller = TextEditingController(text: group.name);
    var isDefault = group.isDefault;
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setDialogState) => AlertDialog(
          title: const Text('编辑分组'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                controller: controller,
                decoration: const InputDecoration(
                  labelText: '分组名称',
                  border: OutlineInputBorder(),
                ),
              ),
              SwitchListTile(
                contentPadding: EdgeInsets.zero,
                title: const Text('设为该类型的默认分组'),
                value: isDefault,
                onChanged: (value) =>
                    setDialogState(() => isDefault = value),
              ),
            ],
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
    final name = controller.text.trim();
    controller.dispose();
    if (result != true || name.isEmpty || !mounted) return;
    try {
      final api = context.read<AppState>().api!;
      await api.updateGroup(
        id: group.id,
        name: name,
        type: group.type,
        isDefault: isDefault,
      );
      if (!mounted) return;
      _loadGroups();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('保存失败：$e')),
      );
    }
  }

  Future<void> _deleteGroup(GroupItem group) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除分组'),
        content: Text(
          '确定删除分组「${group.name}」吗？\n'
          '默认分组和被引用的分组不能删除。',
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
      await api.deleteGroup(group.id);
      if (!mounted) return;
      _loadGroups();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('删除失败：$e')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('用户与权限'),
          bottom: const TabBar(
            tabs: [
              Tab(text: '账号'),
              Tab(text: '分组'),
            ],
          ),
        ),
        body: TabBarView(
          children: [
            _buildAccount(theme),
            _buildGroups(theme),
          ],
        ),
      ),
    );
  }

  Widget _buildAccount(ThemeData theme) {
    if (_loadingUser && _user == null) {
      return const Center(child: CircularProgressIndicator());
    }
    if (_userError != null && _user == null) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(_userError!, textAlign: TextAlign.center),
              const SizedBox(height: 12),
              FilledButton.tonal(
                onPressed: _loadUser,
                child: const Text('重试'),
              ),
            ],
          ),
        ),
      );
    }
    final user = _user;
    if (user == null) return const SizedBox.shrink();
    String mfaLabel() {
      switch (user.mfaStatus) {
        case 'Enable':
        case 'Enabled':
          return '已开启';
        case 'Disable':
        case 'Disabled':
          return '未开启';
        default:
          return user.mfaStatus.isEmpty ? '-' : user.mfaStatus;
      }
    }

    return ListView(
      padding: const EdgeInsets.all(12),
      children: [
        Card(
          margin: EdgeInsets.zero,
          child: Column(
            children: [
              ListTile(
                leading: const Icon(Icons.person_outline),
                title: Text(user.name),
                subtitle: const Text('当前登录用户'),
              ),
              const Divider(height: 1),
              ListTile(
                leading: const Icon(Icons.badge_outlined),
                title: const Text('角色'),
                trailing: Text(user.role.isEmpty ? '-' : user.role),
              ),
              const Divider(height: 1),
              ListTile(
                leading: const Icon(Icons.verified_user_outlined),
                title: const Text('两步验证'),
                trailing: Text(mfaLabel()),
              ),
              const Divider(height: 1),
              ListTile(
                leading: const Icon(Icons.vpn_key_outlined),
                title: const Text('API Key 有效期'),
                trailing: Text(
                  user.apiKeyValidityTime <= 0
                      ? '不限制'
                      : '${user.apiKeyValidityTime} 分钟',
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        Card(
          margin: EdgeInsets.zero,
          child: ListTile(
            leading: const Icon(Icons.edit_outlined),
            title: const Text('修改用户名或密码'),
            trailing: const Icon(Icons.chevron_right),
            onTap: _editAccount,
          ),
        ),
        const SizedBox(height: 12),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 8),
          child: Text(
            '说明：1Panel 社区版是单用户面板，只有当前登录账号。'
            '多用户、角色和细粒度权限是专业版/企业版功能，社区版接口不提供。'
            '“分组”用于给网站、脚本、命令等资源归类，不用于权限控制。',
            style: theme.textTheme.bodySmall?.copyWith(
              color: theme.colorScheme.onSurfaceVariant,
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildGroups(ThemeData theme) {
    return Column(
      children: [
        SizedBox(
          height: 46,
          child: ListView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
            children: [
              for (final entry in _groupTypes)
                Padding(
                  padding: const EdgeInsets.only(right: 8),
                  child: ChoiceChip(
                    label: Text(entry.$2),
                    selected: _groupType == entry.$1,
                    onSelected: (_) {
                      setState(() => _groupType = entry.$1);
                      _loadGroups();
                    },
                  ),
                ),
            ],
          ),
        ),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12),
          child: Row(
            children: [
              Expanded(
                child: Text(
                  '${_groupTypes.firstWhere((e) => e.$1 == _groupType, orElse: () => ('', _groupType)).$2}分组',
                  style: theme.textTheme.titleSmall
                      ?.copyWith(fontWeight: FontWeight.w600),
                ),
              ),
              TextButton.icon(
                onPressed: _addGroup,
                icon: const Icon(Icons.add, size: 18),
                label: const Text('新建'),
              ),
            ],
          ),
        ),
        Expanded(
          child: _loadingGroups && _groups.isEmpty
              ? const Center(child: CircularProgressIndicator())
              : _groupsError != null && _groups.isEmpty
                  ? Center(
                      child: Padding(
                        padding: const EdgeInsets.all(24),
                        child: Text(
                          _groupsError!,
                          textAlign: TextAlign.center,
                        ),
                      ),
                    )
                  : RefreshIndicator(
                      onRefresh: _loadGroups,
                      child: _groups.isEmpty
                          ? ListView(
                              physics: const AlwaysScrollableScrollPhysics(),
                              children: [
                                SizedBox(
                                  height:
                                      MediaQuery.of(context).size.height * 0.5,
                                  child: Center(
                                    child: Text(
                                      '这个类型还没有分组',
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
                              itemCount: _groups.length,
                              itemBuilder: (context, index) {
                                final group = _groups[index];
                                return Card(
                                  margin: const EdgeInsets.only(bottom: 8),
                                  child: ListTile(
                                    leading: const Icon(Icons.folder_outlined),
                                    title: Text(group.name),
                                    subtitle: group.isDefault
                                        ? const Text('默认分组')
                                        : null,
                                    trailing: PopupMenuButton<String>(
                                      icon: const Icon(Icons.more_vert, size: 20),
                                      onSelected: (value) {
                                        if (value == 'edit') {
                                          _editGroup(group);
                                        } else {
                                          _deleteGroup(group);
                                        }
                                      },
                                      itemBuilder: (context) => const [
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
