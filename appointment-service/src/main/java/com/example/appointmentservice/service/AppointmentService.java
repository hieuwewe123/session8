package com.example.appointmentservice.service;

import com.example.appointmentservice.dto.ApiResponseError;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.exception.DoctorServiceUnavailableException;
import com.example.appointmentservice.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final RestTemplate restTemplate;

    public AppointmentService(AppointmentRepository appointmentRepository, RestTemplate restTemplate) {
        this.appointmentRepository = appointmentRepository;
        this.restTemplate = restTemplate;
    }

    public Appointment createAppointment(Appointment appointment) {
        // ==================== KIỂM TRA BỆNH NHÂN ====================
        String patientUrl = "http://PATIENT-SERVICE/api/v1/patients/" + appointment.getPatientId();
        try {
            restTemplate.getForObject(patientUrl, Object.class);
        } catch (Exception e) {
            throw new RuntimeException("Bệnh nhân với ID " + appointment.getPatientId() + " không tồn tại hoặc Patient-Service không khả dụng!");
        }

        // ==================== KIỂM TRA BÁC SĨ ====================
        String doctorUrl = "http://DOCTOR-SERVICE/api/v1/doctors/" + appointment.getDoctorId();
        try {
            restTemplate.getForObject(doctorUrl, Object.class);
        } catch (RestClientException e) {
            // Xử lý lỗi "Lỗi dây chuyền" - Doctor-Service bị sập
            ApiResponseError errorResponse = new ApiResponseError(
                    LocalDateTime.now(),
                    503,
                    "Service Unavailable",
                    "Doctor-Service hiện đang không khả dụng. Không thể tạo lịch hẹn lúc này. Vui lòng thử lại sau.",
                    "/api/v1/appointments"
            );
            throw new DoctorServiceUnavailableException(errorResponse);
        }

        // Tất cả kiểm tra thành công → Lưu lịch hẹn
        return appointmentRepository.save(appointment);
    }
}