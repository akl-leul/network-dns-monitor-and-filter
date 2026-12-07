package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.AdminUser;
import java.util.Optional;

/** Port for persisting and retrieving {@link AdminUser} accounts. */
public interface AdminUserRepository extends Repository<AdminUser, String> {
    Optional<AdminUser> findByUsername(String username);
}
