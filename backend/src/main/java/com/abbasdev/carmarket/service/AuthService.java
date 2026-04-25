package com.abbasdev.carmarket.service;

import com.abbasdev.carmarket.dto.request.LoginRequest;
import com.abbasdev.carmarket.dto.request.RegisterRequest;
import com.abbasdev.carmarket.dto.response.AuthResponse;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.exception.UsernameAlreadyExistsException;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.UserRepository;
import com.abbasdev.carmarket.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("AuthService.register started username={} email={}", request.username(), request.email());
        if (userRepository.existsByUsername(request.username())) {
            log.warn("AuthService.register username already exists username={}", request.username());
            throw new UsernameAlreadyExistsException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            log.warn("AuthService.register email already exists email={}", request.email());
            throw new UsernameAlreadyExistsException("Email already exists");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();

        User savedUser = userRepository.save(user);
        String token = jwtTokenProvider.generateToken(savedUser.getUsername(), savedUser.getRole().name());
        log.info("AuthService.register completed username={} role={}", savedUser.getUsername(), savedUser.getRole());
        return new AuthResponse(token);
    }

    public AuthResponse login(LoginRequest request) {
        log.info("AuthService.login started username={}", request.username());
        User dbUser = userRepository.findByUsername(request.username()).orElse(null);
        if (dbUser != null) {
            log.info("Found user in DB: username={} role={} passwordHash={}",
                    dbUser.getUsername(), dbUser.getRole(), dbUser.getPassword());
            log.info("Password matches: {}", passwordEncoder.matches(request.password(), dbUser.getPassword()));
        }
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (AuthenticationException ex) {
            log.warn("AuthService.login invalid credentials username={}", request.username());
            throw new UnauthorizedException("Invalid credentials");
        }

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> {
                    log.warn("AuthService.login user not found after authentication username={}", request.username());
                    return new UnauthorizedException("Invalid credentials");
                });

        String token = jwtTokenProvider.generateToken(user.getUsername(), user.getRole().name());
        log.info("AuthService.login completed username={} role={}", user.getUsername(), user.getRole());
        return new AuthResponse(token);
    }
}
