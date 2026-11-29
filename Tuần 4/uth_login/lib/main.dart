// pubspec.yaml:  flutter pub add google_fonts
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:google_fonts/google_fonts.dart';

void main() => runApp(const SmartTasksApp());

// ============================================================
// Design tokens (đo từ ảnh thiết kế)
// ============================================================
const kPrimary = Color(0xFF4595EC); // nút Next / Submit, chữ "SmartTasks"
const kBackBtn = Color(0xFF50B0F5); // nút quay lại (vuông bo góc)
const kTitle = Color(0xFF202428); // tiêu đề
const kSubtitle = Color(0xFF56575A); // mô tả
const kHint = Color(0xFF8E8E93); // placeholder
const kIcon = Color(0xFF9C9CA0); // icon trong ô nhập
const kInputText = Color(0xFF242424); // chữ người dùng nhập
const kFieldBg = Color(0xFFF8F8FC);
const kFieldBorder = Color(0xFFE0E0E0);
const kOtpBg = Color(0xFFF3F3F8);
const kOtpBorder = Color(0xFFEAEAF0);
const kInfoBox = Color(0xFFD8E7FA); // khung xanh nhạt ở màn hình 1
const kLogoTeal = Color(0xFF3E8888);
const kLogoRed = Color(0xFFC8372D);

const kOtpLength = 5; // thiết kế có 5 ô OTP

class SmartTasksApp extends StatelessWidget {
  const SmartTasksApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'SmartTasks',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        colorSchemeSeed: kPrimary,
        scaffoldBackgroundColor: Colors.white,
        textTheme: GoogleFonts.interTextTheme(), // font Inter
      ),
      home: const ForgotPasswordScreen(),
    );
  }
}

/// Gói dữ liệu thu thập qua 4 màn hình (email, otp, pass).
class ResetResult {
  final String email;
  final String otp;
  final String password;

  const ResetResult({
    required this.email,
    required this.otp,
    required this.password,
  });
}

// ============================================================
// Widget dùng chung
// ============================================================

void showMsg(BuildContext context, String msg) {
  ScaffoldMessenger.of(context)
    ..hideCurrentSnackBar()
    ..showSnackBar(SnackBar(content: Text(msg)));
}

/// Logo UTH vẽ bằng chữ (gần giống logo thật).
/// Có file logo thì thay bằng: Image.asset('assets/images/uth_logo.png', height: 76)
class UthLogo extends StatelessWidget {
  const UthLogo({super.key});

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        Text(
          'UTH',
          style: GoogleFonts.playfairDisplay(
            fontSize: 38,
            height: 1,
            fontWeight: FontWeight.w800,
            color: kLogoTeal,
          ),
        ),
        const SizedBox(height: 2),
        const Text(
          'UNIVERSITY\nOF TRANSPORT\nHOCHIMINH CITY',
          textAlign: TextAlign.center,
          style: TextStyle(
            fontSize: 7,
            height: 1.25,
            letterSpacing: 1,
            fontWeight: FontWeight.w800,
            color: kLogoRed,
          ),
        ),
      ],
    );
  }
}

/// Nút quay lại: ô vuông bo góc, nền xanh nhạt, mũi tên trắng.
class SquareBackButton extends StatelessWidget {
  const SquareBackButton({super.key});

  @override
  Widget build(BuildContext context) {
    return Material(
      color: kBackBtn,
      borderRadius: BorderRadius.circular(10),
      child: InkWell(
        borderRadius: BorderRadius.circular(10),
        onTap: () => Navigator.pop(context), // pop không kèm dữ liệu => null
        child: const SizedBox(
          width: 36,
          height: 36,
          child: Icon(Icons.chevron_left, color: Colors.white, size: 28),
        ),
      ),
    );
  }
}

class AuthScaffold extends StatelessWidget {
  const AuthScaffold({
    super.key,
    required this.title,
    required this.subtitle,
    required this.children,
    this.showBack = true,
  });

  final String title;
  final String subtitle;
  final List<Widget> children;
  final bool showBack;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.fromLTRB(24, 24, 24, 24),
          child: Column(
            children: [
              SizedBox(
                width: double.infinity,
                height: 36,
                child: Align(
                  alignment: Alignment.centerLeft,
                  child: showBack ? const SquareBackButton() : null,
                ),
              ),
              const SizedBox(height: 24),
              const UthLogo(),
              const SizedBox(height: 14),
              const Text(
                'SmartTasks',
                style: TextStyle(
                  fontSize: 20,
                  fontWeight: FontWeight.w600,
                  color: kPrimary,
                ),
              ),
              const SizedBox(height: 32),
              Text(
                title,
                textAlign: TextAlign.center,
                style: const TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.w700,
                  color: kTitle,
                ),
              ),
              const SizedBox(height: 8),
              Text(
                subtitle,
                textAlign: TextAlign.center,
                style: const TextStyle(
                  fontSize: 12,
                  height: 1.5,
                  color: kSubtitle,
                ),
              ),
              const SizedBox(height: 28),
              ...children,
            ],
          ),
        ),
      ),
    );
  }
}

