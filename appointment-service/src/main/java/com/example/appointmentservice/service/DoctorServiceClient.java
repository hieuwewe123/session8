package com.example.appointmentservice.service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class DoctorServiceClient {

    private final RestTemplate restTemplate;
    private static final String DOCTOR_SERVICE = "doctorServiceCB";  // Phải khớp với tên trong properties

    public DoctorServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = DOCTOR_SERVICE, fallbackMethod = "fallbackCheckDoctorSchedule")
    public String checkDoctorSchedule(Long doctorId) {
        // Ví dụ gọi API Doctor-Service
        String url = "http://localhost:8082/doctors/" + doctorId + "/schedule";
        return restTemplate.getForObject(url, String.class);
    }

    // Fallback method - phải cùng signature (tham số + exception)
    public String fallbackCheckDoctorSchedule(Long doctorId, Throwable throwable) {
        System.err.println("Circuit Breaker OPEN hoặc lỗi: " + throwable.getMessage());
        return "Không thể kiểm tra lịch bác sĩ. Dịch vụ tạm thời không khả dụng.";
    }
}