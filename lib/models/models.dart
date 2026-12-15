class PanelConfig {
  final String baseUrl;
  final String apiKey;

  const PanelConfig({required this.baseUrl, required this.apiKey});

  static String normalizeUrl(String input) {
    var value = input.trim();
    if (value.isEmpty) return value;
    if (!value.startsWith('http://') && !value.startsWith('https://')) {
      value = 'http://$value';
    }
    while (value.endsWith('/')) {
      value = value.substring(0, value.length - 1);
    }
    return value;
  }

  String get wsBaseUrl {
    if (baseUrl.startsWith('https://')) {
      return baseUrl.replaceFirst('https://', 'wss://');
    }
    return baseUrl.replaceFirst('http://', 'ws://');
  }
}

class DashboardData {
  final String hostname;
  final String os;
  final String platform;
  final String kernelVersion;
  final String kernelArch;
  final String prettyDistro;
  final int cpuCores;
  final String cpuModelName;
  final int websiteNumber;
  final int databaseNumber;
  final int cronjobNumber;
  final int appInstalledNumber;
  final String ipV4Addr;

  final double cpuUsedPercent;
  final int cpuTotal;
  final double load1;
  final double load5;
  final double load15;
  final double loadUsagePercent;
  final int procs;

  final int memoryTotal;
  final int memoryUsed;
  final double memoryUsedPercent;
  final int swapMemoryTotal;
  final int swapMemoryUsed;
  final double swapMemoryUsedPercent;

  final int netBytesSent;
  final int netBytesRecv;
  final int ioReadBytes;
  final int ioWriteBytes;
  final int uptime;
  final String timeSinceUptime;
  final List<DiskData> disks;

  const DashboardData({
    required this.hostname,
    required this.os,
    required this.platform,
    required this.kernelVersion,
    required this.kernelArch,
    required this.prettyDistro,
    required this.cpuCores,
    required this.cpuModelName,
    required this.websiteNumber,
    required this.databaseNumber,
    required this.cronjobNumber,
    required this.appInstalledNumber,
    required this.ipV4Addr,
    required this.cpuUsedPercent,
    required this.cpuTotal,
    required this.load1,
    required this.load5,
    required this.load15,
    required this.loadUsagePercent,
    required this.procs,
    required this.memoryTotal,
    required this.memoryUsed,
    required this.memoryUsedPercent,
    required this.swapMemoryTotal,
    required this.swapMemoryUsed,
    required this.swapMemoryUsedPercent,
    required this.netBytesSent,
    required this.netBytesRecv,
    required this.ioReadBytes,
    required this.ioWriteBytes,
    required this.uptime,
    required this.timeSinceUptime,
    required this.disks,
  });

  static double _d(dynamic v) => (v is num) ? v.toDouble() : 0;
  static int _i(dynamic v) => (v is num) ? v.toInt() : 0;
  static String _s(dynamic v) => v == null ? '' : v.toString();

  factory DashboardData.fromJson(Map<String, dynamic> json) {
    final current = (json['currentInfo'] is Map)
        ? Map<String, dynamic>.from(json['currentInfo'] as Map)
        : <String, dynamic>{};
    final rawDisks = current['diskData'];
    final disks = rawDisks is List
        ? rawDisks
            .whereType<Map>()
            .map((e) => DiskData.fromJson(Map<String, dynamic>.from(e)))
            .toList()
        : <DiskData>[];
    return DashboardData(
      hostname: _s(json['hostname']),
      os: _s(json['os']),
      platform: _s(json['platform']),
      kernelVersion: _s(json['kernelVersion']),
      kernelArch: _s(json['kernelArch']),
      prettyDistro: _s(json['prettyDistro']),
      cpuCores: _i(json['cpuCores']),
      cpuModelName: _s(json['cpuModelName']),
      websiteNumber: _i(json['websiteNumber']),
      databaseNumber: _i(json['databaseNumber']),
      cronjobNumber: _i(json['cronjobNumber']),
      appInstalledNumber: _i(json['appInstalledNumber']),
      ipV4Addr: _s(json['ipV4Addr']),
      cpuUsedPercent: _d(current['cpuUsedPercent']),
      cpuTotal: _i(current['cpuTotal']),
      load1: _d(current['load1']),
      load5: _d(current['load5']),
      load15: _d(current['load15']),
      loadUsagePercent: _d(current['loadUsagePercent']),
      procs: _i(current['procs']),
      memoryTotal: _i(current['memoryTotal']),
      memoryUsed: _i(current['memoryUsed']),
      memoryUsedPercent: _d(current['memoryUsedPercent']),
      swapMemoryTotal: _i(current['swapMemoryTotal']),
      swapMemoryUsed: _i(current['swapMemoryUsed']),
      swapMemoryUsedPercent: _d(current['swapMemoryUsedPercent']),
      netBytesSent: _i(current['netBytesSent']),
      netBytesRecv: _i(current['netBytesRecv']),
      ioReadBytes: _i(current['ioReadBytes']),
      ioWriteBytes: _i(current['ioWriteBytes']),
      uptime: _i(current['uptime']),
      timeSinceUptime: _s(current['timeSinceUptime']),
      disks: disks,
    );
  }
}

