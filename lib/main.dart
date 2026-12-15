import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import 'pages/home_shell.dart';
import 'pages/setup_page.dart';
import 'state/app_state.dart';
import 'ui/miuix.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const PanelPilotApp());
}

class PanelPilotApp extends StatelessWidget {
  const PanelPilotApp({super.key});

  @override
  Widget build(BuildContext context) {
    return ChangeNotifierProvider(
      create: (_) => AppState()..init(),
      child: MaterialApp(
        title: 'PanelPilot',
        debugShowCheckedModeBanner: false,
        theme: MiuixTheme.light(),
        darkTheme: MiuixTheme.dark(),
        themeMode: ThemeMode.light,
        builder: (context, child) => MiuixBackground(
          child: child ?? const SizedBox.shrink(),
        ),
        home: const _Root(),
      ),
    );
  }
}

class _Root extends StatelessWidget {
  const _Root();

  @override
  Widget build(BuildContext context) {
    final state = context.watch<AppState>();
    if (!state.loaded) {
      return const Scaffold(body: MiuixLoadingView());
    }
    if (!state.configured) {
      return const SetupPage();
    }
    return const HomeShell();
  }
}
