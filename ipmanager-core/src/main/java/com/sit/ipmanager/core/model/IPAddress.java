package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;

/**
 * Immutable IPv4 address stored as an unsigned 32-bit value inside a {@code long}.
 *
 * <p>Rejects leading zeros on multi-digit octets during parsing so dotted-quad
 * strings stay unambiguous, and implements {@link Comparable} so addresses sort
 * in numeric network order.
 */
public final class IPAddress implements Comparable<IPAddress> {

    private static final long MAX = 0xFFFF_FFFFL;

    private final long value;

    private IPAddress(long value) {
        this.value = value;
    }

    /**
     * Parses a dotted-decimal IPv4 string (such as {@code "192.168.1.10"}) into
     * an {@code IPAddress}.
     *
     * @param text dotted-quad IPv4 text to parse; surrounding whitespace is trimmed
     * @return the parsed {@code IPAddress}
     * @throws InvalidAddressException if {@code text} is {@code null}, does not have
     *         four octets, contains non-digits, has leading zeros on multi-digit
     *         octets, or has an octet outside {@code 0..255}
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
     * Creates an {@code IPAddress} from an unsigned 32-bit numeric value.
     *
     * @param value numeric IPv4 value in the range {@code 0} to {@code 0xFFFF_FFFFL}
     * @return the corresponding {@code IPAddress}
     * @throws InvalidAddressException if {@code value} is outside the unsigned 32-bit range
     */
    public static IPAddress fromLong(long value) {
        if (value < 0 || value > MAX) {
            throw InvalidAddressException.of("IPv4 value", Long.toString(value));
        }
        return new IPAddress(value);
    }

    /**
     * Returns this address as an unsigned 32-bit {@code long}.
     *
     * @return numeric IPv4 representation
     */
    public long toLong() {
        return value;
    }

    /**
     * Returns the immediately following IPv4 address in numeric order.
     *
     * @return the next {@code IPAddress}
     * @throws InvalidAddressException if this address is already {@code 255.255.255.255}
     */
    public IPAddress next() {
        return fromLong(value + 1);
    }

    /**
     * Checks whether this address falls inside an RFC 1918 private range
     * ({@code 10.0.0.0/8}, {@code 172.16.0.0/12}, or {@code 192.168.0.0/16}).
     *
     * @return {@code true} if the address is private, {@code false} otherwise
     */
    public boolean isPrivate() {
        long a = value >>> 24;
        long b = (value >>> 16) & 0xFF;
        return a == 10 || (a == 172 && b >= 16 && b <= 31) || (a == 192 && b == 168);
    }

    /**
     * Formats this address in standard dotted-quad notation.
     *
     * @return dotted-decimal IPv4 string
     */
    @Override
    public String toString() {
        return ((value >>> 24) & 0xFF) + "." + ((value >>> 16) & 0xFF) + "."
                + ((value >>> 8) & 0xFF) + "." + (value & 0xFF);
    }

    /**
     * Compares this address numerically against another {@code IPAddress}.
     *
     * @param other address to compare with
     * @return negative, zero, or positive value for ordering
     */
    @Override
    public int compareTo(IPAddress other) {
        return Long.compare(value, other.value);
    }

    /**
     * Compares equality by underlying 32-bit IPv4 value.
     *
     * @param o object to compare with
     * @return {@code true} if {@code o} is an {@code IPAddress} with the same value
     */
    @Override
    public boolean equals(Object o) {
        return o instanceof IPAddress other && other.value == value;
    }

    /**
     * Returns a hash code based on the underlying IPv4 value.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }
}