class DiskData {
  final String path;
  final String type;
  final int total;
  final int used;
  final int free;
  final double usedPercent;

  const DiskData({
    required this.path,
    required this.type,
    required this.total,
    required this.used,
    required this.free,
    required this.usedPercent,
  });

  factory DiskData.fromJson(Map<String, dynamic> json) {
    double d(dynamic v) => (v is num) ? v.toDouble() : 0;
    int i(dynamic v) => (v is num) ? v.toInt() : 0;
    return DiskData(
      path: json['path']?.toString() ?? '',
      type: json['type']?.toString() ?? '',
      total: i(json['total']),
      used: i(json['used']),
      free: i(json['free']),
      usedPercent: d(json['usedPercent']),
    );
  }
}

class SshCertItem {
  final int id;
  final String name;
  final String encryptionMode;
  final String description;
  final String createdAt;
  final String passPhrase;
  final String privateKey;
  final String publicKey;

  const SshCertItem({
    required this.id,
    required this.name,
    required this.encryptionMode,
    required this.description,
    required this.createdAt,
    required this.passPhrase,
    required this.privateKey,
    required this.publicKey,
  });

  factory SshCertItem.fromJson(Map<String, dynamic> json) {
    return SshCertItem(
      id: (json['id'] is num) ? (json['id'] as num).toInt() : 0,
      name: json['name']?.toString() ?? '',
      encryptionMode: json['encryptionMode']?.toString() ?? '',
      description: json['description']?.toString() ?? '',
      createdAt: json['createdAt']?.toString() ?? '',
      passPhrase: json['passPhrase']?.toString() ?? '',
      privateKey: json['privateKey']?.toString() ?? '',
      publicKey: json['publicKey']?.toString() ?? '',
    );
  }
}

class SshLogItem {
  final String date;
  final String area;
  final String user;
  final String authMode;
  final String address;
  final String port;
  final String status;
  final String message;

  const SshLogItem({
    required this.date,
    required this.area,
    required this.user,
    required this.authMode,
    required this.address,
    required this.port,
    required this.status,
    required this.message,
  });

  factory SshLogItem.fromJson(Map<String, dynamic> json) {
    return SshLogItem(
      date: json['dateStr']?.toString().isNotEmpty == true
          ? json['dateStr'].toString()
          : json['date']?.toString() ?? '',
      area: json['area']?.toString() ?? '',
      user: json['user']?.toString() ?? '',
      authMode: json['authMode']?.toString() ?? '',
      address: json['address']?.toString() ?? '',
      port: json['port']?.toString() ?? '',
      status: json['status']?.toString() ?? '',
      message: json['message']?.toString() ?? '',
    );
  }
}

class SshInfo {
  final bool isActive;
  final bool autoStart;
  final String message;
  final String port;
  final String listenAddress;
  final String passwordAuthentication;
  final String pubkeyAuthentication;
  final String permitRootLogin;
  final String useDNS;
  final String currentUser;

  const SshInfo({
    required this.isActive,
    required this.autoStart,
    required this.message,
    required this.port,
    required this.listenAddress,
    required this.passwordAuthentication,
    required this.pubkeyAuthentication,
    required this.permitRootLogin,
    required this.useDNS,
    required this.currentUser,
  });

  double get portValue => double.tryParse(port) ?? 22;

  factory SshInfo.fromJson(Map<String, dynamic> json) {
    return SshInfo(
      isActive: json['isActive'] == true,
      autoStart: json['autoStart'] == true,
      message: json['message']?.toString() ?? '',
      port: json['port']?.toString() ?? '22',
      listenAddress: json['listenAddress']?.toString() ?? '',
      passwordAuthentication: json['passwordAuthentication']?.toString() ?? '',
      pubkeyAuthentication: json['pubkeyAuthentication']?.toString() ?? '',
      permitRootLogin: json['permitRootLogin']?.toString() ?? '',
      useDNS: json['useDNS']?.toString() ?? '',
      currentUser: json['currentUser']?.toString() ?? '',
    );
  }
}

class SupervisorStatus {
  final String status;
  final String version;
  final bool isExist;
  final bool init;
  final String msg;
  final String configPath;

