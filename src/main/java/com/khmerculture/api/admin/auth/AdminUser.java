package com.khmerculture.api.admin.auth;

public record AdminUser(long id, String email, String passwordHash) {
}
