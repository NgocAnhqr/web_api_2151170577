package com.clinic.service;

import com.clinic.entity.Appointment;
import com.clinic.payload.request.AppointmentRequest;
import java.util.List;

public interface AppointmentService {
    Appointment createAppointment(AppointmentRequest request, String patientEmail);

    void cancelAppointment(Long id);

    void confirmAppointment(Long id);

    void completeAppointment(Long id, String diagnosis, String prescription, String notes);

    List<Appointment> getAppointmentsByPatient(String email);

    List<Appointment> getAppointmentsByDoctor(String email);
}
