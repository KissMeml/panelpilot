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
