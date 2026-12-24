package com.onlinefooddelivery.dto;
import jakarta.validation.constraints.*;

public record ProfileRequest(@NotBlank @Size(max = 100) String fullName,
        @Pattern(regexp = "[0-9]{10}", message = "must be 10 digits") String phone) { }