  const SupervisorStatus({
    required this.status,
    required this.version,
    required this.isExist,
    required this.init,
    required this.msg,
    required this.configPath,
  });

  bool get isRunning => status.toLowerCase() == 'running';

  factory SupervisorStatus.fromJson(Map<String, dynamic> json) {
    return SupervisorStatus(
      status: json['status']?.toString() ?? '',
      version: json['version']?.toString() ?? '',
      isExist: json['isExist'] == true,
      init: json['init'] == true,
      msg: json['msg']?.toString() ?? '',
      configPath: json['configPath']?.toString() ?? '',
    );
  }
}

class SupervisorProcessStatus {
  final String name;
  final String status;
  final String pid;
  final String uptime;
  final String msg;

  const SupervisorProcessStatus({
    required this.name,
    required this.status,
    required this.pid,
    required this.uptime,
    required this.msg,
  });

  factory SupervisorProcessStatus.fromJson(Map<String, dynamic> json) {
    return SupervisorProcessStatus(
      name: json['name']?.toString() ?? '',
      status: json['status']?.toString() ?? '',
      pid: json['PID']?.toString() ?? json['pid']?.toString() ?? '',
      uptime: json['uptime']?.toString() ?? '',
      msg: json['msg']?.toString() ?? '',
    );
  }
}

class SupervisorProcessItem {
  final String name;
  final String command;
  final String user;
  final String dir;
  final String numprocs;
  final String autoRestart;
  final String autoStart;
  final String environment;
  final String msg;
  final List<SupervisorProcessStatus> statuses;

  const SupervisorProcessItem({
    required this.name,
    required this.command,
    required this.user,
    required this.dir,
    required this.numprocs,
    required this.autoRestart,
    required this.autoStart,
    required this.environment,
    required this.msg,
    required this.statuses,
  });

  bool get isRunning =>
      statuses.isNotEmpty && statuses.every((s) => s.status == 'RUNNING');

  factory SupervisorProcessItem.fromJson(Map<String, dynamic> json) {
    final rawStatus = json['status'];
    return SupervisorProcessItem(
      name: json['name']?.toString() ?? '',
      command: json['command']?.toString() ?? '',
      user: json['user']?.toString() ?? '',
      dir: json['dir']?.toString() ?? '',
      numprocs: json['numprocs']?.toString() ?? '1',
      autoRestart: json['autoRestart']?.toString() ?? 'true',
      autoStart: json['autoStart']?.toString() ?? 'true',
      environment: json['environment']?.toString() ?? '',
      msg: json['msg']?.toString() ?? '',
      statuses: rawStatus is List
          ? rawStatus
              .whereType<Map>()
              .map(
                (e) => SupervisorProcessStatus.fromJson(
                  Map<String, dynamic>.from(e),
                ),
              )
              .toList()
          : const [],
    );
  }
}

class PhpSupportExtension {
  final String name;
  final String description;
  final bool installed;
  final String check;

  const PhpSupportExtension({
    required this.name,
    required this.description,
    required this.installed,
    required this.check,
  });

  factory PhpSupportExtension.fromJson(Map<String, dynamic> json) {
    return PhpSupportExtension(
      name: json['name']?.toString() ?? '',
      description: json['description']?.toString() ?? '',
      installed: json['installed'] == true,
      check: json['check']?.toString() ?? '',
    );
  }
}

class PhpExtensionsData {
  final List<String> extensions;
  final List<PhpSupportExtension> supportExtensions;

  const PhpExtensionsData({
    required this.extensions,
    required this.supportExtensions,
  });

  factory PhpExtensionsData.fromJson(Map<String, dynamic> json) {
    final rawExtensions = json['extensions'];
    final rawSupport = json['supportExtensions'];
    return PhpExtensionsData(
      extensions: rawExtensions is List
          ? rawExtensions.map((e) => e.toString()).toList()
          : const [],
      supportExtensions: rawSupport is List
          ? rawSupport
              .whereType<Map>()
              .map(
                (e) => PhpSupportExtension.fromJson(
                  Map<String, dynamic>.from(e),
                ),
              )
              .toList()
          : const [],
    );
  }
}

class NodeModuleItem {
  final String name;
  final String version;
  final String description;

  const NodeModuleItem({
    required this.name,
    required this.version,
    required this.description,
  });

  factory NodeModuleItem.fromJson(Map<String, dynamic> json) {
    return NodeModuleItem(
      name: json['name']?.toString() ?? '',
      version: json['version']?.toString() ?? '',
      description: json['description']?.toString() ?? '',
    );
  }
}

class RuntimeItem {
  final int id;
  final String name;
  final String type;
  final String version;
  final String status;
  final String image;
  final String codeDir;
  final String port;
  final String remark;
  final String container;

