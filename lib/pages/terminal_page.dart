import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';
import 'package:xterm/xterm.dart';

import '../services/terminal_socket.dart';
import '../state/app_state.dart';

class TerminalPage extends StatefulWidget {
  final String title;
  final String path;
  final Map<String, String> query;

  const TerminalPage({
    super.key,
    required this.title,
    required this.path,
    this.query = const {},
  });

  factory TerminalPage.local({String command = ''}) {
    return TerminalPage(
      title: '本机终端',
      path: '/api/v2/hosts/terminal/local',
      query: {
        if (command.isNotEmpty) 'command': command,
      },
    );
  }

  factory TerminalPage.ssh({
    required int hostId,
    String? title,
  }) {
    return TerminalPage(
      title: title ?? 'SSH 终端',
      path: '/api/v2/hosts/terminal/ssh',
      query: {
        'id': '$hostId',
      },
    );
  }

  factory TerminalPage.container({
    required String containerId,
    String command = '/bin/sh',
    String user = 'root',
    String? title,
  }) {
    return TerminalPage(
      title: title ?? '容器终端',
      path: '/api/v2/hosts/terminal/container',
      query: {
        'source': 'container',
        'containerid': containerId,
        'user': user,
        'command': command,
      },
    );
  }

  @override
  State<TerminalPage> createState() => _TerminalPageState();
}

class _TerminalPageState extends State<TerminalPage> {
  late Terminal _terminal;
  TerminalSocket? _socket;
  TerminalStatus _status = TerminalStatus.connecting;
  String? _statusMessage;
  int _cols = 80;
  int _rows = 40;

  @override
  void initState() {
    super.initState();
    _createSession();
  }

  void _createSession() {
    final api = context.read<AppState>().api!;
    _terminal = Terminal(
      maxLines: 10000,
      onOutput: (data) {
        _socket?.sendInput(data);
      },
      onResize: (width, height, _, _) {
        _cols = width;
        _rows = height;
        _socket?.sendResize(width, height);
      },
    );
    final socket = TerminalSocket(
      api: api,
      path: widget.path,
      query: {
        ...widget.query,
        'cols': '$_cols',
        'rows': '$_rows',
      },
      onOutput: (data) {
        if (mounted) _terminal.write(data);
      },
      onReset: () {
        if (mounted) _terminal.write('\x1b[2J\x1b[3J\x1b[H');
      },
      onStatus: (status, message) {
        if (!mounted) return;
        setState(() {
          _status = status;
          _statusMessage = message;
        });
        if (status == TerminalStatus.connected) {
          _socket?.sendResize(_cols, _rows);
        }
      },
    );
    _socket?.close();
    _socket = socket;
    setState(() {
      _status = TerminalStatus.connecting;
      _statusMessage = null;
    });
    socket.connect();
  }

  void _reconnectFresh() {
    _createSession();
  }

  void _sendKey(String value) {
    _socket?.sendInput(value);
  }

  Future<void> _close() async {
    await _socket?.close();
    if (mounted) Navigator.of(context).pop();
  }

  String _statusLabel() {
    switch (_status) {
      case TerminalStatus.connecting:
        return '连接中…';
      case TerminalStatus.connected:
        return '已连接';
      case TerminalStatus.reconnecting:
        return '重连中…';
      case TerminalStatus.expired:
        return '会话已过期';
      case TerminalStatus.kicked:
        return '已被其他端接管';
      case TerminalStatus.closed:
        return '已断开';
    }
  }

  bool get _showOverlay =>
      _status == TerminalStatus.expired ||
      _status == TerminalStatus.kicked ||
      _status == TerminalStatus.closed;

