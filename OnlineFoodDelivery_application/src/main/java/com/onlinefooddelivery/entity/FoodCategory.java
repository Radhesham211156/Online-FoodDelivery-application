package com.onlinefooddelivery.entity;
import jakarta.persistence.*;

@Entity @Table(name = "food_categories")
public class FoodCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String name;
    protected FoodCategory() { }
    public FoodCategory(String name) { this.name = name; }
    public Long getId() { return id; }
    public String getName() { return name; }
}
