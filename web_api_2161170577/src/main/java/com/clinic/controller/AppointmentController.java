package com.clinic.controller;

import com.clinic.entity.Appointment;
import com.clinic.payload.request.AppointmentRequest;
import com.clinic.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointment Management", description = "APIs for managing appointments")
@SecurityRequirement(name = "bearerAuth")
// Controller quản lý các chức năng liên quan đến Lịch Hẹn
public class AppointmentController {

    private final AppointmentService appointmentService;

    @Operation(summary = "Book an appointment (Patient only)")
    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    // API: Đặt lịch hẹn mới (Chỉ dành cho Bệnh nhân)
    public ResponseEntity<Appointment> createAppointment(@Valid @RequestBody AppointmentRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return ResponseEntity.ok(appointmentService.createAppointment(request, email));
    }

    @Operation(summary = "Get my appointments")
    @GetMapping("/my-appointments")
    // API: Lấy danh sách lịch hẹn của người dùng hiện tại (Bệnh nhân hoặc Bác sĩ)
    public ResponseEntity<List<Appointment>> getMyAppointments() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        // Determine role and call appropriate method or handle in service.
        // Service methods are specific so let's check role here or just try both or use
        // role based logic.
        // But cleaner is to check authorities.
        boolean isDoctor = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));
        if (isDoctor) {
            return ResponseEntity.ok(appointmentService.getAppointmentsByDoctor(email));
        } else {
            return ResponseEntity.ok(appointmentService.getAppointmentsByPatient(email));
        }
    }

    @Operation(summary = "Cancel appointment")
    @PatchMapping("/{id}/cancel")
    // API: Hủy lịch hẹn
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id) {
        appointmentService.cancelAppointment(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Confirm appointment (Doctor only)")
    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasRole('DOCTOR')")
    // API: Bác sĩ xác nhận lịch hẹn (Chuyển trạng thái sang Confirmed)
    public ResponseEntity<?> confirmAppointment(@PathVariable Long id) {
        appointmentService.confirmAppointment(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Complete appointment (Doctor only)")
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    // API: Hoàn thành cuộc hẹn (Khám bệnh xong, nhập kết quả chẩn đoán)
    public ResponseEntity<?> completeAppointment(@PathVariable Long id, @RequestBody Map<String, String> body) {
        appointmentService.completeAppointment(id, body.get("diagnosis"), body.get("prescription"), body.get("notes"));
        return ResponseEntity.ok().build();
    }
}
