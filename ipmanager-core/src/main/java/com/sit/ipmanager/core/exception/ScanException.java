```java
package com.sit.ipmanager.core.exception;

/**
 * This exception is thrown when the application encounters a problem while
 * scanning the network to discover connected devices.
 *
 * <p>A network scan, also known as network discovery, is the process of
 * checking a range of IP addresses to identify which devices are connected
 * and available on the network. A scan can fail for several reasons. For
 * example, the network adapter might not be available, the requested IP
 * address range might be unreachable, or another problem might prevent the
 * scanning process from completing.
 *
 * <p>This is an unchecked exception because it extends
 * {@link RuntimeException}. This means Java does not require methods to
 * catch it or declare it in their {@code throws} clause. It should be caught
 * wherever the application can handle the failure appropriately, such as
 * recording the error in a log or informing the user that the scan failed
 * and allowing them to try again.
 */
public class ScanException extends RuntimeException {

    /**
     * Creates a scan exception with a message explaining why the network
     * scan failed.
     *
     * <p>Use this constructor when the application detects a scanning
     * problem directly and there is no original exception that needs to be
     * included.
     *
     * @param message a description of the problem that caused the network
     *                scan to fail
     */
    public ScanException(String message) {
        super(message);
    }

    /**
     * Creates a scan exception with a message and the original cause of the
     * scanning failure.
     *
     * <p>Use this constructor when another exception occurs during the
     * scanning process and you want to report it as a scan-related error.
     * For example, an {@code IOException} might occur while accessing
     * network resources. Including the original exception preserves
     * information about the first failure and makes it easier to identify
     * the actual source of the problem when debugging.
     *
     * @param message a description of the problem that caused the network
     *                scan to fail
     * @param cause   the original exception or error that caused the scan
     *                to fail; this can be {@code null} if the original cause
     *                is not available
     */
    public ScanException(String message, Throwable cause) {
        super(message, cause);
    }
}
```
