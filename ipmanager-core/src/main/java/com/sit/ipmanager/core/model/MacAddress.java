package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;
import java.util.Locale;
import java.util.regex.Pattern;

/** An immutable MAC address, normalized to upper-case colon form (AA:BB:CC:DD:EE:FF). */
public final class MacAddress {

    private static final Pattern FORMAT = Pattern.compile("^([0-9A-F]{2}[:-]){5}[0-9A-F]{2}$");

    private final String value;

    private MacAddress(String value) {
        this.value = value;
    }

    /** Accepts colon or dash separators, in any letter case. */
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

    /** The first three bytes, which identify the vendor. */
    public String oui() {
        return value.substring(0, 8);
    }

    public boolean isBroadcast() {
        return value.equals("FF:FF:FF:FF:FF:FF");
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof MacAddress other && other.value.equals(value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
