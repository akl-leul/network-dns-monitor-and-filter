package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/** Represents an administrator user account for authenticating into the system. */
public class AdminUser implements NetworkEntity {

    private final String id;
    private final String username;
    private String passwordHash;
    private String role;
    private final Instant createdAt;
    private Instant lastLoginAt;

    public AdminUser(
            String id,
            String username,
            String passwordHash,
            String role,
            Instant createdAt,
            Instant lastLoginAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.username = Objects.requireNonNull(username, "username must not be null").trim();
        if (this.username.isEmpty()) {
            throw new IllegalArgumentException("username must not be blank");
        }
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash must not be null");
        this.role = role != null && !role.isBlank() ? role.trim() : "ADMIN";
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.lastLoginAt = lastLoginAt;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash must not be null");
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        if (role != null && !role.isBlank()) {
            this.role = role.trim();
        }
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(Instant lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
}
