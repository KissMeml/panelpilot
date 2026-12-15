import 'dart:convert';
import 'dart:io';

import 'package:crypto/crypto.dart';
import 'package:http/http.dart' as http;

import '../models/models.dart';

class PanelApiException implements Exception {
  final String message;
  final int? code;

  PanelApiException(this.message, {this.code});

  @override
  String toString() => message;
}

class PanelApi {
  final PanelConfig config;
  final http.Client _client;

  PanelApi(this.config, {http.Client? client})
      : _client = client ?? http.Client();

  Map<String, String> buildAuthHeaders() {
    final timestamp =
        (DateTime.now().millisecondsSinceEpoch ~/ 1000).toString();
    final hmac = Hmac(sha256, utf8.encode(config.apiKey))
        .convert(utf8.encode('1panel:$timestamp'));
    return {
      '1Panel-Token': hmac.toString(),
      '1Panel-Timestamp': timestamp,
      '1Panel-Signature-Version': 'hmac-sha256',
      'Accept': 'application/json',
    };
  }

  Map<String, String> authHeaders() => {
        ...buildAuthHeaders(),
        'Content-Type': 'application/json',
      };

  Uri _uri(String path, [Map<String, dynamic>? query]) {
    final uri = Uri.parse('${config.baseUrl}$path');
    if (query == null || query.isEmpty) return uri;
    final params = <String, String>{};
    query.forEach((key, value) {
      if (value != null) params[key] = value.toString();
    });
    return uri.replace(queryParameters: params);
  }

  dynamic _parse(int statusCode, String body) {
    dynamic decoded;
    try {
      decoded = body.isEmpty ? null : jsonDecode(body);
    } catch (_) {
      throw PanelApiException(
        '面板返回了非 JSON 响应（HTTP $statusCode）',
        code: statusCode,
      );
    }
    if (decoded is Map && decoded.containsKey('code')) {
      final code = decoded['code'] is num ? (decoded['code'] as num).toInt() : 0;
      if (code == 200) return decoded['data'];
      final message = decoded['message']?.toString();
      throw PanelApiException(
        (message == null || message.isEmpty)
            ? '请求失败（code $code）'
            : message,
        code: code,
      );
    }
    if (statusCode >= 400) {
      throw PanelApiException('请求失败（HTTP $statusCode）', code: statusCode);
    }
    return decoded;
  }

  Future<dynamic> get(String path, {Map<String, dynamic>? query}) async {
    try {
      final response = await _client
          .get(_uri(path, query), headers: authHeaders())
          .timeout(const Duration(seconds: 20));
      return _parse(response.statusCode, utf8.decode(response.bodyBytes));
    } on PanelApiException {
      rethrow;
    } catch (e) {
      throw PanelApiException(_describeError(e));
    }
  }

  Future<dynamic> post(String path, [Map<String, dynamic>? body]) async {
    try {
      final response = await _client
          .post(
            _uri(path),
            headers: authHeaders(),
            body: jsonEncode(body ?? <String, dynamic>{}),
          )
          .timeout(const Duration(seconds: 30));
      return _parse(response.statusCode, utf8.decode(response.bodyBytes));
    } on PanelApiException {
      rethrow;
    } catch (e) {
      throw PanelApiException(_describeError(e));
    }
  }

  String _describeError(Object e) {
    final text = e.toString();
    if (text.contains('TimeoutException')) return '请求超时，请检查面板地址和网络';
    if (text.contains('SocketException')) return '无法连接面板，请检查地址、端口和网络';
    return '请求出错：$text';
  }

  Future<DashboardData> loadDashboard() async {
    final data = await get('/api/v2/dashboard/base/all/all');
    var map = data is Map ? Map<String, dynamic>.from(data) : <String, dynamic>{};
    if (map['currentInfo'] == null) {
      final current = await get('/api/v2/dashboard/current/all/all');
      if (current is Map) {
        map = {
          ...map,
          'currentInfo': Map<String, dynamic>.from(current),
        };
      }
    }
    return DashboardData.fromJson(map);
  }

