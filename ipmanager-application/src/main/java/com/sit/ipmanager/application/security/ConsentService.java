package com.sit.ipmanager.application.security;

import com.sit.ipmanager.core.model.DeviceConsent;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.ConsentRepository;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Handles the recording and retrieval of device consent information.
 * 
 * This service keeps track of whether a device has given permission to be
 * monitored and have its DNS requests filtered. It uses the
 * {@link ConsentRepository} to store and retrieve consent records.
 */
public class ConsentService {

    private final ConsentRepository consentRepository;

    /**
     * Creates a consent service using the repository provided.
     *
     * @param consentRepository the repository used to save and retrieve device
     *                          consent records; must not be null
     * @throws NullPointerException if the repository is null
     */
    public ConsentService(ConsentRepository consentRepository) {
        this.consentRepository = Objects.requireNonNull(consentRepository, "consentRepository must not be null");
    }

    /**
     * Records or updates the consent status for a device.
     *
     * If a consent record already exists for the given MAC address, the service
     * updates it while keeping its existing ID. If no record exists, a new one
     * is created with a unique ID. In both cases, the current time is recorded,
     * and the resulting record is saved through the repository.
     *
     * @param macAddress the MAC address of the device whose consent is being
     *                   recorded; must not be null
     * @param consented  true if the device has given consent, or false if consent
     *                   has been denied or withdrawn
     * @param actor      the person or system responsible for recording the
     *                   consent
     * @param notes      additional information about the consent record
     * @return the consent record that was created or updated and saved
     * @throws NullPointerException if the MAC address is null
     */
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

    /**
     * Checks whether a device has an existing consent record that allows
     * monitoring and DNS filtering.
     *
     * A null MAC address is treated as having no consent. The method also
     * returns false when no record is found or when the stored record indicates
     * that consent has not been given.
     *
     * @param macAddress the MAC address of the device to check
     * @return true if a consent record exists and indicates that consent was
     *         given; false otherwise
     */
    public boolean hasConsent(MacAddress macAddress) {
        if (macAddress == null) {
            return false;
        }
        return consentRepository.findByMac(macAddress).map(DeviceConsent::isConsented).orElse(false);
    }

    /**
     * Retrieves all device consent records stored in the repository.
     *
     * @return a list containing all stored device consent records
     */
    public List<DeviceConsent> listAll() {
        return consentRepository.findAll();
    }
}
