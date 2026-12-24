package com.onlinefooddelivery.service.impl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import com.onlinefooddelivery.dto.RegisterRequest;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.repository.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock UserRepository users;
    @Mock RoleRepository roles;
    @Mock PasswordEncoder encoder;
    @InjectMocks AuthServiceImpl service;

    private final RegisterRequest request =
            new RegisterRequest("Asha Rao", "Asha@Example.com", "Secret123", "9876543210", "CUSTOMER");

    @Test
    void passwordIsHashedAndEmailLowercased() {
        when(users.existsByEmail("asha@example.com")).thenReturn(false);
        when(roles.findByName("CUSTOMER")).thenReturn(Optional.of(new Role()));
        when(encoder.encode("Secret123")).thenReturn("hashed");
        when(users.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
        service.register(request);
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("hashed");
        assertThat(saved.getValue().getEmail()).isEqualTo("asha@example.com");
    }

    @Test
    void duplicateEmailIsRejected() {
        when(users.existsByEmail("asha@example.com")).thenReturn(true);
        assertThatThrownBy(() -> service.register(request)).isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(409));
        verify(users, never()).save(any());
    }
}