  const RuntimeItem({
    required this.id,
    required this.name,
    required this.type,
    required this.version,
    required this.status,
    required this.image,
    required this.codeDir,
    required this.port,
    required this.remark,
    required this.container,
  });

  bool get isRunning => status == 'Running';

  String get typeLabel {
    switch (type) {
      case 'php':
        return 'PHP';
      case 'node':
        return 'Node.js';
      case 'java':
        return 'Java';
      case 'go':
        return 'Go';
      case 'python':
        return 'Python';
      case 'dotnet':
        return '.NET';
      default:
        return type;
    }
  }

  factory RuntimeItem.fromJson(Map<String, dynamic> json) {
    return RuntimeItem(
      id: (json['id'] is num) ? (json['id'] as num).toInt() : 0,
      name: json['name']?.toString() ?? '',
      type: json['type']?.toString() ?? '',
      version: json['version']?.toString() ?? '',
      status: json['status']?.toString() ?? '',
      image: json['image']?.toString() ?? '',
      codeDir: json['codeDir']?.toString() ?? '',
      port: json['port']?.toString() ?? '',
      remark: json['remark']?.toString() ?? '',
      container: json['container']?.toString() ?? '',
    );
  }
}

class BackupAccountItem {
  final int id;
  final String name;
  final String type;
  final String bucket;
  final String backupPath;
  final bool isPublic;
  final String createdAt;

  const BackupAccountItem({
    required this.id,
    required this.name,
    required this.type,
    required this.bucket,
    required this.backupPath,
    required this.isPublic,
    required this.createdAt,
  });

  factory BackupAccountItem.fromJson(Map<String, dynamic> json) {
    return BackupAccountItem(
      id: (json['id'] is num) ? (json['id'] as num).toInt() : 0,
      name: json['name']?.toString() ?? '',
      type: json['type']?.toString() ?? '',
      bucket: json['bucket']?.toString() ?? '',
      backupPath: json['backupPath']?.toString() ?? '',
      isPublic: json['isPublic'] == true,
      createdAt: json['createdAt']?.toString() ?? '',
    );
  }

  String get typeLabel {
    switch (type) {
      case 'LOCAL':
      case 'local':
        return '本地';
      case 'S3':
      case 's3':
        return 'S3';
      case 'ALIYUN':
      case 'aliyun':
      case 'oss':
        return '阿里云 OSS';
      case 'COS':
      case 'cos':
        return '腾讯云 COS';
      case 'MINIO':
      case 'minio':
        return 'MinIO';
      case 'SFTP':
      case 'sftp':
        return 'SFTP';
      case 'UPYUN':
      case 'upyun':
        return '又拍云';
      case 'OneDrive':
      case 'onedrive':
        return 'OneDrive';
      case 'GoogleDrive':
      case 'google':
        return 'Google Drive';
      default:
        return type;
    }
  }
}

class BackupRecordItem {
  final int id;
  final String createdAt;
  final String accountType;
  final String accountName;
  final int downloadAccountID;
  final String fileDir;
  final String fileName;
  final String status;
  final String message;
  final String description;

  const BackupRecordItem({
    required this.id,
    required this.createdAt,
    required this.accountType,
    required this.accountName,
    required this.downloadAccountID,
    required this.fileDir,
    required this.fileName,
    required this.status,
    required this.message,
    required this.description,
  });

  factory BackupRecordItem.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return BackupRecordItem(
      id: i(json['id']),
      createdAt: json['createdAt']?.toString() ?? '',
      accountType: json['accountType']?.toString() ?? '',
      accountName: json['accountName']?.toString() ?? '',
      downloadAccountID: i(json['downloadAccountID']),
      fileDir: json['fileDir']?.toString() ?? '',
      fileName: json['fileName']?.toString() ?? '',
      status: json['status']?.toString() ?? '',
      message: json['message']?.toString() ?? '',
      description: json['description']?.toString() ?? '',
    );
  }
}

class RecycleBinItem {
  final String name;
  final int size;
  final String type;
  final String deleteTime;
  final String rName;
  final String sourcePath;
  final bool isDir;
  final String from;

  const RecycleBinItem({
    required this.name,
    required this.size,
    required this.type,
    required this.deleteTime,
    required this.rName,
    required this.sourcePath,
    required this.isDir,
    required this.from,
  });

  factory RecycleBinItem.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return RecycleBinItem(
      name: json['name']?.toString() ?? '',
      size: i(json['size']),
      type: json['type']?.toString() ?? '',
      deleteTime: json['deleteTime']?.toString() ?? '',
      rName: json['rName']?.toString() ?? '',
      sourcePath: json['sourcePath']?.toString() ?? '',
      isDir: json['isDir'] == true,
      from: json['from']?.toString() ?? '',
    );
  }
}

