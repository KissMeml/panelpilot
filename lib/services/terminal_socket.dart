import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'panel_api.dart';

enum TerminalStatus { connecting, connected, reconnecting, expired, kicked, closed }

class TerminalSocket {
  TerminalSocket({
    required this.api,
    required this.path,
    required this.query,
    this.onOutput,
    this.onReset,
    this.onStatus,
  });

  final PanelApi api;
  final String path;
  final Map<String, String> query;

  void Function(String data)? onOutput;
  void Function()? onReset;
  void Function(TerminalStatus status, String? message)? onStatus;

  WebSocket? _ws;
  String? _sessionId;
  Timer? _heartbeatTimer;
  Timer? _reconnectTimer;
  Timer? _windowTimer;

  bool _manuallyClosed = false;
  bool _revalidating = false;
  bool _reconnecting = false;
  DateTime? _reconnectStartedAt;
  int _reconnectDelayMs = 1000;

  static const _reconnectWindow = Duration(minutes: 30);
  static const _closeSessionNotFound = 4404;
  static const _closeAttachedElsewhere = 4409;
  static const _closeRevalidate = 4410;

  String? get sessionId => _sessionId;

  Future<void> connect() async {
    _manuallyClosed = false;
    _revalidating = false;
    _reconnecting = false;
    await _open();
  }

  Future<void> _open() async {
    if (_manuallyClosed) return;
    if (!_reconnecting) {
      onStatus?.call(TerminalStatus.connecting, null);
    }
    final params = <String, String>{...query};
    if (_sessionId != null && _sessionId!.isNotEmpty) {
      params['session'] = _sessionId!;
    }
    if (_revalidating) {
      params['terminalRevalidate'] = '1';
    }
    final uri = Uri.parse('${api.config.wsBaseUrl}$path')
        .replace(queryParameters: params);
    try {
      final ws = await WebSocket.connect(
        uri.toString(),
        headers: api.buildAuthHeaders(),
      ).timeout(const Duration(seconds: 15));
      if (_manuallyClosed) {
        await ws.close(1000);
        return;
      }
      _ws = ws;
      onStatus?.call(TerminalStatus.connected, null);
      ws.listen(
        _onMessage,
        onDone: _onDone,
        onError: (Object error) => _onError(error),
        cancelOnError: true,
      );
      _startHeartbeat();
    } catch (e) {
      if (_manuallyClosed) return;
      _scheduleReconnect(message: '连接失败：$e');
    }
  }

  void _onMessage(dynamic raw) {
    if (raw is! String) return;
    Map<String, dynamic> msg;
    try {
      final decoded = jsonDecode(raw);
      if (decoded is! Map) return;
      msg = Map<String, dynamic>.from(decoded);
    } catch (_) {
      return;
    }
    switch (msg['type']) {
      case 'cmd':
        final data = msg['data'];
        if (data is String && data.isNotEmpty) {
          try {
            final bytes = base64Decode(data);
            onOutput?.call(utf8.decode(bytes, allowMalformed: true));
          } catch (_) {}
        }
        break;
      case 'session':
        final id = msg['id']?.toString() ?? '';
        _sessionId = id;
        final wasReconnect = _reconnecting;
        final wasRevalidate = _revalidating;
        _reconnecting = false;
        _revalidating = false;
        _reconnectDelayMs = 1000;
        _clearReconnectTimers();
        if (wasReconnect && !wasRevalidate) {
          onReset?.call();
        }
        break;
      case 'heartbeat':
        break;
      case 'ai_notice':
        final message = msg['message']?.toString();
        if (message != null && message.trim().isNotEmpty) {
          onOutput?.call('\r\n\x1b[33m${message.trim()}\x1b[0m\r\n');
        }
        break;
    }
  }

