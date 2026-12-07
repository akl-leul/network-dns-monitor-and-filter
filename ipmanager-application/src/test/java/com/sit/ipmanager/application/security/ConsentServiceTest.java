package com.sit.ipmanager.application.security;

import com.sit.ipmanager.core.model.DeviceConsent;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.ConsentRepository;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ConsentServiceTest {

    @Test
    void recordsAndUpdatesConsentByMac() {
        ConsentRepository repo = new InMemoryConsentRepo();
        ConsentService service = new ConsentService(repo);
        MacAddress mac = MacAddress.parse("00:1A:2B:3C:4D:5E");

        assertFalse(service.hasConsent(mac));
        service.recordConsent(mac, true, "admin", "Lab agreement signed");
        assertTrue(service.hasConsent(mac));

        service.recordConsent(mac, false, "admin", "Revoked");
        assertFalse(service.hasConsent(mac));
    }

    private static final class InMemoryConsentRepo implements ConsentRepository {
        private final Map<String, DeviceConsent> byId = new HashMap<>();
        @Override public void save(DeviceConsent entity) { byId.put(entity.getId(), entity); }
        @Override public Optional<DeviceConsent> findById(String id) { return Optional.ofNullable(byId.get(id)); }
        @Override public List<DeviceConsent> findAll() { return new ArrayList<>(byId.values()); }
        @Override public boolean deleteById(String id) { return byId.remove(id) != null; }
        @Override public Optional<DeviceConsent> findByMac(MacAddress mac) {
            return byId.values().stream().filter(c -> c.getMacAddress().equals(mac)).findFirst();
        }
    }
}
