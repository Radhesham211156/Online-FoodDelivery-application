package com.onlinefooddelivery.dto;
import jakarta.validation.constraints.*;

public record RestaurantRequest(@NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 255) String address, @NotBlank @Size(max = 80) String city) { }
