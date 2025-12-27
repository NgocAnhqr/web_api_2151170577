package com.clinic.security;

import com.clinic.entity.Doctor;
import com.clinic.entity.Patient;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Try Patient first
        Patient patient = patientRepository.findByEmail(email).orElse(null);
        if (patient != null) {
            return UserPrincipal.create(patient);
        }

        // Try Doctor
        Doctor doctor = doctorRepository.findByEmail(email).orElse(null);
        if (doctor != null) {
            return UserPrincipal.create(doctor);
        }

        // Hardcoded admin check (optional, but requirement says Middleware: admin)
        // If needed, we can add simple admin logic here
        if ("admin@clinic.com".equals(email)) {
            // In real app, put password in config or DB. Here using bcrypt of 'admin123'
            // $2a$10$Something... let's just use what encoder produces.
            // For now, throwing exception if not found in DB or specifically handled.
        }

        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}
