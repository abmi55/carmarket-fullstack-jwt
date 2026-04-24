package com.abbasdev.carmarket.unit;

import com.abbasdev.carmarket.dto.request.LoginRequest;
import com.abbasdev.carmarket.dto.request.RegisterRequest;
import com.abbasdev.carmarket.dto.response.AuthResponse;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.exception.UsernameAlreadyExistsException;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.UserRepository;
import com.abbasdev.carmarket.security.JwtTokenProvider;
import com.abbasdev.carmarket.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerThrowsExceptionWhenUsernameAlreadyExists() {
        RegisterRequest request = new RegisterRequest("anna", "anna@example.com", "secret123");
        when(userRepository.existsByUsername("anna")).thenReturn(true);

        assertThrows(UsernameAlreadyExistsException.class, () -> authService.register(request));
    }

    @Test
    void registerThrowsExceptionWhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest("anna", "anna@example.com", "secret123");
        when(userRepository.existsByUsername("anna")).thenReturn(false);
        when(userRepository.existsByEmail("anna@example.com")).thenReturn(true);

        assertThrows(UsernameAlreadyExistsException.class, () -> authService.register(request));
    }

    @Test
    void registerSavesUserWithHashedPassword() {
        RegisterRequest request = new RegisterRequest("erik", "erik@example.com", "secret123");
        when(userRepository.existsByUsername("erik")).thenReturn(false);
        when(userRepository.existsByEmail("erik@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(jwtTokenProvider.generateToken("erik", "USER")).thenReturn("token");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("hashed", saved.getPassword());
        assertEquals(Role.USER, saved.getRole());
        assertEquals("token", response.token());
    }

    @Test
    void loginReturnsTokenOnValidCredentials() {
        LoginRequest request = new LoginRequest("maria", "pw");
        Authentication auth = new UsernamePasswordAuthenticationToken("maria", "pw");
        User user = User.builder()
                .username("maria")
                .email("maria@example.com")
                .password("hashed")
                .role(Role.USER)
                .build();

        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(auth);
        when(userRepository.findByUsername("maria")).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateToken("maria", "USER")).thenReturn("jwt");

        AuthResponse response = authService.login(request);

        assertEquals("jwt", response.token());
    }

    @Test
    void loginThrowsExceptionWhenInvalidCredentials() {
        LoginRequest request = new LoginRequest("maria", "bad");
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("bad"));

        assertThrows(UnauthorizedException.class, () -> authService.login(request));
    }
}
