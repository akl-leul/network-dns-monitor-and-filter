package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents an administrator user account used to authenticate into the system.
 *
 * <p>Stores the account's unique identifier, trimmed login name, password hash,
 * role (defaulting to {@code "ADMIN"} when blank or omitted), creation timestamp,
 * and most recent login time.
 */
public class AdminUser implements NetworkEntity {

    private final String id;
    private final String username;
    private String passwordHash;
    private String role;
    private final Instant createdAt;
    private Instant lastLoginAt;

    /**
     * Creates a new administrator user account after validating required fields.
     *
     * @param id unique entity identifier; must not be {@code null}
     * @param username login name; trimmed and must not be {@code null} or blank
     * @param passwordHash hashed password representation; must not be {@code null}
     * @param role account role label; defaults to {@code "ADMIN"} if {@code null} or blank
     * @param createdAt account creation timestamp; defaults to {@link Instant#now()} if {@code null}
     * @param lastLoginAt timestamp of the most recent sign-in, or {@code null} if never logged in
     * @throws NullPointerException if {@code id}, {@code username}, or {@code passwordHash} is {@code null}
     * @throws IllegalArgumentException if {@code username} is blank after trimming
     */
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

    /**
     * Returns the unique identifier for this administrator entity.
     *
     * @return the entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the trimmed username used to identify this account.
     *
     * @return the account username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the stored password hash for authentication checks.
     *
     * @return the password hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Updates the stored password hash for this account.
     *
     * @param passwordHash the new password hash; must not be {@code null}
     * @throws NullPointerException if {@code passwordHash} is {@code null}
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash must not be null");
    }

    /**
     * Returns the role assigned to this administrator account.
     *
     * @return the account role
     */
    public String getRole() {
        return role;
    }

    /**
     * Updates the account role if a non-blank value is supplied.
     *
     * @param role the new role label; ignored if {@code null} or blank
     */
    public void setRole(String role) {
        if (role != null && !role.isBlank()) {
            this.role = role.trim();
        }
    }

    /**
     * Returns the timestamp when this account was created.
     *
     * @return the creation time
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns the timestamp of the user's most recent login.
     *
     * @return the last login time, or {@code null} if not yet recorded
     */
    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    /**
     * Records the timestamp of the user's most recent login.
     *
     * @param lastLoginAt the new last-login time, or {@code null} to clear it
     */
    public void setLastLoginAt(Instant lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
}
