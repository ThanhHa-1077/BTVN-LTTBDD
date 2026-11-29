import 'package:flutter/material.dart';

import 'package:shared_preferences/shared_preferences.dart';



// ───────────────────────── Màu sắc & hằng số ─────────────────────────

const kBlue = Color(0xFF2F5BEA);

const kBlueSoft = Color(0xFFE8ECFB);

const kChipBlueBg = Color(0xFFDCE4FB);

const kChipOrangeBg = Color(0xFFFDE9DA);

const kChipOrangeText = Color(0xFFC2612A);

const kTextDark = Color(0xFF111827);

const kTextGray = Color(0xFF6B7280);

const kBarGray = Color(0xFFD9DEEB);

const kDotGray = Color(0xFFD1D5DB);

const kPrefFirstTime = 'isFirstTimeUser';

// Model dữ liệu cho một công việc.
class TaskItem {
  final String id;
  final String title;
  final String category;
  final String time;
  bool isDone;
  final bool isUrgent;

  TaskItem({
    required this.id,
    required this.title,
    required this.category,
    required this.time,
    this.isDone = false,
    this.isUrgent = false,
  });
}

void main() => runApp(const UthTodoApp());



class UthTodoApp extends StatelessWidget {

  const UthTodoApp({super.key});



  @override

  Widget build(BuildContext context) {

    return MaterialApp(

      title: 'UTH Todo',

      debugShowCheckedModeBanner: false,

      theme: ThemeData(

        useMaterial3: true,

        colorSchemeSeed: kBlue,

        scaffoldBackgroundColor: Colors.white,

      ),

      home: const SplashScreen(),

    );

  }

}



// ───────────────────────── Màn 1: Splash ─────────────────────────

class SplashScreen extends StatefulWidget {

  const SplashScreen({super.key});



  @override

  State<SplashScreen> createState() => _SplashScreenState();

}



