package com.sit.ipmanager.core.exception;

/**
 * The error the application throws when an address is not written correctly.
 *
 * <p>It covers text that should be an IP address, a MAC address or a CIDR
 * block but cannot be understood. A CIDR block is a way of writing a range of
 * IP addresses, such as {@code 192.168.1.0/24}.
 *
 * <p>This class extends {@link IllegalArgumentException}, which is Java's
 * usual way of saying that a method was given a value it cannot use. That
 * makes it an unchecked exception, so Java does not force you to catch it.
 * Code that already catches {@code IllegalArgumentException} will catch this
 * one too. If the text comes from a user, catch it and ask them to correct
 * the address.
 */
public class InvalidAddressException extends IllegalArgumentException {

    /**
     * Creates an invalid-address exception with your own description of the
     * problem.
     *
     * @param message a plain explanation of why the address was rejected
     */
    public InvalidAddressException(String message) {
        super(message);
    }

    /**
     * Creates an invalid-address exception with a ready-made message, so that
     * these errors read the same way across the application.
     *
     * <p>For example, {@code of("IPv4", "300.1.1.1")} produces the message
     * {@code Invalid IPv4: '300.1.1.1'}.
     *
     * <p>This method only builds the exception; it does not throw it or check
     * the value. Write {@code throw} in front of the call:
     * {@code throw InvalidAddressException.of("MAC", text);}
     *
     * @param kind  what sort of address was expected, such as {@code "IPv4"},
     *              {@code "MAC"} or {@code "CIDR"}
     * @param value the text that was rejected; it is shown in the message
     * @return the new exception, ready to be thrown
     */
    public static InvalidAddressException of(String kind, String value) {
        return new InvalidAddressException("Invalid " + kind + ": '" + value + "'");
    }
}
