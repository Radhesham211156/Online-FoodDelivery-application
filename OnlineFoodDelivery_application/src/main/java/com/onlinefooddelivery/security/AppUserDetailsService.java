package com.onlinefooddelivery.security;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.onlinefooddelivery.repository.UserRepository;

@Service
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public AppUserDetailsService(UserRepository users) { this.users = users; }

    @Override @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        return users.findByEmail(email.toLowerCase())
                .map(u -> User.withUsername(u.getEmail()).password(u.getPasswordHash())
                        .roles(u.getRole().getName()).disabled(!u.isEnabled()).build())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
