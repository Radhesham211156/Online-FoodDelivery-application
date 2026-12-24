package com.onlinefooddelivery.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "coupons")
public class Coupon {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String code;
    @Column(precision = 5, scale = 2) private BigDecimal discountPercent;
    @Column(precision = 10, scale = 2) private BigDecimal maxDiscount;
    @Column(precision = 10, scale = 2) private BigDecimal minOrder;
    private LocalDateTime expiresAt; private boolean active = true;
    protected Coupon() { }
    public Coupon(String code, BigDecimal pct, BigDecimal max, BigDecimal min, LocalDateTime expiresAt) {
        this.code = code; this.discountPercent = pct; this.maxDiscount = max; this.minOrder = min; this.expiresAt = expiresAt;
    }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public BigDecimal getDiscountPercent() { return discountPercent; }
    public BigDecimal getMaxDiscount() { return maxDiscount; }
    public BigDecimal getMinOrder() { return minOrder; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public boolean isActive() { return active; }
}
