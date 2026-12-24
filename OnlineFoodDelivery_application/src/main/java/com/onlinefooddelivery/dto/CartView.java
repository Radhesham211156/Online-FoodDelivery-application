package com.onlinefooddelivery.dto;
import java.math.BigDecimal;
import java.util.List;

public record CartView(Long restaurantId, List<Line> lines, BigDecimal subtotal,
                       BigDecimal discount, BigDecimal total, Long couponId) {
    public record Line(Long foodItemId, String name, BigDecimal price, int quantity, BigDecimal lineTotal) { }
}
