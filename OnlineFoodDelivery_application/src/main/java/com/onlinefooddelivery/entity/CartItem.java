package com.onlinefooddelivery.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "cart_items")
public class CartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long cartId; private Long foodItemId; private int quantity;
    protected CartItem() { }
    public CartItem(Long cartId, Long foodItemId) { this.cartId = cartId; this.foodItemId = foodItemId; }
    public Long getFoodItemId() { return foodItemId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
