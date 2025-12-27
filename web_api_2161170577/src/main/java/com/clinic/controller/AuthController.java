package com.clinic.controller;

import com.clinic.payload.request.DoctorRequest;
import com.clinic.payload.request.LoginRequest;
import com.clinic.payload.request.PatientRequest;
import com.clinic.payload.response.AuthResponse;
import com.clinic.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication APIs")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Login user (Patient or Doctor)")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    @Operation(summary = "Register new patient")
    @PostMapping("/register/patient")
    public ResponseEntity<?> registerPatient(@Valid @RequestBody PatientRequest request) {
        return ResponseEntity.ok(authService.registerPatient(request));
    }

    @Operation(summary = "Register new doctor")
    @PostMapping("/register/doctor")
    public ResponseEntity<?> registerDoctor(@Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.ok(authService.registerDoctor(request));
    }
}
