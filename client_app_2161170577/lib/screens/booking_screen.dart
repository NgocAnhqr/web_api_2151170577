import 'package:flutter/material.dart';
import '../models/models.dart';
import '../services/api_service.dart';

class BookingScreen extends StatefulWidget {
  final Doctor doctor;

  BookingScreen({required this.doctor});

  @override
  _BookingScreenState createState() => _BookingScreenState();
}

class _BookingScreenState extends State<BookingScreen> {
  final _reasonController = TextEditingController();
  final _dateController = TextEditingController();
  final _timeController = TextEditingController();
  final _apiService = ApiService();
  bool _isLoading = false;

  void _book() async {
    setState(() => _isLoading = true);
    final success = await _apiService.bookAppointment(
      widget.doctor.id,
      _dateController.text, // Expect YYYY-MM-DD
      _timeController.text, // Expect HH:mm
      _reasonController.text,
    );
    setState(() => _isLoading = false);

    if (success) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Booking Successful!')),
      );
      Navigator.pop(context);
    } else {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Booking Failed. Check availability.')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text('Book ${widget.doctor.fullName}')),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          children: [
            Text('Specialization: ${widget.doctor.specialization}'),
            Text('Fee: \$${widget.doctor.consultationFee}'),
            SizedBox(height: 20),
            TextField(
              controller: _dateController,
              decoration: InputDecoration(
                labelText: 'Date (YYYY-MM-DD)', 
                hintText: '2025-01-01'
              ),
            ),
            TextField(
              controller: _timeController,
              decoration: InputDecoration(
                labelText: 'Time (HH:mm)',
                hintText: '09:00'
              ),
            ),
            TextField(
              controller: _reasonController,
              decoration: InputDecoration(labelText: 'Reason'),
            ),
            SizedBox(height: 20),
            _isLoading
                ? CircularProgressIndicator()
                : ElevatedButton(
                    onPressed: _book,
                    child: Text('Confirm Booking'),
                  ),
          ],
        ),
      ),
    );
  }
}
