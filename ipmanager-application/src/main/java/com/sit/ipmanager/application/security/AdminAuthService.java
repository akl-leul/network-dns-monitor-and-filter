package com.sit.ipmanager.application.security;

import com.sit.ipmanager.core.model.AdminUser;
import com.sit.ipmanager.core.port.AdminUserRepository;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Manages administrator accounts and handles the authentication process.
 *
 * <p>This service allows new administrator accounts to be created, checks
 * login credentials, and supports password changes. It uses an
 * {@link AdminUserRepository} to store and retrieve administrator accounts
 * and a {@link PasswordHasher} to securely hash and verify passwords.
 *
 * <p>It also records the time of a successful login so that administrator
 * login activity can be tracked.
 */
public class AdminAuthService {

    private final AdminUserRepository userRepository;
    private final PasswordHasher passwordHasher;

    /**
     * Creates an authentication service with the repository and password
     * hashing component needed to manage administrator accounts.
     *
     * @param userRepository the repository used to store and retrieve administrator accounts
     * @param passwordHasher the component used to hash and verify passwords
     * @throws NullPointerException if either dependency is null
     */
    public AdminAuthService(AdminUserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher must not be null");
    }

    /**
     * Creates and stores a new administrator account.
     *
     * <p>Before creating the account, the method checks whether the username
     * already exists. If it does, an exception is thrown. Otherwise, the
     * password is hashed, a unique ID is generated, and a new administrator
     * account is saved with its creation time.
     *
     * @param username the username for the new administrator account
     * @param rawPassword the original password that will be hashed before storage
     * @param role the role assigned to the new administrator
     * @return the newly created administrator account
     * @throws NullPointerException if the username or password is null
     * @throws IllegalArgumentException if the username is already registered
     */
    public AdminUser createUser(String username, char[] rawPassword, String role) {
        Objects.requireNonNull(username, "username must not be null");
        Objects.requireNonNull(rawPassword, "rawPassword must not be null");
        if (userRepository.findByUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        String hash = passwordHasher.hash(rawPassword);
        AdminUser user = new AdminUser(UUID.randomUUID().toString(), username, hash, role, Instant.now(), null);
        userRepository.save(user);
        return user;
    }

    /**
     * Checks whether the supplied username and password match an existing
     * administrator account.
     *
     * <p>If the credentials are valid, the method updates the account's last
     * login time, saves the updated account, and returns it. If the username
     * or password is missing, the account does not exist, or the password
     * does not match, an empty {@link Optional} is returned.
     *
     * @param username the username of the administrator attempting to log in
     * @param rawPassword the password provided for authentication
     * @return an {@link Optional} containing the authenticated administrator,
     *         or an empty value if authentication fails
     */
    public Optional<AdminUser> authenticate(String username, char[] rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null) {
            return Optional.empty();
        }
        Optional<AdminUser> found = userRepository.findByUsername(username.trim());
        if (found.isEmpty()) {
            return Optional.empty();
        }
        AdminUser user = found.get();
        if (!passwordHasher.verify(rawPassword, user.getPasswordHash())) {
            return Optional.empty();
        }
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        return Optional.of(user);
    }

    /**
     * Changes the password of an existing administrator account.
     *
     * <p>The method first authenticates the user with the current password.
     * If authentication fails, no password changes are made. If it succeeds,
     * the new password is hashed, stored in the account, and saved to the
     * repository.
     *
     * @param username the username of the administrator changing the password
     * @param oldPassword the current password used to verify the account
     * @param newPassword the new password to store after hashing
     * @return {@code true} if the password was successfully changed,
     *         or {@code false} if authentication failed
     */
    public boolean changePassword(String username, char[] oldPassword, char[] newPassword) {
        Optional<AdminUser> authenticated = authenticate(username, oldPassword);
        if (authenticated.isEmpty()) {
            return false;
        }
        AdminUser user = authenticated.get();
        user.setPasswordHash(passwordHasher.hash(newPassword));
        userRepository.save(user);
        return true;
    }
}
