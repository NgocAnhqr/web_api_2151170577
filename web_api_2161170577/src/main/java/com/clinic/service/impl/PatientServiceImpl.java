package com.clinic.service.impl;

import com.clinic.entity.Patient;
import com.clinic.exception.BusinessException;
import com.clinic.payload.request.PatientRequest;
import com.clinic.repository.PatientRepository;
import com.clinic.service.PatientService;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    // private final ModelMapper modelMapper; // Not used currently

    @Override
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @Override
    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Patient not found"));
    }

    @Override
    public Patient updatePatient(Long id, PatientRequest request) {
        Patient patient = getPatientById(id);
        // Map fields, skipping nulls ideally but strict mapping for now
        // Or manual set
        patient.setFullName(request.getFullName());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setAddress(request.getAddress());
        patient.setGender(request.getGender());
        patient.setBloodType(request.getBloodType());
        patient.setEmergencyContact(request.getEmergencyContact());
        return patientRepository.save(patient);
    }

    @Override
    public void deletePatient(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Patient not found");
        }
        patientRepository.deleteById(id);
    }
}
