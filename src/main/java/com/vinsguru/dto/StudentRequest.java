package com.vinsguru.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record StudentRequest(
        @NotBlank(message = "name must not be blank") String name,
        @Min(value = 1, message = "age must be at least 1") @Max(value = 120, message = "age must be at most 120") int age,
        @NotBlank(message = "studentClass must not be blank") String studentClass) {
}
