package com.clinic.repository;

import com.clinic.entity.Appointment;
import com.clinic.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId);

    List<Appointment> findByDoctorId(Long doctorId);

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(a) > 0 FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :appointmentDate AND a.appointmentTime = :appointmentTime AND a.status <> :status")
    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
            @org.springframework.data.repository.query.Param("doctorId") Long doctorId,
            @org.springframework.data.repository.query.Param("appointmentDate") LocalDate appointmentDate,
            @org.springframework.data.repository.query.Param("appointmentTime") String appointmentTime,
            @org.springframework.data.repository.query.Param("status") AppointmentStatus status);
}
