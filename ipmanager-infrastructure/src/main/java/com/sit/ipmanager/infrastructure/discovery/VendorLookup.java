package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.MacAddress;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolves hardware manufacturer names from IEEE MAC address OUI prefixes (first 3 octets).
 */
public class VendorLookup {

    public static final String UNKNOWN_VENDOR = "Unknown Vendor";

    private final Map<String, String> ouiToVendor = new ConcurrentHashMap<>();

    public VendorLookup() {
        loadDefaults();
    }

    private void loadDefaults() {
        ouiToVendor.put("00:1A:2B", "Ayecom / Lab Workstation");
        ouiToVendor.put("00:50:56", "VMware, Inc.");
        ouiToVendor.put("00:0C:29", "VMware, Inc.");
        ouiToVendor.put("08:00:27", "Oracle VirtualBox");
        ouiToVendor.put("52:54:00", "QEMU / KVM Virtual NIC");
        ouiToVendor.put("B8:27:EB", "Raspberry Pi Foundation");
        ouiToVendor.put("DC:A6:32", "Raspberry Pi Trading Ltd");
        ouiToVendor.put("00:1B:21", "Intel Corporate");
        ouiToVendor.put("3C:97:0E", "Wistron InfoComm / Lenovo");
        ouiToVendor.put("F0:18:98", "Apple, Inc.");
        ouiToVendor.put("00:14:22", "Dell Inc.");
        ouiToVendor.put("00:00:0C", "Cisco Systems, Inc.");
        ouiToVendor.put("00:E0:4C", "Realtek Semiconductor Corp.");
    }

    public void register(String ouiPrefix, String vendorName) {
        Objects.requireNonNull(ouiPrefix, "ouiPrefix must not be null");
        Objects.requireNonNull(vendorName, "vendorName must not be null");
        String normalized = ouiPrefix.trim().toUpperCase(Locale.ROOT).replace('-', ':');
        if (normalized.length() != 8) {
            throw new IllegalArgumentException("OUI prefix must be in AA:BB:CC format: " + ouiPrefix);
        }
        ouiToVendor.put(normalized, vendorName.trim());
    }

    public Optional<String> findVendor(MacAddress macAddress) {
        if (macAddress == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(ouiToVendor.get(macAddress.oui()));
    }

    public String resolveVendor(MacAddress macAddress) {
        return findVendor(macAddress).orElse(UNKNOWN_VENDOR);
    }

    public int size() {
        return ouiToVendor.size();
    }
}
