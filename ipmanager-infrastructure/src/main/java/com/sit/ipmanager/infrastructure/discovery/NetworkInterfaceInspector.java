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
 * Inspects active host network interfaces (Wi-Fi, hotspot, Ethernet) to discover
 * local IPv4 addresses, MAC addresses, and CIDR subnets automatically.
 */
public class NetworkInterfaceInspector {

    public record InterfaceInfo(
            String name,
            String displayName,
            IPAddress localIp,
            Optional<MacAddress> macAddress,
            Subnet subnet
    ) {}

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

    private boolean isHotspotInterface(InterfaceInfo info) {
        String ip = info.localIp().toString();
        String desc = info.displayName().toLowerCase();
        return ip.startsWith("192.168.137.")
                || desc.contains("wi-fi direct")
                || desc.contains("hotspot");
    }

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

    private Optional<MacAddress> parseHardwareAddress(byte[] hw) {
        if (hw == null || hw.length != 6) {
            return Optional.empty();
        }
        String formatted = String.format("%02X:%02X:%02X:%02X:%02X:%02X",
                hw[0], hw[1], hw[2], hw[3], hw[4], hw[5]);
        return Optional.of(MacAddress.parse(formatted));
    }
}
