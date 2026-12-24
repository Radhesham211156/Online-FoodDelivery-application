package com.onlinefooddelivery.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.onlinefooddelivery.entity.Payment;

public final class ShopRequests {
    private ShopRequests() { }
    public record CartItemRequest(@NotNull Long foodItemId, @Min(1) @Max(20) int quantity) { }
    public record AddressRequest(@NotBlank @Size(max = 255) String line1,
            @NotBlank @Size(max = 80) String city, @NotBlank @Pattern(regexp = "[0-9]{6}") String pincode) { }
    public record OrderRequest(@NotNull Long addressId, String couponCode, @NotNull Payment.Method paymentMethod) { }
    public record CouponRequest(@NotBlank @Size(max = 30) String code,
            @NotNull @DecimalMin("1") @DecimalMax("100") BigDecimal percent,
            @NotNull @Positive BigDecimal maxDiscount, @NotNull @PositiveOrZero BigDecimal minOrder,
            @NotNull @Future LocalDateTime expiresAt) { }
}
