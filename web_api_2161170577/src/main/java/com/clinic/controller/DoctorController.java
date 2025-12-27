package com.clinic.controller;

import com.clinic.entity.Doctor;
import com.clinic.entity.DoctorSchedule;
import com.clinic.payload.request.DoctorRequest;
import com.clinic.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctor Management", description = "APIs for managing doctors and schedules")
@SecurityRequirement(name = "bearerAuth")
public class DoctorController {

    private final DoctorService doctorService;

    @Operation(summary = "Get all doctors")
    @GetMapping
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    @Operation(summary = "Get doctor by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }

    @Operation(summary = "Update doctor info")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable Long id, @RequestBody DoctorRequest request) {
        return ResponseEntity.ok(doctorService.updateDoctor(id, request));
    }

    @Operation(summary = "Get doctor schedules")
    @GetMapping("/{id}/schedules")
    public ResponseEntity<List<DoctorSchedule>> getSchedules(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctorSchedules(id));
    }

    @Operation(summary = "Add doctor schedule")
    @PostMapping("/{id}/schedules")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<DoctorSchedule> addSchedule(@PathVariable Long id, @RequestBody DoctorSchedule schedule) {
        return ResponseEntity.ok(doctorService.addDoctorSchedule(id, schedule));
    }
}
