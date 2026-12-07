package com.sit.ipmanager.application.security;

import com.sit.ipmanager.core.model.AdminUser;
import com.sit.ipmanager.core.port.AdminUserRepository;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AdminAuthServiceTest {

    @Test
    void createsAuthenticatesAndChangesPassword() {
        AdminUserRepository repo = new InMemoryAdminRepo();
        AdminAuthService auth = new AdminAuthService(repo, new PasswordHasher());

        AdminUser user = auth.createUser("admin", "secret123".toCharArray(), "ADMIN");
        assertEquals("admin", user.getUsername());
        assertTrue(auth.authenticate("admin", "secret123".toCharArray()).isPresent());
        assertTrue(auth.authenticate("admin", "wrong".toCharArray()).isEmpty());

        assertTrue(auth.changePassword("admin", "secret123".toCharArray(), "newpass456".toCharArray()));
        assertTrue(auth.authenticate("admin", "newpass456".toCharArray()).isPresent());
    }

    private static final class InMemoryAdminRepo implements AdminUserRepository {
        private final Map<String, AdminUser> byId = new HashMap<>();
        @Override public void save(AdminUser entity) { byId.put(entity.getId(), entity); }
        @Override public Optional<AdminUser> findById(String id) { return Optional.ofNullable(byId.get(id)); }
        @Override public List<AdminUser> findAll() { return new ArrayList<>(byId.values()); }
        @Override public boolean deleteById(String id) { return byId.remove(id) != null; }
        @Override public Optional<AdminUser> findByUsername(String username) {
            return byId.values().stream().filter(u -> u.getUsername().equals(username)).findFirst();
        }
    }
}