class HostItem {
  final int id;
  final String name;
  final String addr;
  final int port;
  final String user;
  final String authMode;
  final String password;
  final String privateKey;
  final String passPhrase;
  final bool rememberPassword;
  final String description;

  const HostItem({
    required this.id,
    required this.name,
    required this.addr,
    required this.port,
    required this.user,
    required this.authMode,
    required this.password,
    required this.privateKey,
    required this.passPhrase,
    required this.rememberPassword,
    required this.description,
  });

  factory HostItem.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return HostItem(
      id: i(json['id']),
      name: json['name']?.toString() ?? '',
      addr: json['addr']?.toString() ?? '',
      port: i(json['port']),
      user: json['user']?.toString() ?? '',
      authMode: json['authMode']?.toString() ?? '',
      password: json['password']?.toString() ?? '',
      privateKey: json['privateKey']?.toString() ?? '',
      passPhrase: json['passPhrase']?.toString() ?? '',
      rememberPassword: json['rememberPassword'] == true,
      description: json['description']?.toString() ?? '',
    );
  }
}

class UserAccount {
  final String name;
  final String role;
  final String mfaStatus;
  final String authSource;
  final int apiKeyValidityTime;

  const UserAccount({
    required this.name,
    required this.role,
    required this.mfaStatus,
    required this.authSource,
    required this.apiKeyValidityTime,
  });

  factory UserAccount.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return UserAccount(
      name: json['name']?.toString() ?? '',
      role: json['role']?.toString() ?? '',
      mfaStatus: json['mfaStatus']?.toString() ?? '',
      authSource: json['authSource']?.toString() ?? '',
      apiKeyValidityTime: i(json['apiKeyValidityTime']),
    );
  }
}

class GroupItem {
  final int id;
  final String name;
  final String type;
  final bool isDefault;

  const GroupItem({
    required this.id,
    required this.name,
    required this.type,
    required this.isDefault,
  });

  factory GroupItem.fromJson(Map<String, dynamic> json) {
    return GroupItem(
      id: (json['id'] is num) ? (json['id'] as num).toInt() : 0,
      name: json['name']?.toString() ?? '',
      type: json['type']?.toString() ?? '',
      isDefault: json['isDefault'] == true,
    );
  }
}

class MonitorPoint {
  final DateTime time;
  final double cpu;
  final double memory;
  final double load1;
  final double load5;
  final double load15;
  final double netUp;
  final double netDown;
  final double ioRead;
  final double ioWrite;

  const MonitorPoint({
    required this.time,
    required this.cpu,
    required this.memory,
    required this.load1,
    required this.load5,
    required this.load15,
    required this.netUp,
    required this.netDown,
    required this.ioRead,
    required this.ioWrite,
  });
}

class FirewallBaseData {
  final String name;
  final String backend;
  final bool isActive;
  final bool isInit;
  final String version;
  final String pingStatus;

  const FirewallBaseData({
    required this.name,
    required this.backend,
    required this.isActive,
    required this.isInit,
    required this.version,
    required this.pingStatus,
  });

  factory FirewallBaseData.fromJson(Map<String, dynamic> json) {
    return FirewallBaseData(
      name: json['name']?.toString() ?? '',
      backend: json['backend']?.toString() ?? '',
      isActive: json['isActive'] == true,
      isInit: json['isInit'] == true,
      version: json['version']?.toString() ?? '',
      pingStatus: json['pingStatus']?.toString() ?? '',
    );
  }
}

class FirewallRule {
  final String protocol;
  final String sourceAddress;
  final String destinationPort;
  final String action;
  final String description;
  final bool protected;
  final bool isWhitelist;
  final Map<String, dynamic> rawScope;
  final Map<String, dynamic> rawObserved;
  final String instanceKey;

  const FirewallRule({
    required this.protocol,
    required this.sourceAddress,
    required this.destinationPort,
    required this.action,
    required this.description,
    required this.protected,
    required this.isWhitelist,
    required this.rawScope,
    required this.rawObserved,
    required this.instanceKey,
  });

  bool get isAllow => action == 'accept';

  bool get canDelete =>
      !protected && !isWhitelist && instanceKey.isNotEmpty;

