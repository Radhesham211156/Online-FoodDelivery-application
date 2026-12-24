package com.onlinefooddelivery.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record FoodRequest(@NotNull Long categoryId, @NotBlank @Size(max = 120) String name,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price, boolean available, @Size(max = 500) String description) { }
