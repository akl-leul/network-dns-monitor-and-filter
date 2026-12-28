package com.sit.ipmanager.core.util;

import com.sit.ipmanager.core.exception.InvalidAddressException;
import com.sit.ipmanager.core.model.IPAddress;

/**
 * Helper methods for working with IPv4 CIDR address blocks (for example, {@code 192.168.1.0/24}).
 *
 * <p>CIDR notation combines an IP address with a prefix length that tells you how many
 * bits belong to the network portion. This utility class lets the rest of the application
 * calculate subnet masks, network and broadcast addresses, usable host counts, and check
 * whether a given IP address falls inside a block. Because every method is static, this
 * class cannot be created as an object.
 */
public final class CidrUtils {

    /**
     * Private constructor to prevent anyone from creating an instance of this
     * utility class.
     */
    private CidrUtils() {
    }

    /**
     * Reads and validates the prefix length from a CIDR string (the number after the slash).
     *
     * <p>For example, given {@code "192.168.1.0/24"}, this method returns {@code 24}.
     * The prefix must be a whole number from {@code 0} to {@code 32}. If the text is
     * missing the slash, is not a valid number, or falls outside that range, an
     * {@link InvalidAddressException} is thrown.
     *
     * @param cidr the CIDR block string to read the prefix from
     * @return the prefix length as an integer between {@code 0} and {@code 32}
     * @throws InvalidAddressException if the CIDR format is invalid or the prefix is out of range
     */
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

    /**
     * Builds the 32-bit subnet mask corresponding to the given prefix length.
     *
     * <p>The mask has {@code prefix} leading 1-bits followed by 0-bits, returned as an
     * unsigned 32-bit value stored inside a {@code long} (for example, a prefix of
     * {@code 24} produces {@code 0xFFFFFF00L}, which matches {@code 255.255.255.0}).
     * A prefix of {@code 0} returns {@code 0L}.
     *
     * @param prefix the CIDR prefix length (expected to be from {@code 0} to {@code 32})
     * @return the 32-bit subnet mask stored in the lower 32 bits of a {@code long}
     */
    public static long mask(int prefix) {
        return prefix == 0 ? 0L : (0xFFFF_FFFFL << (32 - prefix)) & 0xFFFF_FFFFL;
    }

    /**
     * Calculates the first (network) address of the given CIDR block.
     *
     * <p>This takes the IP address before the slash and applies the subnet mask using a
     * bitwise AND so all host bits are cleared to zero. For example,
     * {@code "192.168.1.42/24"} resolves to {@code 192.168.1.0}.
     *
     * @param cidr the CIDR block string (for example, {@code "192.168.1.0/24"})
     * @return the {@link IPAddress} representing the network address of the block
     * @throws InvalidAddressException if the CIDR string or its IP address is invalid
     */
    public static IPAddress networkAddress(String cidr) {
        IPAddress ip = IPAddress.parse(split(cidr)[0]);
        return IPAddress.fromLong(ip.toLong() & mask(prefixLength(cidr)));
    }

    /**
     * Calculates the last (broadcast) address of the given CIDR block.
     *
     * <p>This takes the block's network address and sets every host bit to 1. For example,
     * {@code "192.168.1.0/24"} has a broadcast address of {@code 192.168.1.255}.
     *
     * @param cidr the CIDR block string (for example, {@code "192.168.1.0/24"})
     * @return the {@link IPAddress} representing the broadcast address of the block
     * @throws InvalidAddressException if the CIDR string or its IP address is invalid
     */
    public static IPAddress broadcastAddress(String cidr) {
        long network = networkAddress(cidr).toLong();
        return IPAddress.fromLong(network | (~mask(prefixLength(cidr)) & 0xFFFF_FFFFL));
    }

    /**
     * Counts how many usable host IP addresses are available inside the given CIDR block.
     *
     * <p>For prefixes up to {@code /30}, the network address and broadcast address are
     * subtracted from the total, so those two reserved addresses are excluded. For
     * {@code /31} (point-to-point links) and {@code /32} (a single host), the total count
     * is returned directly without subtracting two.
     *
     * @param cidr the CIDR block string (for example, {@code "192.168.1.0/24"})
     * @return the number of usable host addresses in the block
     * @throws InvalidAddressException if the CIDR string or prefix is invalid
     */
    public static long usableHostCount(String cidr) {
        int prefix = prefixLength(cidr);
        long total = 1L << (32 - prefix);
        return prefix >= 31 ? total : total - 2;
    }

    /**
     * Checks whether a given IP address falls inside the specified CIDR block.
     *
     * <p>This applies the block's subnet mask to the candidate IP address and checks if
     * the result matches the block's network address.
     *
     * @param cidr the CIDR block string to check against
     * @param ip the IP address to test for membership in the block
     * @return {@code true} if {@code ip} belongs to the CIDR block; {@code false} otherwise
     * @throws InvalidAddressException if the CIDR string or prefix is invalid
     */
    public static boolean contains(String cidr, IPAddress ip) {
        long m = mask(prefixLength(cidr));
        return (ip.toLong() & m) == networkAddress(cidr).toLong();
    }

    /**
     * Splits a CIDR string into its IP address part and prefix length part at the slash.
     *
     * <p>This verifies that the input is not {@code null} and contains exactly one
     * {@code '/'} character, then trims surrounding spaces before splitting.
     *
     * @param cidr the raw CIDR string to split
     * @return a two-element array where index {@code 0} is the IP text and index {@code 1} is the prefix text
     * @throws InvalidAddressException if {@code cidr} is {@code null} or does not contain exactly one slash
     */
    private static String[] split(String cidr) {
        if (cidr == null || cidr.chars().filter(c -> c == '/').count() != 1) {
            throw InvalidAddressException.of("CIDR", String.valueOf(cidr));
        }
        return cidr.trim().split("/");
    }
}
