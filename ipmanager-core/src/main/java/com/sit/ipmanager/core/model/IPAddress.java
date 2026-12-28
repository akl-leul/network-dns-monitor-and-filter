package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;

/**
 * Represents an IPv4 address stored internally as an unsigned 32-bit number
 * inside a {@code long}.
 *
 * <p>This class lets you convert IPv4 addresses back and forth between their
 * familiar dotted-decimal text form (like {@code "192.168.1.10"}) and their
 * underlying numeric value. It also includes helpers to compare addresses,
 * check whether an address falls inside a private network range, and step to
 * the very next address in numeric order.
 *
 * <p>Objects of this class are immutable, so once an IP address is created, its
 * value can never change. During parsing, unnecessary leading zeros in any
 * octet are rejected so that addresses always stay in a clean, consistent
 * format without ambiguity.
 *
 * <p>Because this class implements {@link Comparable}, lists and collections of
 * {@code IPAddress} objects are sorted by their real numeric network order
 * rather than alphabetically as plain text.
 */
public final class IPAddress implements Comparable<IPAddress> {

    private static final long MAX = 0xFFFF_FFFFL;

    private final long value;

    private IPAddress(long value) {
        this.value = value;
    }

    /**
     * Parses a dotted-decimal IPv4 address string and returns the matching
     * {@code IPAddress} object.
     *
     * <p>The input must contain exactly four numbers (octets) separated by
     * dots, such as {@code "192.168.1.10"}, with each number between 0 and 255.
     * Any extra spaces at the very beginning or end of the string are trimmed
     * off before parsing.
     *
     * <p>Strings with missing or extra parts, letters or symbols, or
     * unnecessary leading zeros in multi-digit octets (like {@code "01"}) are
     * rejected.
     *
     * @param text the dotted-decimal IPv4 address text to parse; leading and
     *             trailing spaces are ignored
     * @return an {@code IPAddress} representing the parsed address
     * @throws InvalidAddressException if {@code text} is {@code null}, does not
     *                                 have exactly four dot-separated parts,
     *                                 contains non-digit characters, includes
     *                                 leading zeros in a multi-digit octet, or
     *                                 has an octet outside {@code 0..255}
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
     * Builds an {@code IPAddress} object from an unsigned 32-bit numeric value.
     *
     * <p>Because every IPv4 address is 32 bits wide, the number must fall
     * between {@code 0} and {@code 0xFFFF_FFFFL} inclusive. Anything negative
     * or larger than that maximum cannot represent a real IPv4 address and is
     * rejected.
     *
     * @param value the unsigned numeric value of the IPv4 address; must be
     *              between {@code 0} and {@code 0xFFFF_FFFFL}
     * @return an {@code IPAddress} matching the given number
     * @throws InvalidAddressException if {@code value} is negative or greater
     *                                 than the maximum 32-bit unsigned value
     */
    public static IPAddress fromLong(long value) {
        if (value < 0 || value > MAX) {
            throw InvalidAddressException.of("IPv4 value", Long.toString(value));
        }
        return new IPAddress(value);
    }

    /**
     * Returns this IPv4 address as an unsigned 32-bit numeric value stored in a
     * {@code long}.
     *
     * <p>Working with the numeric form makes math operations, range checks, and
     * ordering straightforward and fast.
     *
     * @return the unsigned numeric value of this IPv4 address
     */
    public long toLong() {
        return value;
    }

    /**
     * Returns the very next IPv4 address immediately following this one in
     * numeric order.
     *
     * <p>It works by adding 1 to the underlying number—for example, calling this
     * on {@code 192.168.1.10} returns {@code 192.168.1.11}. If this address is
     * already the highest possible IPv4 address ({@code 255.255.255.255}),
     * there is no next address and an exception is thrown.
     *
     * @return a new {@code IPAddress} one step higher than this address
     * @throws InvalidAddressException if this address is already
     *                                 {@code 255.255.255.255}
     */
    public IPAddress next() {
        return fromLong(value + 1);
    }

    /**
     * Checks whether this IPv4 address falls inside one of the standard private
     * network ranges defined in RFC 1918:
     * <ul>
     *   <li>{@code 10.0.0.0/8}</li>
     *   <li>{@code 172.16.0.0/12}</li>
     *   <li>{@code 192.168.0.0/16}</li>
     * </ul>
     *
     * <p>These addresses are reserved for internal local networks and are not
     * routed directly on the public internet.
     *
     * @return {@code true} if this address is in one of the private IPv4
     *         ranges, or {@code false} if it is not
     */
    public boolean isPrivate() {
        long a = value >>> 24;
        long b = (value >>> 16) & 0xFF;
        return a == 10 || (a == 172 && b >= 16 && b <= 31) || (a == 192 && b == 168);
    }

    /**
     * Converts this IPv4 address back into its readable dotted-decimal text
     * format (such as {@code "192.168.1.10"}).
     *
     * <p>The stored 32-bit number is split into four 8-bit octets and joined
     * with dots between them.
     *
     * @return the IPv4 address written in dotted-decimal form
     */
    @Override
    public String toString() {
        return ((value >>> 24) & 0xFF) + "." + ((value >>> 16) & 0xFF) + "."
                + ((value >>> 8) & 0xFF) + "." + (value & 0xFF);
    }

    /**
     * Compares this IPv4 address to another one using their real numeric
     * values rather than text order.
     *
     * <p>This ensures sorting puts addresses like {@code 10.0.0.2} before
     * {@code 10.0.0.10}, just as expected on a network.
     *
     * @param other the other {@code IPAddress} to compare against
     * @return a negative number if this address is smaller, {@code 0} if both
     *         are equal, or a positive number if this address is larger
     */
    @Override
    public int compareTo(IPAddress other) {
        return Long.compare(value, other.value);
    }

    /**
     * Checks whether another object represents the exact same IPv4 address as
     * this one.
     *
     * <p>Two {@code IPAddress} instances are equal whenever their underlying
     * numeric values match.
     *
     * @param o the object to compare with this address
     * @return {@code true} if {@code o} is an {@code IPAddress} with the same
     *         numeric value, or {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        return o instanceof IPAddress other && other.value == value;
    }

    /**
     * Generates a hash code based on this address's numeric value.
     *
     * <p>Two equal {@code IPAddress} objects always produce the same hash code,
     * so this class works properly inside hash-based collections like
     * {@code HashSet} and {@code HashMap}.
     *
     * @return the hash code computed from the numeric IPv4 value
     */
    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }
}
