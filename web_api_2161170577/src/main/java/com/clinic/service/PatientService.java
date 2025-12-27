package com.clinic.service;

import com.clinic.entity.Patient;
import com.clinic.payload.request.PatientRequest;
import java.util.List;

public interface PatientService {
    List<Patient> getAllPatients();

    Patient getPatientById(Long id);

    Patient updatePatient(Long id, PatientRequest request);

    void deletePatient(Long id);
}
