
package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Represents an immutable MAC (Media Access Control) address used to identify
 * a network device at the data link layer.
 *
 * <p>Each MAC address contains six hexadecimal octets (six groups of two
 * characters). This class stores addresses in a consistent uppercase,
 * colon-separated format, such as {@code AA:BB:CC:DD:EE:FF}.
 *
 * <p>MAC addresses can be created using the {@link #parse(String)} method,
 * which accepts either colon or dash separators and handles lowercase or
 * uppercase letters. The class also provides methods to retrieve the
 * Organizationally Unique Identifier (OUI) and check whether an address is
 * the broadcast address.
 *
 * <p>Once created, a {@code MacAddress} cannot be modified.
 */
public final class MacAddress {

    private static final Pattern FORMAT = Pattern.compile("^([0-9A-F]{2}[:-]){5}[0-9A-F]{2}$");

    private final String value;

    private MacAddress(String value) {
        this.value = value;
    }

    /**
     * Converts a MAC address string into a {@code MacAddress} object.
     *
     * <p>The method removes leading and trailing whitespace, converts letters
     * to uppercase, and accepts either colons or dashes between the six
     * hexadecimal octets. The returned address always uses uppercase letters
     * and colons as separators.
     *
     * <p>For example, {@code aa-bb-cc-dd-ee-ff} is normalized to
     * {@code AA:BB:CC:DD:EE:FF}.
     *
     * @param text MAC address string to parse; surrounding whitespace is removed
     * @return a {@code MacAddress} containing the normalized address
     * @throws InvalidAddressException if {@code text} is {@code null} or does
     *         not contain exactly six two-character hexadecimal octets separated
     *         by colons or dashes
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
     * Returns the Organizationally Unique Identifier (OUI) of this MAC address.
     *
     * <p>The OUI consists of the first three octets of the address. It is
     * commonly used to identify the manufacturer or organization associated
     * with a network device.
     *
     * <p>The returned value uses the same uppercase, colon-separated format,
     * for example {@code AA:BB:CC}.
     *
     * @return the first three octets of this MAC address
     */
    public String oui() {
        return value.substring(0, 8);
    }

    /**
     * Checks whether this MAC address is the standard Ethernet broadcast address.
     *
     * <p>A broadcast address is represented by six octets containing only
     * {@code FF}, as in {@code FF:FF:FF:FF:FF:FF}. It is used to send a frame
     * to all devices on the local network segment.
     *
     * @return {@code true} if this address is {@code FF:FF:FF:FF:FF:FF};
     *         {@code false} otherwise
     */
    public boolean isBroadcast() {
        return value.equals("FF:FF:FF:FF:FF:FF");
    }

    /**
     * Returns the MAC address in its normalized string format.
     *
     * <p>The returned string always contains uppercase hexadecimal characters
     * separated by colons.
     *
     * @return the normalized MAC address, such as {@code AA:BB:CC:DD:EE:FF}
     */
    @Override
    public String toString() {
        return value;
    }

    /**
     * Checks whether this MAC address is equal to another object.
     *
     * <p>Two {@code MacAddress} objects are equal when their normalized
     * address strings contain the same value. Objects of other types are
     * considered unequal.
     *
     * @param o the object to compare with this MAC address
     * @return {@code true} if {@code o} is a {@code MacAddress} with the same
     *         normalized value; {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        return o instanceof MacAddress other && other.value.equals(value);
    }

    /**
     * Calculates a hash code using the normalized MAC address string.
     *
     * <p>MAC addresses that are equal according to {@link #equals(Object)}
     * produce the same hash code.
     *
     * @return the hash code derived from the MAC address value
     */
    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
