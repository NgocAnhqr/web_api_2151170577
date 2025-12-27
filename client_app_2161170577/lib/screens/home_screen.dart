import 'package:flutter/material.dart';
import '../models/models.dart';
import '../services/api_service.dart';
import 'booking_screen.dart';
import 'login_screen.dart';

class HomeScreen extends StatefulWidget {
  @override
  _HomeScreenState createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> with SingleTickerProviderStateMixin {
  late TabController _tabController;
  final _apiService = ApiService();
  List<Doctor> _doctors = [];
  List<Appointment> _appointments = [];

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 2, vsync: this);
    _loadData();
  }

  void _loadData() async {
    try {
      final doctors = await _apiService.getDoctors();
      final appointments = await _apiService.getMyAppointments();
      setState(() {
        _doctors = doctors;
        _appointments = appointments;
      });
    } catch (e) {
      print(e);
    }
  }

  void _logout() async {
    await _apiService.logout();
    Navigator.pushReplacement(
      context,
      MaterialPageRoute(builder: (context) => LoginScreen()),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('Clinic App'),
        actions: [
          IconButton(icon: Icon(Icons.refresh), onPressed: _loadData),
          IconButton(icon: Icon(Icons.exit_to_app), onPressed: _logout),
        ],
        bottom: TabBar(
          controller: _tabController,
          tabs: [
            Tab(text: 'Doctors'),
            Tab(text: 'My Appointments'),
          ],
        ),
      ),
      body: TabBarView(
        controller: _tabController,
        children: [
          _buildDoctorsList(),
          _buildAppointmentsList(),
        ],
      ),
    );
  }

  Widget _buildDoctorsList() {
    return ListView.builder(
      itemCount: _doctors.length,
      itemBuilder: (context, index) {
        final doctor = _doctors[index];
        return Card(
          child: ListTile(
            title: Text(doctor.fullName),
            subtitle: Text('${doctor.specialization} - \$${doctor.consultationFee}'),
            trailing: ElevatedButton(
              child: Text('Book'),
              onPressed: () {
                Navigator.push(
                  context,
                  MaterialPageRoute(builder: (context) => BookingScreen(doctor: doctor)),
                ).then((_) => _loadData());
              },
            ),
          ),
        );
      },
    );
  }

  Widget _buildAppointmentsList() {
    return ListView.builder(
      itemCount: _appointments.length,
      itemBuilder: (context, index) {
        final apt = _appointments[index];
        return Card(
          child: ListTile(
            title: Text('${apt.doctorName}'),
            subtitle: Text('Date: ${apt.date} ${apt.time}\nStatus: ${apt.status}'),
            isThreeLine: true,
          ),
        );
      },
    );
  }
}
