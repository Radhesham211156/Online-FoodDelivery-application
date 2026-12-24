package com.onlinefooddelivery.dto;

import com.onlinefooddelivery.entity.User;

public record UserResponse(Long id, String fullName, String email, String role, String phone) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().getName(), u.getPhone());
    }
}
