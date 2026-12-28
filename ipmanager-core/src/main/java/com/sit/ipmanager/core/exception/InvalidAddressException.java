package com.sit.ipmanager.core.exception;

/**
 * Unchecked exception thrown when an IP address, MAC address, or CIDR block
 * string is malformed or cannot be parsed.
 *
 * <p>Because it extends {@link IllegalArgumentException}, it signals invalid
 * caller input during validation or address-parsing operations.
 */
public class InvalidAddressException extends IllegalArgumentException {

    /**
     * Creates a new address-validation exception with a descriptive error message.
     *
     * @param message details explaining why the address string was rejected
     */
    public InvalidAddressException(String message) {
        super(message);
    }

    /**
     * Builds a standardized exception describing which kind of address failed
     * parsing and the offending input value.
     *
     * @param kind the address category (for example, {@code "IPv4"}, {@code "MAC"}, or {@code "CIDR"})
     * @param value the raw string that could not be parsed
     * @return a new {@code InvalidAddressException} with a formatted message
     */
    public static InvalidAddressException of(String kind, String value) {
        return new InvalidAddressException("Invalid " + kind + ": '" + value + "'");
    }
}
