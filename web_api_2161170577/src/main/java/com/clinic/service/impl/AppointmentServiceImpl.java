package com.clinic.service.impl;

import com.clinic.entity.Appointment;
import com.clinic.entity.Doctor;
import com.clinic.entity.DoctorSchedule;
import com.clinic.entity.Patient;
import com.clinic.enums.AppointmentStatus;
import com.clinic.exception.BusinessException;
import com.clinic.payload.request.AppointmentRequest;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.DoctorScheduleRepository;
import com.clinic.repository.PatientRepository;
import com.clinic.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;

    @Override
    @Transactional
    public Appointment createAppointment(AppointmentRequest request, String patientEmail) {
        // 1. Kiểm tra ngày đặt có phải quá khứ không
        if (request.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Cannot book appointment in the past");
        }

        // 2. Tìm thông tin Bệnh nhân từ email đăng nhập
        Patient patient = patientRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Patient not found"));

        // 3. Tìm thông tin Bác sĩ
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Doctor not found"));

        // 4. Kiểm tra xem Bác sĩ đã có lịch hẹn vào giờ này chưa (Trùng lịch)
        // Chuẩn hóa giờ về dạng HH:mm
        String time = LocalTime.parse(request.getAppointmentTime()).format(DateTimeFormatter.ofPattern("HH:mm"));

        boolean exists = appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                doctor.getId(), request.getAppointmentDate(), time, AppointmentStatus.cancelled);
        if (exists) {
            throw new BusinessException(HttpStatus.CONFLICT, "Doctor is already booked at this time");
        }

        // 5. Kiểm tra Lịch làm việc của Bác sĩ (DoctorSchedule)
        // Lấy thứ trong tuần (1=Mon, 7=Sun)
        int dayOfWeek = request.getAppointmentDate().getDayOfWeek().getValue();
        List<DoctorSchedule> schedules = doctorScheduleRepository.findByDoctorId(doctor.getId());

        // So khớp ngày và khung giờ làm việc
        boolean isScheduled = schedules.stream().anyMatch(s -> {
            if (s.getDayOfWeek() != dayOfWeek || !s.getIsAvailable())
                return false;
            // Kiểm tra giờ hẹn có nằm trong khung giờ làm việc không
            LocalTime reqTime = LocalTime.parse(request.getAppointmentTime());
            LocalTime start = LocalTime.parse(s.getStartTime());
            LocalTime end = LocalTime.parse(s.getEndTime());
            return !reqTime.isBefore(start) && !reqTime.isAfter(end);
        });

        if (!isScheduled) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Doctor is not available at this time/day");
        }

        // 6. Tạo cuộc hẹn mới và lưu xuống DB
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(time);
        appointment.setReason(request.getReason());
        appointment.setStatus(AppointmentStatus.scheduled);

        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public void cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Appointment not found"));
        appointment.setStatus(AppointmentStatus.cancelled);
        appointmentRepository.save(appointment);
    }

    @Override
    public void confirmAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Appointment not found"));
        appointment.setStatus(AppointmentStatus.confirmed);
        appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public void completeAppointment(Long id, String diagnosis, String prescription, String notes) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Appointment not found"));
        appointment.setStatus(AppointmentStatus.completed);
        appointment.setDiagnosis(diagnosis);
        appointment.setPrescription(prescription);
        appointment.setNotes(notes);
        appointmentRepository.save(appointment);
    }

    @Override
    public List<Appointment> getAppointmentsByPatient(String email) {
        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Patient not found"));
        return appointmentRepository.findByPatientId(patient.getId());
    }

    @Override
    public List<Appointment> getAppointmentsByDoctor(String email) {
        Doctor doctor = doctorRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Doctor not found"));
        return appointmentRepository.findByDoctorId(doctor.getId());
    }
}