  factory FirewallRule.fromJson(Map<String, dynamic> json) {
    final rule = json['rule'] is Map
        ? Map<String, dynamic>.from(json['rule'] as Map)
        : <String, dynamic>{};
    final observed = json['observed'] is Map
        ? Map<String, dynamic>.from(json['observed'] as Map)
        : <String, dynamic>{};
    final scope = rule['scope'] is Map
        ? Map<String, dynamic>.from(rule['scope'] as Map)
        : <String, dynamic>{};
    var description = rule['description']?.toString() ?? '';
    if (description.isEmpty && observed['rule'] is Map) {
      description =
          (observed['rule'] as Map)['description']?.toString() ?? '';
    }
    return FirewallRule(
      protocol: rule['protocol']?.toString() ?? '',
      sourceAddress: rule['sourceAddress']?.toString() ?? '',
      destinationPort: rule['destinationPort']?.toString() ?? '',
      action: rule['action']?.toString() ?? '',
      description: description,
      protected: observed['protected'] == true,
      isWhitelist: json['isWhitelist'] == true,
      rawScope: scope,
      rawObserved: observed,
      instanceKey: observed['instanceKey']?.toString() ?? '',
    );
  }
}

class DbConnection {
  final int id;
  final String database;
  final String type;
  final String from;
  final String version;
  final String address;

  const DbConnection({
    required this.id,
    required this.database,
    required this.type,
    required this.from,
    required this.version,
    required this.address,
  });

  factory DbConnection.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return DbConnection(
      id: i(json['id']),
      database: json['database']?.toString() ?? '',
      type: json['type']?.toString() ?? '',
      from: json['from']?.toString() ?? '',
      version: json['version']?.toString() ?? '',
      address: json['address']?.toString() ?? '',
    );
  }
}

class DatabaseEntry {
  final int id;
  final String name;
  final String from;
  final String username;
  final String password;
  final String format;
  final String description;
  final bool superUser;

  const DatabaseEntry({
    required this.id,
    required this.name,
    required this.from,
    required this.username,
    required this.password,
    required this.format,
    required this.description,
    required this.superUser,
  });

  factory DatabaseEntry.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return DatabaseEntry(
      id: i(json['id']),
      name: json['name']?.toString() ?? '',
      from: json['from']?.toString() ?? '',
      username: json['username']?.toString() ?? '',
      password: json['password']?.toString() ?? '',
      format: json['format']?.toString() ?? '',
      description: json['description']?.toString() ?? '',
      superUser: json['superUser'] == true,
    );
  }
}

class CronjobItem {
  final int id;
  final String name;
  final String type;
  final String spec;
  final String status;
  final String script;
  final String command;
  final String lastRecordStatus;
  final String lastRecordTime;

  const CronjobItem({
    required this.id,
    required this.name,
    required this.type,
    required this.spec,
    required this.status,
    required this.script,
    required this.command,
    required this.lastRecordStatus,
    required this.lastRecordTime,
  });

  bool get isEnabled => status == 'Enable';

  String get typeLabel {
    switch (type) {
      case 'shell':
        return 'Shell 脚本';
      case 'website':
        return '备份网站';
      case 'database':
        return '备份数据库';
      case 'app':
        return '备份应用';
      case 'url':
        return '访问 URL';
      case 'cutWebsiteLog':
        return '切割日志';
      case 'clean':
        return '清理';
      case 'snapshot':
        return '快照';
      default:
        return type;
    }
  }

  factory CronjobItem.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return CronjobItem(
      id: i(json['id']),
      name: json['name']?.toString() ?? '',
      type: json['type']?.toString() ?? '',
      spec: json['spec']?.toString() ?? '',
      status: json['status']?.toString() ?? '',
      script: json['script']?.toString() ?? '',
      command: json['command']?.toString() ?? '',
      lastRecordStatus: json['lastRecordStatus']?.toString() ?? '',
      lastRecordTime: json['lastRecordTime']?.toString() ?? '',
    );
  }
}

class CronjobRecord {
  final int id;
  final int cronjobId;
  final String startTime;
  final String status;
  final String records;
  final String message;
  final String targetPath;
  final String file;

  const CronjobRecord({
    required this.id,
    required this.cronjobId,
    required this.startTime,
    required this.status,
    required this.records,
    required this.message,
    required this.targetPath,
    required this.file,
  });

  factory CronjobRecord.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return CronjobRecord(
      id: i(json['id']),
      cronjobId: i(json['cronjobID']),
      startTime: json['startTime']?.toString() ?? '',
      status: json['status']?.toString() ?? '',
      records: json['records']?.toString() ?? '',
      message: json['message']?.toString() ?? '',
      targetPath: json['targetPath']?.toString() ?? '',
      file: json['file']?.toString() ?? '',
    );
  }
}

class AppStoreItem {
  final int id;
  final String name;
  final String key;
  final String description;
  final String icon;
  final String type;
  final bool installed;
  final List<String> tags;
  final bool gpuSupport;

