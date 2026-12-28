package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents an administrator account used to log in to the application and
 * manage administrative features.
 *
 * <p>Each administrator account keeps track of its unique ID, username,
 * securely hashed password, assigned role, when the account was created, and
 * the date and time of the most recent login.
 *
 * <p>When a new account is created, any extra spaces at the start or end of the
 * username are removed automatically. If no role is given (or if it is left
 * blank), the account defaults to the {@code "ADMIN"} role. If no creation time
 * is supplied, the system records the current date and time instead.
 *
 * <p>Because this class implements {@link NetworkEntity}, administrator accounts
 * can be handled as standard entities across the network management system.
 */
public class AdminUser implements NetworkEntity {

    private final String id;
    private final String username;
    private String passwordHash;
    private String role;
    private final Instant createdAt;
    private Instant lastLoginAt;

    /**
     * Creates a new administrator account with the details provided.
     *
     * <p>Before building the account, this constructor makes sure the essential
     * information is present: the ID, username, and password hash cannot be
     * {@code null}. Leading and trailing spaces are stripped from the username,
     * and it must still have at least one character left after trimming.
     *
     * <p>If the role is {@code null} or contains only whitespace, it is set to
     * {@code "ADMIN"} by default; otherwise, any leading or trailing spaces are
     * removed before saving it.
     *
     * <p>If no creation timestamp is provided ({@code null}), the current date
     * and time are used automatically. The last login timestamp may be
     * {@code null} to indicate that this administrator has not logged in yet.
     *
     * @param id           the unique identifier for this administrator account;
     *                     cannot be {@code null}
     * @param username     the login name for this account; cannot be
     *                     {@code null} or blank after removing extra spaces
