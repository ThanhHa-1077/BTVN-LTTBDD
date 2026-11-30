// UTH SmartTasks - toàn bộ code trong 1 file main.dart
// Kiến trúc MVVM: Model -> Service/Repository -> ViewModel -> View
// Cần thêm package:  flutter pub add provider http

import 'dart:async';
import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import 'package:provider/provider.dart';

// ======================================================================
// ĐIỂM VÀO ỨNG DỤNG
// ======================================================================

void main() {
  runApp(const SmartTasksApp());
}

class SmartTasksApp extends StatelessWidget {
  const SmartTasksApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        ChangeNotifierProvider(create: (_) => ThemeViewModel()),
        ChangeNotifierProvider(create: (_) => TaskViewModel()..load()),
        ChangeNotifierProvider(create: (_) => NotificationViewModel()),
      ],
      child: Consumer<ThemeViewModel>(
        builder: (context, theme, _) => MaterialApp(
          title: 'UTH SmartTasks',
          debugShowCheckedModeBanner: false,
          themeMode: theme.mode,
          theme: AppTheme.light,
          darkTheme: AppTheme.dark,
          home: const MainShell(),
        ),
      ),
    );
  }
}

// ======================================================================
// CẤU HÌNH API
// ======================================================================

/// Cấu hình API mock của UTH SmartTasks.
/// Lấy Base URL và token ở mục "Open in API reference" / "Doc API" trên trang prototype.
const String kApiBaseUrl = 'https://share.tryapps.store';
const String kApiToken = 'DAN_MOCK_API_TOKEN_VAO_DAY';

/// Dữ liệu mẫu của server luôn có ngày cố định (20/10/2026).
/// Bật cờ này để dời ngày về "hôm nay" cho màn Trang chủ có dữ liệu như prototype.
const bool kRebaseSampleDates = true;

// ======================================================================
// HÀM TIỆN ÍCH (ngày giờ)
// ======================================================================

String two(int n) => n.toString().padLeft(2, '0');

DateTime dateOnly(DateTime d) => DateTime(d.year, d.month, d.day);

DateTime addDays(DateTime d, int n) => DateTime(d.year, d.month, d.day + n);

/// Số ngày từ [from] đến [to] (dùng UTC để không bị lệch giờ mùa hè).
int daysBetween(DateTime from, DateTime to) =>
    DateTime.utc(to.year, to.month, to.day)
        .difference(DateTime.utc(from.year, from.month, from.day))
        .inDays;

bool isSameDay(DateTime a, DateTime b) =>
    a.year == b.year && a.month == b.month && a.day == b.day;

String isoDate(DateTime d) => '${d.year}-${two(d.month)}-${two(d.day)}';

const _weekdays = [
  'Thứ Hai',
  'Thứ Ba',
  'Thứ Tư',
  'Thứ Năm',
  'Thứ Sáu',
  'Thứ Bảy',
  'Chủ nhật',
];

/// Ví dụ: "Thứ Ba, 20 tháng 10"
String headerDate(DateTime d) => '${_weekdays[d.weekday - 1]}, ${d.day} tháng ${d.month}';

/// "Hôm nay" / "Ngày mai" / "Tuần này" / "dd/MM"
String dayLabel(DateTime d) {
  final diff = daysBetween(DateTime.now(), d);
  if (diff == 0) return 'Hôm nay';
  if (diff == 1) return 'Ngày mai';
  if (diff > 1 && diff <= 7) return 'Tuần này';
  return '${two(d.day)}/${two(d.month)}';
}

// ======================================================================
// GIAO DIỆN (màu sắc, theme)
// ======================================================================

/// Bảng màu theo prototype UTH Todo (sáng + tối).
class AppPalette {
  const AppPalette._({
    required this.bg,
    required this.card,
    required this.text,
    required this.subText,
    required this.border,
    required this.primary,
    required this.studyBg,
    required this.studyFg,
    required this.lifeBg,
    required this.lifeFg,
    required this.danger,
    required this.success,
  });

  final Color bg;
  final Color card;
  final Color text;
  final Color subText;
  final Color border;
  final Color primary;
  final Color studyBg;
  final Color studyFg;
  final Color lifeBg;
  final Color lifeFg;
  final Color danger;
  final Color success;

  static const light = AppPalette._(
    bg: Color(0xFFF3F4F8),
    card: Color(0xFFFFFFFF),
    text: Color(0xFF14172B),
    subText: Color(0xFF6B7280),
    border: Color(0xFFD9DCE6),
    primary: Color(0xFF3355E6),
    studyBg: Color(0xFFE6ECFF),
    studyFg: Color(0xFF3355E6),
    lifeBg: Color(0xFFFFEBD9),
    lifeFg: Color(0xFFD9701A),
    danger: Color(0xFFE5484D),
    success: Color(0xFF22C55E),
  );

  static const dark = AppPalette._(
    bg: Color(0xFF0F1220),
    card: Color(0xFF1A1E33),
    text: Color(0xFFF1F3FA),
    subText: Color(0xFF9AA1B5),
    border: Color(0xFF353B57),
    primary: Color(0xFF5B7BFF),
    studyBg: Color(0xFF26305C),
    studyFg: Color(0xFF9DB1FF),
    lifeBg: Color(0xFF4A3220),
    lifeFg: Color(0xFFFFB066),
    danger: Color(0xFFFF6B70),
    success: Color(0xFF34D27B),
  );

  static AppPalette of(BuildContext context) =>
      Theme.of(context).brightness == Brightness.dark ? dark : light;
}

class AppTheme {
  static ThemeData get light => _build(AppPalette.light, Brightness.light);
  static ThemeData get dark => _build(AppPalette.dark, Brightness.dark);

  static ThemeData _build(AppPalette p, Brightness b) {
    return ThemeData(
      useMaterial3: true,
      brightness: b,
      scaffoldBackgroundColor: p.bg,
      colorScheme: ColorScheme.fromSeed(seedColor: p.primary, brightness: b)
          .copyWith(primary: p.primary, surface: p.card),
      textTheme: ThemeData(brightness: b).textTheme.apply(
            bodyColor: p.text,
            displayColor: p.text,
          ),
      dividerColor: p.border,
      filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
          backgroundColor: p.primary,
          foregroundColor: Colors.white,
          disabledBackgroundColor: p.border,
          disabledForegroundColor: p.subText,
          minimumSize: const Size.fromHeight(52),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
          textStyle: const TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
        ),
      ),
      floatingActionButtonTheme: FloatingActionButtonThemeData(
        backgroundColor: p.primary,
        foregroundColor: Colors.white,
        shape: const CircleBorder(),
      ),
    );
  }
}

// ======================================================================
// MODEL: Task, SubTask + dữ liệu mẫu
// ======================================================================

enum TaskCategory { study, life }

enum TaskPriority { low, medium, high }

extension TaskCategoryX on TaskCategory {
  String get label => this == TaskCategory.study ? 'Học tập' : 'Cuộc sống';
}

extension TaskPriorityX on TaskPriority {
  String get label => switch (this) {
        TaskPriority.low => 'Thấp',
        TaskPriority.medium => 'Vừa',
        TaskPriority.high => 'Cao',
      };

  String get longLabel => 'Ưu tiên ${label.toLowerCase()}';
}

class SubTask {
  const SubTask({required this.title, this.done = false});

  final String title;
  final bool done;

  SubTask copyWith({String? title, bool? done}) =>
      SubTask(title: title ?? this.title, done: done ?? this.done);

  factory SubTask.fromJson(Map<String, dynamic> json) => SubTask(
        title: (json['title'] ?? json['name'] ?? '').toString(),
        done: json['done'] == true,
      );

  Map<String, dynamic> toJson() => {'title': title, 'done': done};
}

class Task {
  const Task({
    required this.id,
    required this.title,
    this.note = '',
    this.category = TaskCategory.study,
    required this.date,
    this.time = '09:00',
    this.priority = TaskPriority.medium,
    this.remind = true,
    this.done = false,
    this.subtasks = const [],
  });

  final int id;
  final String title;
  final String note;
  final TaskCategory category;
  final DateTime date;
  final String time; // "HH:mm"
  final TaskPriority priority;
  final bool remind;
  final bool done;
  final List<SubTask> subtasks;

  int get subtasksDone => subtasks.where((s) => s.done).length;

  Task copyWith({
    int? id,
    String? title,
    String? note,
    TaskCategory? category,
    DateTime? date,
    String? time,
    TaskPriority? priority,
    bool? remind,
    bool? done,
    List<SubTask>? subtasks,
  }) {
    return Task(
      id: id ?? this.id,
      title: title ?? this.title,
      note: note ?? this.note,
      category: category ?? this.category,
      date: date ?? this.date,
      time: time ?? this.time,
      priority: priority ?? this.priority,
      remind: remind ?? this.remind,
      done: done ?? this.done,
      subtasks: subtasks ?? this.subtasks,
    );
  }

