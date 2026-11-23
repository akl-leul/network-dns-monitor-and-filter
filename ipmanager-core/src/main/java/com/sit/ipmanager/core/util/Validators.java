package com.sit.ipmanager.core.util;

import java.util.Locale;
import java.util.regex.Pattern;

/** Small input checks shared by the core and application modules. */
public final class Validators {

    private static final Pattern IPV4 = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$");

    private static final Pattern DOMAIN_LABEL = Pattern.compile("^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$");

    private Validators() {
    }

    public static boolean isValidIpv4(String text) {
        return text != null && IPV4.matcher(text.trim()).matches();
    }

    /** Lower-cases a domain and strips surrounding spaces and a trailing dot. */
    public static String normalizeDomain(String domain) {
        if (domain == null) {
            return "";
        }
        String d = domain.trim().toLowerCase(Locale.ROOT);
        return d.endsWith(".") ? d.substring(0, d.length() - 1) : d;
    }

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

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }
}
