package com.onlinefooddelivery.service;

import com.onlinefooddelivery.dto.*;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    UserResponse updateProfile(String email, ProfileRequest request);
    UserResponse findByEmail(String email);
}
