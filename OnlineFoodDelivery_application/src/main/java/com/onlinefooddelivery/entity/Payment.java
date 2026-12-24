package com.onlinefooddelivery.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "payments")
public class Payment {
    public enum Method { COD, MOCK_ONLINE }
    public enum Status { PENDING, PAID, FAILED, REFUNDED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long orderId;
    @Enumerated(EnumType.STRING) private Method method;
    @Enumerated(EnumType.STRING) private Status status;
    @Column(precision = 10, scale = 2) private BigDecimal amount;
    protected Payment() { }
    public Payment(Long orderId, Method method, Status status, BigDecimal amount) {
        this.orderId = orderId; this.method = method; this.status = status; this.amount = amount;
    }
    public Method getMethod() { return method; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
