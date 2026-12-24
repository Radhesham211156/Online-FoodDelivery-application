package com.onlinefooddelivery.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 64) String password,
        @Pattern(regexp = "\\d{10}", message = "must be 10 digits") String phone,
        @NotNull @Pattern(regexp = "CUSTOMER|OWNER") String role) { }
