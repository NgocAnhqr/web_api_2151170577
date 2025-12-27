package com.clinic.service;

import com.clinic.entity.Doctor;
import com.clinic.entity.DoctorSchedule;
import com.clinic.payload.request.DoctorRequest;
import java.util.List;

public interface DoctorService {
    List<Doctor> getAllDoctors();

    Doctor getDoctorById(Long id);

    Doctor updateDoctor(Long id, DoctorRequest request);

    void deleteDoctor(Long id);

    List<DoctorSchedule> getDoctorSchedules(Long doctorId);

    DoctorSchedule addDoctorSchedule(Long doctorId, DoctorSchedule schedule);
}
