package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.AdminUser;
import java.util.Optional;

/**
 * Defines repository operations for saving, retrieving, and managing
 * {@link AdminUser} accounts.
 *
 * <p>This interface extends {@link Repository} to inherit the standard storage
 * operations using {@link String} account IDs, and adds a lookup method for
 * finding an admin user by their username.
 */
public interface AdminUserRepository extends Repository<AdminUser, String> {

    /**
     * Looks up an admin user with the given username.
     *
     * <p>If a matching account exists, it is returned inside the
     * {@link Optional}. If no account matches, an empty {@link Optional} is
     * returned instead.
     *
     * @param username the username to search for
     * @return an {@link Optional} holding the matching {@link AdminUser}, or an
     *         empty {@link Optional} if none is found
     */
    Optional<AdminUser> findByUsername(String username);
}
