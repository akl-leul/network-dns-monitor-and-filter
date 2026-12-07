package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;
import org.pcap4j.core.BpfProgram;
import org.pcap4j.core.PcapAddress;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNetworkInterface;
import org.pcap4j.core.Pcaps;
import org.pcap4j.packet.IpV4Packet;
import org.pcap4j.packet.Packet;
import org.pcap4j.packet.UdpPacket;
import java.net.Inet4Address;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Packet-level DNS sniffer using Npcap/libpcap (Pcap4J) to capture live UDP port 53
 * queries on a local adapter (such as Windows Mobile Hotspot 192.168.137.1) even when
 * Windows SharedAccess (ICS) holds the UDP socket on port 53.
 */
public class PacketCaptureDnsSniffer implements AutoCloseable {

    @FunctionalInterface
    public interface CapturedQueryListener {
        void onDnsQuery(IPAddress clientIp, String domain);
    }

    private final IPAddress targetInterfaceIp;
    private final DnsPacketCodec codec;
    private final CapturedQueryListener listener;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile String statusMessage = "Not started";
    private PcapHandle handle;
    private Thread captureThread;

    public PacketCaptureDnsSniffer(
            IPAddress targetInterfaceIp,
            DnsPacketCodec codec,
            CapturedQueryListener listener) {
        this.targetInterfaceIp = Objects.requireNonNull(targetInterfaceIp, "targetInterfaceIp must not be null");
        this.codec = Objects.requireNonNull(codec, "codec must not be null");
        this.listener = Objects.requireNonNull(listener, "listener must not be null");
    }

    public synchronized boolean start() {
        if (running.get()) {
            return true;
        }
        try {
            PcapNetworkInterface nif = findInterfaceByIp(targetInterfaceIp);
            if (nif == null) {
                statusMessage = "Npcap interface not found for " + targetInterfaceIp;
                return false;
            }
            handle = nif.openLive(65536, PcapNetworkInterface.PromiscuousMode.PROMISCUOUS, 50);
            handle.setFilter("udp dst port 53", BpfProgram.BpfCompileMode.OPTIMIZE);
            running.set(true);
            statusMessage = "Npcap live capture active on " + targetInterfaceIp + " (UDP 53)";

            captureThread = new Thread(this::captureLoop, "ndmf-pcap-dns-sniffer");
            captureThread.setDaemon(true);
            captureThread.start();
            return true;
        } catch (UnsatisfiedLinkError | NoClassDefFoundError err) {
            statusMessage = "Npcap driver not installed (install from npcap.com for port 53 capture)";
            return false;
        } catch (Exception ex) {
            statusMessage = "Npcap unavailable: " + ex.getMessage();
            return false;
        }
    }

    private void captureLoop() {
        while (running.get() && handle != null && handle.isOpen()) {
            try {
                Packet packet = handle.getNextPacket();
                if (packet == null) {
                    continue;
                }
                IpV4Packet ipv4 = packet.get(IpV4Packet.class);
                UdpPacket udp = packet.get(UdpPacket.class);
                if (ipv4 == null || udp == null || udp.getPayload() == null) {
                    continue;
                }
                byte[] dnsBytes = udp.getPayload().getRawData();
                DnsMessage msg = codec.decode(dnsBytes);
                if (!msg.isQuery() || msg.primaryDomain().isBlank()) {
                    continue;
                }
                IPAddress clientIp = IPAddress.parse(ipv4.getHeader().getSrcAddr().getHostAddress());
                listener.onDnsQuery(clientIp, msg.primaryDomain());
            } catch (Exception ignored) {
                // Ignore malformed packets or transient timeout ticks
            }
        }
    }

    private PcapNetworkInterface findInterfaceByIp(IPAddress targetIp) throws Exception {
        for (PcapNetworkInterface nif : Pcaps.findAllDevs()) {
            for (PcapAddress addr : nif.getAddresses()) {
                if (addr.getAddress() instanceof Inet4Address v4
                        && targetIp.toString().equals(v4.getHostAddress())) {
                    return nif;
                }
            }
        }
        return null;
    }

    public boolean isRunning() {
        return running.get();
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    @Override
    public synchronized void close() {
        running.set(false);
        if (handle != null && handle.isOpen()) {
            try {
                handle.breakLoop();
            } catch (Exception ignored) {
            }
            handle.close();
        }
    }
}