  factory Task.fromJson(Map<String, dynamic> json) {
    final rawSubs = json['subtasks'];
    return Task(
      id: (json['id'] as num?)?.toInt() ?? 0,
      title: (json['title'] ?? '').toString(),
      note: (json['note'] ?? '').toString(),
      category:
          json['category'] == 'study' ? TaskCategory.study : TaskCategory.life,
      date: dateOnly(
          DateTime.tryParse((json['date'] ?? '').toString()) ?? DateTime.now()),
      time: (json['time'] ?? '09:00').toString(),
      priority: switch (json['priority']) {
        'high' => TaskPriority.high,
        'low' => TaskPriority.low,
        _ => TaskPriority.medium,
      },
      remind: json['remind'] == true,
      done: json['done'] == true,
      subtasks: rawSubs is List
          ? rawSubs
              .whereType<Map>()
              .map((e) => SubTask.fromJson(Map<String, dynamic>.from(e)))
              .toList()
          : const [],
    );
  }

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'note': note,
        'category': category.name,
        'date': isoDate(date),
        'time': time,
        'priority': priority.name,
        'remind': remind,
        'done': done,
        'subtasks': subtasks.map((s) => s.toJson()).toList(),
      };
}

/// Dữ liệu mẫu dùng khi chưa gọi được API (giống prototype).
class SampleData {
  static List<Task> tasks() {
    final today = dateOnly(DateTime.now());
    return [
      Task(
        id: 1,
        title: 'Nộp bài tập Lập trình di động',
        note: 'Nộp file .zip lên hệ thống của trường. Nhớ kèm ảnh chụp màn hình app.',
        category: TaskCategory.study,
        date: today,
        time: '09:00',
        priority: TaskPriority.high,
        done: true,
        subtasks: const [
          SubTask(title: 'Hoàn thiện màn hình đăng nhập', done: true),
          SubTask(title: 'Chụp ảnh màn hình app', done: true),
          SubTask(title: 'Nén file và nộp bài', done: true),
        ],
      ),
      Task(
        id: 2,
        title: 'Ôn chương 3 – Cấu trúc dữ liệu',
        note: 'Tập trung phần cây nhị phân và bảng băm.',
        category: TaskCategory.study,
        date: today,
        time: '14:00',
        subtasks: const [
          SubTask(title: 'Đọc lại slide bài giảng', done: true),
          SubTask(title: 'Làm 10 bài tập cuối chương'),
        ],
      ),
      Task(
        id: 3,
        title: 'Đi chợ mua đồ cho tuần',
        category: TaskCategory.life,
        date: today,
        time: '17:30',
        remind: false,
      ),
      Task(
        id: 4,
        title: 'Tập thể dục 30 phút',
        category: TaskCategory.life,
        date: today,
        time: '06:30',
        done: true,
      ),
      Task(
        id: 5,
        title: 'Gọi điện về nhà',
        category: TaskCategory.life,
        date: addDays(today, 1),
        time: '21:00',
        priority: TaskPriority.low,
        remind: false,
      ),
      Task(
        id: 6,
        title: 'Họp nhóm đồ án',
        category: TaskCategory.study,
        date: addDays(today, 3),
        time: '20:00',
        priority: TaskPriority.high,
      ),
    ];
  }
}

// ======================================================================
// SERVICE: gọi HTTP tới API mock
// ======================================================================

class ApiException implements Exception {
  ApiException(this.message);
  final String message;

  @override
  String toString() => message;
}

/// Tầng gọi HTTP – chỉ biết URL, header, JSON. Không biết gì về UI.
///   GET    /mock/teach/tasks        – danh sách (Trang chủ, Danh sách)
///   GET    /mock/teach/tasks/{id}   – chi tiết
///   POST   /mock/teach/tasks        – thêm mới
///   PATCH  /mock/teach/tasks/{id}   – sửa / đánh dấu xong
///   DELETE /mock/teach/tasks/{id}   – xóa
class TaskApi {
  TaskApi({http.Client? client}) : _client = client ?? http.Client();

  final http.Client _client;
  static const _timeout = Duration(seconds: 10);

  Uri _uri([String path = '']) => Uri.parse('$kApiBaseUrl/mock/teach/tasks$path');

  Map<String, String> get _headers => {
        'Authorization': 'Bearer $kApiToken',
        'Accept': 'application/json',
        'Content-Type': 'application/json',
      };

  dynamic _decode(http.Response res) {
    if (res.statusCode < 200 || res.statusCode >= 300) {
      throw ApiException('Server trả về lỗi ${res.statusCode}');
    }
    if (res.body.isEmpty) return null;
    return jsonDecode(utf8.decode(res.bodyBytes));
  }

