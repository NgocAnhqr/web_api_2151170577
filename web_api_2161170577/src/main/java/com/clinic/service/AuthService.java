package com.clinic.service;

import com.clinic.entity.Doctor;
import com.clinic.entity.Patient;

import com.clinic.exception.BusinessException;
import com.clinic.payload.request.DoctorRequest;
import com.clinic.payload.request.LoginRequest;
import com.clinic.payload.request.PatientRequest;
import com.clinic.payload.response.AuthResponse;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.PatientRepository;
import com.clinic.security.JwtTokenProvider;
import com.clinic.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    public AuthResponse login(LoginRequest loginRequest) {
        // 1. Xác thực Email/Password qua AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        // 2. Nếu xác thực thành công, lưu vào SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // 3. Tạo Token JWT từ thông tin user
        String token = jwtTokenProvider.generateToken(authentication);

        // 4. Lấy thông tin user (Patient hoặc Doctor) để trả về client
        Object userObj = null;
        if ("PATIENT".equals(userPrincipal.getRoleName())) {
            Patient p = patientRepository.findById(userPrincipal.getId()).orElse(null);
            // manually hide password if entity implies it or use DTO.
            // Better to use DTO but for speed returning entity with risk awareness or
            // clearing password
            if (p != null)
                p.setPassword(null); // Xóa password trước khi trả về
            userObj = p;
        } else if ("DOCTOR".equals(userPrincipal.getRoleName())) {
            Doctor d = doctorRepository.findById(userPrincipal.getId()).orElse(null);
            if (d != null)
                d.setPassword(null);
            userObj = d;
        }

        // 5. Trả về Response chứa Token và Info
        return AuthResponse.builder()
                .success(true)
                .data(AuthResponse.Data.builder()
                        .token(token)
                        .user(userObj)
                        .role(userPrincipal.getRoleName())
                        .build())
                .student_id("2161170577")
                .build();
    }

    public Patient registerPatient(PatientRequest request) {
        if (patientRepository.existsByEmail(request.getEmail()) || doctorRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Email already in use");
        }

        Patient patient = modelMapper.map(request, Patient.class);
        patient.setPassword(passwordEncoder.encode(request.getPassword()));
        return patientRepository.save(patient);
    }

    public Doctor registerDoctor(DoctorRequest request) {
        if (patientRepository.existsByEmail(request.getEmail()) || doctorRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Email already in use");
        }

        Doctor doctor = modelMapper.map(request, Doctor.class);
        doctor.setPassword(passwordEncoder.encode(request.getPassword()));
        return doctorRepository.save(doctor);
    }
}