/// Ô nhập dùng chung.
/// - Email / OTP: isPassword = false  => luôn hiển thị chữ (KHÔNG ẩn).
/// - Mật khẩu:    isPassword = true   => mặc định ẩn, có nút mắt để hiện/ẩn.
///   showToggle = false => ẩn cố định, không có nút mắt (dùng ở màn Confirm).
class AuthTextField extends StatefulWidget {
  const AuthTextField({
    super.key,
    required this.hint,
    required this.icon,
    this.controller,
    this.initialValue,
    this.isPassword = false,
    this.showToggle = true,
    this.readOnly = false,
    this.keyboardType,
    this.textInputAction,
    this.onSubmitted,
  });

  final String hint;
  final IconData icon;
  final TextEditingController? controller;
  final String? initialValue;
  final bool isPassword;
  final bool showToggle;
  final bool readOnly;
  final TextInputType? keyboardType;
  final TextInputAction? textInputAction;
  final ValueChanged<String>? onSubmitted;

  @override
  State<AuthTextField> createState() => _AuthTextFieldState();
}

class _AuthTextFieldState extends State<AuthTextField> {
  bool _obscure = true; // true = đang ẩn mật khẩu

  OutlineInputBorder _border(Color color, [double width = 1]) {
    return OutlineInputBorder(
      borderRadius: BorderRadius.circular(8),
      borderSide: BorderSide(color: color, width: width),
    );
  }

  @override
  Widget build(BuildContext context) {
    final showEye = widget.isPassword && widget.showToggle;

    return TextFormField(
      controller: widget.controller,
      initialValue: widget.controller == null ? widget.initialValue : null,
      readOnly: widget.readOnly,
      obscureText: widget.isPassword && _obscure,
      keyboardType: widget.keyboardType,
      textInputAction: widget.textInputAction,
      onFieldSubmitted: widget.onSubmitted,
      autocorrect: !widget.isPassword,
      enableSuggestions: !widget.isPassword,
      style: const TextStyle(fontSize: 13, color: kInputText),
      decoration: InputDecoration(
        hintText: widget.hint,
        hintStyle: const TextStyle(fontSize: 13, color: kHint),
        prefixIcon: Icon(widget.icon, size: 18, color: kIcon),
        prefixIconConstraints: const BoxConstraints(minWidth: 44, minHeight: 44),
        suffixIcon: showEye
            ? IconButton(
                padding: EdgeInsets.zero,
                constraints: const BoxConstraints(minWidth: 40, minHeight: 40),
                tooltip: _obscure ? 'Show password' : 'Hide password',
                onPressed: () => setState(() => _obscure = !_obscure),
                icon: Icon(
                  _obscure
                      ? Icons.visibility_off_outlined
                      : Icons.visibility_outlined,
                  size: 18,
                  color: kIcon,
                ),
              )
            : null,
        suffixIconConstraints: const BoxConstraints(minWidth: 40, minHeight: 40),
        filled: true,
        fillColor: kFieldBg,
        isDense: true,
        contentPadding: const EdgeInsets.symmetric(vertical: 14),
        border: _border(kFieldBorder),
        enabledBorder: _border(kFieldBorder),
        focusedBorder: _border(kPrimary, 1.5),
      ),
    );
  }
}

class PrimaryButton extends StatelessWidget {
  const PrimaryButton({super.key, required this.label, required this.onPressed});

  final String label;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: double.infinity,
      height: 44,
      child: FilledButton(
        onPressed: onPressed,
        style: FilledButton.styleFrom(
          backgroundColor: kPrimary,
          foregroundColor: Colors.white,
          shape: const StadiumBorder(),
          textStyle: const TextStyle(fontSize: 14, fontWeight: FontWeight.w500),
        ),
        child: Text(label),
      ),
    );
  }
}

// ============================================================
// Màn hình 1: Forget Password?
// ============================================================

class ForgotPasswordScreen extends StatefulWidget {
  const ForgotPasswordScreen({super.key});

  @override
  State<ForgotPasswordScreen> createState() => _ForgotPasswordScreenState();
}

