package com.sit.ipmanager.core.exception;

/** Thrown when an IP address, MAC address or CIDR string cannot be parsed. */
public class InvalidAddressException extends IllegalArgumentException {

    public InvalidAddressException(String message) {
        super(message);
    }

    public static InvalidAddressException of(String kind, String value) {
        return new InvalidAddressException("Invalid " + kind + ": '" + value + "'");
    }
}
