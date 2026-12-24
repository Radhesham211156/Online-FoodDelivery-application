package com.onlinefooddelivery.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.entity.User;
import com.onlinefooddelivery.repository.*;
import com.onlinefooddelivery.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    public AuthServiceImpl(UserRepository users, RoleRepository roles, PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Override @Transactional
    public UserResponse register(RegisterRequest r) {
        String email = r.email().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        User user = new User(roles.findByName(r.role()).orElseThrow(), r.fullName(),
                email, encoder.encode(r.password()), r.phone());
        return UserResponse.from(users.save(user));
    }

    @Override @Transactional
    public UserResponse updateProfile(String email, ProfileRequest r) {
        User u = users.findByEmail(email).orElseThrow();
        u.update(r.fullName(), r.phone());
        return UserResponse.from(u);
    }

    @Override @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        return UserResponse.from(users.findByEmail(email.toLowerCase()).orElseThrow());
    }
}