class _ForgotPasswordScreenState extends State<ForgotPasswordScreen> {
  final _emailCtrl = TextEditingController();
  ResetResult? _result; // dữ liệu nhận về từ màn hình 4

  static final _emailRegex = RegExp(r'^[^@\s]+@[^@\s]+\.[^@\s]+$');

  @override
  void dispose() {
    _emailCtrl.dispose();
    super.dispose();
  }

  Future<void> _next() async {
    final email = _emailCtrl.text.trim();
    if (!_emailRegex.hasMatch(email)) {
      showMsg(context, 'Please enter a valid email');
      return;
    }

    // Truyền xuôi: email -> màn hình 2. Chờ kết quả trả ngược từ màn hình 4.
    final result = await Navigator.push<ResetResult>(
      context,
      MaterialPageRoute(builder: (_) => VerifyCodeScreen(email: email)),
    );

    if (result != null && mounted) {
      setState(() => _result = result); // mũi tên đỏ: email, otp, pass (từ màn hình 4)
    }
  }

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      showBack: false,
      title: 'Forget Password?',
      subtitle: 'Enter your Email, we will send you a verification code.',
      children: [
        AuthTextField(
          controller: _emailCtrl,
          hint: 'Your Email',
          icon: Icons.mail_outline,
          keyboardType: TextInputType.emailAddress,
          textInputAction: TextInputAction.done,
          onSubmitted: (_) => _next(),
        ),
        const SizedBox(height: 28),
        PrimaryButton(label: 'Next', onPressed: _next),
        if (_result != null) ...[
          const SizedBox(height: 32),
          ResultCard(result: _result!),
        ],
      ],
    );
  }
}

/// Khung xanh nhạt: dữ liệu (email, otp, pass) trả về từ màn hình 4.
class ResultCard extends StatelessWidget {
  const ResultCard({super.key, required this.result});

  final ResetResult result;

  @override
  Widget build(BuildContext context) {
    const style = TextStyle(fontSize: 15, height: 1.6, color: kTitle);
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(vertical: 24, horizontal: 16),
      decoration: BoxDecoration(
        color: kInfoBox,
        borderRadius: BorderRadius.circular(20),
      ),
      child: Column(
        children: [
          Text('email: ${result.email}', style: style),
          Text('otp: ${result.otp}', style: style),
          Text('pass: ${result.password}', style: style), // chỉ hiện để demo luồng dữ liệu
          const SizedBox(height: 8),
          const Text(
            '(từ màn hình 4)',
            style: TextStyle(fontSize: 12, color: kSubtitle),
          ),
        ],
      ),
    );
  }
}

// ============================================================
// Màn hình 2: Verify Code
// ============================================================

class VerifyCodeScreen extends StatefulWidget {
  const VerifyCodeScreen({super.key, required this.email});

  final String email;

  @override
  State<VerifyCodeScreen> createState() => _VerifyCodeScreenState();
}

class _VerifyCodeScreenState extends State<VerifyCodeScreen> {
  final _controllers = List.generate(kOtpLength, (_) => TextEditingController());
  final _nodes = List.generate(kOtpLength, (_) => FocusNode());

  String get _otp => _controllers.map((c) => c.text).join();

  @override
  void dispose() {
    for (final c in _controllers) {
      c.dispose();
    }
    for (final n in _nodes) {
      n.dispose();
    }
    super.dispose();
  }

  void _onChanged(int i, String value) {
    if (value.isNotEmpty && i < kOtpLength - 1) _nodes[i + 1].requestFocus();
    if (value.isEmpty && i > 0) _nodes[i - 1].requestFocus();
  }

  Future<void> _next() async {
    if (_otp.length < kOtpLength) {
      showMsg(context, 'Please enter the $kOtpLength-digit code');
      return;
    }

    final result = await Navigator.push<ResetResult>(
      context,
      MaterialPageRoute(
        builder: (_) => ResetPasswordScreen(email: widget.email, otp: _otp),
      ),
    );

    // Chuyển tiếp kết quả từ màn hình 4 về màn hình 1.
    if (result != null && mounted) Navigator.pop(context, result);
  }

  OutlineInputBorder _border(Color c, [double w = 1]) => OutlineInputBorder(
        borderRadius: BorderRadius.circular(10),
        borderSide: BorderSide(color: c, width: w),
      );

