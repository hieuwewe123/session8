package com.example.appointmentservice.controller;

import com.example.appointmentservice.dto.ApiResponseError;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.exception.DoctorServiceUnavailableException;
import com.example.appointmentservice.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<Appointment> createAppointment(@RequestBody Appointment appointment) {
        Appointment saved = appointmentService.createAppointment(appointment);
        return ResponseEntity.ok(saved);
    }

    /**
     * Xử lý lỗi khi Doctor-Service bị sập (Lỗi dây chuyền)
     */
    @ExceptionHandler(DoctorServiceUnavailableException.class)
    public ResponseEntity<ApiResponseError> handleDoctorServiceUnavailable(
            DoctorServiceUnavailableException ex) {

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)   // 503
                .body(ex.getErrorResponse());
    }
}