  Future<List<ContainerItem>> loadContainers({
    String name = '',
    String state = 'all',
    int page = 1,
    int pageSize = 100,
  }) async {
    final data = await post('/api/v2/containers/search', {
      'page': page,
      'pageSize': pageSize,
      'name': name,
      'state': state,
      'orderBy': 'name',
      'order': 'null',
      'filters': '',
      'excludeAppStore': false,
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => ContainerItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<List<RuntimeItem>> loadRuntimes({
    String type = '',
    String name = '',
    String status = '',
  }) async {
    final data = await post('/api/v2/runtimes/search', {
      'page': 1,
      'pageSize': 200,
      'type': type,
      'name': name,
      'status': status,
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => RuntimeItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> operateRuntime(int id, String operate) async {
    await post('/api/v2/runtimes/operate', {
      'ID': id,
      'operate': operate,
    });
  }

  Future<void> deleteRuntime(int id) async {
    await post('/api/v2/runtimes/del', {
      'id': id,
      'forceDelete': false,
      'deleteImage': false,
      'taskID': DateTime.now().millisecondsSinceEpoch.toString(),
    });
  }

  Future<List<SshCertItem>> loadSshCerts({int page = 1, int pageSize = 100}) async {
    final data = await post('/api/v2/hosts/ssh/cert/search', {
      'page': page,
      'pageSize': pageSize,
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => SshCertItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> createSshCert({
    required String name,
    required String mode,
    required String encryptionMode,
    required String passPhrase,
    required String privateKey,
    required String publicKey,
    required String description,
  }) async {
    String encode(String value) =>
        value.isEmpty ? '' : base64Encode(utf8.encode(value));
    await post('/api/v2/hosts/ssh/cert', {
      'name': name,
      'mode': mode,
      'encryptionMode': encryptionMode,
      'passPhrase': encode(passPhrase),
      'privateKey': encode(privateKey),
      'publicKey': encode(publicKey),
      'description': description,
    });
  }

  Future<void> updateSshCert({
    required int id,
    required String name,
    required String passPhrase,
    required String privateKey,
    required String publicKey,
    required String description,
  }) async {
    String encode(String value) =>
        value.isEmpty ? '' : base64Encode(utf8.encode(value));
    await post('/api/v2/hosts/ssh/cert/update', {
      'id': id,
      'name': name,
      'mode': 'input',
      'encryptionMode': '',
      'passPhrase': encode(passPhrase),
      'privateKey': encode(privateKey),
      'publicKey': encode(publicKey),
      'description': description,
    });
  }

  Future<void> deleteSshCerts(List<int> ids, {bool forceDelete = false}) async {
    await post('/api/v2/hosts/ssh/cert/delete', {
      'ids': ids,
      'forceDelete': forceDelete,
    });
  }

  Future<void> syncSshCerts() async {
    await post('/api/v2/hosts/ssh/cert/sync', <String, dynamic>{});
  }

  Future<List<SshLogItem>> loadSshLogs({
    String info = '',
    String status = 'All',
    int page = 1,
    int pageSize = 100,
  }) async {
    final data = await post('/api/v2/hosts/ssh/log', {
      'page': page,
      'pageSize': pageSize,
      'info': info,
      'Status': status,
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => SshLogItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> cleanSshLogs() async {
    await post('/api/v2/hosts/ssh/log/clean', <String, dynamic>{});
  }

  Future<String> exportSshLogs({
    String info = '',
    String status = 'All',
  }) async {
    final data = await post('/api/v2/hosts/ssh/log/export', {
      'page': 1,
      'pageSize': 1000,
      'info': info,
      'Status': status,
    });
    return data?.toString() ?? '';
  }

  Future<SshInfo> loadSshInfo() async {
    final data = await post('/api/v2/hosts/ssh/search', <String, dynamic>{});
    if (data is Map) {
      return SshInfo.fromJson(Map<String, dynamic>.from(data));
    }
    throw PanelApiException('SSH 信息格式异常');
  }

  Future<void> operateSsh(String operation) async {
    await post('/api/v2/hosts/ssh/operate', {'operation': operation});
  }

  Future<void> updateSshSetting(String key, String newValue) async {
    await post('/api/v2/hosts/ssh/update', {
      'key': key,
      'newValue': newValue,
    });
  }

  Future<SupervisorStatus> loadSupervisorStatus() async {
    final data = await post('/api/v2/hosts/tool/status', {'type': 'supervisord'});
    if (data is Map) {
      return SupervisorStatus.fromJson(Map<String, dynamic>.from(data));
    }
    throw PanelApiException('Supervisor 状态格式异常');
  }

  Future<void> operateSupervisor(String operate) async {
    await post('/api/v2/hosts/tool/operate', {
      'type': 'supervisord',
      'operate': operate,
    });
  }

  Future<List<SupervisorProcessItem>> loadSupervisorProcesses() async {
    final data = await get('/api/v2/hosts/tool/supervisor/process');
    if (data is List) {
      return data
          .whereType<Map>()
          .map(
            (e) => SupervisorProcessItem.fromJson(
              Map<String, dynamic>.from(e),
            ),
          )
          .toList();
    }
    return const [];
  }

  Future<void> operateSupervisorProcess({
    required String operate,
    required String name,
    String command = '',
    String user = '',
    String dir = '',
    String numprocs = '1',
    String autoRestart = 'true',
    String autoStart = 'true',
    String environment = '',
  }) async {
    await post('/api/v2/hosts/tool/supervisor/process', {
      'operate': operate,
      'name': name,
      'command': command,
      'user': user,
      'dir': dir,
      'numprocs': numprocs,
      'autoRestart': autoRestart,
      'autoStart': autoStart,
      'environment': environment,
    });
  }

  Future<String> loadSupervisorProcessFile(String name, String file) async {
    final data = await post('/api/v2/hosts/tool/supervisor/process/file/get', {
      'name': name,
      'file': file,
    });
    return data?.toString() ?? '';
  }

  Future<PhpExtensionsData> loadPhpExtensions(int runtimeId) async {
    final data = await get('/api/v2/runtimes/php/$runtimeId/extensions');
    if (data is Map) {
      return PhpExtensionsData.fromJson(Map<String, dynamic>.from(data));
    }
    return const PhpExtensionsData(
      extensions: [],
      supportExtensions: [],
    );
  }

  Future<void> operatePhpExtension({
    required int runtimeId,
    required String name,
    required bool install,
  }) async {
    await post(
      install
          ? '/api/v2/runtimes/php/extensions/install'
          : '/api/v2/runtimes/php/extensions/uninstall',
      {
        'ID': runtimeId,
        'name': name,
        'taskID': DateTime.now().millisecondsSinceEpoch.toString(),
      },
    );
  }

  Future<List<NodeModuleItem>> loadNodeModules(int runtimeId) async {
    final data = await post('/api/v2/runtimes/node/modules', {
      'ID': runtimeId,
    });
    if (data is List) {
      return data
          .whereType<Map>()
          .map((e) => NodeModuleItem.fromJson(Map<String, dynamic>.from(e)))
          .toList();
    }
    return const [];
  }

  Future<void> operateNodeModule({
    required int runtimeId,
    required String operate,
    required String module,
    String pkgManager = 'npm',
  }) async {
    await post('/api/v2/runtimes/node/modules/operate', {
      'ID': runtimeId,
      'Operate': operate,
      'Module': module,
      'PkgManager': pkgManager,
    });
  }

  Future<void> syncRuntimes() async {
    await post('/api/v2/runtimes/sync', <String, dynamic>{});
  }

  Future<List<BackupAccountItem>> loadBackupAccounts() async {
    final data = await post('/api/v2/backups/search', {
      'page': 1,
      'pageSize': 200,
      'type': '',
      'info': '',
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => BackupAccountItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<List<BackupRecordItem>> loadBackupRecords({
    String type = '',
    int page = 1,
    int pageSize = 200,
  }) async {
    final data = await post('/api/v2/backups/record/search', {
      'page': page,
      'pageSize': pageSize,
      'type': type,
      'name': '',
      'detailName': '',
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => BackupRecordItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> deleteBackupRecords(List<int> ids) async {
    await post('/api/v2/backups/record/del', {'ids': ids});
  }

  Future<String> downloadBackupRecord(BackupRecordItem item) async {
    final data = await post('/api/v2/backups/record/download', {
      'downloadAccountID': item.downloadAccountID,
      'fileDir': item.fileDir,
      'fileName': item.fileName,
    });
    return data?.toString() ?? '';
  }

  Future<String> loadLocalBackupDir() async {
    final data = await get('/api/v2/backups/local');
    return data?.toString() ?? '';
  }

  Future<String> loadRecycleBinStatus() async {
    final data = await get('/api/v2/files/recycle/status');
    return data?.toString() ?? '';
  }

  Future<List<RecycleBinItem>> loadRecycleBin({
    int page = 1,
    int pageSize = 200,
  }) async {
    final data = await post('/api/v2/files/recycle/search', {
      'page': page,
      'pageSize': pageSize,
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => RecycleBinItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> restoreRecycleItem(RecycleBinItem item) async {
    await post('/api/v2/files/recycle/reduce', {
      'from': item.from,
      'rName': item.rName,
      'name': item.name,
    });
  }

  Future<void> clearRecycleBin() async {
    await post('/api/v2/files/recycle/clear');
  }

  Future<List<HostItem>> loadHosts() async {
    final data = await post('/api/v2/hosts/search', {
      'page': 1,
      'pageSize': 200,
      'groupID': 0,
      'info': '',
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => HostItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Map<String, dynamic> _hostPayload({
    int? id,
    required String name,
    required String addr,
    required int port,
    required String user,
    required String authMode,
    required String password,
    required String privateKey,
    required String passPhrase,
    required bool rememberPassword,
    required String description,
  }) {
    final data = <String, dynamic>{
      'name': name,
      'addr': addr,
      'port': port,
      'user': user,
      'authMode': authMode,
      'password': password,
      'privateKey': privateKey,
      'passPhrase': passPhrase,
      'rememberPassword': rememberPassword,
      'description': description,
      'groupID': 0,
      'configurePasswordless': false,
      'bootstrapAuth': '',
    };
    if (id != null) data['id'] = id;
    return data;
  }

  Future<void> saveHost({
    int? id,
    required String name,
    required String addr,
    required int port,
    required String user,
    required String authMode,
    required String password,
    required String privateKey,
    required String passPhrase,
    required bool rememberPassword,
    required String description,
  }) async {
    final payload = _hostPayload(
      id: id,
      name: name,
      addr: addr,
      port: port,
      user: user,
      authMode: authMode,
      password: password,
      privateKey: privateKey,
      passPhrase: passPhrase,
      rememberPassword: rememberPassword,
      description: description,
    );
    await post(
      id == null ? '/api/v2/hosts' : '/api/v2/hosts/update',
      payload,
    );
  }

  Future<void> deleteHosts(List<int> ids) async {
    await post('/api/v2/hosts/del', {'ids': ids});
  }

  Future<void> testHostById(int id) async {
    await post('/api/v2/hosts/test/byid', {'id': id});
  }

  Future<void> testHostByInfo({
    required String addr,
    required int port,
    required String user,
    required String authMode,
    required String password,
    required String privateKey,
    required String passPhrase,
  }) async {
    await post('/api/v2/hosts/test/byinfo', {
      'addr': addr,
      'port': port,
      'user': user,
      'authMode': authMode,
      'password': password,
      'privateKey': privateKey,
      'passPhrase': passPhrase,
      'configurePasswordless': false,
      'bootstrapAuth': '',
    });
  }

  Future<UserAccount> loadCurrentUser() async {
    final data = await get('/api/v2/core/auth/current');
    if (data is Map) {
      return UserAccount.fromJson(Map<String, dynamic>.from(data));
    }
    throw PanelApiException('用户信息格式异常');
  }

  Future<void> updateCurrentUser({
    required String name,
    String? newPassword,
    String? oldPassword,
  }) async {
    final body = <String, dynamic>{'name': name};
    if (newPassword != null && newPassword.isNotEmpty) {
      body['password'] = newPassword;
      body['oldPassword'] = oldPassword ?? '';
    }
    await post('/api/v2/core/auth/current/update', body);
  }

  Future<List<GroupItem>> loadGroups(String type) async {
    final data = await post('/api/v2/core/groups/search', {'type': type});
    if (data is List) {
      return data
          .whereType<Map>()
          .map((e) => GroupItem.fromJson(Map<String, dynamic>.from(e)))
          .toList();
    }
    return const [];
  }

  Future<void> createGroup({required String name, required String type}) async {
    await post('/api/v2/core/groups', {'name': name, 'type': type});
  }

  Future<void> updateGroup({
    required int id,
    required String name,
    required String type,
    required bool isDefault,
  }) async {
    await post('/api/v2/core/groups/update', {
      'id': id,
      'name': name,
      'type': type,
      'isDefault': isDefault,
    });
  }

  Future<void> deleteGroup(int id) async {
    await post('/api/v2/core/groups/del', {'id': id});
  }

  Future<List<MonitorPoint>> loadMonitor({
    required DateTime start,
    required DateTime end,
  }) async {
    final data = await post('/api/v2/hosts/monitor/search', {
      'param': 'all',
      'io': '',
      'network': '',
      'startTime': start.toUtc().toIso8601String(),
      'endTime': end.toUtc().toIso8601String(),
    });
    if (data is! List) return const [];
    final buckets = <int, _MonitorAccumulator>{};
    for (final entry in data) {
      if (entry is! Map) continue;
      final param = entry['param']?.toString() ?? '';
      final dates = entry['date'];
      final values = entry['value'];
      if (dates is! List || values is! List) continue;
      final count = dates.length < values.length ? dates.length : values.length;
      for (var i = 0; i < count; i++) {
        final time = DateTime.tryParse(dates[i].toString());
        final value = values[i];
        if (time == null || value is! Map) continue;
        final acc = buckets.putIfAbsent(
          time.millisecondsSinceEpoch,
          () => _MonitorAccumulator(time),
        );
        double num_(dynamic v) => (v is num) ? v.toDouble() : 0;
        switch (param) {
          case 'base':
            acc.cpu = num_(value['cpu']);
            acc.memory = num_(value['memory']);
            acc.load1 = num_(value['cpuLoad1']);
            acc.load5 = num_(value['cpuLoad5']);
            acc.load15 = num_(value['cpuLoad15']);
            break;
          case 'io':
            acc.ioRead += num_(value['read']);
            acc.ioWrite += num_(value['write']);
            break;
          case 'network':
            acc.netUp += num_(value['up']);
            acc.netDown += num_(value['down']);
            break;
        }
      }
    }
    final points = buckets.values.map((acc) => acc.toPoint()).toList()
      ..sort((a, b) => a.time.compareTo(b.time));
    return points;
  }

  Future<FirewallBaseData> loadFirewallBase() async {
    final data = await post('/api/v2/hosts/firewall/base', {'name': 'system'});
    if (data is Map) {
      return FirewallBaseData.fromJson(Map<String, dynamic>.from(data));
    }
    throw PanelApiException('防火墙状态格式异常');
  }

  Future<void> operateFirewall(bool start) async {
    await post('/api/v2/hosts/firewall/operate', {
      'operation': start ? 'start' : 'stop',
      'withDockerRestart': true,
    });
  }

  List<Map<String, dynamic>> _firewallScopes(FirewallBaseData base) {
    final backend = base.backend;
    if (backend == 'iptables' || backend == 'nftables') {
      return [
        for (final family in ['ipv4', 'ipv6'])
          for (final chain in [
            '1PANEL_BASIC_BEFORE',
            '1PANEL_BASIC',
            '1PANEL_BASIC_AFTER',
          ])
            {
              'provider': backend,
              'family': family,
              'table': 'filter',
              'chain': chain,
              'direction': 'input',
            },
      ];
    }
    if (backend == 'firewalld') {
      return [
        {
          'provider': 'firewalld',
          'family': 'inet',
          'zone': 'public',
          'direction': 'input',
        },
      ];
    }
    if (backend == 'ufw') {
      return [
        {
          'provider': 'ufw',
          'family': 'inet',
          'chain': 'incoming',
          'direction': 'input',
        },
      ];
    }
    return const [];
  }

  Future<List<FirewallRule>> loadFirewallRules(FirewallBaseData base) async {
    final scopes = _firewallScopes(base);
    if (scopes.isEmpty) return const [];
    final data = await post('/api/v2/hosts/firewall/rules/search', {
      'page': 1,
      'pageSize': 200,
      'info': '',
      'scopes': scopes,
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => FirewallRule.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> createFirewallRule({
    required FirewallBaseData base,
    required List<String> ports,
    required String protocol,
    required String sourceAddress,
    required String action,
    String description = '',
    String family = 'auto',
  }) async {
    final scopes = _firewallScopes(base);
    if (scopes.isEmpty) {
      throw PanelApiException('当前防火墙后端不支持添加规则');
    }
    if (ports.isEmpty) {
      throw PanelApiException('至少需要一个端口');
    }
    final baseScope = scopes.first;
    final String familyName;
    if (base.backend == 'firewalld' || base.backend == 'ufw') {
      familyName = 'inet';
    } else if (family == 'ipv4' || family == 'ipv6') {
      familyName = family;
    } else {
      familyName = sourceAddress.contains(':') ? 'ipv6' : 'ipv4';
    }
    final scope = <String, dynamic>{
      ...baseScope,
      'family': familyName,
      if (base.backend == 'iptables' || base.backend == 'nftables')
        'chain': '1PANEL_BASIC',
    };

    Map<String, dynamic> buildItem(String destinationPort) => {
          'sourceKind': 'user',
          'rule': {
            'scope': scope,
            'protocol': protocol,
            'sourceAddress': sourceAddress,
            'destinationPort': destinationPort,
            'action': action,
            'description': description,
          },
        };

    // ufw and iptables accept comma-separated ports in one rule; nftables and
    // firewalld expect one rule per port or port range.
    final combined = base.backend == 'ufw' || base.backend == 'iptables';
    final items = combined
        ? [buildItem(ports.join(','))]
        : ports.map(buildItem).toList();

    await post('/api/v2/hosts/firewall/rules', {
      'items': items,
    });
  }

  Future<void> deleteFirewallRule(FirewallRule rule) async {
    if (!rule.canDelete) {
      throw PanelApiException('该规则受保护，不能删除');
    }
    await post('/api/v2/hosts/firewall/rules/delete', {
      'targets': [
        {
          'scope': rule.rawScope,
          'instanceKey': rule.instanceKey,
          'observed': rule.rawObserved,
        },
      ],
    });
  }

  Future<List<DbConnection>> loadDbConnections(String engines) async {
    final data = await get('/api/v2/databases/db/list/$engines');
    if (data is List) {
      return data
          .whereType<Map>()
          .map((e) => DbConnection.fromJson(Map<String, dynamic>.from(e)))
          .toList();
    }
    return const [];
  }

  Future<List<DatabaseEntry>> loadDatabases({
    required String engine,
    required String database,
    int page = 1,
    int pageSize = 100,
  }) async {
    final path =
        engine == 'postgresql' ? '/api/v2/databases/pg/search' : '/api/v2/databases/search';
    final data = await post(path, {
      'page': page,
      'pageSize': pageSize,
      'info': '',
      'database': database,
      'orderBy': 'name',
      'order': 'null',
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => DatabaseEntry.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> createDatabase({
    required String engine,
    required DbConnection connection,
    required String name,
    required String password,
  }) async {
    final encoded = base64Encode(utf8.encode(password));
    if (engine == 'postgresql') {
      await post('/api/v2/databases/pg', {
        'existingUser': false,
        'name': name,
        'from': 'local',
        'database': connection.database,
        'format': '',
        'username': name,
        'password': encoded,
        'superUser': false,
        'description': '',
      });
    } else {
      await post('/api/v2/databases', {
        'name': name,
        'from': 'local',
        'database': connection.database,
        'format': 'utf8mb4',
        'collation': 'utf8mb4_general_ci',
        'username': name,
        'password': encoded,
        'permission': '%',
        'description': '',
      });
    }
  }

  Future<void> deleteDatabase({
    required String engine,
    required DbConnection connection,
    required int id,
  }) async {
    final path =
        engine == 'postgresql' ? '/api/v2/databases/pg/del' : '/api/v2/databases/del';
    await post(path, {
      'id': id,
      'type': connection.type,
      'database': connection.database,
      'forceDelete': false,
      'deleteBackup': false,
    });
  }

  Future<void> changeDatabasePassword({
    required String engine,
    required DbConnection connection,
    required int id,
    required String password,
  }) async {
    final path = engine == 'postgresql'
        ? '/api/v2/databases/pg/password'
        : '/api/v2/databases/change/password';
    await post(path, {
      'id': id,
      'from': 'local',
      'type': connection.type,
      'database': connection.database,
      'value': base64Encode(utf8.encode(password)),
    });
  }

  Future<List<CronjobItem>> loadCronjobs({
    String info = '',
    int page = 1,
    int pageSize = 100,
  }) async {
    final data = await post('/api/v2/cronjobs/search', {
      'page': page,
      'pageSize': pageSize,
      'info': info,
      'groupIDs': <int>[],
      'orderBy': 'createdAt',
      'order': 'null',
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => CronjobItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Map<String, dynamic> _cronjobPayload({
    int? id,
    required String name,
    required String spec,
    required String script,
    String type = 'shell',
  }) {
    final data = <String, dynamic>{
      'name': name,
      'type': type,
      'groupID': 0,
      'specCustom': false,
      'spec': spec,
      'executor': 'bash',
      'scriptMode': 'custom',
      'script': script,
      'command': '',
      'containerName': '',
      'user': '',
      'retainCopies': 1,
      'retryTimes': 0,
      'timeout': 3600,
      'ignoreErr': false,
      'compressType': '',
      'secret': '',
      'args': '',
      'alertCount': 0,
      'alertTriggerMode': '',
    };
    if (id != null) data['id'] = id;
    return data;
  }

  Future<void> createCronjob({
    required String name,
    required String spec,
    required String script,
  }) async {
    await post(
      '/api/v2/cronjobs',
      _cronjobPayload(name: name, spec: spec, script: script),
    );
  }

  Future<void> updateCronjob({
    required int id,
    required String name,
    required String spec,
    required String script,
    String type = 'shell',
  }) async {
    await post(
      '/api/v2/cronjobs/update',
      _cronjobPayload(
        id: id,
        name: name,
        spec: spec,
        script: script,
        type: type,
      ),
    );
  }

  Future<void> deleteCronjobs(List<int> ids) async {
    await post('/api/v2/cronjobs/del', {
      'ids': ids,
      'cleanData': false,
      'cleanRemoteData': false,
    });
  }

  Future<void> setCronjobStatus(int id, bool enabled) async {
    await post('/api/v2/cronjobs/status', {
      'id': id,
      'status': enabled ? 'Enable' : 'Disable',
    });
  }

  Future<void> runCronjobOnce(int id) async {
    await post('/api/v2/cronjobs/handle', {'id': id});
  }

  Future<List<CronjobRecord>> loadCronjobRecords(int cronjobId) async {
    final data = await post('/api/v2/cronjobs/search/records', {
      'page': 1,
      'pageSize': 50,
      'cronjobID': cronjobId,
      'startTime': '',
      'endTime': '',
      'status': '',
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => CronjobRecord.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<String> loadCronjobRecordLog(int recordId) async {
    final data = await post('/api/v2/cronjobs/records/log', {
      'id': recordId,
    });
    return data?.toString() ?? '';
  }

  Future<List<AppStoreItem>> loadAppStore({
    String name = '',
    int page = 1,
    int pageSize = 100,
  }) async {
    final data = await post('/api/v2/apps/search', {
      'page': page,
      'pageSize': pageSize,
      'name': name,
      'tags': <String>[],
      'type': '',
      'recommend': false,
      'resource': '',
      'showCurrentArch': true,
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => AppStoreItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<Map<String, dynamic>> loadAppByKey(String key) async {
    final data = await get('/api/v2/apps/$key');
    if (data is Map) return Map<String, dynamic>.from(data);
    throw PanelApiException('应用信息格式异常');
  }

  Future<AppDetailData> loadAppDetail({
    required int appId,
    required String version,
    required String type,
  }) async {
    final data = await get(
      '/api/v2/apps/detail/$appId/$version/$type',
    );
    if (data is Map) {
      return AppDetailData.fromJson(Map<String, dynamic>.from(data));
    }
    throw PanelApiException('应用详情格式异常');
  }

  Future<void> installApp({
    required int appDetailId,
    required String name,
    required Map<String, dynamic> params,
  }) async {
    await post('/api/v2/apps/install', {
      'appDetailId': appDetailId,
      'name': name,
      'params': params,
      'taskID': DateTime.now().millisecondsSinceEpoch.toString(),
    });
  }

  Future<List<AppInstalledItem>> loadInstalledApps({
    String name = '',
    int page = 1,
    int pageSize = 100,
  }) async {
    final data = await post('/api/v2/apps/installed/search', {
      'page': page,
      'pageSize': pageSize,
      'name': name,
      'type': '',
      'tags': <String>[],
      'update': false,
      'unused': false,
      'all': false,
      'sync': false,
      'checkUpdate': false,
      'appStore': true,
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => AppInstalledItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> operateInstalledApp(
    int installId,
    String operate, {
    bool forceDelete = false,
  }) async {
    await post('/api/v2/apps/installed/op', {
      'installId': installId,
      'operate': operate,
      'forceDelete': forceDelete,
      'deleteBackup': false,
      'deleteDB': false,
      'deleteImage': false,
      'backup': false,
      'pullImage': true,
      'taskID': DateTime.now().millisecondsSinceEpoch.toString(),
    });
  }

  Future<FileListing> loadFiles({
    String path = '/',
    String search = '',
    bool containSub = false,
    int page = 1,
    int pageSize = 200,
  }) async {
    final data = await post('/api/v2/files/search', {
      'path': path,
      'search': search,
      'containSub': containSub,
      'expand': false,
      'dir': true,
      'showHidden': true,
      'page': page,
      'pageSize': pageSize,
      'sortBy': 'name',
      'sortOrder': 'asc',
      'isDetail': false,
    });
    if (data is Map) {
      final map = Map<String, dynamic>.from(data);
      if (map['path'] == null) map['path'] = path;
      return FileListing.fromJson(map);
    }
    return FileListing(path: path, total: 0, items: const []);
  }

  Future<FileContent> loadFileContent(String path) async {
    final data = await post('/api/v2/files/content', {
      'path': path,
      'isDetail': false,
    });
    if (data is Map) {
      return FileContent.fromJson(Map<String, dynamic>.from(data));
    }
    return FileContent(path: path, content: '', size: 0);
  }

  Future<void> saveFileContent(String path, String content) async {
    await post('/api/v2/files/save', {
      'path': path,
      'content': content,
    });
  }

  Future<void> createFile({
    required String path,
    required bool isDir,
    String content = '',
  }) async {
    await post('/api/v2/files', {
      'path': path,
      'content': content,
      'isDir': isDir,
      'mode': isDir ? 493 : 420,
      'isLink': false,
      'isSymlink': false,
      'linkPath': '',
      'sub': false,
    });
  }

  Future<void> renameFile(String oldName, String newName) async {
    await post('/api/v2/files/rename', {
      'oldName': oldName,
      'newName': newName,
    });
  }

  Future<void> deleteFile(String path, {required bool isDir}) async {
    await post('/api/v2/files/del', {
      'path': path,
      'isDir': isDir,
      'forceDelete': false,
    });
  }

  Future<void> uploadFiles(List<String> filePaths, String targetDir) async {
    if (filePaths.isEmpty) return;
    final request = http.MultipartRequest(
      'POST',
      _uri('/api/v2/files/upload'),
    );
    request.headers.addAll(buildAuthHeaders());
    request.fields['path'] = targetDir;
    request.fields['overwrite'] = 'true';
    for (final path in filePaths) {
      request.files.add(await http.MultipartFile.fromPath('file', path));
    }
    final streamed = await request.send().timeout(const Duration(minutes: 10));
    final response = await http.Response.fromStream(streamed);
    _parse(response.statusCode, utf8.decode(response.bodyBytes));
  }

  Future<String> downloadFile(String remotePath, String savePath) async {
    final request = http.Request(
      'GET',
      _uri('/api/v2/files/download', {'path': remotePath}),
    );
    request.headers.addAll(buildAuthHeaders());
    final streamed = await _client.send(request).timeout(
          const Duration(minutes: 10),
        );
    if (streamed.statusCode != 200) {
      final body = await streamed.stream.bytesToString();
      String message = '下载失败（HTTP ${streamed.statusCode}）';
      try {
        final decoded = jsonDecode(body);
        if (decoded is Map && decoded['message'] != null) {
          message = decoded['message'].toString();
        }
      } catch (_) {}
      throw PanelApiException(message, code: streamed.statusCode);
    }
    final file = File(savePath);
    await file.parent.create(recursive: true);
    final sink = file.openWrite();
    await streamed.stream.pipe(sink).timeout(const Duration(minutes: 10));
    return savePath;
  }

  Future<List<WebsiteItem>> loadWebsites({
    String name = '',
    String type = '',
    int page = 1,
    int pageSize = 100,
  }) async {
    final data = await post('/api/v2/websites/search', {
      'page': page,
      'pageSize': pageSize,
      'name': name,
      'type': type,
      'orderBy': 'createdAt',
      'order': 'null',
      'websiteGroupId': 0,
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => WebsiteItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> operateWebsite(int id, String operate) async {
    await post('/api/v2/websites/operate', {
      'id': id,
      'operate': operate,
    });
  }

  Future<void> deleteWebsite(int id) async {
    await post('/api/v2/websites/del', {
      'id': id,
      'deleteApp': false,
      'deleteBackup': false,
      'forceDelete': false,
      'deleteDB': false,
    });
  }

  Future<WebsiteLogResult> loadWebsiteLog(
    int id, {
    String logType = 'access.log',
    int page = 1,
    int pageSize = 300,
  }) async {
    final data = await post('/api/v2/websites/log/search', {
      'id': id,
      'logType': logType,
      'page': page,
      'pageSize': pageSize,
    });
    if (data is Map) {
      return WebsiteLogResult.fromJson(Map<String, dynamic>.from(data));
    }
    return const WebsiteLogResult(
      enable: false,
      content: '',
      end: true,
      path: '',
    );
  }

  Future<List<ImageItem>> loadImages({String name = ''}) async {
    final data = await post('/api/v2/containers/image/search', {
      'page': 1,
      'pageSize': 200,
      'name': name,
      'orderBy': 'createdAt',
      'order': 'descending',
    });
    final items = _extractItems(data);
    return items
        .whereType<Map>()
        .map((e) => ImageItem.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<void> pullImage(String imageName) async {
    await post('/api/v2/containers/image/pull', {
      'repoID': 0,
      'imageName': [imageName],
      'taskID': DateTime.now().millisecondsSinceEpoch.toString(),
    });
  }

  Future<void> removeImage(ImageItem image) async {
    final names = image.tags.isNotEmpty ? image.tags : [image.shortId];
    await post('/api/v2/containers/image/remove', {
      'names': names,
      'taskID': DateTime.now().millisecondsSinceEpoch.toString(),
      'force': false,
    });
  }

  Future<void> operateContainer(List<String> names, String operation) async {
    await post('/api/v2/containers/operate', {
      'names': names,
      'operation': operation,
    });
  }

  Future<String> loadContainerLog(String container, {int tail = 200}) async {
    final data = await get('/api/v2/containers/search/log', query: {
      'container': container,
      'since': 'all',
      'tail': tail,
      'timestamp': false,
      'containerType': 'container',
    });
    if (data is String) return data;
    if (data is Map && data['result'] != null) return data['result'].toString();
    return data?.toString() ?? '';
  }

  List<dynamic> _extractItems(dynamic data) {
    if (data is List) return data;
    if (data is Map) {
      final items = data['items'] ?? data['list'] ?? data['data'];
      if (items is List) return items;
    }
    return const [];
  }
}

class _MonitorAccumulator {
  final DateTime time;
  double cpu = 0;
  double memory = 0;
  double load1 = 0;
  double load5 = 0;
  double load15 = 0;
  double netUp = 0;
  double netDown = 0;
  double ioRead = 0;
  double ioWrite = 0;

  _MonitorAccumulator(this.time);

  MonitorPoint toPoint() => MonitorPoint(
        time: time,
        cpu: cpu,
        memory: memory,
        load1: load1,
        load5: load5,
        load15: load15,
        netUp: netUp,
        netDown: netDown,
        ioRead: ioRead,
        ioWrite: ioWrite,
      );
}
