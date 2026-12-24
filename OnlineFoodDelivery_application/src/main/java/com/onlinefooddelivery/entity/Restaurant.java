package com.onlinefooddelivery.entity;
import jakarta.persistence.*;

@Entity @Table(name = "restaurants")
public class Restaurant {
    public enum Status { PENDING, APPROVED, REJECTED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "owner_id") private Long ownerId;
    private String name;
    private String address;
    private String city;
    @Enumerated(EnumType.STRING) private Status status = Status.PENDING;

    protected Restaurant() { }
    public Restaurant(Long ownerId, String name, String address, String city) {
        this.ownerId = ownerId; this.name = name; this.address = address; this.city = city;
    }
    private String imagePath;
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
