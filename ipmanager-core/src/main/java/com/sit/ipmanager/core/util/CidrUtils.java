package com.sit.ipmanager.core.util;

import com.sit.ipmanager.core.exception.InvalidAddressException;
import com.sit.ipmanager.core.model.IPAddress;

/** Helpers for CIDR blocks such as 192.168.1.0/24. */
public final class CidrUtils {

    private CidrUtils() {
    }

    public static int prefixLength(String cidr) {
        String[] parts = split(cidr);
        try {
            int prefix = Integer.parseInt(parts[1]);
            if (prefix < 0 || prefix > 32) {
                throw InvalidAddressException.of("CIDR prefix", cidr);
            }
            return prefix;
        } catch (NumberFormatException e) {
            throw InvalidAddressException.of("CIDR prefix", cidr);
        }
    }

    public static long mask(int prefix) {
        return prefix == 0 ? 0L : (0xFFFF_FFFFL << (32 - prefix)) & 0xFFFF_FFFFL;
    }

    public static IPAddress networkAddress(String cidr) {
        IPAddress ip = IPAddress.parse(split(cidr)[0]);
        return IPAddress.fromLong(ip.toLong() & mask(prefixLength(cidr)));
    }

    public static IPAddress broadcastAddress(String cidr) {
        long network = networkAddress(cidr).toLong();
        return IPAddress.fromLong(network | (~mask(prefixLength(cidr)) & 0xFFFF_FFFFL));
    }

    /** Usable host addresses (network and broadcast excluded for prefixes up to /30). */
    public static long usableHostCount(String cidr) {
        int prefix = prefixLength(cidr);
        long total = 1L << (32 - prefix);
        return prefix >= 31 ? total : total - 2;
    }

    public static boolean contains(String cidr, IPAddress ip) {
        long m = mask(prefixLength(cidr));
        return (ip.toLong() & m) == networkAddress(cidr).toLong();
    }

    private static String[] split(String cidr) {
        if (cidr == null || cidr.chars().filter(c -> c == '/').count() != 1) {
            throw InvalidAddressException.of("CIDR", String.valueOf(cidr));
        }
        return cidr.trim().split("/");
    }
}
