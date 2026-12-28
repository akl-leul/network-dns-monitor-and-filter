```java
package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents an administrator account that can be used to log in to the
 * application and access administrator features.
 *
 * <p>This class stores the information needed to identify and manage an
 * administrator account. It includes a unique ID, username, hashed password,
 * account role, account creation time, and the time of the user's most
 * recent login.
 *
 * <p>The username is trimmed when the account is created, so unnecessary
 * spaces at the beginning or end are removed. If no valid role is provided,
 * the account is assigned the default role {@code "ADMIN"}. If no creation
 * timestamp is provided, the current time is used.
 *
 * <p>The class implements {@link NetworkEntity}, which means an administrator
 * account is treated as an entity within the network management system.
 */
public class AdminUser implements NetworkEntity {

    private final String id;
    private final String username;
    private String passwordHash;
    private String role;
    private final Instant createdAt;
    private Instant lastLoginAt;

    /**
     * Creates a new administrator account using the supplied account details.
     *
     * <p>The constructor checks that the required values are provided before
     * creating the account. The ID, username, and password hash must not be
     * {@code null}. The username is also trimmed to remove unnecessary spaces,
     * and it must contain at least one character after trimming.
     *
     * <p>If the role is {@code null} or blank, the account is assigned the
     * default role {@code "ADMIN"}. Otherwise, the supplied role is trimmed
     * before it is stored.
     *
     * <p>If the creation timestamp is {@code null}, the current date and time
     * are used. The last login timestamp can be {@code null}, which means
     * that no login time has been recorded.
     *
     * @param id           the unique identifier for this administrator account;
     *                     must not be {@code null}
     * @param username
