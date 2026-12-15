import 'package:material_ui/material_ui.dart';

import '../ui/widgets.dart';
import 'containers_page.dart';
import 'files_page.dart';
import 'more_page.dart';
import 'overview_page.dart';
import 'terminal_page.dart';
import 'websites_page.dart';

class HomeShell extends StatefulWidget {
  const HomeShell({super.key});

  @override
  State<HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends State<HomeShell> {
  int _index = 0;

  static const _titles = ['概览', '网站', '容器', '文件', '更多'];

  static const _navItems = [
    MiuixNavItem(
      icon: Icons.grid_view_outlined,
      selectedIcon: Icons.grid_view_rounded,
      label: '概览',
    ),
    MiuixNavItem(
      icon: Icons.language_outlined,
      selectedIcon: Icons.language_rounded,
      label: '网站',
    ),
    MiuixNavItem(
      icon: Icons.widgets_outlined,
      selectedIcon: Icons.widgets_rounded,
      label: '容器',
    ),
    MiuixNavItem(
      icon: Icons.folder_outlined,
      selectedIcon: Icons.folder_rounded,
      label: '文件',
    ),
    MiuixNavItem(
      icon: Icons.more_horiz_outlined,
      selectedIcon: Icons.more_horiz_rounded,
      label: '更多',
    ),
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.transparent,
      appBar: AppBar(
        toolbarHeight: 64,
        titleSpacing: 20,
        title: Text(
          _titles[_index],
          style: const TextStyle(
            fontSize: 24,
            fontWeight: FontWeight.w800,
            letterSpacing: 0.2,
            color: MiuixColors.ink,
          ),
        ),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 16),
            child: MiuixGlassButton(
              tooltip: '本机终端',
              icon: Icons.terminal_rounded,
              onPressed: () {
                Navigator.of(context).push(
                  MaterialPageRoute(
                    builder: (_) => TerminalPage.local(),
                  ),
                );
              },
            ),
          ),
        ],
      ),
      body: IndexedStack(
        index: _index,
        children: const [
          OverviewPage(),
          WebsitesPage(),
          ContainersPage(),
          FilesPage(),
          MorePage(),
        ],
      ),
      bottomNavigationBar: SafeArea(
        top: false,
        minimum: const EdgeInsets.fromLTRB(16, 0, 16, 10),
        child: MiuixBottomNav(
          selectedIndex: _index,
          onSelected: (value) => setState(() => _index = value),
          items: _navItems,
        ),
      ),
    );
  }
}
