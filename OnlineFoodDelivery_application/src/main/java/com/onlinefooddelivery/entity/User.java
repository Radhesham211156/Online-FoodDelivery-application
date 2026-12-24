package com.onlinefooddelivery.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "role_id")
    private Role role;
    @Column(name = "full_name")
    private String fullName;
    private String email;
    @Column(name = "password_hash", length = 100)
    private String passwordHash;
    private String phone;
    private boolean enabled = true;

    protected User() { }

    public User(Role role, String fullName, String email, String passwordHash, String phone) {
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.phone = phone;
    }

    public String getPhone() { return phone; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void update(String fullName, String phone) { this.fullName = fullName; this.phone = phone; }
    public Long getId() { return id; }
    public Role getRole() { return role; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isEnabled() { return enabled; }
}
