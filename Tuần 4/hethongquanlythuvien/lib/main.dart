import 'package:flutter/material.dart';

void main() {
  runApp(const LibraryApp());
}

// ───────────────────────── 1. MÔ HÌNH DỮ LIỆU (MODELS) ─────────────────────────
class Book {
  final String id;
  final String title;
  bool isSelected; // Trạng thái checkbox ở màn hình mượn
  bool isBorrowed; // Trạng thái sách đã mượn hay chưa
  String? borrowedByStudentName; // Tên sinh viên mượn

  Book({
    required this.id,
    required this.title,
    this.isSelected = false,
    this.isBorrowed = false,
    this.borrowedByStudentName,
  });
}

class Student {
  final String id;
  final String name;
  List<Book> borrowedBooks;

  Student({
    required this.id,
    required this.name,
    List<Book>? borrowedBooks,
  }) : borrowedBooks = borrowedBooks ?? [];
}
// ───────────────────────── 2. CẤU HÌNH ỨNG DỤNG ─────────────────────────
class LibraryApp extends StatelessWidget {
  const LibraryApp({super.key});
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Hệ thống Quản lý Thư viện',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        primaryColor: const Color(0xFF2F5BEA),
        scaffoldBackgroundColor: const Color(0xFFF8FAFC),
        appBarTheme: const AppBarTheme(
          backgroundColor: Colors.white,
          foregroundColor: Colors.black,
          elevation: 0,
          centerTitle: true,
        ),
      ),
      home: const MainLibraryScreen(),
    );
  }
}
// ───────────────────────── 3. MÀN HÌNH CHÍNH & CHUYỂN TAB ─────────────────────────
class MainLibraryScreen extends StatefulWidget {
  const MainLibraryScreen({super.key});

  @override
  State<MainLibraryScreen> createState() => _MainLibraryScreenState();
}

class _MainLibraryScreenState extends State<MainLibraryScreen> {
  int _currentTab = 0; // 0: Quản lý, 1: DS Sách, 2: Sinh viên

  // Dữ liệu danh sách sách khởi tạo
  final List<Book> _books = [
    Book(id: 'b1', title: 'Flutter Apprentice '),
    Book(id: 'b2', title: 'How to Build Android Applications with Kotlin'),
    Book(id: 'b3', title: 'System Design Interview '),
    Book(id: 'b4', title: 'Cache Memory: Principles and Applications '),
  ];

  // Dữ liệu danh sách sinh viên khởi tạo
  final List<Student> _students = [
    Student(id: 's1', name: 'Liễu Như Yên'),
    Student(id: 's2', name: 'Phó Thừa Trạch'),
    Student(id: 's3', name: 'Cố Cảnh Thâm'),
  ];

  late Student _activeStudent;

  @override
  void initState() {
    super.initState();
    _activeStudent = _students[0]; // Mặc định chọn sinh viên đầu tiên
  }

  // Xử lý mượn sách
  void _borrowSelectedBooks() {
    final selectedBooks = _books.where((b) => b.isSelected && !b.isBorrowed).toList();

    if (selectedBooks.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Vui lòng chọn ít nhất 1 cuốn sách chưa mượn!')),
      );
      return;
    }

