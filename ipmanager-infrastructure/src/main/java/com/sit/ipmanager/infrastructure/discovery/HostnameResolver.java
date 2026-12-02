package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.IPAddress;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;

/**
 * Resolves reverse-DNS hostnames for discovered IPv4 addresses, falling back
 * to the IP string when no PTR record or local hostname is available.
 */
public class HostnameResolver {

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
