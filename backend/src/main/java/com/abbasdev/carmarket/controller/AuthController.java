package com.abbasdev.carmarket.controller;

import com.abbasdev.carmarket.dto.request.LoginRequest;
import com.abbasdev.carmarket.dto.request.RegisterRequest;
import com.abbasdev.carmarket.dto.response.AuthResponse;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Incoming request: method=POST endpoint=/api/auth/register username={} email={}", request.username(), request.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Incoming request: method=POST endpoint=/api/auth/login username={}", request.username());
        try {
            return ResponseEntity.ok(authService.login(request));
        } catch (UnauthorizedException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
    }
}
