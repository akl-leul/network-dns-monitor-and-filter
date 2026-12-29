package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.util.CidrUtils;

import java.net.Inet4Address;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Optional;

/**
 * Examines the network interfaces available on the current machine to find
 * active IPv4 connections and their network details.
 *
 * It collects information such as the interface name, local IP address,
 * MAC address when available, and the subnet associated with each IPv4
 * address. It can also select a likely primary interface based on common
 * hotspot, private-network, and virtual-interface indicators.
 */
public class NetworkInterfaceInspector {

    /**
     * Holds the network details collected for a single active IPv4 interface.
     *
     * @param name the system name of the network interface
     * @param displayName the human-readable name of the network interface
     * @param localIp the IPv4 address assigned to the interface
     * @param macAddress the hardware MAC address, if it is available
     * @param subnet the subnet calculated from the local IP address and
     *               network prefix length
     */
    public record InterfaceInfo(
            String name,
            String displayName,
            IPAddress localIp,
            Optional<MacAddress> macAddress,
            Subnet subnet
    ) {}

    /**
     * Finds all active, non-loopback, non-virtual network interfaces that
     * have a valid IPv4 address and network prefix.
     *
     * For each matching interface, the method collects its local IP address,
     * available MAC address, and calculated subnet. Interfaces with IPv6
     * addresses or invalid prefix lengths are skipped.
     *
     * If the system does not provide its network interfaces or a
     * {@link SocketException} occurs while inspecting them, an empty list
     * is returned.
     *
     * @return an unmodifiable list of the discovered IPv4 interface details;
     *         an empty list if no suitable interfaces are available
     */
    public List<InterfaceInfo> listActiveIpv4Interfaces() {
        List<InterfaceInfo> result = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) {
                return Collections.emptyList();
            }
            while (interfaces.hasMoreElements()) {
                NetworkInterface nif = interfaces.nextElement();
                if (!nif.isUp() || nif.isLoopback() || nif.isVirtual()) {
                    continue;
                }
                Optional<MacAddress> mac = parseHardwareAddress(nif.getHardwareAddress());
                for (InterfaceAddress ifAddr : nif.getInterfaceAddresses()) {
                    if (!(ifAddr.getAddress() instanceof Inet4Address ipv4)) {
                        continue;
                    }
                    short prefix = ifAddr.getNetworkPrefixLength();
                    if (prefix <= 0 || prefix > 32) {
                        continue;
                    }
                    IPAddress localIp = IPAddress.parse(ipv4.getHostAddress());
                    IPAddress networkIp = IPAddress.fromLong(localIp.toLong() & CidrUtils.mask(prefix));
                    Subnet subnet = new Subnet(nif.getDisplayName(), networkIp + "/" + prefix);
                    result.add(new InterfaceInfo(nif.getName(), nif.getDisplayName(), localIp, mac, subnet));
                }
            }
        } catch (SocketException e) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Selects the interface that is most likely to be the machine's primary
     * network connection.
     *
     * The method checks the available interfaces in this order:
     * <ol>
     *   <li>Interfaces that appear to be Wi-Fi Direct or hotspot connections.</li>
     *   <li>Private-address interfaces that are not identified as virtual
     *       or link-local.</li>
     *   <li>Other interfaces with private IP addresses.</li>
     *   <li>The first available interface, regardless of address type.</li>
     * </ol>
     *
     * @return an {@link Optional} containing the selected interface, or
     *         {@link Optional#empty()} if no active IPv4 interfaces are found
     */
    public Optional<InterfaceInfo> findPrimaryInterface() {
        List<InterfaceInfo> active = listActiveIpv4Interfaces();
        return active.stream()
                .filter(info -> isHotspotInterface(info))
                .findFirst()
                .or(() -> active.stream()
                        .filter(info -> info.localIp().isPrivate() && !isVirtualOrLinkLocal(info))
                        .findFirst())
                .or(() -> active.stream()
                        .filter(info -> info.localIp().isPrivate())
                        .findFirst())
                .or(() -> active.stream().findFirst());
    }

    /**
     * Checks whether an interface looks like a hotspot or Wi-Fi Direct
     * connection based on its IP address and display name.
     *
     * The method recognizes addresses beginning with {@code 192.168.137.}
     * and interface names containing {@code wi-fi direct} or {@code hotspot}.
     *
     * @param info the interface information to examine
     * @return {@code true} if the interface matches one of these indicators;
     *         {@code false} otherwise
     */
    private boolean isHotspotInterface(InterfaceInfo info) {
        String ip = info.localIp().toString();
        String desc = info.displayName().toLowerCase();
        return ip.startsWith("192.168.137.")
                || desc.contains("wi-fi direct")
                || desc.contains("hotspot");
    }

    /**
     * Checks whether an interface appears to be virtual or uses a link-local
     * IPv4 address.
     *
     * It identifies link-local addresses beginning with {@code 169.254.}
     * and checks the interface name and display name for common virtual
     * networking or Bluetooth indicators.
     *
     * @param info the interface information to examine
     * @return {@code true} if the interface appears virtual or link-local;
     *         {@code false} otherwise
     */
    private boolean isVirtualOrLinkLocal(InterfaceInfo info) {
        String ip = info.localIp().toString();
        if (ip.startsWith("169.254.")) {
            return true;
        }
        String desc = (info.name() + " " + info.displayName()).toLowerCase();
        return desc.contains("hyper-v")
                || desc.contains("vethernet")
                || desc.contains("wsl")
                || desc.contains("virtualbox")
                || desc.contains("vmware")
                || desc.contains("bluetooth");
    }

    /**
     * Converts a six-byte hardware address into a {@link MacAddress}.
     *
     * The bytes are formatted as uppercase hexadecimal pairs separated
     * by colons. If the supplied array is null or does not contain exactly
     * six bytes, no MAC address is returned.
     *
     * @param hw the raw hardware address bytes provided by the network interface
     * @return an {@link Optional} containing the parsed MAC address when the
     *         byte array has exactly six bytes, or empty otherwise
     */
    private Optional<MacAddress> parseHardwareAddress(byte[] hw) {
        if (hw == null || hw.length != 6) {
            return Optional.empty();
        }
        String formatted = String.format("%02X:%02X:%02X:%02X:%02X:%02X",
                hw[0], hw[1], hw[2], hw[3], hw[4], hw[5]);
        return Optional.of(MacAddress.parse(formatted));
    }
}
