package com.sit.ipmanager.core.util;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A collection of simple helper methods for checking and cleaning user inputs
 * before the rest of the application uses them.
 *
 * <p>Both the core and application modules share this class to make sure IPv4
 * addresses, domain names, and required text fields are handled consistently.
 * Because every method here is static, this class cannot be created as an object.
 */
public final class Validators {

    private static final Pattern IPV4 = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$");

    private static final Pattern DOMAIN_LABEL = Pattern.compile("^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$");

    /**
     * Private constructor to prevent anyone from creating an instance of this
     * utility class.
     */
    private Validators() {
    }

    /**
     * Checks whether the given text is a valid IPv4 address (for example, {@code 192.168.1.1}).
     *
     * <p>Any extra spaces at the start or end of the text are ignored before checking.
     * Each of the four dot-separated numbers must be between 0 and 255. If the input is
     * {@code null}, empty, or does not match that format, this method returns {@code false}.
     *
     * @param text the text to check as an IPv4 address
     * @return {@code true} if the text is a valid IPv4 address; {@code false} otherwise
     */
    public static boolean isValidIpv4(String text) {
        return text != null && IPV4.matcher(text.trim()).matches();
    }

    /**
     * Cleans up a domain name so it can be compared or checked consistently.
     *
     * <p>This method converts the domain to lowercase (in a locale-safe way), removes
     * any extra spaces around it, and drops a single trailing dot if one is present
     * (for example, {@code " Example.COM. "} becomes {@code "example.com"}).
     * If the input is {@code null}, it returns an empty string instead of crashing.
     *
     * @param domain the raw domain name to clean up
     * @return the cleaned, lowercase domain name, or an empty string if {@code domain} is {@code null}
     */
    public static String normalizeDomain(String domain) {
        if (domain == null) {
            return "";
        }
        String d = domain.trim().toLowerCase(Locale.ROOT);
        return d.endsWith(".") ? d.substring(0, d.length() - 1) : d;
    }

    /**
     * Checks whether the given text is a valid domain name (for example, {@code example.com}).
     *
     * <p>The input is first cleaned using {@link #normalizeDomain(String)}. A valid domain
     * must not be empty, must be 253 characters or fewer in total, and each dot-separated
     * part (label) must be 1 to 63 characters long containing only lowercase letters, digits,
     * or hyphens—and it cannot start or end with a hyphen.
     *
     * @param domain the domain name to check
     * @return {@code true} if the domain name is valid; {@code false} otherwise
     */
    public static boolean isValidDomain(String domain) {
        String d = normalizeDomain(domain);
        if (d.isEmpty() || d.length() > 253) {
            return false;
        }
        for (String label : d.split("\\.", -1)) {
            if (!DOMAIN_LABEL.matcher(label).matches()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Makes sure a required text value is not missing or made up only of spaces.
     *
     * <p>If {@code value} is {@code null} or blank, this method throws an
     * {@link IllegalArgumentException} that names the field so the caller gets a clear
     * error message. Otherwise, it returns the value with leading and trailing spaces removed.
     *
     * @param value the text value to check
     * @param fieldName the name of the field, used in the error message if the check fails
     * @return the trimmed, non-blank text value
     * @throws IllegalArgumentException if {@code value} is {@code null} or blank
     */
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }
}