    setState(() {
      for (var book in selectedBooks) {
        book.isBorrowed = true;
        book.borrowedByStudentName = _activeStudent.name;
        book.isSelected = false;
        _activeStudent.borrowedBooks.add(book);
      }
    });

    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text('Đã mượn thành công ${selectedBooks.length} cuốn sách cho ${_activeStudent.name}')),
    );
  }

  // Thêm sách mới
  void _addNewBook(String title) {
    if (title.trim().isEmpty) return;
    setState(() {
      _books.add(Book(
        id: DateTime.now().millisecondsSinceEpoch.toString(),
        title: title.trim(),
      ));
    });
  }

  // Thêm sinh viên mới
  void _addNewStudent(String name) {
    if (name.trim().isEmpty) return;
    setState(() {
      _students.add(Student(
        id: DateTime.now().millisecondsSinceEpoch.toString(),
        name: name.trim(),
      ));
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text(
          'Hệ thống\nQuản lý Thư viện',
          textAlign: TextAlign.center,
          style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
        ),
      ),
      body: SafeArea(
        child: _buildCurrentTabContent(),
      ),
      bottomNavigationBar: BottomNavigationBar(
        currentIndex: _currentTab,
        onTap: (index) => setState(() => _currentTab = index),
        selectedItemColor: const Color(0xFF2F5BEA),
        unselectedItemColor: Colors.grey,
        items: const [
          BottomNavigationBarItem(
            icon: Icon(Icons.home_rounded),
            label: 'Quản lý',
          ),
          BottomNavigationBarItem(
            icon: Icon(Icons.article_outlined),
            label: 'DS Sách',
          ),
          BottomNavigationBarItem(
            icon: Icon(Icons.person_outline),
            label: 'Sinh viên',
          ),
        ],
      ),
    );
  }

  Widget _buildCurrentTabContent() {
    switch (_currentTab) {
      case 0:
        return _buildBorrowTab();
      case 1:
        return _buildBookListTab();
      case 2:
        return _buildStudentListTab();
      default:
        return _buildBorrowTab();
    }
  }

  // ──────────────── TAB 1: QUẢN LÝ MƯỢN SÁCH (GIỐNG 100% GIAO DIỆN SLIDE) ────────────────
  Widget _buildBorrowTab() {
    final availableBooks = _books.where((b) => !b.isBorrowed).toList();

    return SingleChildScrollView(
      padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Section: Sinh viên
          const Text(
            'Sinh viên',
            style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: Container(
                  padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    border: Border.all(color: Colors.grey.shade300),
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: Text(
                    _activeStudent.name,
                    style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w600),
                  ),
                ),
              ),
              const SizedBox(width: 12),
              ElevatedButton(
                onPressed: _showChangeStudentDialog,
                style: ElevatedButton.styleFrom(
                  backgroundColor: const Color(0xFF2F5BEA),
                  foregroundColor: Colors.white,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(10),
                  ),
                  padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
                ),
                child: const Text('Thay đổi', style: TextStyle(fontWeight: FontWeight.bold)),
              ),
            ],
          ),
          const SizedBox(height: 24),

          // Section: Danh sách sách (Khung xám chứa danh sách)
          const Text(
            'Danh sách sách',
            style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 8),
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: const Color(0xFFE2E8F0), // Nền xám nhạt như hình slide
              borderRadius: BorderRadius.circular(16),
            ),
            child: availableBooks.isEmpty
                ? const Padding(
                    padding: EdgeInsets.all(16.0),
                    child: Center(
                      child: Text(
                        'Đã mượn hết sách trong thư viện!',
                        style: TextStyle(color: Colors.grey),
                      ),
                    ),
                  )
                : Column(
                    children: availableBooks.map((book) {
                      return Container(
                        margin: const EdgeInsets.only(bottom: 10),
                        decoration: BoxDecoration(
                          color: Colors.white,
                          borderRadius: BorderRadius.circular(12),
                        ),
                        child: CheckboxListTile(
                          value: book.isSelected,
                          activeColor: const Color(0xFF2F5BEA),
                          title: Text(
                            book.title,
                            style: const TextStyle(fontSize: 14, fontWeight: FontWeight.w500),
                          ),
                          controlAffinity: ListTileControlAffinity.leading,
                          onChanged: (val) {
                            setState(() {
                              book.isSelected = val ?? false;
                            });
                          },
                        ),
                      );
                    }).toList(),
                  ),
          ),
          const SizedBox(height: 24),

          // Nút "Thêm" (Thực hiện mượn sách)
          SizedBox(
            width: double.infinity,
            height: 48,
            child: ElevatedButton(
              onPressed: _borrowSelectedBooks,
              style: ElevatedButton.styleFrom(
                backgroundColor: const Color(0xFF2F5BEA),
                foregroundColor: Colors.white,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
              ),
              child: const Text(
                'Thêm',
                style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
              ),
            ),
          ),
          const SizedBox(height: 32),

          // Hiển thị danh sách sách sinh viên hiện tại đã mượn
          Text(
            'Sách ${_activeStudent.name} đang mượn:',
            style: const TextStyle(fontSize: 15, fontWeight: FontWeight.bold, color: Colors.grey),
          ),
          const SizedBox(height: 8),
          if (_activeStudent.borrowedBooks.isEmpty)
            const Text('Chưa mượn cuốn sách nào.', style: TextStyle(color: Colors.grey, fontStyle: FontStyle.italic))
          else
            Column(
              children: _activeStudent.borrowedBooks.map((b) {
                return Card(
                  margin: const EdgeInsets.only(bottom: 6),
                  child: ListTile(
                    leading: const Icon(Icons.bookmark, color: Color(0xFF2F5BEA)),
                    title: Text(b.title),
                    trailing: TextButton(
                      onPressed: () {
                        setState(() {
                          b.isBorrowed = false;
                          b.borrowedByStudentName = null;
                          _activeStudent.borrowedBooks.remove(b);
                        });
                      },
                      child: const Text('Trả sách', style: TextStyle(color: Colors.red)),
                    ),
                  ),
                );
              }).toList(),
            ),
        ],
      ),
    );
  }

  // ──────────────── TAB 2: QUẢN LÝ DANH SÁCH SÁCH ────────────────
  Widget _buildBookListTab() {
    return Padding(
      padding: const EdgeInsets.all(16.0),
      child: Column(
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text('Tổng số: ${_books.length} sách', style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
              IconButton(
                icon: const Icon(Icons.add_circle, color: Color(0xFF2F5BEA), size: 30),
                onPressed: _showAddBookDialog,
              )
            ],
          ),
          const SizedBox(height: 10),
          Expanded(
            child: ListView.builder(
              itemCount: _books.length,
              itemBuilder: (context, index) {
                final book = _books[index];
                return Card(
                  margin: const EdgeInsets.only(bottom: 8),
                  child: ListTile(
                    leading: Icon(
                      book.isBorrowed ? Icons.remove_circle : Icons.check_circle,
                      color: book.isBorrowed ? Colors.orange : Colors.green,
                    ),
                    title: Text(book.title, style: const TextStyle(fontWeight: FontWeight.w600)),
                    subtitle: Text(
                      book.isBorrowed ? 'Đã mượn bởi: ${book.borrowedByStudentName}' : 'Sẵn sàng cho mượn',
                      style: TextStyle(color: book.isBorrowed ? Colors.red : Colors.green, fontSize: 12),
                    ),
                  ),
                );
              },
            ),
          )
        ],
      ),
    );
  }

  // ──────────────── TAB 3: QUẢN LÝ DANH SÁCH SINH VIÊN ────────────────
  Widget _buildStudentListTab() {
    return Padding(
      padding: const EdgeInsets.all(16.0),
      child: Column(
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text('Tổng số: ${_students.length} sinh viên', style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
              IconButton(
                icon: const Icon(Icons.person_add, color: Color(0xFF2F5BEA), size: 30),
                onPressed: _showAddStudentDialog,
              )
            ],
          ),
          const SizedBox(height: 10),
          Expanded(
            child: ListView.builder(
              itemCount: _students.length,
              itemBuilder: (context, index) {
                final student = _students[index];
                return Card(
                  margin: const EdgeInsets.only(bottom: 8),
                  child: ListTile(
                    leading: const CircleAvatar(
                      backgroundColor: Color(0xFFE8ECFB),
                      child: Icon(Icons.person, color: Color(0xFF2F5BEA)),
                    ),
                    title: Text(student.name, style: const TextStyle(fontWeight: FontWeight.bold)),
                    subtitle: Text('Đã mượn: ${student.borrowedBooks.length} cuốn sách'),
                  ),
                );
              },
            ),
          )
        ],
      ),
    );
  }

  // ──────────────── DIALOGS VÀ POPUP HỖ TRỢ ────────────────
  void _showChangeStudentDialog() {
    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('Chọn sinh viên'),
          content: SizedBox(
            width: double.maxFinite,
            child: ListView.builder(
              shrinkWrap: true,
              itemCount: _students.length,
              itemBuilder: (context, index) {
                final st = _students[index];
                return ListTile(
                  title: Text(st.name),
                  trailing: st.id == _activeStudent.id ? const Icon(Icons.check, color: Color(0xFF2F5BEA)) : null,
                  onTap: () {
                    setState(() {
                      _activeStudent = st;
                    });
                    Navigator.pop(context);
                  },
                );
              },
            ),
          ),
        );
      },
    );
  }

  void _showAddBookDialog() {
    final controller = TextEditingController();
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Thêm sách mới'),
        content: TextField(
          controller: controller,
          decoration: const InputDecoration(hintText: 'Nhập tên sách...'),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context), child: const Text('Hủy')),
          ElevatedButton(
            onPressed: () {
              _addNewBook(controller.text);
              Navigator.pop(context);
            },
            child: const Text('Thêm'),
          )
        ],
      ),
    );
  }

  void _showAddStudentDialog() {
    final controller = TextEditingController();
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Thêm sinh viên mới'),
        content: TextField(
          controller: controller,
          decoration: const InputDecoration(hintText: 'Nhập tên sinh viên...'),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context), child: const Text('Hủy')),
          ElevatedButton(
            onPressed: () {
              _addNewStudent(controller.text);
              Navigator.pop(context);
            },
            child: const Text('Thêm'),
          )
        ],
      ),
    );
  }
}