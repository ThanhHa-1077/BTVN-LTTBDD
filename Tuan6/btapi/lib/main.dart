import 'dart:async';
import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

/// API lấy dữ liệu sản phẩm (GET)
const String kProductApi =
    'https://mock.apidog.com/m1/890655-872447-default/v2/product';

const Color kBlue = Color(0xFF2196F3);
const Color kPriceRed = Color(0xFFD50000);

void main() => runApp(const MyApp());

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'UTH SmartTasks',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        colorSchemeSeed: kBlue,
        scaffoldBackgroundColor: Colors.white,
      ),
      home: const ProductDetailScreen(),
    );
  }
}

// ============================================================
// MODEL
// ============================================================
class Product {
  final String name;
  final String price;
  final String description;
  final String imageUrl;

  const Product({
    required this.name,
    required this.price,
    required this.description,
    required this.imageUrl,
  });

  /// Đọc JSON linh hoạt: tự tìm field tên / giá / mô tả / ảnh
  /// dù API đặt tên field khác nhau hoặc lồng bên trong object khác.
  factory Product.fromJson(Map<String, dynamic> json) {
    final flat = <String, dynamic>{};
    _flatten(json, flat);

    // --- Tên & giá ---
    final name =
        _findValue(flat, ['name', 'title', 'productname'])?.toString() ?? '';
    final price = _formatPrice(_findValue(flat, ['price', 'cost', 'amount']));

    // --- Ảnh ---
    var imageUrl = _findValue(flat, [
          'image',
          'imageurl',
          'image_url',
          'img',
          'thumbnail',
          'thumb',
          'photo',
          'picture',
          'pic',
          'cover',
          'avatar',
          'url',
          'src',
        ])?.toString() ??
        '';
    if (!_looksLikeUrl(imageUrl)) {
      // Không thấy field ảnh: lấy giá trị đầu tiên trông giống đường dẫn URL
      imageUrl = flat.values
          .map((v) => v.toString())
          .firstWhere(_looksLikeUrl, orElse: () => '');
    }
    imageUrl = imageUrl.trim();
    if (imageUrl.startsWith('//')) imageUrl = 'https:$imageUrl';

    // --- Mô tả ---
    var description = _findValue(flat, [
          'description',
          'desc',
          'detail',
          'details',
          'content',
          'about',
          'summary',
          'info',
          'body',
        ])?.toString() ??
        '';
    if (description.isEmpty) {
      // Không thấy field mô tả: lấy chuỗi dài nhất (không phải tên / URL)
      var best = '';
      for (final v in flat.values) {
        if (v is! String || v == name || _looksLikeUrl(v)) continue;
        if (v.length > best.length) best = v;
      }
      if (best.length >= 20) description = best;
    }

    return Product(
      name: name,
      price: price,
      description: description,
      imageUrl: imageUrl,
    );
  }
}

/// Gom toàn bộ field (kể cả lồng nhau) vào một map phẳng, key viết thường.
/// Field ở cấp ngoài được ưu tiên hơn field lồng bên trong.
void _flatten(dynamic node, Map<String, dynamic> out) {
  if (node is List) {
    for (final item in node) {
      _flatten(item, out);
    }
    return;
  }
  if (node is! Map) return;

  final nested = <dynamic>[];
  node.forEach((k, v) {
    final key = k.toString().toLowerCase();
    if (v is Map) {
      nested.add(v);
    } else if (v is List) {
      if (v.isNotEmpty && v.first is! Map && v.first is! List) {
        out.putIfAbsent(key, () => v.first); // vd: "images": ["url1", "url2"]
      } else {
        nested.add(v);
      }
    } else if (v != null) {
      out.putIfAbsent(key, () => v);
    }
  });
  for (final n in nested) {
    _flatten(n, out);
  }
}

bool _hasText(dynamic v) => v != null && v.toString().trim().isNotEmpty;

