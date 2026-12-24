package com.onlinefooddelivery.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.onlinefooddelivery.entity.User;
import com.onlinefooddelivery.repository.*;

/** Creates the first admin when ADMIN_PASSWORD is set. */
@Component
public class AdminInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final String password;

    public AdminInitializer(UserRepository users, RoleRepository roles, PasswordEncoder encoder,
                            @Value("${ADMIN_PASSWORD:}") String password) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        String email = "admin@example.com";
        if (!password.isBlank() && !users.existsByEmail(email)) {
            users.save(new User(roles.findByName("ADMIN").orElseThrow(), "Administrator",
                    email, encoder.encode(password), null));
        }
    }
}
