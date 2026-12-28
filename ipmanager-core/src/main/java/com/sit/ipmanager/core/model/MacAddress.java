package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Immutable MAC address normalized to uppercase colon-separated hexadecimal
 * form ({@code AA:BB:CC:DD:EE:FF}).
 *
 * <p>Validates hardware address strings during parsing and provides helpers for
 * inspecting the Organizationally Unique Identifier (OUI) prefix and broadcast
 * addresses.
 */
public final class MacAddress {

    private static final Pattern FORMAT = Pattern.compile("^([0-9A-F]{2}[:-]){5}[0-9A-F]{2}$");

    private final String value;

    private MacAddress(String value) {
        this.value = value;
    }

    /**
     * Parses a MAC address string accepting colon or dash separators in any
     * letter case and returns its normalized uppercase colon-separated form.
     *
     * @param text MAC address string to parse; surrounding whitespace is trimmed
     * @return the normalized {@code MacAddress}
     * @throws InvalidAddressException if {@code text} is {@code null} or does not
     *         match six hexadecimal octets separated by {@code :} or {@code -}
     */
    public static MacAddress parse(String text) {
        if (text == null) {
            throw InvalidAddressException.of("MAC address", "null");
        }
        String upper = text.trim().toUpperCase(Locale.ROOT);
        if (!FORMAT.matcher(upper).matches()) {
            throw InvalidAddressException.of("MAC address", text);
        }
        return new MacAddress(upper.replace('-', ':'));
    }

    /**
     * Returns the Organizationally Unique Identifier (the first three bytes,
     * formatted as {@code AA:BB:CC}), which identifies the hardware vendor.
     *
     * @return the OUI prefix of this MAC address
     */
    public String oui() {
        return value.substring(0, 8);
    }

    /**
     * Checks whether this address is the Layer 2 broadcast address
     * ({@code FF:FF:FF:FF:FF:FF}).
     *
     * @return {@code true} if this is the broadcast address, {@code false} otherwise
     */
    public boolean isBroadcast() {
        return value.equals("FF:FF:FF:FF:FF:FF");
    }

    /**
     * Returns the normalized uppercase colon-separated MAC address string.
     *
     * @return formatted MAC address
     */
    @Override
    public String toString() {
        return value;
    }

    /**
     * Compares equality using the normalized MAC address string.
     *
     * @param o the object to compare against
     * @return {@code true} if {@code o} is a {@code MacAddress} with the same value
     */
    @Override
    public boolean equals(Object o) {
        return o instanceof MacAddress other && other.value.equals(value);
    }

    /**
     * Returns a hash code derived from the normalized MAC address string.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
