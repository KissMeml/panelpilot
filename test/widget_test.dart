import 'package:flutter_test/flutter_test.dart';
import 'package:panelpilot/models/models.dart';
import 'package:panelpilot/services/panel_api.dart';

void main() {
  test('normalizes panel url', () {
    expect(
      PanelConfig.normalizeUrl('1.2.3.4:12345/'),
      'http://1.2.3.4:12345',
    );
    expect(
      PanelConfig.normalizeUrl('https://panel.example.com/'),
      'https://panel.example.com',
    );
  });

  test('builds ws url from http and https', () {
    const httpConfig = PanelConfig(
      baseUrl: 'http://1.2.3.4:12345',
      apiKey: 'key',
    );
    const httpsConfig = PanelConfig(
      baseUrl: 'https://panel.example.com',
      apiKey: 'key',
    );
    expect(httpConfig.wsBaseUrl, 'ws://1.2.3.4:12345');
    expect(httpsConfig.wsBaseUrl, 'wss://panel.example.com');
  });

  test('builds auth headers', () {
    const config = PanelConfig(
      baseUrl: 'http://1.2.3.4:12345',
      apiKey: 'test-key',
    );
    final api = PanelApi(config);
    final headers = api.buildAuthHeaders();
    expect(headers['1Panel-Signature-Version'], 'hmac-sha256');
    expect(headers['1Panel-Token'], isNotEmpty);
    expect(int.tryParse(headers['1Panel-Timestamp'] ?? ''), isNotNull);
  });
}
