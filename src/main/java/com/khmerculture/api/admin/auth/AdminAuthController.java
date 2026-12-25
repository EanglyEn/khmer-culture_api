package com.khmerculture.api.admin.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AdminAuthInterceptor.ADMIN_PATH)
public class AdminAuthController {

    private final AdminAuthService authService;

    public AdminAuthController(AdminAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AdminAuthService.LoginResult login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.email(), request.password());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        authService.logout(AdminAuthInterceptor.bearerToken(request));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/session")
    public Map<String, String> session(HttpServletRequest request) {
        Object email = request.getAttribute(AdminAuthInterceptor.ADMIN_EMAIL_ATTRIBUTE);
        return email == null ? Map.of("status", "ok", "via", "key") : Map.of("status", "ok", "email", (String) email);
    }
}
