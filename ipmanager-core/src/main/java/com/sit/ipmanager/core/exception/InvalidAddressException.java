```java
package com.sit.ipmanager.core.exception;

/**
 * This exception is thrown when the application receives an address that
 * does not follow the expected format.
 *
 * <p>It is used when text that should represent an IP address, a MAC address,
 * or a CIDR block cannot be recognized as a valid address. A CIDR block
 * represents a range of IP addresses using an address and a prefix length.
 * For example, {@code 192.168.1.0/24} represents a range of IP addresses.
 *
 * <p>This class extends {@link IllegalArgumentException}, which is commonly
 * used in Java when a method receives a value that is not valid for the
 * operation being performed. Since it is an unchecked exception, Java does
 * not require it to be caught or declared in a method's {@code throws}
 * clause. It can also be handled by existing code that catches
 * {@code IllegalArgumentException}. When an invalid address comes from user
 * input, the application can catch this exception and ask the user to enter
 * a valid address.
 */
public class InvalidAddressException extends IllegalArgumentException {

    /**
     * Creates an invalid-address exception with a message explaining why the
     * supplied address was rejected.
     *
     * <p>Use this constructor when you want to provide a specific error
     * message that describes the address validation problem.
     *
     * @param message a description of why the address was considered invalid
     */
    public InvalidAddressException(String message) {
        super(message);
    }

    /**
     * Creates and returns an invalid-address exception with a standard
     * message containing the expected address type and the rejected value.
     *
     * <p>This method helps keep invalid-address error messages consistent
     * throughout the application. For example, calling
     * {@code of("IPv4", "300.1.1.1")} creates an exception with the message
     * {@code Invalid IPv4: '300.1.1.1'}.
     *
     * <p>This method only creates and returns the exception. It does not
     * throw the exception or check whether the supplied value is valid.
     * To throw the returned exception, use the {@code throw} keyword, as
     * shown here:
     * {@code throw InvalidAddressException.of("MAC", text);}
     *
     * @param kind  the type of address that was expected, such as
     *              {@code "IPv4"}, {@code "MAC"}, or {@code "CIDR"}
     * @param value the text that was rejected; this value is included in
     *              the exception message
     * @return a new
