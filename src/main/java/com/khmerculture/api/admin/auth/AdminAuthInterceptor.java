package com.khmerculture.api.admin.auth;

import com.khmerculture.api.admin.AdminProperties;
import com.khmerculture.api.common.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import tools.jackson.databind.ObjectMapper;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String KEY_HEADER = "X-Admin-Key";
    public static final String ADMIN_PATH = "/api/v1/admin";
    public static final String LOGIN_PATH = ADMIN_PATH + "/login";
    public static final String ADMIN_EMAIL_ATTRIBUTE = "adminEmail";

    private static final String BEARER = "Bearer ";
    private static final Set<String> READ_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    private final AdminProperties properties;
    private final AdminAuthService authService;
    private final ObjectMapper objectMapper;

    public AdminAuthInterceptor(AdminProperties properties, AdminAuthService authService, ObjectMapper objectMapper) {
        this.properties = properties;
        this.authService = authService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (CorsUtils.isPreFlightRequest(request) || !needsAdmin(request)) {
            return true;
        }
        Optional<String> email = authService.emailForToken(bearerToken(request));
        if (email.isPresent()) {
            request.setAttribute(ADMIN_EMAIL_ATTRIBUTE, email.get());
            return true;
        }
        if (keyMatches(request.getHeader(KEY_HEADER))) {
            return true;
        }
        return reject(response, "Sign in as an admin (session expired or missing)");
    }

    static String bearerToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        return header != null && header.startsWith(BEARER) ? header.substring(BEARER.length()).trim() : null;
    }

    private boolean needsAdmin(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.equals(LOGIN_PATH)) {
            return false;
        }
        boolean adminPath = path.equals(ADMIN_PATH) || path.startsWith(ADMIN_PATH + "/");
        return adminPath || !READ_METHODS.contains(request.getMethod());
    }

    private boolean keyMatches(String given) {
        if (given == null || !properties.isConfigured()) {
            return false;
        }
        return MessageDigest.isEqual(
                given.getBytes(StandardCharsets.UTF_8),
                properties.apiKey().getBytes(StandardCharsets.UTF_8));
    }

    private boolean reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), ApiError.of(message));
        return false;
    }
}
