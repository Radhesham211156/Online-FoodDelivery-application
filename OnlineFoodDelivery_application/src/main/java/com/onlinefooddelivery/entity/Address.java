package com.onlinefooddelivery.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "addresses")
public class Address {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId; private String line1; private String city; private String pincode;
    protected Address() { }
    public Address(Long userId, String line1, String city, String pincode) {
        this.userId = userId; this.line1 = line1; this.city = city; this.pincode = pincode;
    }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getLine1() { return line1; }
    public String getCity() { return city; }
    public String getPincode() { return pincode; }
    public String text() { return line1 + ", " + city + " - " + pincode; }
}