  Future<List<Task>> fetchTasks() async {
    final res = await _client.get(_uri(), headers: _headers).timeout(_timeout);
    final data = _decode(res);
    if (data is! List) {
      throw ApiException('Dữ liệu trả về không phải danh sách');
    }
    return data
        .whereType<Map>()
        .map((e) => Task.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  Future<Task> fetchTask(int id) async {
    final res = await _client.get(_uri('/$id'), headers: _headers).timeout(_timeout);
    final data = _decode(res);
    if (data is! Map) {
      throw ApiException('Dữ liệu chi tiết không đúng định dạng');
    }
    return Task.fromJson(Map<String, dynamic>.from(data));
  }

  Future<void> createTask(Task task) async {
    final res = await _client
        .post(_uri(), headers: _headers, body: jsonEncode(task.toJson()))
        .timeout(_timeout);
    _decode(res);
  }

  Future<void> patchTask(int id, Map<String, dynamic> body) async {
    final res = await _client
        .patch(_uri('/$id'), headers: _headers, body: jsonEncode(body))
        .timeout(_timeout);
    _decode(res);
  }

  Future<void> deleteTask(int id) async {
    final res = await _client.delete(_uri('/$id'), headers: _headers).timeout(_timeout);
    _decode(res);
  }
}

// ======================================================================
// REPOSITORY
// ======================================================================

/// Repository: nơi ViewModel lấy dữ liệu. Che giấu việc dữ liệu đến từ API.
class TaskRepository {
  TaskRepository({TaskApi? api}) : _api = api ?? TaskApi();

  final TaskApi _api;
  int _dayShift = 0;

  Future<List<Task>> fetchTasks() async {
    final list = await _api.fetchTasks();
    if (kRebaseSampleDates && list.isNotEmpty) {
      final earliest =
          list.map((t) => t.date).reduce((a, b) => a.isBefore(b) ? a : b);
      _dayShift = daysBetween(earliest, DateTime.now());
    }
    return list.map(_shift).toList();
  }

  Future<Task> fetchTask(int id) async => _shift(await _api.fetchTask(id));

  Future<void> create(Task task) => _api.createTask(task);

  Future<void> patch(int id, Map<String, dynamic> body) => _api.patchTask(id, body);

  Future<void> delete(int id) => _api.deleteTask(id);

  Task _shift(Task t) =>
      _dayShift == 0 ? t : t.copyWith(date: addDays(t.date, _dayShift));
}

// ======================================================================
// VIEWMODEL: Trang chủ / Danh sách / Chi tiết
// ======================================================================

/// ViewModel dùng chung cho Trang chủ, Danh sách và Chi tiết.
/// View chỉ đọc state từ đây và gọi hàm; không tự gọi API.
class TaskViewModel extends ChangeNotifier {
  TaskViewModel({TaskRepository? repository})
      : _repo = repository ?? TaskRepository();

  final TaskRepository _repo;

  List<Task> _tasks = [];
  bool _loading = false;
  String? _error;
  TaskCategory? _filter; // null = Tất cả
  String _query = '';

  // ---------- state cho View ----------
  bool get isLoading => _loading;
  bool get hasData => _tasks.isNotEmpty;
  String? get error => _error;
  TaskCategory? get filter => _filter;

  int get pendingCount => _tasks.where((t) => !t.done).length;

  int pendingByCategory(TaskCategory c) =>
      _tasks.where((t) => !t.done && t.category == c).length;

  List<Task> get _visible {
    final q = _query.trim().toLowerCase();
    return _tasks
        .where((t) =>
            (_filter == null || t.category == _filter) &&
            (q.isEmpty || t.title.toLowerCase().contains(q)))
        .toList()
      ..sort(_byDateTime);
  }

  List<Task> get pendingTasks => _visible.where((t) => !t.done).toList();
  List<Task> get doneTasks => _visible.where((t) => t.done).toList();

  List<Task> get todayTasks {
    final now = DateTime.now();
    return _tasks.where((t) => isSameDay(t.date, now)).toList()..sort(_byDateTime);
  }

  int get todayTotal => todayTasks.length;
  int get todayDone => todayTasks.where((t) => t.done).length;
  double get progress => todayTotal == 0 ? 0 : todayDone / todayTotal;

  Task? byId(int id) {
    for (final t in _tasks) {
      if (t.id == id) return t;
    }
    return null;
  }

  // ---------- bộ lọc ----------
  void setFilter(TaskCategory? c) {
    _filter = c;
    notifyListeners();
  }

  void setQuery(String q) {
    _query = q;
    notifyListeners();
  }

  void clearError() {
    _error = null;
    notifyListeners();
  }

  // ---------- gọi API ----------
  Future<void> load() async {
    _loading = true;
    _error = null;
    notifyListeners();
    try {
      _tasks = await _repo.fetchTasks();
    } catch (e) {
      _error = '${_describe(e)} Đang dùng dữ liệu đã có / dữ liệu mẫu.';
      if (_tasks.isEmpty) _tasks = SampleData.tasks();
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  /// GET /tasks/{id} khi mở màn Chi tiết.
  /// Mock server luôn trả cùng 1 mẫu, nên chỉ nhận khi đúng id.
  Future<void> refreshDetail(int id) async {
    try {
      final remote = await _repo.fetchTask(id);
      if (remote.id != id) return;
      final i = _indexOf(id);
      if (i >= 0) {
        _tasks[i] = remote;
        notifyListeners();
      }
    } catch (_) {
      // Không gọi được thì cứ dùng dữ liệu đang có trên máy.
    }
  }

  Future<Task> addTask(Task draft) async {
    final id = _tasks.fold<int>(0, (m, t) => t.id > m ? t.id : m) + 1;
    final task = draft.copyWith(id: id);
    _tasks.add(task);
    notifyListeners();
    await _sync(() => _repo.create(task));
    return task;
  }

  Future<void> update(Task task) async {
    final i = _indexOf(task.id);
    if (i < 0) return;
    _tasks[i] = task;
    notifyListeners();
    await _sync(() => _repo.patch(task.id, task.toJson()));
  }

  Future<void> toggleDone(int id) async {
    final i = _indexOf(id);
    if (i < 0) return;
    final updated = _tasks[i].copyWith(done: !_tasks[i].done);
    _tasks[i] = updated;
    notifyListeners();
    await _sync(() => _repo.patch(id, {'done': updated.done}));
  }

  Future<void> delete(int id) async {
    _tasks.removeWhere((t) => t.id == id);
    notifyListeners();
    await _sync(() => _repo.delete(id));
  }

  // ---------- việc nhỏ ----------
  Future<void> toggleSubtask(int id, int index) {
    final t = byId(id);
    if (t == null || index < 0 || index >= t.subtasks.length) return Future.value();
    final subs = [...t.subtasks];
    subs[index] = subs[index].copyWith(done: !subs[index].done);
    return _replaceSubtasks(id, subs);
  }

  Future<void> addSubtask(int id, String title) {
    final t = byId(id);
    final name = title.trim();
    if (t == null || name.isEmpty) return Future.value();
    return _replaceSubtasks(id, [...t.subtasks, SubTask(title: name)]);
  }

  Future<void> renameSubtask(int id, int index, String title) {
    final t = byId(id);
    final name = title.trim();
    if (t == null || name.isEmpty || index < 0 || index >= t.subtasks.length) {
      return Future.value();
    }
    final subs = [...t.subtasks];
    subs[index] = subs[index].copyWith(title: name);
    return _replaceSubtasks(id, subs);
  }

  Future<void> removeSubtask(int id, int index) {
    final t = byId(id);
    if (t == null || index < 0 || index >= t.subtasks.length) return Future.value();
    final subs = [...t.subtasks]..removeAt(index);
    return _replaceSubtasks(id, subs);
  }

  void resetSample() {
    _tasks = SampleData.tasks();
    _error = null;
    _filter = null;
    _query = '';
    notifyListeners();
  }

  // ---------- nội bộ ----------
  Future<void> _replaceSubtasks(int id, List<SubTask> subs) async {
    final i = _indexOf(id);
    if (i < 0) return;
    _tasks[i] = _tasks[i].copyWith(subtasks: subs);
    notifyListeners();
    await _sync(
        () => _repo.patch(id, {'subtasks': subs.map((s) => s.toJson()).toList()}));
  }

  /// Cập nhật giao diện trước (optimistic), rồi mới đồng bộ lên server.
  Future<void> _sync(Future<void> Function() call) async {
    try {
      await call();
    } catch (e) {
      _error = '${_describe(e)} Thay đổi mới chỉ lưu trên máy.';
      notifyListeners();
    }
  }

  String _describe(Object e) =>
      e is ApiException ? '${e.message}.' : 'Không kết nối được tới API.';

  int _indexOf(int id) => _tasks.indexWhere((t) => t.id == id);

  static int _byDateTime(Task a, Task b) {
    final c = a.date.compareTo(b.date);
    return c != 0 ? c : a.time.compareTo(b.time);
  }
}

// ======================================================================
// VIEWMODEL: form Thêm mới / Sửa
// ======================================================================

enum DayOption { today, tomorrow, week }

/// ViewModel của form Thêm mới / Sửa việc (MVVM).
/// View chỉ hiển thị state và gọi setter; việc kiểm tra hợp lệ nằm ở đây.
class AddTaskViewModel extends ChangeNotifier {
  AddTaskViewModel()
      : _original = null,
        _date = dateOnly(DateTime.now());

  AddTaskViewModel.edit(Task task)
      : _original = task,
        title = task.title,
        note = task.note,
        category = task.category,
        _date = task.date,
        time = task.time,
        remind = task.remind,
        priority = task.priority;

  final Task? _original;
  DateTime _date;

  String title = '';
  String note = '';
  TaskCategory category = TaskCategory.study;
  String time = '19:00';
  bool remind = true;
  TaskPriority priority = TaskPriority.medium;

  bool get isEditing => _original != null;
  bool get canSave => title.trim().isNotEmpty;

  DayOption? get dayOption {
    final diff = daysBetween(DateTime.now(), _date);
    return switch (diff) {
      0 => DayOption.today,
      1 => DayOption.tomorrow,
      3 => DayOption.week,
      _ => null,
    };
  }

  void setTitle(String v) {
    title = v;
    notifyListeners();
  }

  void setNote(String v) => note = v;

  void setCategory(TaskCategory c) {
    category = c;
    notifyListeners();
  }

  void setDay(DayOption option) {
    final today = dateOnly(DateTime.now());
    _date = switch (option) {
      DayOption.today => today,
      DayOption.tomorrow => addDays(today, 1),
      DayOption.week => addDays(today, 3),
    };
    notifyListeners();
  }

  void setTime(String v) {
    time = v;
    notifyListeners();
  }

  void setRemind(bool v) {
    remind = v;
    notifyListeners();
  }

  void setPriority(TaskPriority p) {
    priority = p;
    notifyListeners();
  }

  Task buildTask() => Task(
        id: _original?.id ?? 0,
        title: title.trim(),
        note: note.trim(),
        category: category,
        date: _date,
        time: time,
        priority: priority,
        remind: remind,
        done: _original?.done ?? false,
        subtasks: _original?.subtasks ?? const [],
      );
}

// ======================================================================
// VIEWMODEL: Thông báo (10 giây -> rỗng)
// ======================================================================

enum NotiType { dueSoon, overdue, success, reminder }

class AppNotification {
  const AppNotification({
    required this.type,
    required this.title,
    required this.body,
    required this.time,
    this.unread = false,
  });

  final NotiType type;
  final String title;
  final String body;
  final String time;
  final bool unread;

  AppNotification copyWith({bool? unread}) => AppNotification(
        type: type,
        title: title,
        body: body,
        time: time,
        unread: unread ?? this.unread,
      );
}

/// Thực hành MVVM: ViewModel giữ danh sách thông báo,
/// sau [clearAfter] (10 giây) danh sách về rỗng -> View hiện emptyView.
class NotificationViewModel extends ChangeNotifier {
  NotificationViewModel({this.clearAfter = const Duration(seconds: 10)}) {
    _seed();
  }

  final Duration clearAfter;
  List<AppNotification> _items = [];
  Timer? _timer;

  List<AppNotification> get items => List.unmodifiable(_items);
  bool get isEmpty => _items.isEmpty;
  int get unreadCount => _items.where((n) => n.unread).length;

  void _seed() {
    _items = const [
      AppNotification(
        type: NotiType.dueSoon,
        title: 'Sắp đến hạn',
        body: 'Ôn chương 3 – Cấu trúc dữ liệu lúc 14:00.',
        time: '13:45',
        unread: true,
      ),
      AppNotification(
        type: NotiType.overdue,
        title: 'Đã quá hạn',
        body: 'Bài đọc tham khảo môn Mạng máy tính chưa xong.',
        time: '10:10',
        unread: true,
      ),
      AppNotification(
        type: NotiType.success,
        title: 'Làm tốt lắm!',
        body: 'Bạn đã xong 2 việc trong sáng nay.',
        time: '11:30',
      ),
      AppNotification(
        type: NotiType.reminder,
        title: 'Nhắc việc',
        body: 'Họp nhóm đồ án trong tuần này.',
        time: 'Hôm qua',
      ),
    ];
    _timer?.cancel();
    _timer = Timer(clearAfter, () {
      _items = [];
      notifyListeners();
    });
  }

  void markAllRead() {
    _items = _items.map((n) => n.copyWith(unread: false)).toList();
    notifyListeners();
  }

  /// Nạp lại 4 thông báo mẫu và đếm lại 10 giây.
  void reset() {
    _seed();
    notifyListeners();
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }
}

// ======================================================================
// VIEWMODEL: Giao diện sáng / tối
// ======================================================================

class ThemeViewModel extends ChangeNotifier {
  bool _dark = false;

  bool get isDark => _dark;
  ThemeMode get mode => _dark ? ThemeMode.dark : ThemeMode.light;

  void setDark(bool value) {
    _dark = value;
    notifyListeners();
  }
}

// ======================================================================
// WIDGET DÙNG CHUNG
// ======================================================================

/// Thẻ nền trắng bo góc dùng khắp app. Đặt trong ListView/Column kéo giãn.
class AppCard extends StatelessWidget {
  const AppCard({
    super.key,
    required this.child,
    this.padding = const EdgeInsets.all(16),
  });

  final Widget child;
  final EdgeInsetsGeometry padding;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Material(
      color: p.card,
      borderRadius: BorderRadius.circular(16),
      clipBehavior: Clip.antiAlias,
      child: Padding(padding: padding, child: child),
    );
  }
}

class CategoryTag extends StatelessWidget {
  const CategoryTag(this.category, {super.key});

  final TaskCategory category;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final study = category == TaskCategory.study;
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
      decoration: BoxDecoration(
        color: study ? p.studyBg : p.lifeBg,
        borderRadius: BorderRadius.circular(6),
      ),
      child: Text(
        category.label,
        style: TextStyle(
          fontSize: 11,
          fontWeight: FontWeight.w600,
          color: study ? p.studyFg : p.lifeFg,
        ),
      ),
    );
  }
}

class RoundCheck extends StatelessWidget {
  const RoundCheck({super.key, required this.done, required this.onTap});