  const AppStoreItem({
    required this.id,
    required this.name,
    required this.key,
    required this.description,
    required this.icon,
    required this.type,
    required this.installed,
    required this.tags,
    required this.gpuSupport,
  });

  factory AppStoreItem.fromJson(Map<String, dynamic> json) {
    return AppStoreItem(
      id: (json['id'] is num) ? (json['id'] as num).toInt() : 0,
      name: json['name']?.toString() ?? '',
      key: json['key']?.toString() ?? '',
      description: json['description']?.toString() ?? '',
      icon: json['icon']?.toString() ?? '',
      type: json['type']?.toString() ?? '',
      installed: json['installed'] == true,
      tags: json['tags'] is List
          ? (json['tags'] as List).map((e) => e.toString()).toList()
          : const [],
      gpuSupport: json['gpuSupport'] == true,
    );
  }
}

class AppInstalledItem {
  final int id;
  final String name;
  final String appName;
  final String version;
  final String status;
  final String message;
  final int httpPort;
  final int httpsPort;
  final bool canUpdate;
  final String appKey;

  const AppInstalledItem({
    required this.id,
    required this.name,
    required this.appName,
    required this.version,
    required this.status,
    required this.message,
    required this.httpPort,
    required this.httpsPort,
    required this.canUpdate,
    required this.appKey,
  });

  bool get isRunning => status.toLowerCase() == 'running';

  factory AppInstalledItem.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return AppInstalledItem(
      id: i(json['id']),
      name: json['name']?.toString() ?? '',
      appName: json['appName']?.toString() ?? '',
      version: json['version']?.toString() ?? '',
      status: json['status']?.toString() ?? '',
      message: json['message']?.toString() ?? '',
      httpPort: i(json['httpPort']),
      httpsPort: i(json['httpsPort']),
      canUpdate: json['canUpdate'] == true,
      appKey: json['appKey']?.toString() ?? '',
    );
  }
}

class AppDetailData {
  final int id;
  final int appId;
  final String version;
  final String image;
  final int memoryRequired;
  final String architectures;
  final bool gpuSupport;
  final Map<String, dynamic> params;

  const AppDetailData({
    required this.id,
    required this.appId,
    required this.version,
    required this.image,
    required this.memoryRequired,
    required this.architectures,
    required this.gpuSupport,
    required this.params,
  });

  factory AppDetailData.fromJson(Map<String, dynamic> json) {
    final rawParams = json['params'];
    return AppDetailData(
      id: (json['id'] is num) ? (json['id'] as num).toInt() : 0,
      appId: (json['appId'] is num) ? (json['appId'] as num).toInt() : 0,
      version: json['version']?.toString() ?? '',
      image: json['image']?.toString() ?? '',
      memoryRequired: (json['memoryRequired'] is num)
          ? (json['memoryRequired'] as num).toInt()
          : 0,
      architectures: json['architectures']?.toString() ?? '',
      gpuSupport: json['gpuSupport'] == true,
      params: rawParams is Map ? Map<String, dynamic>.from(rawParams) : {},
    );
  }
}

class FileEntry {
  final String name;
  final String path;
  final bool isDir;
  final int size;
  final String extension;
  final String mode;
  final String modTime;

  const FileEntry({
    required this.name,
    required this.path,
    required this.isDir,
    required this.size,
    required this.extension,
    required this.mode,
    required this.modTime,
  });

  factory FileEntry.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return FileEntry(
      name: json['name']?.toString() ?? '',
      path: json['path']?.toString() ?? '',
      isDir: json['isDir'] == true,
      size: i(json['size']),
      extension: json['extension']?.toString() ?? '',
      mode: json['mode']?.toString() ?? '',
      modTime: json['modTime']?.toString() ?? '',
    );
  }
}

class FileListing {
  final String path;
  final int total;
  final List<FileEntry> items;

  const FileListing({
    required this.path,
    required this.total,
    required this.items,
  });

  factory FileListing.fromJson(Map<String, dynamic> json) {
    final rawItems = json['items'];
    final items = rawItems is List
        ? rawItems
            .whereType<Map>()
            .map((e) => FileEntry.fromJson(Map<String, dynamic>.from(e)))
            .toList()
        : <FileEntry>[];
    int total = (json['itemTotal'] is num)
        ? (json['itemTotal'] as num).toInt()
        : items.length;
    return FileListing(
      path: json['path']?.toString() ?? '',
      total: total,
      items: items,
    );
  }
}

class FileContent {
  final String path;
  final String content;
  final int size;

  const FileContent({
    required this.path,
    required this.content,
    required this.size,
  });

  factory FileContent.fromJson(Map<String, dynamic> json) {
    return FileContent(
      path: json['path']?.toString() ?? '',
      content: json['content']?.toString() ?? '',
      size: (json['size'] is num) ? (json['size'] as num).toInt() : 0,
    );
  }
}