/// Tìm theo tên field: ưu tiên khớp chính xác, sau đó khớp một phần.
dynamic _findValue(Map<String, dynamic> flat, List<String> keys) {
  for (final k in keys) {
    final v = flat[k.toLowerCase()];
    if (_hasText(v)) return v;
  }
  for (final e in flat.entries) {
    if (!_hasText(e.value)) continue;
    if (keys.any((k) => e.key.contains(k.toLowerCase()))) return e.value;
  }
  return null;
}

bool _looksLikeUrl(String s) {
  final t = s.trim();
  return t.startsWith('http://') ||
      t.startsWith('https://') ||
      t.startsWith('//');
}

/// 4000000 -> "4.000.000₫"
String _formatPrice(dynamic v) {
  if (v == null) return '';
  final n = v is num ? v : num.tryParse(v.toString());
  if (n == null) return v.toString(); // API đã trả sẵn chuỗi giá
  final s = n.round().toString();
  final buf = StringBuffer();
  for (var i = 0; i < s.length; i++) {
    final left = s.length - i;
    buf.write(s[i]);
    if (left > 1 && left % 3 == 1) buf.write('.');
  }
  return '$buf₫';
}

// ============================================================
// GỌI API
// ============================================================
Future<Product> fetchProduct() async {
  final response = await http
      .get(Uri.parse(kProductApi), headers: {'Accept': 'application/json'})
      .timeout(const Duration(seconds: 15));

  if (response.statusCode != 200) {
    throw Exception('Máy chủ trả về lỗi ${response.statusCode}');
  }

  // utf8.decode để hiển thị đúng tiếng Việt có dấu
  final raw = utf8.decode(response.bodyBytes);
  debugPrint('RAW API: $raw'); // xem JSON thật trong Debug Console
  return _parseProduct(jsonDecode(raw));
}

/// Hỗ trợ: object trực tiếp, object bọc trong data/product/result,
/// hoặc danh sách (lấy phần tử đầu tiên).
Product _parseProduct(dynamic body) {
  dynamic data = body;
  for (var i = 0; i < 4; i++) {
    if (data is Map<String, dynamic>) {
      final inner = data['data'] ?? data['product'] ?? data['result'];
      if (inner != null) {
        data = inner;
        continue;
      }
    }
    if (data is List && data.isNotEmpty) {
      data = data.first;
      continue;
    }
    break;
  }
  if (data is! Map<String, dynamic>) {
    throw const FormatException('Dữ liệu API không đúng định dạng');
  }
  return Product.fromJson(data);
}

String _errorMessage(Object e) {
  if (e is TimeoutException) {
    return 'Hết thời gian chờ. Vui lòng kiểm tra kết nối Internet.';
  }
  if (e is FormatException) {
    return 'Dữ liệu trả về không đúng định dạng.';
  }
  final text = e.toString();
  if (text.startsWith('Exception: ')) {
    return text.replaceFirst('Exception: ', '');
  }
  return 'Không thể kết nối. Vui lòng kiểm tra Internet và thử lại.';
}

// ============================================================
// MÀN HÌNH PRODUCT DETAIL
// ============================================================
class ProductDetailScreen extends StatefulWidget {
  const ProductDetailScreen({super.key});

  @override
  State<ProductDetailScreen> createState() => _ProductDetailScreenState();
}

class _ProductDetailScreenState extends State<ProductDetailScreen> {
  // Khởi tạo ngay tại khai báo (không dùng initState) để không bị
  // LateInitializationError khi Hot Reload.
  late Future<Product> _future = fetchProduct();

