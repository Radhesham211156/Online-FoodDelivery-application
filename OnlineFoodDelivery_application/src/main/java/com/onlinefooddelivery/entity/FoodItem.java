package com.onlinefooddelivery.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name = "food_items")
public class FoodItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "restaurant_id") private Long restaurantId;
    @Column(name = "category_id") private Long categoryId;
    private String name;
    @Column(precision = 10, scale = 2) private BigDecimal price;
    private boolean available = true;
    private boolean deleted;

    protected FoodItem() { }
    public FoodItem(Long restaurantId) { this.restaurantId = restaurantId; }
    public void update(Long categoryId, String name, BigDecimal price, boolean available) {
        this.categoryId = categoryId; this.name = name; this.price = price; this.available = available;
    }
    public void delete() { deleted = true; }
    private String description;
    private String imagePath;
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public Long getId() { return id; }
    public Long getRestaurantId() { return restaurantId; }
    public Long getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public boolean isDeleted() { return deleted; }
}
