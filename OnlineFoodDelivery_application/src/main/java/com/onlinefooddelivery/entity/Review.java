package com.onlinefooddelivery.entity;
import jakarta.persistence.*;

@Entity @Table(name = "reviews")
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long orderId; private int rating; private String comment;
    protected Review() { }
    public Review(Long orderId, int rating, String comment) { this.orderId = orderId; this.rating = rating; this.comment = comment; }
}
