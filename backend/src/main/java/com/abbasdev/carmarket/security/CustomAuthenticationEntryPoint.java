package com.abbasdev.carmarket.security;

import com.abbasdev.carmarket.dto.response.ErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;
import java.time.Instant;

public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ErrorResponse body = new ErrorResponse(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Unauthorized",
                authException.getMessage() == null ? "Unauthorized" : authException.getMessage(),
                Instant.now().toString()
        );

        response.getWriter().write(
                "{\"status\":" + body.status()
                        + ",\"error\":\"" + escapeJson(body.error())
                        + "\",\"message\":\"" + escapeJson(body.message())
                        + "\",\"timestamp\":\"" + escapeJson(body.timestamp())
                        + "\"}"
        );
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