  final bool done;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return GestureDetector(
      onTap: onTap,
      behavior: HitTestBehavior.opaque,
      child: Padding(
        padding: const EdgeInsets.all(4),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 150),
          width: 24,
          height: 24,
          decoration: BoxDecoration(
            shape: BoxShape.circle,
            color: done ? p.primary : Colors.transparent,
            border: Border.all(color: done ? p.primary : p.border, width: 1.6),
          ),
          child: done
              ? const Icon(Icons.check_rounded, size: 16, color: Colors.white)
              : null,
        ),
      ),
    );
  }
}

class TaskTile extends StatelessWidget {
  const TaskTile({
    super.key,
    required this.task,
    required this.onTap,
    required this.onToggle,
    this.showDay = false,
    this.compactWhenDone = false,
  });

  final Task task;
  final VoidCallback onTap;
  final VoidCallback onToggle;

  /// true: "Hôm nay, 14:00" – false: chỉ "14:00".
  final bool showDay;

  /// true: việc đã xong chỉ hiện tiêu đề gạch ngang.
  final bool compactWhenDone;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final meta = showDay ? '${dayLabel(task.date)}, ${task.time}' : task.time;
    final overdue = !task.done && daysBetween(DateTime.now(), task.date) < 0;
    final showMeta = !(task.done && compactWhenDone);

    return Material(
      color: p.card,
      borderRadius: BorderRadius.circular(16),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.fromLTRB(10, 10, 12, 10),
          child: Row(
            children: [
              RoundCheck(done: task.done, onTap: onToggle),
              const SizedBox(width: 8),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      task.title,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: TextStyle(
                        fontSize: 15,
                        fontWeight: FontWeight.w600,
                        color: task.done ? p.subText : p.text,
                        decoration: task.done ? TextDecoration.lineThrough : null,
                      ),
                    ),
                    if (showMeta) ...[
                      const SizedBox(height: 5),
                      Row(
                        children: [
                          CategoryTag(task.category),
                          const SizedBox(width: 8),
                          Flexible(
                            child: Text(
                              meta,
                              overflow: TextOverflow.ellipsis,
                              style: TextStyle(
                                fontSize: 12,
                                color: overdue ? p.danger : p.subText,
                              ),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ],
                ),
              ),
              if (task.priority == TaskPriority.high && !task.done)
                Container(
                  margin: const EdgeInsets.only(right: 6),
                  padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
                  decoration: BoxDecoration(
                    color: p.danger.withAlpha(30),
                    borderRadius: BorderRadius.circular(8),
                  ),
                  child: Text(
                    'Gấp',
                    style: TextStyle(
                      fontSize: 11,
                      fontWeight: FontWeight.w700,
                      color: p.danger,
                    ),
                  ),
                ),
              Icon(Icons.chevron_right_rounded, color: p.subText, size: 20),
            ],
          ),
        ),
      ),
    );
  }
}

class ErrorBanner extends StatelessWidget {
  const ErrorBanner({
    super.key,
    required this.message,
    required this.onRetry,
    required this.onClose,
  });

  final String message;
  final VoidCallback onRetry;
  final VoidCallback onClose;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Container(
      margin: const EdgeInsets.only(bottom: 12),
      padding: const EdgeInsets.fromLTRB(12, 8, 4, 8),
      decoration: BoxDecoration(
        color: p.danger.withAlpha(26),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Row(
        children: [
          Icon(Icons.cloud_off_rounded, color: p.danger, size: 20),
          const SizedBox(width: 10),
          Expanded(
            child: Text(message, style: TextStyle(fontSize: 12.5, color: p.text)),
          ),
          TextButton(onPressed: onRetry, child: const Text('Thử lại')),
          IconButton(
            onPressed: onClose,
            icon: Icon(Icons.close_rounded, size: 18, color: p.subText),
            visualDensity: VisualDensity.compact,
          ),
        ],
      ),
    );
  }
}

// ======================================================================
// VIEW: điều hướng
// ======================================================================

void openTaskDetail(BuildContext context, int taskId) {
  Navigator.of(context).push(
    MaterialPageRoute(builder: (_) => TaskDetailView(taskId: taskId)),
  );
}

void openAddTask(BuildContext context) {
  Navigator.of(context).push(
    MaterialPageRoute(builder: (_) => const AddTaskView(), fullscreenDialog: true),
  );
}

void openEditTask(BuildContext context, Task task) {
  Navigator.of(context).push(
    MaterialPageRoute(builder: (_) => AddTaskView(task: task), fullscreenDialog: true),
  );
}

// ======================================================================
// VIEW: Trang chủ
// ======================================================================

/// Flow Trang chủ: tiến độ hôm nay + việc hôm nay (GET /mock/teach/tasks).
class HomeView extends StatelessWidget {
  const HomeView({
    super.key,
    required this.onSeeAll,
    required this.onOpenNotifications,
  });

  final VoidCallback onSeeAll;
  final VoidCallback onOpenNotifications;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final vm = context.watch<TaskViewModel>();
    final unread = context.select<NotificationViewModel, int>((n) => n.unreadCount);
    final today = vm.todayTasks;

    return SafeArea(
      bottom: false,
      child: RefreshIndicator(
        onRefresh: vm.load,
        child: ListView(
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.fromLTRB(20, 12, 20, 24),
          children: [
            Row(
              children: [
                Container(
                  width: 44,
                  height: 44,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: p.primary.withAlpha(30),
                  ),
                  child: Icon(Icons.person_rounded, color: p.primary),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        headerDate(DateTime.now()),
                        style: TextStyle(fontSize: 12.5, color: p.subText),
                      ),
                      const Text(
                        'Chào bạn!',
                        style: TextStyle(fontSize: 22, fontWeight: FontWeight.w800),
                      ),
                    ],
                  ),
                ),
                InkWell(
                  onTap: onOpenNotifications,
                  customBorder: const CircleBorder(),
                  child: Container(
                    width: 44,
                    height: 44,
                    decoration: BoxDecoration(shape: BoxShape.circle, color: p.card),
                    child: Stack(
                      alignment: Alignment.center,
                      children: [
                        Icon(Icons.notifications_none_rounded, color: p.text),
                        if (unread > 0)
                          Positioned(
                            top: 11,
                            right: 12,
                            child: Container(
                              width: 9,
                              height: 9,
                              decoration: BoxDecoration(
                                color: p.danger,
                                shape: BoxShape.circle,
                              ),
                            ),
                          ),
                      ],
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 16),
            if (vm.error != null)
              ErrorBanner(message: vm.error!, onRetry: vm.load, onClose: vm.clearError),
            _ProgressCard(done: vm.todayDone, total: vm.todayTotal, progress: vm.progress),
            const SizedBox(height: 14),
            Row(
              children: [
                Expanded(
                  child: _CategoryCard(
                    icon: Icons.school_outlined,
                    iconBg: p.studyBg,
                    iconFg: p.studyFg,
                    title: TaskCategory.study.label,
                    count: vm.pendingByCategory(TaskCategory.study),
                    onTap: () {
                      vm.setFilter(TaskCategory.study);
                      onSeeAll();
                    },
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: _CategoryCard(
                    icon: Icons.home_outlined,
                    iconBg: p.lifeBg,
                    iconFg: p.lifeFg,
                    title: TaskCategory.life.label,
                    count: vm.pendingByCategory(TaskCategory.life),
                    onTap: () {
                      vm.setFilter(TaskCategory.life);
                      onSeeAll();
                    },
                  ),
                ),
              ],
            ),
            const SizedBox(height: 22),
            Row(
              children: [
                const Expanded(
                  child: Text(
                    'Việc hôm nay',
                    style: TextStyle(fontSize: 17, fontWeight: FontWeight.w700),
                  ),
                ),
                TextButton(
                  onPressed: () {
                    vm.setFilter(null);
                    onSeeAll();
                  },
                  child: const Text('Xem tất cả'),
                ),
              ],
            ),
            const SizedBox(height: 6),
            if (vm.isLoading && !vm.hasData)
              const Padding(
                padding: EdgeInsets.symmetric(vertical: 40),
                child: Center(child: CircularProgressIndicator()),
              )
            else if (today.isEmpty)
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 32),
                child: Center(
                  child: Text(
                    'Hôm nay chưa có việc nào',
                    style: TextStyle(color: p.subText),
                  ),
                ),
              )
            else
              for (final t in today) ...[
                TaskTile(
                  task: t,
                  onTap: () => openTaskDetail(context, t.id),
                  onToggle: () => vm.toggleDone(t.id),
                ),
                const SizedBox(height: 10),
              ],
          ],
        ),
      ),
    );
  }
}