  void _onDone() {
    _stopHeartbeat();
    final ws = _ws;
    _ws = null;
    if (_manuallyClosed) return;
    final code = ws?.closeCode;
    final reason = ws?.closeReason;
    switch (code) {
      case 1000:
        _sessionId = null;
        onStatus?.call(TerminalStatus.closed, reason);
        break;
      case _closeSessionNotFound:
        _sessionId = null;
        _reconnecting = false;
        _revalidating = false;
        _clearReconnectTimers();
        onStatus?.call(TerminalStatus.expired, reason);
        break;
      case _closeAttachedElsewhere:
        _reconnecting = false;
        _revalidating = false;
        _clearReconnectTimers();
        onStatus?.call(TerminalStatus.kicked, reason);
        break;
      case _closeRevalidate:
        _revalidating = true;
        if (!_manuallyClosed && _sessionId != null) {
          _open();
        }
        break;
      default:
        _scheduleReconnect(message: reason);
    }
  }

  void _onError(Object error) {
    _stopHeartbeat();
    if (_manuallyClosed) return;
    _scheduleReconnect(message: error.toString());
  }

  void _scheduleReconnect({String? message}) {
    if (_manuallyClosed) return;
    if (_sessionId == null || _sessionId!.isEmpty) {
      _reconnecting = false;
      onStatus?.call(TerminalStatus.expired, message ?? '连接已断开');
      return;
    }
    final now = DateTime.now();
    if (!_reconnecting) {
      _reconnecting = true;
      _reconnectStartedAt = now;
      _reconnectDelayMs = 1000;
      _windowTimer?.cancel();
      _windowTimer = Timer(_reconnectWindow, () {
        if (_manuallyClosed) return;
        _reconnecting = false;
        _sessionId = null;
        _clearReconnectTimers();
        onStatus?.call(TerminalStatus.expired, '会话已过期');
      });
    } else if (now.difference(_reconnectStartedAt!) > _reconnectWindow) {
      _reconnecting = false;
      _sessionId = null;
      _clearReconnectTimers();
      onStatus?.call(TerminalStatus.expired, '会话已过期');
      return;
    }
    onStatus?.call(TerminalStatus.reconnecting, message);
    _reconnectTimer?.cancel();
    _reconnectTimer = Timer(Duration(milliseconds: _reconnectDelayMs), () {
      _reconnectTimer = null;
      if (_manuallyClosed || !_reconnecting) return;
      _open();
    });
    _reconnectDelayMs = (_reconnectDelayMs * 2).clamp(1000, 8000);
  }

  void _startHeartbeat() {
    _stopHeartbeat();
    _heartbeatTimer = Timer.periodic(const Duration(seconds: 10), (_) {
      _sendRaw({
        'type': 'heartbeat',
        'timestamp': DateTime.now().millisecondsSinceEpoch.toString(),
      });
    });
  }

  void _stopHeartbeat() {
    _heartbeatTimer?.cancel();
    _heartbeatTimer = null;
  }

  void _clearReconnectTimers() {
    _reconnectTimer?.cancel();
    _reconnectTimer = null;
    _windowTimer?.cancel();
    _windowTimer = null;
  }

  bool _sendRaw(Map<String, dynamic> msg) {
    final ws = _ws;
    if (ws == null || ws.readyState != WebSocket.open) return false;
    ws.add(jsonEncode(msg));
    return true;
  }

  void sendInput(String data) {
    _sendRaw({
      'type': 'cmd',
      'data': base64Encode(utf8.encode(data)),
    });
  }

  void sendResize(int cols, int rows) {
    if (cols <= 0 || rows <= 0) return;
    _sendRaw({'type': 'resize', 'cols': cols, 'rows': rows});
  }

  Future<void> close() async {
    _manuallyClosed = true;
    _reconnecting = false;
    _revalidating = false;
    _stopHeartbeat();
    _clearReconnectTimers();
    _sessionId = null;
    final ws = _ws;
    _ws = null;
    if (ws != null) {
      try {
        await ws.close(1000, 'closed by user');
      } catch (_) {}
    }
  }
}
