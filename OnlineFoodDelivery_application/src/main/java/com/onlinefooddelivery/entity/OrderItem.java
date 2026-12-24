package com.onlinefooddelivery.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long orderId; private Long foodItemId; private String itemName;
    @Column(precision = 10, scale = 2) private BigDecimal unitPrice;
    private int quantity;
    protected OrderItem() { }
    public OrderItem(Long orderId, Long foodItemId, String itemName, BigDecimal unitPrice, int quantity) {
        this.orderId = orderId; this.foodItemId = foodItemId; this.itemName = itemName;
        this.unitPrice = unitPrice; this.quantity = quantity;
    }
    public String getItemName() { return itemName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
}
