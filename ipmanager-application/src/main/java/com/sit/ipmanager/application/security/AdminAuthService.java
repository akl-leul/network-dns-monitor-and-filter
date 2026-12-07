package com.sit.ipmanager.application.security;

import com.sit.ipmanager.core.model.AdminUser;
import com.sit.ipmanager.core.port.AdminUserRepository;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Handles administrator registration, password verification, and login auditing. */
public class AdminAuthService {

    private final AdminUserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public AdminAuthService(AdminUserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher must not be null");
    }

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
