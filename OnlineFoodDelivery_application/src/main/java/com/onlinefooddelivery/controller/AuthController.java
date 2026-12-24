package com.onlinefooddelivery.controller;

import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.*;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    private final AuthenticationManager manager;

    public AuthController(AuthService service, AuthenticationManager manager) {
        this.service = service;
        this.manager = manager;
    }

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest body) {
        return service.register(body);
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest body,
                              HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = manager.authenticate(UsernamePasswordAuthenticationToken
                .unauthenticated(body.email(), body.password()));
        request.getSession(true);
        request.changeSessionId(); // blocks session fixation
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        new HttpSessionSecurityContextRepository().saveContext(context, request, response);
        return service.findByEmail(auth.getName());
    }

    @PutMapping("/profile")
    public UserResponse profile(Principal principal, @Valid @RequestBody ProfileRequest body) {
        return service.updateProfile(principal.getName(), body);
    }

    @GetMapping("/me")
    public UserResponse me(Principal principal) {
        return service.findByEmail(principal.getName());
    }
}
