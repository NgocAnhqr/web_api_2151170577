import 'dart:convert';
import 'package:http/http.dart' as http;
import 'package:shared_preferences/shared_preferences.dart';
import '../models/models.dart';

class ApiService {
  // Use 10.0.2.2 for Android Emulator, localhost for iOS/Web.
  static const String baseUrl = 'http://10.0.2.2:8080/api'; 
  
  Future<bool> login(String email, String password) async {
    final response = await http.post(
      Uri.parse('$baseUrl/auth/login'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'email': email, 'password': password}),
    );

    if (response.statusCode == 200) {
      final data = jsonDecode(response.body);
      final token = data['data']['token'];
      final prefs = await SharedPreferences.getInstance();
      await prefs.setString('token', token);
      await prefs.setString('role', data['data']['role']);
      return true;
    }
    return false;
  }

  Future<String?> getToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString('token');
  }

  Future<void> logout() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.clear();
  }

  Future<List<Doctor>> getDoctors() async {
    final token = await getToken();
    final response = await http.get(
      Uri.parse('$baseUrl/doctors'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      List<dynamic> body = jsonDecode(response.body);
      return body.map((dynamic item) => Doctor.fromJson(item)).toList();
    } else {
      throw Exception('Failed to load doctors');
    }
  }

  Future<List<Appointment>> getMyAppointments() async {
    final token = await getToken();
    final response = await http.get(
      Uri.parse('$baseUrl/appointments/my-appointments'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      List<dynamic> body = jsonDecode(response.body);
      return body.map((dynamic item) => Appointment.fromJson(item)).toList();
    } else {
      throw Exception('Failed to load appointments');
    }
  }

  Future<bool> bookAppointment(int doctorId, String date, String time, String reason) async {
    final token = await getToken();
    final response = await http.post(
      Uri.parse('$baseUrl/appointments'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: jsonEncode({
        'doctorId': doctorId,
        'appointmentDate': date, // YYYY-MM-DD
        'appointmentTime': time, // HH:mm
        'reason': reason,
      }),
    );

    return response.statusCode == 200;
  }
}
