package com.sit.ipmanager.application.security;

import com.sit.ipmanager.core.model.DeviceConsent;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.ConsentRepository;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Manages explicit device monitoring and DNS filtering consent records. */
public class ConsentService {

    private final ConsentRepository consentRepository;

    public ConsentService(ConsentRepository consentRepository) {
        this.consentRepository = Objects.requireNonNull(consentRepository, "consentRepository must not be null");
    }

    public DeviceConsent recordConsent(MacAddress macAddress, boolean consented, String actor, String notes) {
        Objects.requireNonNull(macAddress, "macAddress must not be null");
        Optional<DeviceConsent> existing = consentRepository.findByMac(macAddress);
        DeviceConsent record = existing
                .map(c -> new DeviceConsent(c.getId(), macAddress, consented, Instant.now(), actor, notes))
                .orElseGet(() -> new DeviceConsent(
                        UUID.randomUUID().toString(), macAddress, consented, Instant.now(), actor, notes));
        consentRepository.save(record);
        return record;
    }

    public boolean hasConsent(MacAddress macAddress) {
        if (macAddress == null) {
            return false;
        }
        return consentRepository.findByMac(macAddress).map(DeviceConsent::isConsented).orElse(false);
    }

    public List<DeviceConsent> listAll() {
        return consentRepository.findAll();
    }
}