  void _reload() {
    setState(() {
      _future = fetchProduct();
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: Column(
          children: [
            const _Header(),
            Expanded(
              child: FutureBuilder<Product>(
                future: _future,
                builder: (context, snapshot) {
                  if (snapshot.connectionState == ConnectionState.waiting) {
                    return const Center(child: CircularProgressIndicator());
                  }
                  if (snapshot.hasError) {
                    return _ErrorView(
                      message: _errorMessage(snapshot.error!),
                      onRetry: _reload,
                    );
                  }
                  return _ProductContent(product: snapshot.data!);
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Thanh tiêu đề: nút back xanh + "Product detail"
class _Header extends StatelessWidget {
  const _Header();

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 12, 20, 12),
      child: SizedBox(
        height: 40,
        child: Stack(
          alignment: Alignment.center,
          children: [
            Align(
              alignment: Alignment.centerLeft,
              child: Material(
                color: kBlue,
                borderRadius: BorderRadius.circular(10),
                child: InkWell(
                  borderRadius: BorderRadius.circular(10),
                  onTap: () => Navigator.maybePop(context),
                  child: const SizedBox(
                    width: 36,
                    height: 36,
                    child: Icon(Icons.chevron_left,
                        color: Colors.white, size: 28),
                  ),
                ),
              ),
            ),
            const Text(
              'Product detail',
              style: TextStyle(
                color: kBlue,
                fontSize: 18,
                fontWeight: FontWeight.w500,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Nội dung: ảnh, tên, giá, mô tả
class _ProductContent extends StatelessWidget {
  final Product product;

  const _ProductContent({required this.product});

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      padding: const EdgeInsets.fromLTRB(20, 8, 20, 24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Ảnh sản phẩm
          ClipRRect(
            borderRadius: BorderRadius.circular(24),
            child: AspectRatio(
              aspectRatio: 1,
              child: _ProductImage(url: product.imageUrl),
            ),
          ),
          const SizedBox(height: 24),

          // Tên sản phẩm
          Text(
            product.name.isEmpty ? 'Chưa có tên sản phẩm' : product.name,
            style: const TextStyle(
              fontSize: 14,
              fontWeight: FontWeight.w600,
              height: 1.3,
            ),
          ),
          const SizedBox(height: 8),

          // Giá
          if (product.price.isNotEmpty)
            Text(
              'Giá: ${product.price}',
              style: const TextStyle(
                color: kPriceRed,
                fontSize: 16,
                fontWeight: FontWeight.bold,
              ),
            ),
          const SizedBox(height: 14),

          // Mô tả
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(14),
            decoration: BoxDecoration(
              color: const Color(0xFFF4F4F4),
              borderRadius: BorderRadius.circular(10),
            ),
            child: Text(
              product.description.isEmpty
                  ? 'Chưa có mô tả cho sản phẩm này.'
                  : product.description,
              style: const TextStyle(
                fontSize: 12,
                height: 1.45,
                color: Colors.black87,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _ProductImage extends StatelessWidget {
  final String url;

  const _ProductImage({required this.url});

  Widget _placeholder(IconData icon) => Container(
        color: Colors.grey.shade200,
        child: Center(child: Icon(icon, size: 48, color: Colors.grey)),
      );

  @override
  Widget build(BuildContext context) {
    debugPrint('IMAGE URL: "$url"');
    if (url.isEmpty) return _placeholder(Icons.image_not_supported_outlined);

    return Image.network(
      url,
      fit: BoxFit.cover,
      loadingBuilder: (context, child, progress) {
        if (progress == null) return child;
        final total = progress.expectedTotalBytes;
        return Container(
          color: Colors.grey.shade200,
          child: Center(
            child: CircularProgressIndicator(
              value:
                  total != null ? progress.cumulativeBytesLoaded / total : null,
            ),
          ),
        );
      },
      errorBuilder: (context, error, stack) {
        debugPrint('LỖI TẢI ẢNH: $error');
        return _placeholder(Icons.broken_image_outlined);
      },
    );
  }
}

class _ErrorView extends StatelessWidget {
  final String message;
  final VoidCallback onRetry;

  const _ErrorView({required this.message, required this.onRetry});

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            const Icon(Icons.wifi_off_rounded, size: 56, color: Colors.grey),
            const SizedBox(height: 16),
            Text(
              message,
              textAlign: TextAlign.center,
              style: const TextStyle(fontSize: 14),
            ),
            const SizedBox(height: 16),
            FilledButton.icon(
              onPressed: onRetry,
              icon: const Icon(Icons.refresh),
              label: const Text('Thử lại'),
            ),
          ],
        ),
      ),
    );
  }
}