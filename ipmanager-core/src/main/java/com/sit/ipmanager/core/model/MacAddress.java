package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Represents a MAC (Media Access Control) address that identifies a network
 * device at the data link layer.
 *
 * <p>Every MAC address is made up of six pairs of hexadecimal characters
 * (octets). This class keeps every address in one consistent format: uppercase
 * letters separated by colons, such as {@code AA:BB:CC:DD:EE:FF}.
 *
 * <p>You can create a {@code MacAddress} using {@link #parse(String)}, which
 * accepts either colons or dashes as separators and handles both lowercase and
 * uppercase input. The class also includes helpers to pull out the
 * Organizationally Unique Identifier (OUI) and check whether the address is the
 * network broadcast address.
 *
 * <p>Objects of this class are immutable, so once created, a MAC address can
 * never be changed.
 */
public final class MacAddress {

    private static final Pattern FORMAT = Pattern.compile("^([0-9A-F]{2}[:-]){5}[0-9A-F]{2}$");

    private final String value;

    private MacAddress(String value) {
        this.value = value;
    }

    /**
     * Parses a MAC address string into a normalized {@code MacAddress} object.
     *
     * <p>Any extra spaces at the start or end are removed, letters are
     * converted to uppercase, and either colons ({@code :}) or dashes
     * ({@code -}) are accepted between the six octets. The stored result
     * always uses uppercase letters and colons.
     *
     * <p>For example, {@code aa-bb-cc-dd-ee-ff} is turned into
     * {@code AA:BB:CC:DD:EE:FF}.
     *
     * @param text the MAC address text to parse; leading and trailing spaces
     *             are trimmed automatically
     * @return a {@code MacAddress} holding the cleaned-up, normalized address
     * @throws InvalidAddressException if {@code text} is {@code null} or does
     *                                 not contain exactly six two-character
     *                                 hexadecimal octets separated by colons or
     *                                 dashes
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
     * Gets the Organizationally Unique Identifier (OUI) portion of this MAC
     * address.
     *
     * <p>The OUI is the first three octets of the address and is commonly used
     * to identify the manufacturer or organization that built the network
     * hardware. It is returned in the same uppercase, colon-separated format,
     * such as {@code AA:BB:CC}.
     *
     * @return the first three octets of this MAC address
     */
    public String oui() {
        return value.substring(0, 8);
    }

    /**
     * Checks whether this MAC address is the standard Ethernet broadcast
     * address ({@code FF:FF:FF:FF:FF:FF}).
     *
     * <p>Broadcast addresses are used to send a network frame to every device
     * on the local network segment at once.
     *
     * @return {@code true} if this address is {@code FF:FF:FF:FF:FF:FF}, or
     *         {@code false} otherwise
     */
    public boolean isBroadcast() {
        return value.equals("FF:FF:FF:FF:FF:FF");
    }

    /**
     * Returns this MAC address in its normalized text format, using uppercase
     * hexadecimal characters separated by colons.
     *
     * @return the normalized MAC address string, such as
     *         {@code AA:BB:CC:DD:EE:FF}
     */
    @Override
    public String toString() {
        return value;
    }

    /**
     * Checks whether another object represents the exact same MAC address as
     * this one.
     *
     * <p>Two {@code MacAddress} objects are equal when their normalized address
     * strings match. Objects of any other type are never equal.
     *
     * @param o the object to compare against this MAC address
     * @return {@code true} if {@code o} is a {@code MacAddress} with the same
     *         normalized value, or {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        return o instanceof MacAddress other && other.value.equals(value);
    }

    /**
     * Generates a hash code from the normalized MAC address string.
     *
     * <p>Equal {@code MacAddress} objects produce the same hash code, matching
     * {@link #equals(Object)}.
     *
     * @return the hash code calculated from the normalized MAC address value
     */
    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
