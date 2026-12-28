
package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.AdminUser;
import java.util.Optional;

/**
 * Defines the repository operations for storing, retrieving, and managing
 * {@link AdminUser} accounts.
 *
 * <p>Extends {@link Repository} to provide the standard repository operations
 * for admin users, using {@link String} as the account identifier. It also
 * provides a method for finding an admin user by username.
 */
public interface AdminUserRepository extends Repository<AdminUser, String> {

    /**
     * Searches for an admin user with the specified username.
     *
     * <p>The result is returned as an {@link Optional}. If a matching user
     * is found, the optional contains that user. Otherwise, it is empty.
     *
     * @param username username to search for
     * @return an {@link Optional} containing the matching admin user,
     *         or an empty optional if no matching user is found
     */
    Optional<AdminUser> findByUsername(String username);
}
