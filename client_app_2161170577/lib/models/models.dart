class User {
  final String token;
  // Add other user fields if needed

  User({required this.token});

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      token: json['data']['token'],
    );
  }
}

class Doctor {
  final int id;
  final String fullName;
  final String specialization;
  final double consultationFee;
  final double rating;

  Doctor({
    required this.id,
    required this.fullName,
    required this.specialization,
    required this.consultationFee,
    required this.rating,
  });

  factory Doctor.fromJson(Map<String, dynamic> json) {
    return Doctor(
      id: json['id'],
      fullName: json['full_name'] ?? json['fullName'],
      specialization: json['specialization'],
      consultationFee: json['consultation_fee'] != null 
          ? (json['consultation_fee'] as num).toDouble() 
          : (json['consultationFee'] as num).toDouble(),
      rating: (json['rating'] as num).toDouble(),
    );
  }
}

class Appointment {
  final int id;
  final String date;
  final String time;
  final String doctorName;
  final String status;
  final String reason;

  Appointment({
    required this.id,
    required this.date,
    required this.time,
    required this.doctorName,
    required this.status,
    required this.reason,
  });

  factory Appointment.fromJson(Map<String, dynamic> json) {
    return Appointment(
      id: json['id'],
      date: json['appointment_date'] ?? json['appointmentDate'],
      time: json['appointment_time'] ?? json['appointmentTime'],
      doctorName: json['doctor']['full_name'] ?? json['doctor']['fullName'],
      status: json['status'],
      reason: json['reason'],
    );
  }
}
