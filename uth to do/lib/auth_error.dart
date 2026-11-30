import 'package:firebase_auth/firebase_auth.dart';
String mapAuthError(Object error) {
  if (error is FirebaseAuthException) {
    switch (error.code) {
      case 'invalid-email':
        return 'Định dạng email không hợp lệ.';
      case 'user-not-found':
      case 'wrong-password':
      case 'invalid-credential':
        return 'Email hoặc mật khẩu không đúng.';
      case 'email-already-in-use':
        return 'Email này đã được đăng ký tài khoản.';
      case 'weak-password':
        return 'Mật khẩu quá yếu (tối thiểu 6 ký tự).';
      case 'too-many-requests':
        return 'Thử quá nhiều lần, vui lòng thử lại sau.';
      default:
        return error.message ?? 'Lỗi xác thực không xác định.';
    }
  }
  return 'Đã xảy ra lỗi, vui lòng thử lại.';
}