  @override
  Widget build(BuildContext context) {
    return PopScope(
      canPop: false,
      onPopInvokedWithResult: (didPop, _) async {
        if (didPop) return;
        await _close();
      },
      child: Scaffold(
        backgroundColor: const Color(0xFF1E1E1E),
        appBar: AppBar(
          backgroundColor: const Color(0xFF252526),
          foregroundColor: Colors.white,
          title: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(widget.title, style: const TextStyle(fontSize: 16)),
              Text(
                _statusLabel(),
                style: TextStyle(
                  fontSize: 11,
                  color: _status == TerminalStatus.connected
                      ? Colors.greenAccent
                      : Colors.amberAccent,
                ),
              ),
            ],
          ),
          actions: [
            IconButton(
              tooltip: '重连',
              onPressed: _reconnectFresh,
              icon: const Icon(Icons.refresh),
            ),
            IconButton(
              tooltip: '关闭会话',
              onPressed: _close,
              icon: const Icon(Icons.close),
            ),
          ],
        ),
        body: SafeArea(
          child: Column(
            children: [
              Expanded(
                child: Stack(
                  children: [
                    Positioned.fill(
                      child: TerminalView(
                        _terminal,
                        autofocus: true,
                        padding: const EdgeInsets.all(8),
                        theme: TerminalThemes.defaultTheme,
                        textStyle: const TerminalStyle(fontSize: 14),
                        backgroundOpacity: 1,
                      ),
                    ),
                    if (_showOverlay)
                      Positioned.fill(
                        child: Container(
                          color: Colors.black.withValues(alpha: 0.72),
                          child: Center(
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Icon(
                                  _status == TerminalStatus.kicked
                                      ? Icons.devices
                                      : Icons.link_off,
                                  color: Colors.white70,
                                  size: 44,
                                ),
                                const SizedBox(height: 10),
                                Text(
                                  _statusLabel(),
                                  style: const TextStyle(
                                    color: Colors.white,
                                    fontSize: 16,
                                  ),
                                ),
                                if (_statusMessage != null &&
                                    _statusMessage!.isNotEmpty) ...[
                                  const SizedBox(height: 6),
                                  Padding(
                                    padding: const EdgeInsets.symmetric(
                                        horizontal: 32),
                                    child: Text(
                                      _statusMessage!,
                                      textAlign: TextAlign.center,
                                      style: const TextStyle(
                                        color: Colors.white60,
                                        fontSize: 12,
                                      ),
                                    ),
                                  ),
                                ],
                                const SizedBox(height: 16),
                                FilledButton.icon(
                                  onPressed: _reconnectFresh,
                                  icon: const Icon(Icons.refresh),
                                  label: const Text('重新连接'),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                  ],
                ),
              ),
              Container(
                color: const Color(0xFF252526),
                padding:
                    const EdgeInsets.symmetric(horizontal: 6, vertical: 4),
                child: Row(
                  children: [
                    _KeyButton(
                      label: 'Ctrl+C',
                      onTap: () => _sendKey('\x03'),
                    ),
                    _KeyButton(
                      label: 'Tab',
                      onTap: () => _sendKey('\t'),
                    ),
                    _KeyButton(
                      label: 'Esc',
                      onTap: () => _sendKey('\x1b'),
                    ),
                    _KeyButton(
                      label: '↑',
                      onTap: () => _sendKey('\x1b[A'),
                    ),
                    _KeyButton(
                      label: '↓',
                      onTap: () => _sendKey('\x1b[B'),
                    ),
                    const Spacer(),
                    Text(
                      '$_cols×$_rows',
                      style: const TextStyle(
                        color: Colors.white38,
                        fontSize: 11,
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _KeyButton extends StatelessWidget {
  final String label;
  final VoidCallback onTap;

  const _KeyButton({required this.label, required this.onTap});

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 3),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(6),
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
          decoration: BoxDecoration(
            color: Colors.white10,
            borderRadius: BorderRadius.circular(6),
          ),
          child: Text(
            label,
            style: const TextStyle(color: Colors.white70, fontSize: 12),
          ),
        ),
      ),
    );
  }
}
