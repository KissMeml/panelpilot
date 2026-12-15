import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../state/app_state.dart';
import '../ui/widgets.dart';

class SetupPage extends StatefulWidget {
  final bool fromSettings;

  const SetupPage({super.key, this.fromSettings = false});

  @override
  State<SetupPage> createState() => _SetupPageState();
}

class _SetupPageState extends State<SetupPage> {
  final _formKey = GlobalKey<FormState>();
  late final TextEditingController _urlController;
  late final TextEditingController _keyController;
  bool _testing = false;
  bool _obscureKey = true;
  String? _error;
  String? _success;

  @override
  void initState() {
    super.initState();
    final state = context.read<AppState>();
    _urlController = TextEditingController(text: state.config?.baseUrl ?? '');
    _keyController = TextEditingController(text: state.config?.apiKey ?? '');
  }

  @override
  void dispose() {
    _urlController.dispose();
    _keyController.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() {
      _testing = true;
      _error = null;
      _success = null;
    });
    final state = context.read<AppState>();
    try {
      final baseUrl = _urlController.text.trim();
      final apiKey = _keyController.text.trim();
      await state.saveConfig(baseUrl: baseUrl, apiKey: apiKey);
      final data = await state.api!.loadDashboard();
      if (!mounted) return;
      setState(() {
        _testing = false;
        _success = '连接成功：${data.hostname.isEmpty ? '面板' : data.hostname}';
      });
      if (widget.fromSettings) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('配置已保存')),
        );
        Navigator.of(context).pop();
      }
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _testing = false;
        _error = e.toString();
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      backgroundColor: Colors.transparent,
      appBar: widget.fromSettings
          ? AppBar(title: const Text('面板配置'))
          : null,
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 460),
              child: Form(
                key: _formKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    if (!widget.fromSettings) ...[
                      Center(
                        child: Container(
                          decoration: BoxDecoration(
                            borderRadius: BorderRadius.circular(26),
                            boxShadow: [
                              BoxShadow(
                                color: MiuixColors.blue.withValues(alpha: 0.32),
                                blurRadius: 34,
                                offset: const Offset(0, 14),
                              ),
                            ],
                          ),
                          child: const MiuixIconBadge(
                            icon: Icons.dns_rounded,
                            size: 80,
                            gradient: true,
                          ),
                        ),
                      ),
                      const SizedBox(height: 22),
                      Text(
                        'PanelPilot',
                        textAlign: TextAlign.center,
                        style: theme.textTheme.headlineMedium?.copyWith(
                          fontWeight: FontWeight.w900,
                          fontSize: 30,
                          letterSpacing: -0.5,
                          color: MiuixColors.ink,
                        ),
                      ),
                      const SizedBox(height: 8),
                      Center(
                        child: Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 14,
                            vertical: 5,
                          ),
                          decoration: BoxDecoration(
                            color: MiuixColors.blueSoft,
                            borderRadius: BorderRadius.circular(999),
                            border: Border.all(
                              color: Colors.white.withValues(alpha: 0.9),
                            ),
                          ),
                          child: const Text(
                            '非官方 1Panel 管理客户端',
                            style: TextStyle(
                              color: MiuixColors.blueDeep,
                              fontSize: 12,
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ),
                      ),
                      const SizedBox(height: 26),
                    ],
                    MiuixGlass(
                      padding: const EdgeInsets.all(20),
                      borderRadius: BorderRadius.circular(30),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          TextFormField(
                            controller: _urlController,
                            keyboardType: TextInputType.url,
                            autocorrect: false,
                            decoration: const InputDecoration(
                              labelText: '面板地址',
                              hintText: 'http://1.2.3.4:12345',
                              prefixIcon: Icon(Icons.link_rounded),
                              border: kMiuixInputBorder,
                            ),
                            validator: (value) {
                              if (value == null || value.trim().isEmpty) {
                                return '请输入面板地址';
                              }
                              return null;
                            },
                          ),
                          const SizedBox(height: 14),
                          TextFormField(
                            controller: _keyController,
                            obscureText: _obscureKey,
                            autocorrect: false,
                            enableSuggestions: false,
                            decoration: InputDecoration(
                              labelText: 'API Key',
                              hintText: '在面板「API 接口」中生成',
                              prefixIcon: const Icon(Icons.key_rounded),
                              border: kMiuixInputBorder,
                              suffixIcon: IconButton(
                                onPressed: () => setState(
                                  () => _obscureKey = !_obscureKey,
                                ),
                                icon: Icon(
                                  _obscureKey
                                      ? Icons.visibility_outlined
                                      : Icons.visibility_off_outlined,
                                ),
                              ),
                            ),
                            validator: (value) {
                              if (value == null || value.trim().isEmpty) {
                                return '请输入 API Key';
                              }
                              return null;
                            },
                          ),
                          const SizedBox(height: 12),
                          Container(
                            padding: const EdgeInsets.all(12),
                            decoration: BoxDecoration(
                              color: MiuixColors.blueSoft.withValues(alpha: 0.7),
                              borderRadius: BorderRadius.circular(16),
                            ),
                            child: Row(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                const Icon(
                                  Icons.info_outline_rounded,
                                  size: 16,
                                  color: MiuixColors.blue,
                                ),
                                const SizedBox(width: 8),
                                Expanded(
                                  child: Text(
                                    'API Key 在 1Panel 左下角用户信息 → API 接口中生成并启用，'
                                    '同时把本机 IP 加入白名单（或临时填 0.0.0.0/0）。',
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: MiuixColors.inkSoft,
                                      height: 1.4,
                                    ),
                                  ),
                                ),
                              ],
                            ),
                          ),
                          if (_error != null) ...[
                            const SizedBox(height: 14),
                            Container(
                              padding: const EdgeInsets.all(12),
                              decoration: BoxDecoration(
                                color: theme.colorScheme.errorContainer,
                                borderRadius: BorderRadius.circular(16),
                              ),
                              child: Text(
                                _error!,
                                style: TextStyle(
                                  color: theme.colorScheme.onErrorContainer,
                                ),
                              ),
                            ),
                          ],
                          if (_success != null) ...[
                            const SizedBox(height: 14),
                            Container(
                              padding: const EdgeInsets.all(12),
                              decoration: BoxDecoration(
                                color: const Color(0xFFE4F8F4),
                                borderRadius: BorderRadius.circular(16),
                              ),
                              child: Text(
                                _success!,
                                style: const TextStyle(
                                  color: Color(0xFF157A6E),
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                            ),
                          ],
                          const SizedBox(height: 18),
                          SizedBox(
                            height: 52,
                            child: FilledButton.icon(
                              onPressed: _testing ? null : _submit,
                              icon: _testing
                                  ? const MiuixSpinner(
                                      size: 18,
                                      color: Colors.white,
                                      strokeWidth: 2,
                                    )
                                  : const Icon(Icons.login_rounded),
                              label: Text(_testing ? '正在验证…' : '验证并保存'),
                            ),
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(height: 20),
                    Text(
                      '独立开源客户端，与 1Panel 官方无关，不使用其商标与代码。',
                      textAlign: TextAlign.center,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: MiuixColors.inkSoft.withValues(alpha: 0.75),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
