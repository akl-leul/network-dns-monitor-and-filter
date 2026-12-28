
package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;

/**
 * Represents an IPv4 address as an unsigned 32-bit number stored inside
 * a {@code long}.
 *
 * <p>This class provides methods for converting IPv4 addresses between
 * their normal dotted-decimal format and numeric values. It also allows
 * addresses to be compared, checked against private IP ranges, and moved
 * to the next address in numeric order.
 *
 * <p>The class is immutable, meaning that an address cannot be changed
 * after it has been created. It also rejects IPv4 addresses that contain
 * unnecessary leading zeros in their octets. This helps keep address
 * formatting consistent and avoids confusion when reading or comparing
 * addresses.
 *
 * <p>By implementing {@link Comparable}, IPv4 addresses can also be sorted
 * according to their actual numeric values rather than as ordinary text.
 */
public final class IPAddress implements Comparable<IPAddress> {

    private static final long MAX = 0xFFFF_FFFFL;

    private final long value;

    private IPAddress(long value) {
        this.value = value;
    }

    /**
     * Converts a dotted-decimal IPv4 address string into an {@code IPAddress}
     * object.
     *
     * <p>The method expects the address to contain exactly four numeric
     * octets separated by dots, such as {@code "192.168.1.10"}.
     * Each octet must contain a value between 0 and 255. Spaces before
     * or after the complete address are removed before parsing.
     *
     * <p>Addresses with missing octets, extra parts, non-numeric characters,
     * or unnecessary leading zeros in multi-digit octets are rejected.
     *
     * @param text the IPv4 address string to convert; surrounding whitespace
     *             is removed before parsing
     * @return an {@code IPAddress} object representing the parsed address
     * @throws InvalidAddressException if {@code text} is {@code null}, does
     *         not contain exactly four octets, contains non-digit characters,
     *         has leading zeros in multi-digit octets, or contains an octet
     *         outside the range {@code 0..255}
     */
    public static IPAddress parse(String text) {
        if (text == null) {
            throw InvalidAddressException.of("IPv4 address", "null");
        }
        String[] parts = text.trim().split("\\.", -1);
        if (parts.length != 4) {
            throw InvalidAddressException.of("IPv4 address", text);
        }
        long result = 0;
        for (String part : parts) {
            if (part.isEmpty() || part.length() > 3 || !part.chars().allMatch(Character::isDigit)
                    || (part.length() > 1 && part.charAt(0) == '0')) {
                throw InvalidAddressException.of("IPv4 address", text);
            }
            int octet = Integer.parseInt(part);
            if (octet > 255) {
                throw InvalidAddressException.of("IPv4 address", text);
            }
            result = (result << 8) | octet;
        }
        return new IPAddress(result);
    }

    /**
     * Creates an {@code IPAddress} object from its numeric IPv4 value.
     *
     * <p>An IPv4 address consists of 32 bits, so its unsigned numeric
     * value must be between 0 and {@code 0xFFFF_FFFFL}. Values outside
     * this range cannot represent a valid IPv4 address and are rejected.
     *
     * @param value the unsigned numeric representation of the IPv4 address;
     *              must be between {@code 0} and {@code 0xFFFF_FFFFL}
     * @return an {@code IPAddress} representing the given numeric value
     * @throws InvalidAddressException if the value is negative or greater
     *                                  than the maximum unsigned 32-bit value
     */
    public static IPAddress fromLong(long value) {
        if (value < 0 || value > MAX) {
            throw InvalidAddressException.of("IPv4 value", Long.toString(value));
        }
        return new IPAddress(value);
    }

    /**
     * Returns the numeric representation of this IPv4 address.
     *
     * <p>The address is stored as an unsigned 32-bit value inside a
     * {@code long}, which makes it easier to perform numeric operations
     * and compare addresses.
     *
     * @return the unsigned numeric value of this IPv4 address
     */
    public long toLong() {
        return value;
    }

    /**
     * Returns the next IPv4 address after this one in numeric order.
     *
     * <p>The returned address is calculated by adding one to the current
     * numeric value. For example, calling this method on
     * {@code 192.168.1.10} returns {@code 192.168.1.11}.
     *
     * <p>The method cannot produce another address if the current address
     * is already the maximum IPv4 address.
     *
     * @return a new {@code IPAddress} representing the next IPv4 address
     * @throws InvalidAddressException if the current address is
     *                                  {@code 255.255.255.255}
     */
    public IPAddress next() {
        return fromLong(value + 1);
    }

    /**
     * Checks whether this IPv4 address belongs to one of the standard
     * private address ranges defined by RFC 1918.
     *
     * <p>The private IPv4 ranges are:
     * <ul>
     *   <li>{@code 10.0.0.0/8}</li>
     *   <li>{@code 172.16.0.0/12}</li>
     *   <li>{@code 192.168.0.0/16}</li>
     * </ul>
     *
     * <p>These addresses are commonly used inside private networks and
     * are not directly routable over the public internet.
     *
     * @return {@code true} if the address belongs to one of the private
     *         IPv4 ranges, or {@code false} otherwise
     */
    public boolean isPrivate() {
        long a = value >>> 24;
        long b = (value >>> 16) & 0xFF;
        return a == 10 || (a == 172 && b >= 16 && b <= 31) || (a == 192 && b == 168);
    }

    /**
     * Converts this IPv4 address into its standard dotted-decimal format.
     *
     * <p>The numeric value is separated into four octets, and each octet
     * is written as a decimal number with dots between them.
     *
     * <p>For example, an address stored as a numeric value is returned
     * in a readable format such as {@code "192.168.1.10"}.
     *
     * @return the IPv4 address as a dotted-decimal string
     */
    @Override
    public String toString() {
        return ((value >>> 24) & 0xFF) + "." + ((value >>> 16) & 0xFF) + "."
                + ((value >>> 8) & 0xFF) + "." + (value & 0xFF);
    }

    /**
     * Compares this IPv4 address with another address using their numeric
     * values.
     *
     * <p>This allows addresses to be sorted in their actual network order
     * instead of being compared alphabetically as strings.
     *
     * @param other the IPv4 address to compare with
     * @return a negative value if this address is smaller, zero if both
     *         addresses are equal, or a positive value if this address
     *         is greater
     */
    @Override
    public int compareTo(IPAddress other) {
        return Long.compare(value, other.value);
    }

    /**
     * Checks whether another object represents the same IPv4 address.
     *
     * <p>Two {@code IPAddress} objects are considered equal when their
     * underlying numeric values are the same.
     *
     * @param o the object to compare with this address
     * @return {@code true} if the object is an {@code IPAddress} with
     *         the same numeric value, or {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        return o instanceof IPAddress other && other.value == value;
    }

    /**
     * Calculates a hash code using the numeric value of this IPv4 address.
     *
     * <p>Addresses with the same numeric value produce the same hash code.
     * This allows {@code IPAddress} objects to work correctly in collections
     * such as {@code HashSet} and {@code HashMap}.
     *
     * @return the hash code calculated from the IPv4 numeric value
     */
    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }
}