class _SplashScreenState extends State<SplashScreen>

    with SingleTickerProviderStateMixin {

  late final AnimationController _progress = AnimationController(

    vsync: this,

    duration: const Duration(milliseconds: 1800),

  );



  @override

  void initState() {

    super.initState();

    // Chạy thanh tiến trình xong thì chuyển màn hình.

    _progress.forward().whenComplete(_route);

  }



  Future<void> _route() async {

    final prefs = await SharedPreferences.getInstance();

    final isFirstTime = prefs.getBool(kPrefFirstTime) ?? true;

    if (!mounted) return;

    Navigator.of(context).pushReplacement(

      MaterialPageRoute(

        builder: (_) =>

            isFirstTime ? const OnboardingScreen() : const HomeScreen(),

      ),

    );

  }



  @override

  void dispose() {

    _progress.dispose();

    super.dispose();

  }



  @override

  Widget build(BuildContext context) {

    return Scaffold(

      backgroundColor: kBlue,

      body: SafeArea(

        child: Column(

          children: [

            Expanded(

              child: Center(

                child: Column(

                  mainAxisSize: MainAxisSize.min,

                  children: [

                    Container(

                      width: 88,

                      height: 88,

                      decoration: BoxDecoration(

                        color: Colors.white,

                        borderRadius: BorderRadius.circular(22),

                      ),

                      child: const Icon(Icons.checklist_rounded,

                          color: kBlue, size: 52),

                    ),

                    const SizedBox(height: 24),

                    const Text(

                      'UTH Todo',

                      style: TextStyle(

                        color: Colors.white,

                        fontSize: 32,

                        fontWeight: FontWeight.w800,

                      ),

                    ),

                    const SizedBox(height: 8),

                    const Text(

                      'Việc học, việc nhà — gọn gàng mỗi ngày',

                      style: TextStyle(color: Colors.white70, fontSize: 13),

                    ),

                  ],

                ),

              ),

            ),

            Padding(

              padding: const EdgeInsets.fromLTRB(56, 0, 56, 24),

              child: Column(

                children: [

                  AnimatedBuilder(

                    animation: _progress,

                    builder: (_, __) => ClipRRect(

                      borderRadius: BorderRadius.circular(8),

                      child: LinearProgressIndicator(

                        value: _progress.value,

                        minHeight: 3,

                        color: Colors.white,

                        backgroundColor: Colors.white24,

                      ),

                    ),

                  ),

                  const SizedBox(height: 12),

                  const Text(

                    'Phiên bản 2.1.0',

                    style: TextStyle(color: Colors.white70, fontSize: 11),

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



// ───────────────────────── Dữ liệu từng bước ─────────────────────────

class _OnboardingData {

  final Widget illustration;

  final String title;

  final String subtitle;



  const _OnboardingData({

    required this.illustration,

    required this.title,

    required this.subtitle,

  });

}



// ───────────────────────── Màn 2-4: Onboarding (Layout Template) ─────────────────────────

class OnboardingScreen extends StatefulWidget {

  const OnboardingScreen({super.key});



  @override

  State<OnboardingScreen> createState() => _OnboardingScreenState();

}



class _OnboardingScreenState extends State<OnboardingScreen> {

  final _controller = PageController();

  int _page = 0;



  final List<_OnboardingData> _pages = const [

    _OnboardingData(

      illustration: _ChecklistIllustration(),

      title: 'Mọi việc, gọn trong một chỗ',

      subtitle: 'Ghi lại bài tập, việc nhà, lịch hẹn. Không còn quên việc nào.',

    ),

    _OnboardingData(

      illustration: _CategoryIllustration(),

      title: 'Chia theo Học tập và Cuộc sống',

      subtitle: 'Mỗi việc có nhóm riêng, nhìn là biết hôm nay cần làm gì.',

    ),

    _OnboardingData(

      illustration: _ReminderIllustration(),

      title: 'Nhắc đúng lúc',

      subtitle: 'Bật thông báo để UTH Todo nhắc bạn trước hạn chút.',

    ),

  ];



  bool get _isLast => _page == _pages.length - 1;



  void _next() {

    if (_isLast) {

      _finish();

    } else {

      _controller.nextPage(

        duration: const Duration(milliseconds: 300),

        curve: Curves.easeInOut,

      );

    }

  }



  /// Nhấn "Bỏ qua" hoặc "Bắt đầu ngay": lưu trạng thái rồi vào màn hình chính.

  Future<void> _finish() async {

    final prefs = await SharedPreferences.getInstance();

    await prefs.setBool(kPrefFirstTime, false);

    if (!mounted) return;

    Navigator.of(context).pushReplacement(

      MaterialPageRoute(builder: (_) => const HomeScreen()),

    );

  }



  @override

  void dispose() {

    _controller.dispose();

    super.dispose();

  }



  @override

  Widget build(BuildContext context) {

    return Scaffold(

      body: SafeArea(

        child: Padding(

          padding: const EdgeInsets.symmetric(horizontal: 24),

          child: Column(

            children: [

              const SizedBox(height: 16),

              _Header(onSkip: _finish), // Header Bar

              const SizedBox(height: 24),

              Expanded(

                // Body: vuốt trái/phải để đổi bước

                child: PageView.builder(

                  controller: _controller,

                  itemCount: _pages.length,

                  onPageChanged: (i) => setState(() => _page = i),

                  itemBuilder: (_, i) => _OnboardingPage(data: _pages[i]),

                ),

              ),

              // Footer: chấm chỉ báo + nút chính

              Row(

                children: List.generate(

                  _pages.length,

                  (i) => _Dot(active: i == _page),

                ),

              ),

              const SizedBox(height: 24),

              SizedBox(

                width: double.infinity,

                height: 52,

                child: ElevatedButton(

                  onPressed: _next,

                  style: ElevatedButton.styleFrom(

                    backgroundColor: kBlue,

                    foregroundColor: Colors.white,

                    elevation: 0,

                    shape: RoundedRectangleBorder(

                      borderRadius: BorderRadius.circular(14),

                    ),

                  ),

                  child: Text(

                    _isLast ? 'Bắt đầu ngay' : 'Tiếp tục',

                    style: const TextStyle(

                      fontSize: 15,

                      fontWeight: FontWeight.w600,

                    ),

                  ),

                ),

              ),

              const SizedBox(height: 24),

            ],

          ),

        ),

      ),

    );

  }

}



class _Header extends StatelessWidget {

  final VoidCallback onSkip;

  const _Header({required this.onSkip});



  @override

  Widget build(BuildContext context) {

    return Row(

      children: [

        Container(

          width: 24,

          height: 24,

          decoration: BoxDecoration(

            color: kBlue,

            borderRadius: BorderRadius.circular(6),

          ),

          child: const Icon(Icons.checklist_rounded,

              color: Colors.white, size: 16),

        ),

        const SizedBox(width: 8),

        const Text.rich(

          TextSpan(

            style: TextStyle(fontSize: 14, fontWeight: FontWeight.w700),

            children: [

              TextSpan(text: 'UTH', style: TextStyle(color: kTextDark)),

              TextSpan(text: ' Todo', style: TextStyle(color: kBlue)),

            ],

          ),

        ),

        const Spacer(),

        InkWell(

          onTap: onSkip,

          child: const Padding(

            padding: EdgeInsets.symmetric(vertical: 4, horizontal: 2),

            child: Text(

              'Bỏ qua',

              style: TextStyle(color: kTextGray, fontSize: 13),

            ),

          ),

        ),

      ],

    );

  }

}



class _OnboardingPage extends StatelessWidget {

  final _OnboardingData data;

  const _OnboardingPage({required this.data});



  @override

  Widget build(BuildContext context) {

    return Column(

      crossAxisAlignment: CrossAxisAlignment.start,

      children: [

        Expanded(

          child: Container(

            width: double.infinity,

            padding: const EdgeInsets.all(24),

            decoration: BoxDecoration(

              color: kBlueSoft,

              borderRadius: BorderRadius.circular(24),

            ),

            child: Center(child: data.illustration),

          ),

        ),

        const SizedBox(height: 28),

        Text(

          data.title,

          style: const TextStyle(

            fontSize: 24,

            height: 1.25,

            fontWeight: FontWeight.w800,

            color: kTextDark,

          ),

        ),

        const SizedBox(height: 8),

        Text(

          data.subtitle,

          style: const TextStyle(fontSize: 14, height: 1.5, color: kTextGray),

        ),

        const SizedBox(height: 24),

      ],

    );

  }

}



class _Dot extends StatelessWidget {

  final bool active;

  const _Dot({required this.active});



  @override

  Widget build(BuildContext context) {

    return AnimatedContainer(

      duration: const Duration(milliseconds: 250),

      margin: const EdgeInsets.only(right: 6),

      width: active ? 24 : 8,

      height: 8,

      decoration: BoxDecoration(

        color: active ? kBlue : kDotGray,

        borderRadius: BorderRadius.circular(4),

      ),

    );

  }

}



// ───────────────────────── Hình minh họa ─────────────────────────

class _WhiteCard extends StatelessWidget {

  final Widget child;

  const _WhiteCard({required this.child});



  @override

  Widget build(BuildContext context) {

    return Container(

      width: double.infinity,

      padding: const EdgeInsets.all(14),

      decoration: BoxDecoration(

        color: Colors.white,

        borderRadius: BorderRadius.circular(14),

        boxShadow: const [

          BoxShadow(

            color: Color(0x14000000),

            blurRadius: 8,

            offset: Offset(0, 2),

          ),

        ],

      ),

      child: child,

    );

  }

}



class _Bar extends StatelessWidget {

  final double widthFactor;

  const _Bar([this.widthFactor = 1]);



  @override

  Widget build(BuildContext context) {

    return FractionallySizedBox(

      widthFactor: widthFactor,

      alignment: Alignment.centerLeft,

      child: Container(

        height: 6,

        decoration: BoxDecoration(

          color: kBarGray,

          borderRadius: BorderRadius.circular(3),

        ),

      ),

    );

  }

}



class _CheckCircle extends StatelessWidget {

  final bool checked;

  const _CheckCircle({required this.checked});



  @override

  Widget build(BuildContext context) {

    return Container(

      width: 20,

      height: 20,

      decoration: BoxDecoration(

        shape: BoxShape.circle,

        color: checked ? kBlue : Colors.transparent,

        border: checked ? null : Border.all(color: kBarGray, width: 1.5),

      ),

      child: checked

          ? const Icon(Icons.check, color: Colors.white, size: 14)

          : null,

    );

  }

}



class _Chip extends StatelessWidget {

  final String text;

  final Color background;

  final Color foreground;

  const _Chip(this.text, this.background, this.foreground);



  @override

  Widget build(BuildContext context) {

    return Container(

      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),

      decoration: BoxDecoration(

        color: background,

        borderRadius: BorderRadius.circular(6),

      ),

      child: Text(

        text,

        style: TextStyle(

          color: foreground,

          fontSize: 11,

          fontWeight: FontWeight.w600,

        ),

      ),

    );

  }

}



/// Bước 1: danh sách việc cần làm

class _ChecklistIllustration extends StatelessWidget {

  const _ChecklistIllustration();



  Widget _row(bool checked) => Padding(

        padding: const EdgeInsets.only(bottom: 10),

        child: _WhiteCard(

          child: Row(

            children: [

              _CheckCircle(checked: checked),

              const SizedBox(width: 12),

              const Expanded(child: _Bar()),

            ],

          ),

        ),

      );



  @override

  Widget build(BuildContext context) {

    return Column(

      mainAxisSize: MainAxisSize.min,

      children: [_row(true), _row(false), _row(false)],

    );

  }

}



/// Bước 2: thẻ phân loại nhóm công việc

class _CategoryIllustration extends StatelessWidget {

  const _CategoryIllustration();



  Widget _card(String label, Color bg, Color fg) => Padding(

        padding: const EdgeInsets.only(bottom: 10),

        child: _WhiteCard(

          child: Column(

            crossAxisAlignment: CrossAxisAlignment.start,

            children: [

              _Chip(label, bg, fg),

              const SizedBox(height: 10),

              const _Bar(),

              const SizedBox(height: 6),

              const _Bar(0.6),

            ],

          ),

        ),

      );



  @override

  Widget build(BuildContext context) {

    return Column(

      mainAxisSize: MainAxisSize.min,

      children: [

        _card('Học tập', kChipBlueBg, kBlue),

        _card('Cuộc sống', kChipOrangeBg, kChipOrangeText),

      ],

    );

  }

}



/// Bước 3: chuông + thông báo nhắc nhở

class _ReminderIllustration extends StatelessWidget {

  const _ReminderIllustration();



  @override

  Widget build(BuildContext context) {

    return _WhiteCard(

      child: Column(

        mainAxisSize: MainAxisSize.min,

        children: [

          Container(

            width: 56,

            height: 56,

            decoration: const BoxDecoration(

              color: kBlueSoft,

              shape: BoxShape.circle,

            ),

            child: const Icon(Icons.notifications_none_rounded,

                color: kBlue, size: 28),

          ),

          const SizedBox(height: 12),

          Container(

            padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),

            decoration: BoxDecoration(

              border: Border.all(color: kBarGray),

              borderRadius: BorderRadius.circular(10),

            ),

            child: const Row(

              mainAxisSize: MainAxisSize.min,

              children: [

                CircleAvatar(radius: 3, backgroundColor: kBlue),

                SizedBox(width: 6),

                Text(

                  'Ôn bài Toán lúc 19:00',

                  style: TextStyle(fontSize: 11, color: kTextDark),

                ),

              ],

            ),

          ),

        ],

      ),

    );

  }

}



// ───────────────────────── Màn hình chính (placeholder) ─────────────────────────

class HomeScreen extends StatefulWidget {

  const HomeScreen({super.key});



  @override

  State<HomeScreen> createState() => _HomeScreenState();

}



class _HomeScreenState extends State<HomeScreen> {

  int _currentTab = 0; // 0: Trang chủ, 1: Danh sách

  String _selectedCategory = 'Tất cả';

  String _searchQuery = '';



  // Dữ liệu mẫu khởi tạo theo đúng thiết kế

  final List<TaskItem> _tasks = [

    TaskItem(id: '1', title: 'Nộp bài tập Lập trình di động', category: 'Học tập', time: 'Hôm nay, 09:00', isDone: true, isUrgent: true),

    TaskItem(id: '2', title: 'Ôn chương 3 – Cấu trúc dữ liệu', category: 'Học tập', time: 'Hôm nay, 14:00', isDone: false),

    TaskItem(id: '3', title: 'Đi chợ mua đồ cho tuần', category: 'Cuộc sống', time: 'Hôm nay, 17:30', isDone: false),

    TaskItem(id: '4', title: 'Họp nhóm đồ án', category: 'Học tập', time: 'Thứ Năm, 20:00', isDone: false),

    TaskItem(id: '5', title: 'Tập thể dục 30 phút', category: 'Cuộc sống', time: 'Hôm nay, 06:30', isDone: true),

    TaskItem(id: '6', title: 'Đọc 20 trang sách', category: 'Cuộc sống', time: 'Hôm nay, 21:00', isDone: true),

  ];



  void _toggleTaskStatus(String id) {
    final index = _tasks.indexWhere((task) => task.id == id);
    if (index == -1) return;

    setState(() {
      _tasks[index].isDone = !_tasks[index].isDone;
    });
  }



  @override

  Widget build(BuildContext context) {

    return Scaffold(

      backgroundColor: const Color(0xFFF8FAFC),

      body: SafeArea(

        child: _currentTab == 0 ? _buildHomeTab() : _buildListTab(),

      ),

      // Floating Action Button nút bấm (+) ở giữa

      floatingActionButton: FloatingActionButton(

        onPressed: () {

          ScaffoldMessenger.of(context).showSnackBar(

            const SnackBar(content: Text('Chức năng thêm công việc mới')),

          );

        },

        backgroundColor: const Color(0xFF2F5BEA),

        shape: const CircleBorder(),

        elevation: 4,

        child: const Icon(Icons.add, color: Colors.white, size: 30),

      ),

      floatingActionButtonLocation: FloatingActionButtonLocation.centerDocked,

      bottomNavigationBar: BottomAppBar(

        shape: const CircularNotchedRectangle(),

        notchMargin: 8.0,

        color: Colors.white,

        elevation: 10,

        child: SizedBox(

          height: 60,

          child: Row(

            mainAxisAlignment: MainAxisAlignment.spaceAround,

            children: [

              _buildNavItem(0, Icons.home_rounded, 'Trang chủ'),

              _buildNavItem(1, Icons.format_list_bulleted_rounded, 'Danh sách'),

              const SizedBox(width: 48), // Khoảng trống cho FAB ở giữa

              _buildNavItem(2, Icons.notifications_none_rounded, 'Thông báo'),

              _buildNavItem(3, Icons.tune_rounded, 'Cài đặt'),

            ],

          ),

        ),

      ),

    );

  }



  Widget _buildNavItem(int index, IconData icon, String label) {

    final isSelected = _currentTab == index;

    return InkWell(

      onTap: () {

        if (index <= 1) setState(() => _currentTab = index); // Hai tab này hiện đã được triển khai.

      },

      child: Column(

        mainAxisSize: MainAxisSize.min,

        children: [

          Icon(icon, color: isSelected ? const Color(0xFF2F5BEA) : const Color(0xFF94A3B8)),

          const SizedBox(height: 2),

          Text(

            label,

            style: TextStyle(

              fontSize: 11,

              fontWeight: isSelected ? FontWeight.bold : FontWeight.normal,

              color: isSelected ? const Color(0xFF2F5BEA) : const Color(0xFF94A3B8),

            ),

          ),

        ],

      ),

    );

  }



  // =========================================================================

  // MÀN HÌNH TRANG CHỦ (TAB 0)

  // =========================================================================

  Widget _buildHomeTab() {

    final totalCount = _tasks.length;

    final doneCount = _tasks.where((t) => t.isDone).length;

    final int percentage = totalCount > 0 ? ((doneCount / totalCount) * 100).round() : 0;



    final studyRemaining = _tasks.where((t) => t.category == 'Học tập' && !t.isDone).length;

    final lifeRemaining = _tasks.where((t) => t.category == 'Cuộc sống' && !t.isDone).length;



    return SingleChildScrollView(

      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 16),

      child: Column(

        crossAxisAlignment: CrossAxisAlignment.start,

        children: [

          // 1. Header Bar

          Row(

            children: [

              const CircleAvatar(

                radius: 20,

                backgroundColor: Color(0xFFDCE4FB),

                child: Text('MA', style: TextStyle(color: Color(0xFF2F5BEA), fontWeight: FontWeight.bold)),

              ),

              const SizedBox(width: 12),

              const Column(

                crossAxisAlignment: CrossAxisAlignment.start,

                children: [

                  Text('Thứ Ba, 20 tháng 10', style: TextStyle(color: Color(0xFF64748B), fontSize: 12)),

                  Text('Chào UTH!', style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),

                ],

              ),

              const Spacer(),

              Stack(

                children: [

                  IconButton(

                    onPressed: () {},

                    icon: const Icon(Icons.notifications_none_rounded, size: 28),

                  ),

                  Positioned(

                    right: 12,

                    top: 12,

                    child: Container(

                      width: 8,

                      height: 8,

                      decoration: const BoxDecoration(color: Colors.red, shape: BoxShape.circle),

                    ),

                  )

                ],

              ),

            ],

          ),

          const SizedBox(height: 20),



          // 2. Thẻ Tiến độ (Progress Card)

          Container(

            padding: const EdgeInsets.all(20),

            decoration: BoxDecoration(

              color: const Color(0xFF2F5BEA),

              borderRadius: BorderRadius.circular(20),

            ),

            child: Row(

              children: [

                Expanded(

                  child: Column(

                    crossAxisAlignment: CrossAxisAlignment.start,

                    children: [

                      const Text('Tiến độ hôm nay', style: TextStyle(color: Colors.white70, fontSize: 13)),

                      const SizedBox(height: 6),

                      Text('$doneCount/$totalCount việc', style: const TextStyle(color: Colors.white, fontSize: 24, fontWeight: FontWeight.bold)),

                      const SizedBox(height: 4),

                      const Text('Bắt đầu từ việc nhỏ nhất nhé.', style: TextStyle(color: Colors.white70, fontSize: 12)),

                    ],

                  ),

                ),

                Stack(

                  alignment: Alignment.center,

                  children: [

                    SizedBox(

                      width: 60,

                      height: 60,

                      child: CircularProgressIndicator(

                        value: totalCount > 0 ? doneCount / totalCount : 0,

                        backgroundColor: Colors.white24,

                        color: Colors.white,

                        strokeWidth: 6,

                      ),

                    ),

                    Text('$percentage%', style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold, fontSize: 13)),

                  ],

                ),

              ],

            ),

          ),

          const SizedBox(height: 20),



          // 3. Thẻ Nhóm (Category Cards)

          Row(

            children: [

              Expanded(child: _buildCategoryCard('Học tập', '$studyRemaining việc còn lại', Icons.school_outlined, const Color(0xFFE8ECFB), const Color(0xFF2F5BEA))),

              const SizedBox(width: 12),

              Expanded(child: _buildCategoryCard('Cuộc sống', '$lifeRemaining việc còn lại', Icons.home_outlined, const Color(0xFFFDE9DA), const Color(0xFFC2612A))),

            ],

          ),

          const SizedBox(height: 24),



          // 4. Danh sách Việc hôm nay

          Row(

            mainAxisAlignment: MainAxisAlignment.spaceBetween,

            children: [

              const Text('Việc hôm nay', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),

              TextButton(

                onPressed: () => setState(() => _currentTab = 1),

                child: const Text('Xem tất cả', style: TextStyle(color: Color(0xFF2F5BEA))),

              ),

            ],

          ),

          const SizedBox(height: 8),

          ListView.builder(

            shrinkWrap: true,

            physics: const NeverScrollableScrollPhysics(),

            itemCount: _tasks.length > 4 ? 4 : _tasks.length,

            itemBuilder: (context, index) => _buildTaskTile(_tasks[index]),

          ),

        ],

      ),

    );

  }



  // =========================================================================

  // MÀN HÌNH DANH SÁCH (TAB 1)

  // =========================================================================

  Widget _buildListTab() {

    final pendingTasks = _tasks.where((t) {

      final matchesCat = _selectedCategory == 'Tất cả' || t.category == _selectedCategory;

      final matchesSearch = t.title.toLowerCase().contains(_searchQuery.toLowerCase());

      return !t.isDone && matchesCat && matchesSearch;

    }).toList();



    final completedTasks = _tasks.where((t) {

      final matchesCat = _selectedCategory == 'Tất cả' || t.category == _selectedCategory;

      final matchesSearch = t.title.toLowerCase().contains(_searchQuery.toLowerCase());

      return t.isDone && matchesCat && matchesSearch;

    }).toList();



    return Padding(

      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 16),

      child: Column(

        crossAxisAlignment: CrossAxisAlignment.start,

        children: [

          Row(

            mainAxisAlignment: MainAxisAlignment.spaceBetween,

            children: [

              const Text('Danh sách', style: TextStyle(fontSize: 26, fontWeight: FontWeight.bold)),

              Text('${_tasks.where((t) => !t.isDone).length} việc chưa xong', style: const TextStyle(color: Color(0xFF64748B), fontSize: 13)),

            ],

          ),

          const SizedBox(height: 16),



          // Search Bar

          TextField(

            onChanged: (val) => setState(() => _searchQuery = val),

            decoration: InputDecoration(

              hintText: 'Tìm công việc',

              prefixIcon: const Icon(Icons.search, color: Color(0xFF94A3B8)),

              filled: true,

              fillColor: const Color(0xFFF1F5F9),

              contentPadding: const EdgeInsets.symmetric(vertical: 10),

              border: OutlineInputBorder(borderRadius: BorderRadius.circular(12), borderSide: BorderSide.none),

            ),

          ),

          const SizedBox(height: 16),



          // Filter Chips

          Row(

            children: ['Tất cả', 'Học tập', 'Cuộc sống'].map((cat) {

              final isSelected = _selectedCategory == cat;

              return Padding(

                padding: const EdgeInsets.only(right: 8),

                child: ChoiceChip(

                  label: Text(cat),

                  selected: isSelected,

                  selectedColor: const Color(0xFF1E293B),

                  backgroundColor: Colors.white,

                  labelStyle: TextStyle(color: isSelected ? Colors.white : const Color(0xFF64748B), fontWeight: FontWeight.w600),

                  onSelected: (_) => setState(() => _selectedCategory = cat),

                  shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20)),

                ),

              );

            }).toList(),

          ),

          const SizedBox(height: 16),



          // Danh sách cuộn

          Expanded(

            child: ListView(

              children: [

                if (pendingTasks.isNotEmpty) ...[

                  const Text('CẦN LÀM', style: TextStyle(fontSize: 12, fontWeight: FontWeight.bold, color: Color(0xFF64748B))),

                  const SizedBox(height: 8),

                  ...pendingTasks.map((task) => _buildTaskTile(task)),

                ],

                if (completedTasks.isNotEmpty) ...[

                  const SizedBox(height: 16),

                  const Text('ĐÃ XONG', style: TextStyle(fontSize: 12, fontWeight: FontWeight.bold, color: Color(0xFF64748B))),

                  const SizedBox(height: 8),

                  ...completedTasks.map((task) => _buildTaskTile(task)),

                ],

              ],

            ),

          ),

        ],

      ),

    );

  }



  // Widget Thẻ danh mục

  Widget _buildCategoryCard(String title, String subtitle, IconData icon, Color bg, Color iconColor) {

    return Container(

      padding: const EdgeInsets.all(16),

      decoration: BoxDecoration(color: Colors.white, borderRadius: BorderRadius.circular(16)),

      child: Column(

        crossAxisAlignment: CrossAxisAlignment.start,

        children: [

          Container(

            padding: const EdgeInsets.all(8),

            decoration: BoxDecoration(color: bg, borderRadius: BorderRadius.circular(10)),

            child: Icon(icon, color: iconColor, size: 20),

          ),

          const SizedBox(height: 12),

          Text(title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 15)),

          const SizedBox(height: 2),

          Text(subtitle, style: const TextStyle(color: Color(0xFF64748B), fontSize: 12)),

        ],

      ),

    );

  }



  // Widget Item Công việc

  Widget _buildTaskTile(TaskItem task) {

    final bool isStudy = task.category == 'Học tập';

    return Container(

      margin: const EdgeInsets.only(bottom: 10),

      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),

      decoration: BoxDecoration(

        color: Colors.white,

        borderRadius: BorderRadius.circular(14),

      ),

      child: Row(

        children: [

          GestureDetector(

            onTap: () => _toggleTaskStatus(task.id),

            child: Container(

              width: 24,

              height: 24,

              decoration: BoxDecoration(

                shape: BoxShape.circle,

                color: task.isDone ? const Color(0xFF2F5BEA) : Colors.transparent,

                border: Border.all(color: task.isDone ? const Color(0xFF2F5BEA) : const Color(0xFFCBD5E1), width: 2),

              ),

              child: task.isDone ? const Icon(Icons.check, size: 16, color: Colors.white) : null,

            ),

          ),

          const SizedBox(width: 12),

          Expanded(

            child: Column(

              crossAxisAlignment: CrossAxisAlignment.start,

              children: [

                Text(

                  task.title,

                  style: TextStyle(

                    fontSize: 14,

                    fontWeight: FontWeight.w600,

                    decoration: task.isDone ? TextDecoration.lineThrough : null,

                    color: task.isDone ? const Color(0xFF94A3B8) : const Color(0xFF0F172A),

                  ),

                ),

                const SizedBox(height: 4),

                Row(

                  children: [

                    Container(

                      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),

                      decoration: BoxDecoration(

                        color: isStudy ? const Color(0xFFE8ECFB) : const Color(0xFFFDE9DA),

                        borderRadius: BorderRadius.circular(6),

                      ),

                      child: Text(

                        task.category,

                        style: TextStyle(fontSize: 10, fontWeight: FontWeight.bold, color: isStudy ? const Color(0xFF2F5BEA) : const Color(0xFFC2612A)),

                      ),

                    ),

                    const SizedBox(width: 8),

                    Text(task.time, style: const TextStyle(fontSize: 11, color: Color(0xFF94A3B8))),

                  ],

                ),

              ],

            ),

          ),

          if (task.isUrgent && !task.isDone)

            Container(

              padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),

              margin: const EdgeInsets.only(right: 8),

              decoration: BoxDecoration(color: const Color(0xFFFEE2E2), borderRadius: BorderRadius.circular(6)),

              child: const Text('Gấp', style: TextStyle(color: Color(0xFFEF4444), fontSize: 10, fontWeight: FontWeight.bold)),

            ),

          const Icon(Icons.chevron_right, color: Color(0xFFCBD5E1)),

        ],

      ),

    );

  }

}