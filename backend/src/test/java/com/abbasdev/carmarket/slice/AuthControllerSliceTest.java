package com.abbasdev.carmarket.slice;

import com.abbasdev.carmarket.controller.AuthController;
import com.abbasdev.carmarket.dto.response.AuthResponse;
import com.abbasdev.carmarket.exception.UsernameAlreadyExistsException;
import com.abbasdev.carmarket.security.SecurityConfig;
import com.abbasdev.carmarket.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerSliceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private com.abbasdev.carmarket.security.JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void postRegisterWithValidBodyReturnsCreated() throws Exception {
        when(authService.register(any())).thenReturn(new AuthResponse("token"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"anna\",\"email\":\"anna@example.com\",\"password\":\"secret123\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void postRegisterWithDuplicateUsernameReturnsConflict() throws Exception {
        when(authService.register(any())).thenThrow(new UsernameAlreadyExistsException("Username already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"anna\",\"email\":\"anna@example.com\",\"password\":\"secret123\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void postRegisterWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"email\":\"not-email\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postLoginWithInvalidCredentialsReturnsUnauthorized() throws Exception {
        when(authService.login(any())).thenThrow(new ResponseStatusException(UNAUTHORIZED, "Invalid credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"anna\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }
}
