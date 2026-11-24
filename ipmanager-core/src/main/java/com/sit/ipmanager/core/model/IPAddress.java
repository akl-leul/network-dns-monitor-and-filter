package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;

/** An immutable IPv4 address stored as an unsigned 32-bit value. */
public final class IPAddress implements Comparable<IPAddress> {

    private static final long MAX = 0xFFFF_FFFFL;

    private final long value;

    private IPAddress(long value) {
        this.value = value;
    }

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

    public static IPAddress fromLong(long value) {
        if (value < 0 || value > MAX) {
            throw InvalidAddressException.of("IPv4 value", Long.toString(value));
        }
        return new IPAddress(value);
    }

    public long toLong() {
        return value;
    }

    public IPAddress next() {
        return fromLong(value + 1);
    }

    /** True for the RFC 1918 ranges 10/8, 172.16/12 and 192.168/16. */
    public boolean isPrivate() {
        long a = value >>> 24;
        long b = (value >>> 16) & 0xFF;
        return a == 10 || (a == 172 && b >= 16 && b <= 31) || (a == 192 && b == 168);
    }

    @Override
    public String toString() {
        return ((value >>> 24) & 0xFF) + "." + ((value >>> 16) & 0xFF) + "."
                + ((value >>> 8) & 0xFF) + "." + (value & 0xFF);
    }

    @Override
    public int compareTo(IPAddress other) {
        return Long.compare(value, other.value);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof IPAddress other && other.value == value;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }
}
