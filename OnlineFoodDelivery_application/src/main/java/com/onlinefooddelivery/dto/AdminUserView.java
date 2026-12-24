package com.onlinefooddelivery.dto;

public record AdminUserView(Long id, String fullName, String email, String role, boolean enabled) { }
