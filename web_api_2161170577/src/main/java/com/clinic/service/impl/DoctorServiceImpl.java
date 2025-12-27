package com.clinic.service.impl;

import com.clinic.entity.Doctor;
import com.clinic.entity.DoctorSchedule;
import com.clinic.exception.BusinessException;
import com.clinic.payload.request.DoctorRequest;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.DoctorScheduleRepository;
import com.clinic.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;

    @Override
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Override
    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }

    @Override
    public Doctor updateDoctor(Long id, DoctorRequest request) {
        Doctor doctor = getDoctorById(id);
        doctor.setFullName(request.getFullName());
        doctor.setPhoneNumber(request.getPhoneNumber());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setQualification(request.getQualification());
        doctor.setExperience(request.getExperience());
        doctor.setConsultationFee(request.getConsultationFee());
        return doctorRepository.save(doctor);
    }

    @Override
    public void deleteDoctor(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Doctor not found");
        }
        doctorRepository.deleteById(id);
    }

    @Override
    public List<DoctorSchedule> getDoctorSchedules(Long doctorId) {
        return doctorScheduleRepository.findByDoctorId(doctorId);
    }

    @Override
    public DoctorSchedule addDoctorSchedule(Long doctorId, DoctorSchedule schedule) {
        Doctor doctor = getDoctorById(doctorId);
        schedule.setDoctor(doctor);
        return doctorScheduleRepository.save(schedule);
    }
}
