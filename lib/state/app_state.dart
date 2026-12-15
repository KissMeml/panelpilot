import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../models/models.dart';
import '../services/panel_api.dart';

class AppState extends ChangeNotifier {
  AppState({this.apiFactory});

  static const _keyBaseUrl = 'panel_base_url';
  static const _keyApiKey = 'panel_api_key';

  final PanelApi Function(PanelConfig)? apiFactory;

  PanelApi _createApi(PanelConfig config) =>
      apiFactory?.call(config) ?? PanelApi(config);

  PanelConfig? _config;
  PanelApi? _api;
  bool _loaded = false;

  PanelConfig? get config => _config;
  PanelApi? get api => _api;
  bool get loaded => _loaded;
  bool get configured => _config != null && _api != null;

  Future<void> init() async {
    final prefs = await SharedPreferences.getInstance();
    final baseUrl = prefs.getString(_keyBaseUrl);
    final apiKey = prefs.getString(_keyApiKey);
    if (baseUrl != null &&
        baseUrl.isNotEmpty &&
        apiKey != null &&
        apiKey.isNotEmpty) {
      _config = PanelConfig(baseUrl: baseUrl, apiKey: apiKey);
      _api = _createApi(_config!);
    }
    _loaded = true;
    notifyListeners();
  }

  Future<void> saveConfig({
    required String baseUrl,
    required String apiKey,
  }) async {
    final normalized = PanelConfig.normalizeUrl(baseUrl);
    final config = PanelConfig(baseUrl: normalized, apiKey: apiKey.trim());
    final api = _createApi(config);
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_keyBaseUrl, config.baseUrl);
    await prefs.setString(_keyApiKey, config.apiKey);
    _config = config;
    _api = api;
    notifyListeners();
  }

  Future<void> clearConfig() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_keyBaseUrl);
    await prefs.remove(_keyApiKey);
    _config = null;
    _api = null;
    notifyListeners();
  }
}
