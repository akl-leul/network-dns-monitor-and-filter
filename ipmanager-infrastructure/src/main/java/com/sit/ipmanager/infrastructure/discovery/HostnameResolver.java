package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.IPAddress;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;

/**
 * Looks up hostnames for discovered IPv4 addresses using reverse DNS.
 *
 * The resolver attempts to find the canonical hostname associated with an
 * IP address. If no usable hostname is found or the lookup fails, it returns
 * the original IP address as a string instead.
 */
public class HostnameResolver {

    /**
     * Resolves the hostname associated with the given IP address.
     *
     * The method uses Java's {@link InetAddress} lookup to retrieve the
     * canonical hostname. If the result is null or blank, or if the lookup
     * fails with an {@link UnknownHostException}, the IP address itself
     * is returned.
     *
     * @param ipAddress the IPv4 address whose hostname should be resolved
     * @return the resolved canonical hostname, or the IP address as a string
     *         if no usable hostname is available
     * @throws NullPointerException if {@code ipAddress} is null
     */
    public String resolve(IPAddress ipAddress) {
        Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        try {
            InetAddress addr = InetAddress.getByName(ipAddress.toString());
            String canonical = addr.getCanonicalHostName();
            if (canonical == null || canonical.isBlank()) {
                return ipAddress.toString();
            }
            return canonical;
        } catch (UnknownHostException e) {
            return ipAddress.toString();
        }
    }
}
