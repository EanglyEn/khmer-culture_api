package com.khmerculture.api.admin.auth;

import com.khmerculture.api.admin.AdminProperties;
import com.khmerculture.api.common.TooManyRequestsException;
import com.khmerculture.api.common.UnauthorizedException;
import com.khmerculture.api.common.ValidationException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdminAuthService {

    static final int MIN_PASSWORD_LENGTH = 8;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final String WRONG_LOGIN = "Wrong email or password";

    private final AdminAccountRepository repository;
    private final LoginAttempts attempts;
    private final AdminProperties properties;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();
    private final String unknownUserHash;

    public AdminAuthService(AdminAccountRepository repository, LoginAttempts attempts, AdminProperties properties) {
        this.repository = repository;
        this.attempts = attempts;
        this.properties = properties;
        this.unknownUserHash = encoder.encode("not-a-real-password");
    }

    public LoginResult login(String email, String password) {
        String normalized = normalize(email);
        if (attempts.isBlocked(normalized)) {
            throw new TooManyRequestsException("Too many wrong passwords. Try again in 15 minutes.");
        }
        Optional<AdminUser> user = repository.findByEmail(normalized);
        String hash = user.map(AdminUser::passwordHash).orElse(unknownUserHash);
        boolean matches = encoder.matches(password == null ? "" : password, hash);
        if (user.isEmpty() || !matches) {
            attempts.recordFailure(normalized);
            throw new UnauthorizedException(WRONG_LOGIN);
        }
        attempts.clear(normalized);
        Instant now = Instant.now();
        repository.deleteExpiredSessions(now);
        String token = newToken();
        Instant expiresAt = now.plus(properties.sessionTtl());
        repository.createSession(hashToken(token), user.get().id(), expiresAt);
        return new LoginResult(token, user.get().email(), expiresAt);
    }

    @Transactional(readOnly = true)
    public Optional<String> emailForToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return repository.findSessionEmail(hashToken(token), Instant.now());
    }

    public void logout(String token) {
        if (token != null && !token.isBlank()) {
            repository.deleteSession(hashToken(token));
        }
    }

    public boolean createAccountIfMissing(String email, String password) {
        String normalized = normalize(email);
        if (!EMAIL.matcher(normalized).matches()) {
            throw new ValidationException(List.of("email: not a valid email address"));
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException(List.of("password: use at least " + MIN_PASSWORD_LENGTH + " characters"));
        }
        if (repository.findByEmail(normalized).isPresent()) {
            return false;
        }
        repository.createUser(normalized, encoder.encode(password));
        return true;
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    public record LoginResult(String token, String email, Instant expiresAt) {
    }
}
