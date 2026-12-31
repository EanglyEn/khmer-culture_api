package com.khmerculture.api.admin.auth;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminAccountRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public AdminAccountRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<AdminUser> findByEmail(String email) {
        return jdbc.query("SELECT id, email, password_hash FROM admin_users WHERE email = :email",
                        new MapSqlParameterSource("email", email),
                        (rs, row) -> new AdminUser(rs.getLong("id"), rs.getString("email"), rs.getString("password_hash")))
                .stream()
                .findFirst();
    }

    public void createUser(String email, String passwordHash) {
        jdbc.update("""
                INSERT INTO admin_users (email, password_hash, created_at)
                VALUES (:email, :hash, :now)
                """, new MapSqlParameterSource()
                .addValue("email", email)
                .addValue("hash", passwordHash)
                .addValue("now", OffsetDateTime.now(ZoneOffset.UTC)));
    }

    public void createSession(String tokenHash, long userId, Instant expiresAt) {
        jdbc.update("""
                INSERT INTO admin_sessions (token_hash, user_id, expires_at)
                VALUES (:token, :userId, :expiresAt)
                """, new MapSqlParameterSource()
                .addValue("token", tokenHash)
                .addValue("userId", userId)
                .addValue("expiresAt", expiresAt.atOffset(ZoneOffset.UTC)));
    }

    public Optional<String> findSessionEmail(String tokenHash, Instant now) {
        return jdbc.query("""
                        SELECT u.email FROM admin_sessions s JOIN admin_users u ON u.id = s.user_id
                        WHERE s.token_hash = :token AND s.expires_at > :now
                        """, new MapSqlParameterSource()
                        .addValue("token", tokenHash)
                        .addValue("now", now.atOffset(ZoneOffset.UTC)),
                        (rs, row) -> rs.getString("email"))
                .stream()
                .findFirst();
    }

    public void deleteSession(String tokenHash) {
        jdbc.update("DELETE FROM admin_sessions WHERE token_hash = :token", new MapSqlParameterSource("token", tokenHash));
    }

    public void deleteExpiredSessions(Instant now) {
        jdbc.update("DELETE FROM admin_sessions WHERE expires_at <= :now",
                new MapSqlParameterSource("now", now.atOffset(ZoneOffset.UTC)));
    }
}
