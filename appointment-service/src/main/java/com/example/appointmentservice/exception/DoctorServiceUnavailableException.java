package com.example.appointmentservice.exception;

import com.example.appointmentservice.dto.ApiResponseError;
import lombok.Getter;

@Getter
public class DoctorServiceUnavailableException extends RuntimeException {

    private final ApiResponseError errorResponse;

    public DoctorServiceUnavailableException(ApiResponseError errorResponse) {
        this.errorResponse = errorResponse;
    }
}