class _ProgressCard extends StatelessWidget {
  const _ProgressCard({
    required this.done,
    required this.total,
    required this.progress,
  });

  final int done;
  final int total;
  final double progress;

  String get _message {
    if (total == 0) return 'Hôm nay chưa có việc nào';
    if (progress >= 1) return 'Xong hết rồi, tuyệt vời!';
    if (progress >= 0.5) return 'Đã hơn nửa chặng, cố lên!';
    return 'Bắt đầu thôi nào!';
  }

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: p.primary,
        borderRadius: BorderRadius.circular(20),
      ),
      child: Row(
        children: [
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Text(
                  'Tiến độ hôm nay',
                  style: TextStyle(color: Colors.white70, fontSize: 13),
                ),
                const SizedBox(height: 6),
                Text(
                  '$done/$total việc',
                  style: const TextStyle(
                    color: Colors.white,
                    fontSize: 28,
                    fontWeight: FontWeight.w800,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  _message,
                  style: const TextStyle(color: Colors.white70, fontSize: 13),
                ),
              ],
            ),
          ),
          SizedBox(
            width: 64,
            height: 64,
            child: Stack(
              fit: StackFit.expand,
              children: [
                CircularProgressIndicator(
                  value: progress,
                  strokeWidth: 6,
                  backgroundColor: Colors.white24,
                  valueColor: const AlwaysStoppedAnimation<Color>(Colors.white),
                ),
                Center(
                  child: Text(
                    '${(progress * 100).round()}%',
                    style: const TextStyle(
                      color: Colors.white,
                      fontWeight: FontWeight.w700,
                      fontSize: 13,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _CategoryCard extends StatelessWidget {
  const _CategoryCard({
    required this.icon,
    required this.iconBg,
    required this.iconFg,
    required this.title,
    required this.count,
    required this.onTap,
  });

  final IconData icon;
  final Color iconBg;
  final Color iconFg;
  final String title;
  final int count;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Material(
      color: p.card,
      borderRadius: BorderRadius.circular(16),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Container(
                width: 36,
                height: 36,
                decoration: BoxDecoration(
                  color: iconBg,
                  borderRadius: BorderRadius.circular(10),
                ),
                child: Icon(icon, size: 20, color: iconFg),
              ),
              const SizedBox(height: 12),
              Text(title, style: const TextStyle(fontWeight: FontWeight.w700)),
              const SizedBox(height: 2),
              Text(
                '$count việc còn lại',
                style: TextStyle(fontSize: 12.5, color: p.subText),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

// ======================================================================
// VIEW: Danh sách
// ======================================================================

/// Flow Danh sách: tìm kiếm + lọc nhóm + Cần làm / Đã xong (GET /mock/teach/tasks).
class TaskListView extends StatelessWidget {
  const TaskListView({super.key});

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final vm = context.watch<TaskViewModel>();
    final pending = vm.pendingTasks;
    final done = vm.doneTasks;

    return SafeArea(
      bottom: false,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(20, 12, 20, 0),
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                const Expanded(
                  child: Text(
                    'Danh sách',
                    style: TextStyle(fontSize: 28, fontWeight: FontWeight.w800),
                  ),
                ),
                Padding(
                  padding: const EdgeInsets.only(bottom: 5),
                  child: Text(
                    '${vm.pendingCount} việc chưa xong',
                    style: TextStyle(fontSize: 13, color: p.subText),
                  ),
                ),
              ],
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(20, 14, 20, 0),
            child: TextField(
              onChanged: vm.setQuery,
              decoration: InputDecoration(
                hintText: 'Tìm công việc',
                hintStyle: TextStyle(color: p.subText),
                prefixIcon: Icon(Icons.search_rounded, color: p.subText),
                filled: true,
                fillColor: p.card,
                isDense: true,
                contentPadding: const EdgeInsets.symmetric(vertical: 14),
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(14),
                  borderSide: BorderSide.none,
                ),
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(20, 12, 20, 8),
            child: Row(
              children: [
                _FilterPill(
                  label: 'Tất cả',
                  selected: vm.filter == null,
                  onTap: () => vm.setFilter(null),
                ),
                const SizedBox(width: 8),
                _FilterPill(
                  label: TaskCategory.study.label,
                  selected: vm.filter == TaskCategory.study,
                  onTap: () => vm.setFilter(TaskCategory.study),
                ),
                const SizedBox(width: 8),
                _FilterPill(
                  label: TaskCategory.life.label,
                  selected: vm.filter == TaskCategory.life,
                  onTap: () => vm.setFilter(TaskCategory.life),
                ),
              ],
            ),
          ),
          Expanded(
            child: RefreshIndicator(
              onRefresh: vm.load,
              child: ListView(
                physics: const AlwaysScrollableScrollPhysics(),
                padding: const EdgeInsets.fromLTRB(20, 4, 20, 24),
                children: [
                  if (vm.error != null)
                    ErrorBanner(
                      message: vm.error!,
                      onRetry: vm.load,
                      onClose: vm.clearError,
                    ),
                  if (vm.isLoading && !vm.hasData)
                    const Padding(
                      padding: EdgeInsets.symmetric(vertical: 48),
                      child: Center(child: CircularProgressIndicator()),
                    )
                  else if (pending.isEmpty && done.isEmpty)
                    Padding(
                      padding: const EdgeInsets.symmetric(vertical: 48),
                      child: Center(
                        child: Text(
                          'Không có công việc nào',
                          style: TextStyle(color: p.subText),
                        ),
                      ),
                    )
                  else ...[
                    if (pending.isNotEmpty) ...[
                      _SectionLabel('CẦN LÀM'),
                      for (final t in pending) ...[
                        TaskTile(
                          task: t,
                          showDay: true,
                          onTap: () => openTaskDetail(context, t.id),
                          onToggle: () => vm.toggleDone(t.id),
                        ),
                        const SizedBox(height: 10),
                      ],
                    ],
                    if (done.isNotEmpty) ...[
                      const SizedBox(height: 6),
                      _SectionLabel('ĐÃ XONG'),
                      for (final t in done) ...[
                        TaskTile(
                          task: t,
                          showDay: true,
                          compactWhenDone: true,
                          onTap: () => openTaskDetail(context, t.id),
                          onToggle: () => vm.toggleDone(t.id),
                        ),
                        const SizedBox(height: 10),
                      ],
                    ],
                  ],
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _SectionLabel extends StatelessWidget {
  const _SectionLabel(this.text);

  final String text;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Padding(
      padding: const EdgeInsets.fromLTRB(2, 4, 0, 10),
      child: Text(
        text,
        style: TextStyle(
          fontSize: 12,
          fontWeight: FontWeight.w700,
          letterSpacing: 0.8,
          color: p.subText,
        ),
      ),
    );
  }
}

class _FilterPill extends StatelessWidget {
  const _FilterPill({
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Material(
      color: selected ? p.text : p.card,
      borderRadius: BorderRadius.circular(20),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 9),
          child: Text(
            label,
            style: TextStyle(
              fontSize: 13.5,
              fontWeight: FontWeight.w600,
              color: selected ? p.bg : p.text,
            ),
          ),
        ),
      ),
    );
  }
}

// ======================================================================
// VIEW: Chi tiết
// ======================================================================

/// Flow Chi tiết: GET /tasks/{id}, PATCH /tasks/{id}, DELETE /tasks/{id}.
class TaskDetailView extends StatefulWidget {
  const TaskDetailView({super.key, required this.taskId});

  final int taskId;

  @override
  State<TaskDetailView> createState() => _TaskDetailViewState();
}

class _TaskDetailViewState extends State<TaskDetailView> {
  final _subCtl = TextEditingController();
  Task? _cached; // giữ bản cuối để không bị trắng màn khi vừa xóa xong

  @override
  void initState() {
    super.initState();
    context.read<TaskViewModel>().refreshDetail(widget.taskId);
  }

  @override
  void dispose() {
    _subCtl.dispose();
    super.dispose();
  }

  void _addSub(String value) {
    if (value.trim().isEmpty) return;
    context.read<TaskViewModel>().addSubtask(widget.taskId, value);
    _subCtl.clear();
  }

  Future<void> _editSub(int index, String current) async {
    final vm = context.read<TaskViewModel>();
    final result = await showDialog<String>(
      context: context,
      builder: (_) => _PromptDialog(title: 'Sửa việc nhỏ', initial: current),
    );
    if (result != null) vm.renameSubtask(widget.taskId, index, result);
  }

  Future<void> _confirmDelete(Task task) async {
    final vm = context.read<TaskViewModel>();
    final nav = Navigator.of(context);
    final ok = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Xóa công việc?'),
        content: Text('"${task.title}" sẽ bị xóa khỏi danh sách.'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx, false),
            child: const Text('Hủy'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(ctx, true),
            child: const Text('Xóa'),
          ),
        ],
      ),
    );
    if (ok == true) {
      nav.pop();
      vm.delete(task.id);
    }
  }

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final vm = context.watch<TaskViewModel>();
    final current = vm.byId(widget.taskId);
    if (current != null) _cached = current;
    final task = _cached;
    if (task == null) return const Scaffold();

    final subs = task.subtasks;
    final subProgress = subs.isEmpty ? 0.0 : task.subtasksDone / subs.length;

    return Scaffold(
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(4, 4, 8, 0),
              child: Row(
                children: [
                  TextButton.icon(
                    onPressed: () => Navigator.of(context).pop(),
                    icon: const Icon(Icons.chevron_left_rounded),
                    label: const Text('Quay lại'),
                  ),
                  const Spacer(),
                  TextButton(
                    onPressed: () => openEditTask(context, task),
                    child: const Text('Sửa'),
                  ),
                ],
              ),
            ),
            Expanded(
              child: ListView(
                padding: const EdgeInsets.fromLTRB(20, 4, 20, 16),
                children: [
                  Row(
                    children: [
                      CategoryTag(task.category),
                      const SizedBox(width: 8),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
                        decoration: BoxDecoration(
                          color: task.priority == TaskPriority.high
                              ? p.danger.withAlpha(30)
                              : p.border.withAlpha(110),
                          borderRadius: BorderRadius.circular(6),
                        ),
                        child: Text(
                          task.priority.longLabel,
                          style: TextStyle(
                            fontSize: 11,
                            fontWeight: FontWeight.w600,
                            color: task.priority == TaskPriority.high
                                ? p.danger
                                : p.subText,
                          ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 10),
                  Text(
                    task.title,
                    style: TextStyle(
                      fontSize: 26,
                      fontWeight: FontWeight.w800,
                      height: 1.2,
                      decoration: task.done ? TextDecoration.lineThrough : null,
                    ),
                  ),
                  const SizedBox(height: 16),
                  AppCard(
                    padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
                    child: Column(
                      children: [
                        _InfoRow(
                          icon: Icons.calendar_today_outlined,
                          label: 'Hạn chót',
                          value: '${dayLabel(task.date)}, ${task.time}',
                        ),
                        Divider(height: 1, color: p.border.withAlpha(120)),
                        _InfoRow(
                          icon: Icons.notifications_none_rounded,
                          label: 'Nhắc nhở',
                          value: task.remind ? 'Trước 15 phút' : 'Tắt',
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 18),
                  Text(
                    'Ghi chú',
                    style: TextStyle(
                      fontSize: 13,
                      fontWeight: FontWeight.w600,
                      color: p.subText,
                    ),
                  ),
                  const SizedBox(height: 8),
                  AppCard(
                    child: Text(
                      task.note.isEmpty ? 'Không có ghi chú' : task.note,
                      style: TextStyle(
                        fontSize: 14.5,
                        height: 1.4,
                        color: task.note.isEmpty ? p.subText : p.text,
                      ),
                    ),
                  ),
                  const SizedBox(height: 18),
                  Row(
                    children: [
                      Expanded(
                        child: Text(
                          'Việc nhỏ',
                          style: TextStyle(
                            fontSize: 13,
                            fontWeight: FontWeight.w600,
                            color: p.subText,
                          ),
                        ),
                      ),
                      Text(
                        '${task.subtasksDone}/${subs.length}',
                        style: TextStyle(fontSize: 13, color: p.subText),
                      ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  LinearProgressIndicator(
                    value: subProgress,
                    minHeight: 5,
                    borderRadius: BorderRadius.circular(3),
                    color: p.primary,
                    backgroundColor: p.border.withAlpha(120),
                  ),
                  const SizedBox(height: 10),
                  AppCard(
                    padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
                    child: Column(
                      children: [
                        for (var i = 0; i < subs.length; i++)
                          Row(
                            children: [
                              RoundCheck(
                                done: subs[i].done,
                                onTap: () => vm.toggleSubtask(task.id, i),
                              ),
                              const SizedBox(width: 6),
                              Expanded(
                                child: Text(
                                  subs[i].title,
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: TextStyle(
                                    fontSize: 14.5,
                                    color: subs[i].done ? p.subText : p.text,
                                    decoration: subs[i].done
                                        ? TextDecoration.lineThrough
                                        : null,
                                  ),
                                ),
                              ),
                              IconButton(
                                onPressed: () => _editSub(i, subs[i].title),
                                icon: Icon(Icons.edit_outlined, color: p.subText),
                                iconSize: 18,
                                visualDensity: VisualDensity.compact,
                              ),
                              IconButton(
                                onPressed: () => vm.removeSubtask(task.id, i),
                                icon: Icon(Icons.delete_outline_rounded, color: p.danger),
                                iconSize: 18,
                                visualDensity: VisualDensity.compact,
                              ),
                            ],
                          ),
                        Row(
                          children: [
                            const SizedBox(width: 6),
                            Icon(Icons.add_rounded, color: p.subText),
                            const SizedBox(width: 10),
                            Expanded(
                              child: TextField(
                                controller: _subCtl,
                                onSubmitted: _addSub,
                                textInputAction: TextInputAction.done,
                                decoration: InputDecoration(
                                  hintText: 'Thêm việc nhỏ',
                                  hintStyle: TextStyle(color: p.subText),
                                  border: InputBorder.none,
                                ),
                              ),
                            ),
                            TextButton(
                              onPressed: () => _addSub(_subCtl.text),
                              child: const Text('Thêm'),
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(20, 0, 20, 12),
              child: Column(
                children: [
                  FilledButton(
                    onPressed: () => vm.toggleDone(task.id),
                    child: Text(task.done ? 'Đánh dấu chưa xong' : 'Đánh dấu hoàn thành'),
                  ),
                  const SizedBox(height: 4),
                  TextButton(
                    onPressed: () => _confirmDelete(task),
                    style: TextButton.styleFrom(foregroundColor: p.danger),
                    child: const Text('Xóa công việc'),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _InfoRow extends StatelessWidget {
  const _InfoRow({required this.icon, required this.label, required this.value});

  final IconData icon;
  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 14),
      child: Row(
        children: [
          Icon(icon, size: 20, color: p.subText),
          const SizedBox(width: 10),
          Text(label, style: TextStyle(color: p.subText)),
          const Spacer(),
          Text(value, style: const TextStyle(fontWeight: FontWeight.w600)),
        ],
      ),
    );
  }
}

class _PromptDialog extends StatefulWidget {
  const _PromptDialog({required this.title, required this.initial});

  final String title;
  final String initial;

  @override
  State<_PromptDialog> createState() => _PromptDialogState();
}

class _PromptDialogState extends State<_PromptDialog> {
  late final TextEditingController _ctl = TextEditingController(text: widget.initial);

  @override
  void dispose() {
    _ctl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: Text(widget.title),
      content: TextField(
        controller: _ctl,
        autofocus: true,
        onSubmitted: (v) => Navigator.pop(context, v),
      ),
      actions: [
        TextButton(
          onPressed: () => Navigator.pop(context),
          child: const Text('Hủy'),
        ),
        TextButton(
          onPressed: () => Navigator.pop(context, _ctl.text),
          child: const Text('Lưu'),
        ),
      ],
    );
  }
}

// ======================================================================
// VIEW: Thêm mới / Sửa
// ======================================================================

/// Màn Thêm mới (và Sửa) theo MVVM: toàn bộ state form nằm trong AddTaskViewModel.
class AddTaskView extends StatelessWidget {
  const AddTaskView({super.key, this.task});

  final Task? task;

  @override
  Widget build(BuildContext context) {
    return ChangeNotifierProvider<AddTaskViewModel>(
      create: (_) => task == null ? AddTaskViewModel() : AddTaskViewModel.edit(task!),
      child: const _AddTaskForm(),
    );
  }
}

class _AddTaskForm extends StatefulWidget {
  const _AddTaskForm();

  @override
  State<_AddTaskForm> createState() => _AddTaskFormState();
}

class _AddTaskFormState extends State<_AddTaskForm> {
  late final TextEditingController _titleCtl;
  late final TextEditingController _noteCtl;

  @override
  void initState() {
    super.initState();
    final form = context.read<AddTaskViewModel>();
    _titleCtl = TextEditingController(text: form.title);
    _noteCtl = TextEditingController(text: form.note);
  }

  @override
  void dispose() {
    _titleCtl.dispose();
    _noteCtl.dispose();
    super.dispose();
  }

  Future<void> _pickTime(AddTaskViewModel form) async {
    final parts = form.time.split(':');
    final initial = TimeOfDay(
      hour: int.tryParse(parts.first) ?? 19,
      minute: int.tryParse(parts.length > 1 ? parts[1] : '') ?? 0,
    );
    final picked = await showTimePicker(context: context, initialTime: initial);
    if (picked != null) {
      form.setTime('${two(picked.hour)}:${two(picked.minute)}');
    }
  }

  void _save() {
    final form = context.read<AddTaskViewModel>();
    if (!form.canSave) return;
    final tasks = context.read<TaskViewModel>();
    final messenger = ScaffoldMessenger.of(context);
    final task = form.buildTask();
    final editing = form.isEditing;

    Navigator.of(context).pop();
    if (editing) {
      tasks.update(task);
    } else {
      tasks.addTask(task);
    }
    messenger.showSnackBar(
      SnackBar(content: Text(editing ? 'Đã cập nhật công việc' : 'Đã thêm công việc')),
    );
  }

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final form = context.watch<AddTaskViewModel>();

    return Scaffold(
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(8, 4, 8, 0),
              child: Row(
                children: [
                  TextButton(
                    onPressed: () => Navigator.of(context).pop(),
                    child: const Text('Hủy'),
                  ),
                  Expanded(
                    child: Text(
                      form.isEditing ? 'Sửa việc' : 'Việc mới',
                      textAlign: TextAlign.center,
                      style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700),
                    ),
                  ),
                  TextButton(
                    onPressed: form.canSave ? _save : null,
                    child: const Text('Lưu'),
                  ),
                ],
              ),
            ),
            Expanded(
              child: ListView(
                padding: const EdgeInsets.fromLTRB(20, 8, 20, 16),
                children: [
                  AppCard(
                    padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('Tên công việc',
                            style: TextStyle(fontSize: 12, color: p.subText)),
                        TextField(
                          controller: _titleCtl,
                          onChanged: form.setTitle,
                          textInputAction: TextInputAction.next,
                          style: const TextStyle(fontSize: 16),
                          decoration: InputDecoration(
                            hintText: 'Ví dụ: Ôn chương 4 – Giải thuật',
                            hintStyle: TextStyle(color: p.subText),
                            border: InputBorder.none,
                            isDense: true,
                            contentPadding: const EdgeInsets.symmetric(vertical: 8),
                          ),
                        ),
                        Divider(height: 20, color: p.border.withAlpha(120)),
                        Text('Ghi chú',
                            style: TextStyle(fontSize: 12, color: p.subText)),
                        TextField(
                          controller: _noteCtl,
                          onChanged: form.setNote,
                          minLines: 2,
                          maxLines: 4,
                          decoration: InputDecoration(
                            hintText: 'Thêm ghi chú (không bắt buộc)',
                            hintStyle: TextStyle(color: p.subText),
                            border: InputBorder.none,
                            isDense: true,
                            contentPadding: const EdgeInsets.symmetric(vertical: 8),
                          ),
                        ),
                      ],
                    ),
                  ),
                  const _FormLabel('Nhóm'),
                  Row(
                    children: [
                      for (final c in TaskCategory.values) ...[
                        Expanded(
                          child: _ChoiceBox(
                            label: c.label,
                            selected: form.category == c,
                            onTap: () => form.setCategory(c),
                          ),
                        ),
                        if (c != TaskCategory.values.last) const SizedBox(width: 10),
                      ],
                    ],
                  ),
                  const _FormLabel('Ngày'),
                  Row(
                    children: [
                      Expanded(
                        child: _ChoiceBox(
                          label: 'Hôm nay',
                          selected: form.dayOption == DayOption.today,
                          onTap: () => form.setDay(DayOption.today),
                        ),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: _ChoiceBox(
                          label: 'Ngày mai',
                          selected: form.dayOption == DayOption.tomorrow,
                          onTap: () => form.setDay(DayOption.tomorrow),
                        ),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: _ChoiceBox(
                          label: 'Tuần này',
                          selected: form.dayOption == DayOption.week,
                          onTap: () => form.setDay(DayOption.week),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 14),
                  AppCard(
                    padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 6),
                    child: Column(
                      children: [
                        InkWell(
                          onTap: () => _pickTime(form),
                          child: Padding(
                            padding: const EdgeInsets.symmetric(vertical: 12),
                            child: Row(
                              children: [
                                Icon(Icons.access_time_rounded,
                                    size: 20, color: p.subText),
                                const SizedBox(width: 10),
                                const Text('Giờ'),
                                const Spacer(),
                                Container(
                                  padding: const EdgeInsets.symmetric(
                                      horizontal: 12, vertical: 6),
                                  decoration: BoxDecoration(
                                    color: p.bg,
                                    borderRadius: BorderRadius.circular(8),
                                  ),
                                  child: Text(
                                    form.time,
                                    style: const TextStyle(fontWeight: FontWeight.w600),
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                        Divider(height: 1, color: p.border.withAlpha(120)),
                        Padding(
                          padding: const EdgeInsets.symmetric(vertical: 8),
                          child: Row(
                            children: [
                              Icon(Icons.notifications_none_rounded,
                                  size: 20, color: p.subText),
                              const SizedBox(width: 10),
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    const Text('Nhắc tôi'),
                                    Text(
                                      'Trước 15 phút',
                                      style: TextStyle(fontSize: 12, color: p.subText),
                                    ),
                                  ],
                                ),
                              ),
                              Switch(
                                value: form.remind,
                                onChanged: form.setRemind,
                                activeTrackColor: p.success,
                              ),
                            ],
                          ),
                        ),
                      ],
                    ),
                  ),
                  const _FormLabel('Mức ưu tiên'),
                  Container(
                    padding: const EdgeInsets.all(4),
                    decoration: BoxDecoration(
                      color: p.border.withAlpha(90),
                      borderRadius: BorderRadius.circular(14),
                    ),
                    child: Row(
                      children: [
                        for (final pr in TaskPriority.values)
                          Expanded(
                            child: GestureDetector(
                              onTap: () => form.setPriority(pr),
                              behavior: HitTestBehavior.opaque,
                              child: AnimatedContainer(
                                duration: const Duration(milliseconds: 150),
                                height: 40,
                                alignment: Alignment.center,
                                decoration: BoxDecoration(
                                  color: form.priority == pr ? p.card : Colors.transparent,
                                  borderRadius: BorderRadius.circular(10),
                                ),
                                child: Text(
                                  pr.label,
                                  style: TextStyle(
                                    fontWeight: FontWeight.w600,
                                    color: form.priority == pr ? p.text : p.subText,
                                  ),
                                ),
                              ),
                            ),
                          ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(20, 0, 20, 12),
              child: FilledButton(
                onPressed: form.canSave ? _save : null,
                child: Text(form.isEditing ? 'Lưu thay đổi' : 'Lưu công việc'),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _FormLabel extends StatelessWidget {
  const _FormLabel(this.text);

  final String text;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Padding(
      padding: const EdgeInsets.only(top: 18, bottom: 8),
      child: Text(
        text,
        style: TextStyle(fontSize: 13, fontWeight: FontWeight.w600, color: p.subText),
      ),
    );
  }
}

class _ChoiceBox extends StatelessWidget {
  const _ChoiceBox({
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Material(
      color: selected ? p.primary.withAlpha(25) : p.card,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(14),
        side: BorderSide(
          color: selected ? p.primary : Colors.transparent,
          width: 1.5,
        ),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Container(
          height: 46,
          alignment: Alignment.center,
          child: Text(
            label,
            style: TextStyle(
              fontSize: 14.5,
              fontWeight: FontWeight.w600,
              color: selected ? p.primary : p.text,
            ),
          ),
        ),
      ),
    );
  }
}

// ======================================================================
// VIEW: Thông báo
// ======================================================================

/// Thực hành 1 – MVVM: View chỉ vẽ theo state của NotificationViewModel.
/// Có dữ liệu -> danh sách; rỗng (sau 10 giây) -> emptyView.
class NotificationView extends StatelessWidget {
  const NotificationView({
    super.key,
    required this.onAddTask,
    required this.onOpenSettings,
  });

  final VoidCallback onAddTask;
  final VoidCallback onOpenSettings;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final vm = context.watch<NotificationViewModel>();

    return SafeArea(
      bottom: false,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(20, 12, 12, 0),
            child: Row(
              children: [
                const Expanded(
                  child: Text(
                    'Thông báo',
                    style: TextStyle(fontSize: 28, fontWeight: FontWeight.w800),
                  ),
                ),
                if (!vm.isEmpty)
                  TextButton(
                    onPressed: vm.unreadCount == 0 ? null : vm.markAllRead,
                    child: const Text('Đánh dấu đã đọc'),
                  ),
              ],
            ),
          ),
          Expanded(
            child: AnimatedSwitcher(
              duration: const Duration(milliseconds: 300),
              child: vm.isEmpty
                  ? _EmptyView(
                      key: const ValueKey('empty'),
                      onAddTask: onAddTask,
                      onOpenSettings: onOpenSettings,
                    )
                  : ListView.separated(
                      key: const ValueKey('list'),
                      padding: const EdgeInsets.fromLTRB(20, 12, 20, 24),
                      itemCount: vm.items.length,
                      separatorBuilder: (_, _) => Column(
  mainAxisSize: MainAxisSize.min,
  children: [
    const SizedBox(height: 4),
    Divider(height: 1, color: p.border.withAlpha(110)),
    const SizedBox(height: 4),
  ],
),
itemBuilder: (_, i) => _NotificationTile(item: vm.items[i]),
                    ),
            ),
          ),
        ],
      ),
    );
  }
}

class _NotificationTile extends StatelessWidget {
  const _NotificationTile({required this.item});

  final AppNotification item;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final (IconData icon, Color color) = switch (item.type) {
      NotiType.dueSoon => (Icons.alarm_rounded, p.primary),
      NotiType.overdue => (Icons.warning_amber_rounded, p.danger),
      NotiType.success => (Icons.check_rounded, p.success),
      NotiType.reminder => (Icons.alarm_rounded, p.primary),
    };

    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 14),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 40,
            height: 40,
            decoration: BoxDecoration(
              color: color.withAlpha(30),
              borderRadius: BorderRadius.circular(12),
            ),
            child: Icon(icon, color: color, size: 22),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Expanded(
                      child: Text(
                        item.title,
                        style: const TextStyle(
                          fontSize: 15,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ),
                    Text(item.time, style: TextStyle(fontSize: 12, color: p.subText)),
                    if (item.unread) ...[
                      const SizedBox(width: 8),
                      Container(
                        width: 8,
                        height: 8,
                        decoration: BoxDecoration(
                          color: p.primary,
                          shape: BoxShape.circle,
                        ),
                      ),
                    ],
                  ],
                ),
                const SizedBox(height: 3),
                Text(
                  item.body,
                  style: TextStyle(fontSize: 13.5, color: p.subText, height: 1.3),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _EmptyView extends StatelessWidget {
  const _EmptyView({super.key, required this.onAddTask, required this.onOpenSettings});

  final VoidCallback onAddTask;
  final VoidCallback onOpenSettings;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    return Center(
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 32),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            SizedBox(
              width: 130,
              height: 130,
              child: Stack(
                alignment: Alignment.center,
                children: [
                  Container(
                    width: 120,
                    height: 120,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      color: p.primary.withAlpha(22),
                    ),
                    child: Center(
                      child: Container(
                        width: 82,
                        height: 82,
                        decoration: BoxDecoration(shape: BoxShape.circle, color: p.card),
                        child: Icon(
                          Icons.notifications_none_rounded,
                          size: 42,
                          color: p.primary,
                        ),
                      ),
                    ),
                  ),
                  Positioned(
                    right: 14,
                    bottom: 14,
                    child: Container(
                      width: 28,
                      height: 28,
                      decoration: BoxDecoration(color: p.success, shape: BoxShape.circle),
                      child: const Icon(Icons.check_rounded, size: 18, color: Colors.white),
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 20),
            const Text(
              'Chưa có thông báo nào',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.w700),
            ),
            const SizedBox(height: 8),
            Text(
              'Khi có việc sắp đến hạn, quá hạn hoặc lời nhắc, bạn sẽ thấy chúng ở đây.',
              textAlign: TextAlign.center,
              style: TextStyle(fontSize: 14, height: 1.4, color: p.subText),
            ),
            const SizedBox(height: 24),
            FilledButton.icon(
              onPressed: onAddTask,
              icon: const Icon(Icons.add_rounded),
              label: const Text('Thêm việc cần làm'),
              style: FilledButton.styleFrom(
                minimumSize: const Size(220, 48),
                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
              ),
            ),
            const SizedBox(height: 6),
            TextButton(
              onPressed: onOpenSettings,
              child: const Text('Cài đặt nhắc việc'),
            ),
          ],
        ),
      ),
    );
  }
}

// ======================================================================
// VIEW: Cài đặt
// ======================================================================

class SettingsView extends StatelessWidget {
  const SettingsView({super.key});

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final theme = context.watch<ThemeViewModel>();
    final tasks = context.read<TaskViewModel>();
    final notis = context.read<NotificationViewModel>();
    final messenger = ScaffoldMessenger.of(context);

    return SafeArea(
      bottom: false,
      child: ListView(
        padding: const EdgeInsets.fromLTRB(20, 12, 20, 24),
        children: [
          const Text(
            'Cài đặt',
            style: TextStyle(fontSize: 28, fontWeight: FontWeight.w800),
          ),
          const SizedBox(height: 16),
          AppCard(
            padding: EdgeInsets.zero,
            child: Column(
              children: [
                SwitchListTile(
                  secondary: Icon(Icons.dark_mode_outlined, color: p.subText),
                  title: const Text('Giao diện tối'),
                  value: theme.isDark,
                  onChanged: theme.setDark,
                ),
                Divider(height: 1, color: p.border.withAlpha(120)),
                ListTile(
                  leading: Icon(Icons.sync_rounded, color: p.subText),
                  title: const Text('Tải lại từ API'),
                  onTap: () async {
                    await tasks.load();
                    messenger.showSnackBar(
                      SnackBar(
                        content: Text(
                          tasks.error == null
                              ? 'Đã tải lại danh sách'
                              : 'Không gọi được API',
                        ),
                      ),
                    );
                  },
                ),
                Divider(height: 1, color: p.border.withAlpha(120)),
                ListTile(
                  leading: Icon(Icons.restart_alt_rounded, color: p.subText),
                  title: const Text('Đặt lại dữ liệu mẫu'),
                  onTap: () {
                    tasks.resetSample();
                    notis.reset();
                    messenger.showSnackBar(
                      const SnackBar(content: Text('Đã đặt lại dữ liệu mẫu')),
                    );
                  },
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          Text(
            'API: $kApiBaseUrl/mock/teach/tasks',
            style: TextStyle(fontSize: 12, color: p.subText),
          ),
        ],
      ),
    );
  }
}

// ======================================================================
// VIEW: khung chính (bottom bar + nút +)
// ======================================================================

/// Khung chính: 4 tab + nút + ở giữa.
class MainShell extends StatefulWidget {
  const MainShell({super.key});

  @override
  State<MainShell> createState() => _MainShellState();
}

class _MainShellState extends State<MainShell> {
  int _index = 0;

  void _go(int i) => setState(() => _index = i);

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final unread = context.select<NotificationViewModel, int>((n) => n.unreadCount);

    return Scaffold(
      body: IndexedStack(
        index: _index,
        children: [
          HomeView(onSeeAll: () => _go(1), onOpenNotifications: () => _go(2)),
          const TaskListView(),
          NotificationView(
            onAddTask: () => openAddTask(context),
            onOpenSettings: () => _go(3),
          ),
          const SettingsView(),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () => openAddTask(context),
        child: const Icon(Icons.add_rounded, size: 30),
      ),
      floatingActionButtonLocation: FloatingActionButtonLocation.centerDocked,
      bottomNavigationBar: BottomAppBar(
        color: p.card,
        surfaceTintColor: Colors.transparent,
        shape: const CircularNotchedRectangle(),
        notchMargin: 8,
        height: 68,
        padding: const EdgeInsets.symmetric(horizontal: 8),
        child: Row(
          children: [
            Expanded(
              child: _NavItem(
                icon: Icons.home_outlined,
                activeIcon: Icons.home_rounded,
                label: 'Trang chủ',
                selected: _index == 0,
                onTap: () => _go(0),
              ),
            ),
            Expanded(
              child: _NavItem(
                icon: Icons.format_list_bulleted_rounded,
                activeIcon: Icons.format_list_bulleted_rounded,
                label: 'Danh sách',
                selected: _index == 1,
                onTap: () => _go(1),
              ),
            ),
            const SizedBox(width: 72),
            Expanded(
              child: _NavItem(
                icon: Icons.notifications_none_rounded,
                activeIcon: Icons.notifications_rounded,
                label: 'Thông báo',
                selected: _index == 2,
                showBadge: unread > 0,
                onTap: () => _go(2),
              ),
            ),
            Expanded(
              child: _NavItem(
                icon: Icons.tune_rounded,
                activeIcon: Icons.tune_rounded,
                label: 'Cài đặt',
                selected: _index == 3,
                onTap: () => _go(3),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _NavItem extends StatelessWidget {
  const _NavItem({
    required this.icon,
    required this.activeIcon,
    required this.label,
    required this.selected,
    required this.onTap,
    this.showBadge = false,
  });

  final IconData icon;
  final IconData activeIcon;
  final String label;
  final bool selected;
  final bool showBadge;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final p = AppPalette.of(context);
    final color = selected ? p.primary : p.subText;
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(12),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Stack(
            clipBehavior: Clip.none,
            children: [
              Icon(selected ? activeIcon : icon, color: color, size: 24),
              if (showBadge)
                Positioned(
                  right: -2,
                  top: -1,
                  child: Container(
                    width: 8,
                    height: 8,
                    decoration: BoxDecoration(color: p.danger, shape: BoxShape.circle),
                  ),
                ),
            ],
          ),
          const SizedBox(height: 2),
          Text(
            label,
            style: TextStyle(
              fontSize: 11,
              fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
              color: color,
            ),
          ),
        ],
      ),
    );
  }
}