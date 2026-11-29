import 'package:flutter/material.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return const MaterialApp(
      debugShowCheckedModeBanner: false,
      home: CalculatorScreen(),
    );
  }
}

class CalculatorScreen extends StatefulWidget {
  const CalculatorScreen({super.key});

  @override
  State<CalculatorScreen> createState() => _CalculatorScreenState();
}

class _CalculatorScreenState extends State<CalculatorScreen> {
  final TextEditingController _num1Controller = TextEditingController();
  final TextEditingController _num2Controller = TextEditingController();

  String _selectedOperator = '+';
  String _result = '';

  void _calculate(String operator) {
    setState(() {
      _selectedOperator = operator;

      double? num1 = double.tryParse(_num1Controller.text);
      double? num2 = double.tryParse(_num2Controller.text);

      if (num1 == null || num2 == null) {
        _result = 'Vui lòng nhập số hợp lệ!';
        return;
      }

      double res = 0;
      switch (operator) {
        case '+':
          res = num1 + num2;
          break;
        case '-':
          res = num1 - num2;
          break;
        case '*':
          res = num1 * num2;
          break;
        case '/':
          if (num2 == 0) {
            _result = 'Không thể chia cho 0!';
            return;
          }
          res = num1 / num2;
          break;
      }

      _result = res % 1 == 0 ? res.toInt().toString() : res.toString();
    });
  }

  @override
  void dispose() {
    _num1Controller.dispose();
    _num2Controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.white,
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 24.0, vertical: 20.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const SizedBox(height: 20),
              const Center(
                child: Text(
                  'Thực hành 03',
                  style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
                ),
              ),
              const SizedBox(height: 30),

              // Ô nhập số 1
              TextField(
                controller: _num1Controller,
                keyboardType: TextInputType.number,
                decoration: InputDecoration(
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                  contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                ),
                onChanged: (_) {
                  if (_num1Controller.text.isNotEmpty && _num2Controller.text.isNotEmpty) {
                    _calculate(_selectedOperator);
                  }
                },
              ),
              const SizedBox(height: 20),

              // Hàng nút chọn phép toán
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  _buildOperatorButton('+', Colors.redAccent),
                  _buildOperatorButton('-', Colors.orangeAccent),
                  _buildOperatorButton('*', Colors.deepPurpleAccent),
                  _buildOperatorButton('/', Colors.black87),
                ],
              ),
              const SizedBox(height: 20),

              // Ô nhập số 2
              TextField(
                controller: _num2Controller,
                keyboardType: TextInputType.number,
                decoration: InputDecoration(
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                  contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                ),
                onChanged: (_) {
                  if (_num1Controller.text.isNotEmpty && _num2Controller.text.isNotEmpty) {
                    _calculate(_selectedOperator);
                  }
                },
              ),
              const SizedBox(height: 20),

              // Hiển thị kết quả
              Text(
                'Kết quả: $_result',
                style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w500),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildOperatorButton(String symbol, Color color) {
    bool isSelected = _selectedOperator == symbol;

    return GestureDetector(
      onTap: () => _calculate(symbol),
      child: Container(
        width: 60,
        height: 50,
        decoration: BoxDecoration(
          color: color,
          borderRadius: BorderRadius.circular(10),
          border: isSelected ? Border.all(color: Colors.black, width: 2.5) : null,
        ),
        child: Center(
          child: Text(
            symbol,
            style: const TextStyle(
              color: Colors.white,
              fontSize: 20,
              fontWeight: FontWeight.bold,
            ),
          ),
        ),
      ),
    );
  }
}