package com.onlinefooddelivery.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "orders")
public class CustomerOrder {
    public enum Status { PLACED, ACCEPTED, REJECTED, PREPARING, OUT_FOR_DELIVERY, DELIVERED;
        public boolean canMoveTo(Status next) {
            return switch (this) {
                case PLACED -> next == ACCEPTED || next == REJECTED;
                case ACCEPTED -> next == PREPARING;
                case PREPARING -> next == OUT_FOR_DELIVERY;
                case OUT_FOR_DELIVERY -> next == DELIVERED;
                default -> false;
            };
        }
    }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId; private Long restaurantId; private Long couponId;
    private String deliveryAddress;
    @Enumerated(EnumType.STRING) private Status status = Status.PLACED;
    @Column(precision = 10, scale = 2) private BigDecimal subtotal;
    @Column(precision = 10, scale = 2) private BigDecimal discount;
    @Column(precision = 10, scale = 2) private BigDecimal total;
    @Column(insertable = false, updatable = false) private LocalDateTime createdAt;
    protected CustomerOrder() { }
    public CustomerOrder(Long userId, Long restaurantId, Long couponId, String address,
                         BigDecimal subtotal, BigDecimal discount, BigDecimal total) {
        this.userId = userId; this.restaurantId = restaurantId; this.couponId = couponId;
        this.deliveryAddress = address; this.subtotal = subtotal; this.discount = discount; this.total = total;
    }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getRestaurantId() { return restaurantId; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDiscount() { return discount; }
    public BigDecimal getTotal() { return total; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