  Widget _otpBox(int i) {
    // OTP là mã xác thực nên hiển thị số (không ẩn), giống thiết kế.
    return TextField(
      controller: _controllers[i],
      focusNode: _nodes[i],
      autofocus: i == 0,
      expands: true,
      maxLines: null,
      minLines: null,
      maxLength: 1,
      textAlign: TextAlign.center,
      textAlignVertical: TextAlignVertical.center,
      keyboardType: TextInputType.number,
      inputFormatters: [FilteringTextInputFormatter.digitsOnly],
      style: const TextStyle(
        fontSize: 20,
        fontWeight: FontWeight.w600,
        color: kTitle,
      ),
      onChanged: (v) => _onChanged(i, v),
      decoration: InputDecoration(
        counterText: '',
        filled: true,
        fillColor: kOtpBg,
        contentPadding: EdgeInsets.zero,
        border: _border(kOtpBorder),
        enabledBorder: _border(kOtpBorder),
        focusedBorder: _border(kPrimary, 1.5),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      title: 'Verify Code',
      subtitle: 'Enter the code\nwe just sent you on your registered Email',
      children: [
        Row(
          children: [
            for (var i = 0; i < kOtpLength; i++) ...[
              if (i > 0) const SizedBox(width: 12),
              Expanded(child: AspectRatio(aspectRatio: 1, child: _otpBox(i))),
            ],
          ],
        ),
        const SizedBox(height: 28),
        PrimaryButton(label: 'Next', onPressed: _next),
      ],
    );
  }
}

// ============================================================
// Màn hình 3: Create new password
// ============================================================

class ResetPasswordScreen extends StatefulWidget {
  const ResetPasswordScreen({super.key, required this.email, required this.otp});

  final String email;
  final String otp;

  @override
  State<ResetPasswordScreen> createState() => _ResetPasswordScreenState();
}

class _ResetPasswordScreenState extends State<ResetPasswordScreen> {
  final _passCtrl = TextEditingController();
  final _confirmCtrl = TextEditingController();

  @override
  void dispose() {
    _passCtrl.dispose();
    _confirmCtrl.dispose();
    super.dispose();
  }

  Future<void> _next() async {
    final pass = _passCtrl.text;
    if (pass.length < 6) {
      showMsg(context, 'Password must be at least 6 characters');
      return;
    }
    if (pass != _confirmCtrl.text) {
      showMsg(context, 'Passwords do not match');
      return;
    }

    final result = await Navigator.push<ResetResult>(
      context,
      MaterialPageRoute(
        builder: (_) => ConfirmScreen(
          data: ResetResult(email: widget.email, otp: widget.otp, password: pass),
        ),
      ),
    );

    if (result != null && mounted) Navigator.pop(context, result);
  }

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      title: 'Create new password',
      subtitle:
          'Your new password must be different from\npreviously used password',
      children: [
        // Mật khẩu: mặc định ẩn, bấm icon con mắt để hiện / ẩn
        AuthTextField(
          controller: _passCtrl,
          hint: 'Password',
          icon: Icons.lock_outline,
          isPassword: true,
          textInputAction: TextInputAction.next,
        ),
        const SizedBox(height: 20),
        AuthTextField(
          controller: _confirmCtrl,
          hint: 'Confirm Password',
          icon: Icons.lock_outline,
          isPassword: true,
          textInputAction: TextInputAction.done,
          onSubmitted: (_) => _next(),
        ),
        const SizedBox(height: 28),
        PrimaryButton(label: 'Next', onPressed: _next),
      ],
    );
  }
}

// ============================================================
// Màn hình 4: Confirm
// ============================================================

class ConfirmScreen extends StatelessWidget {
  const ConfirmScreen({super.key, required this.data});

  final ResetResult data;

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      title: 'Confirm',
      subtitle: 'We are here to help you!',
      children: [
        // Email: hiển thị nguyên văn, KHÔNG ẩn
        AuthTextField(
          initialValue: data.email,
          hint: 'Email',
          icon: Icons.person_outline,
          readOnly: true,
        ),
        const SizedBox(height: 20),
        // OTP: hiển thị nguyên văn
        AuthTextField(
          initialValue: data.otp,
          hint: 'OTP',
          icon: Icons.mail_outline,
          readOnly: true,
        ),
        const SizedBox(height: 20),
        // Mật khẩu: ẩn như thiết kế (••••••••••)
        AuthTextField(
          initialValue: data.password,
          hint: 'Password',
          icon: Icons.lock_outline,
          isPassword: true,
          showToggle: false,
          readOnly: true,
        ),
        const SizedBox(height: 28),
        PrimaryButton(
          label: 'Submit',
          // Trả (email, otp, pass) ngược lại; màn 3 -> 2 -> 1 chuyển tiếp lên trên.
          onPressed: () => Navigator.pop(context, data),
        ),
      ],
    );
  }
}