class WebsiteItem {
  final int id;
  final String primaryDomain;
  final String alias;
  final String type;
  final String protocol;
  final String status;
  final String remark;
  final String sitePath;
  final String appName;
  final String runtimeName;
  final String sslStatus;
  final String createdAt;
  final String expireDate;

  const WebsiteItem({
    required this.id,
    required this.primaryDomain,
    required this.alias,
    required this.type,
    required this.protocol,
    required this.status,
    required this.remark,
    required this.sitePath,
    required this.appName,
    required this.runtimeName,
    required this.sslStatus,
    required this.createdAt,
    required this.expireDate,
  });

  bool get isRunning => status == 'running';

  String get typeLabel {
    switch (type) {
      case 'static':
        return '静态';
      case 'proxy':
        return '反向代理';
      case 'runtime':
        return '运行环境';
      case 'stream':
        return 'TCP/UDP';
      default:
        return type;
    }
  }

  factory WebsiteItem.fromJson(Map<String, dynamic> json) {
    String s(dynamic v) => v == null ? '' : v.toString();
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse(s(v)) ?? 0;
    return WebsiteItem(
      id: i(json['id']),
      primaryDomain: s(json['primaryDomain']),
      alias: s(json['alias']),
      type: s(json['type']),
      protocol: s(json['protocol']),
      status: s(json['status']),
      remark: s(json['remark']),
      sitePath: s(json['sitePath']),
      appName: s(json['appName']),
      runtimeName: s(json['runtimeName']),
      sslStatus: s(json['sslStatus']),
      createdAt: s(json['createdAt']),
      expireDate: s(json['expireDate']),
    );
  }
}

class WebsiteLogResult {
  final bool enable;
  final String content;
  final bool end;
  final String path;

  const WebsiteLogResult({
    required this.enable,
    required this.content,
    required this.end,
    required this.path,
  });

  factory WebsiteLogResult.fromJson(Map<String, dynamic> json) {
    return WebsiteLogResult(
      enable: json['enable'] == true,
      content: json['content']?.toString() ?? '',
      end: json['end'] == true,
      path: json['path']?.toString() ?? '',
    );
  }
}

class ImageItem {
  final String id;
  final List<String> tags;
  final int size;
  final String createdAt;
  final bool isUsed;
  final bool isPinned;
  final String description;

  const ImageItem({
    required this.id,
    required this.tags,
    required this.size,
    required this.createdAt,
    required this.isUsed,
    required this.isPinned,
    required this.description,
  });

  String get displayName => tags.isEmpty ? shortId : tags.join(', ');

  String get shortId {
    final raw = id.startsWith('sha256:') ? id.substring(7) : id;
    return raw.length > 12 ? raw.substring(0, 12) : raw;
  }

  factory ImageItem.fromJson(Map<String, dynamic> json) {
    int i(dynamic v) => (v is num) ? v.toInt() : int.tryParse('$v') ?? 0;
    return ImageItem(
      id: json['id']?.toString() ?? '',
      tags: json['tags'] is List
          ? (json['tags'] as List).map((e) => e.toString()).toList()
          : const [],
      size: i(json['size']),
      createdAt: json['createdAt']?.toString() ?? '',
      isUsed: json['isUsed'] == true,
      isPinned: json['isPinned'] == true,
      description: json['description']?.toString() ?? '',
    );
  }
}

class ContainerItem {
  final String name;
  final String containerID;
  final String imageName;
  final String state;
  final String createTime;
  final String runTime;
  final List<String> ports;
  final List<String> network;
  final bool isFromApp;
  final bool isFromCompose;

  const ContainerItem({
    required this.name,
    required this.containerID,
    required this.imageName,
    required this.state,
    required this.createTime,
    required this.runTime,
    required this.ports,
    required this.network,
    required this.isFromApp,
    required this.isFromCompose,
  });

  bool get isRunning => state == 'running';

  factory ContainerItem.fromJson(Map<String, dynamic> json) {
    List<String> strList(dynamic v) =>
        v is List ? v.map((e) => e.toString()).toList() : <String>[];
    return ContainerItem(
      name: json['name']?.toString() ?? '',
      containerID: json['containerID']?.toString() ?? '',
      imageName: json['imageName']?.toString() ?? '',
      state: json['state']?.toString() ?? '',
      createTime: json['createTime']?.toString() ?? '',
      runTime: json['runTime']?.toString() ?? '',
      ports: strList(json['ports']),
      network: strList(json['network']),
      isFromApp: json['isFromApp'] == true,
      isFromCompose: json['isFromCompose'] == true,
    );
  }
}
