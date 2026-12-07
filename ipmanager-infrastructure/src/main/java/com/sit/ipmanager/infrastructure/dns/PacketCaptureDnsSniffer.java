package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.infrastructure.web.WindowsFirewallBlocker;
import org.pcap4j.core.BpfProgram;
import org.pcap4j.core.PcapAddress;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNetworkInterface;
import org.pcap4j.core.Pcaps;
import org.pcap4j.packet.EthernetPacket;
import org.pcap4j.packet.IpV4Packet;
import org.pcap4j.packet.IpV4Rfc791Tos;
import org.pcap4j.packet.Packet;
import org.pcap4j.packet.TcpPacket;
import org.pcap4j.packet.UdpPacket;
import org.pcap4j.packet.UnknownPacket;
import org.pcap4j.packet.namednumber.IpNumber;
import org.pcap4j.packet.namednumber.IpVersion;
import org.pcap4j.packet.namednumber.TcpPort;
import org.pcap4j.packet.namednumber.UdpPort;
import java.net.Inet4Address;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Packet-level DNS sniffer and sinkhole injector using Npcap/libpcap (Pcap4J).
 * Captures live UDP port 53 queries on a local adapter (e.g. 192.168.137.1) even when
 * Windows SharedAccess (ICS) holds port 53, and injects forged DNS sinkhole/NXDOMAIN
 * responses for blocked domains/apps so client devices are blocked immediately.
 */
public class PacketCaptureDnsSniffer implements AutoCloseable {

    @FunctionalInterface
    public interface CapturedQueryListener {
        void onDnsQuery(IPAddress clientIp, String domain);
    }

    private final IPAddress targetInterfaceIp;
    private final DnsPacketCodec codec;
    private final DnsFilterServer.QueryEvaluator evaluator;
    private final CapturedQueryListener listener;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile String statusMessage = "Not started";
    private PcapHandle handle;
    private Thread captureThread;

    public PacketCaptureDnsSniffer(
            IPAddress targetInterfaceIp,
            DnsPacketCodec codec,
            CapturedQueryListener listener) {
        this(targetInterfaceIp, codec, null, listener);
    }

    public PacketCaptureDnsSniffer(
            IPAddress targetInterfaceIp,
            DnsPacketCodec codec,
            DnsFilterServer.QueryEvaluator evaluator,
            CapturedQueryListener listener) {
        this.targetInterfaceIp = Objects.requireNonNull(targetInterfaceIp, "targetInterfaceIp must not be null");
        this.codec = Objects.requireNonNull(codec, "codec must not be null");
        this.evaluator = evaluator;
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
            handle = nif.openLive(65536, PcapNetworkInterface.PromiscuousMode.PROMISCUOUS, 20);
            handle.setFilter("udp port 53 or tcp", BpfProgram.BpfCompileMode.OPTIMIZE);
            running.set(true);
            statusMessage = "Npcap live capture + active RST/blackhole blocking on " + targetInterfaceIp;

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
                EthernetPacket eth = packet.get(EthernetPacket.class);
                IpV4Packet ipv4 = packet.get(IpV4Packet.class);
                if (ipv4 == null) {
                    continue;
                }
                TcpPacket tcp = packet.get(TcpPacket.class);
                if (tcp != null) {
                    handleTcpPacket(eth, ipv4, tcp);
                    continue;
                }
                UdpPacket udp = packet.get(UdpPacket.class);
                if (udp == null || udp.getPayload() == null) {
                    continue;
                }
                byte[] dnsBytes = udp.getPayload().getRawData();
                DnsMessage msg = codec.decode(dnsBytes);
                if (msg.primaryDomain().isBlank()) {
                    continue;
                }
                if (!msg.isQuery()) {
                    String domain = msg.primaryDomain();
                    if (WindowsFirewallBlocker.isDomainOrParentBlocked(domain)) {
                        List<String> answerIps = codec.extractAnswerIpv4s(dnsBytes);
                        WindowsFirewallBlocker.blockObservedIpsAsync(domain, answerIps);
                    }
                    continue;
                }
                IPAddress clientIp = IPAddress.parse(ipv4.getHeader().getSrcAddr().getHostAddress());
                String domain = msg.primaryDomain();

                if (evaluator != null) {
                    DnsFilterServer.DnsDecision decision = evaluator.evaluate(clientIp, domain);
                    if (decision instanceof DnsFilterServer.DnsDecision.Sinkhole sinkhole) {
                        WindowsFirewallBlocker.blockDomainAsync(domain);
                        byte[] dnsResp = msg.primaryQType() == DnsQuestion.TYPE_A
                                ? codec.encodeSinkholeResponse(msg, sinkhole.address(), 300)
                                : codec.encodeNxDomainResponse(msg);
                        injectReply(eth, ipv4, udp, dnsResp);
                        injectReply(eth, ipv4, udp, dnsResp);
                    } else if (decision instanceof DnsFilterServer.DnsDecision.NxDomain) {
                        WindowsFirewallBlocker.blockDomainAsync(domain);
                        byte[] dnsResp = codec.encodeNxDomainResponse(msg);
                        injectReply(eth, ipv4, udp, dnsResp);
                        injectReply(eth, ipv4, udp, dnsResp);
                    }
                } else {
                    listener.onDnsQuery(clientIp, domain);
                }
            } catch (Exception ignored) {
                // Ignore malformed packets or transient timeout ticks
            }
        }
    }

    private void injectReply(EthernetPacket eth, IpV4Packet ipv4, UdpPacket udp, byte[] dnsResp) {
        if (eth == null || handle == null || !handle.isOpen()) {
            return;
        }
        try {
            Inet4Address srcIp = ipv4.getHeader().getDstAddr();
            Inet4Address dstIp = ipv4.getHeader().getSrcAddr();
            UdpPort srcPort = udp.getHeader().getDstPort();
            UdpPort dstPort = udp.getHeader().getSrcPort();

            UnknownPacket.Builder dnsPayload = new UnknownPacket.Builder().rawData(dnsResp);
            UdpPacket.Builder udpBuilder = new UdpPacket.Builder()
                    .srcPort(srcPort)
                    .dstPort(dstPort)
                    .srcAddr(srcIp)
                    .dstAddr(dstIp)
                    .correctChecksumAtBuild(true)
                    .correctLengthAtBuild(true)
                    .payloadBuilder(dnsPayload);

            IpV4Packet.Builder ipBuilder = new IpV4Packet.Builder()
                    .version(IpVersion.IPV4)
                    .tos(IpV4Rfc791Tos.newInstance((byte) 0))
                    .identification((short) (System.nanoTime() & 0xFFFF))
                    .ttl((byte) 64)
                    .protocol(IpNumber.UDP)
                    .srcAddr(srcIp)
                    .dstAddr(dstIp)
                    .correctChecksumAtBuild(true)
                    .correctLengthAtBuild(true)
                    .payloadBuilder(udpBuilder);

            EthernetPacket reply = new EthernetPacket.Builder()
                    .srcAddr(eth.getHeader().getDstAddr())
                    .dstAddr(eth.getHeader().getSrcAddr())
                    .type(eth.getHeader().getType())
                    .payloadBuilder(ipBuilder)
                    .paddingAtBuild(true)
                    .build();

            handle.sendPacket(reply);
        } catch (Exception ignored) {
        }
    }

    private void handleTcpPacket(EthernetPacket eth, IpV4Packet ipv4, TcpPacket tcp) {
        if (eth == null || handle == null || !handle.isOpen()) {
            return;
        }
        TcpPacket.TcpHeader hdr = tcp.getHeader();
        if (hdr.getRst()) {
            return;
        }
        String srcIp = ipv4.getHeader().getSrcAddr().getHostAddress();
        String dstIp = ipv4.getHeader().getDstAddr().getHostAddress();
        if (!WindowsFirewallBlocker.isIpBlocked(dstIp) && !WindowsFirewallBlocker.isIpBlocked(srcIp)) {
            return;
        }
        try {
            Inet4Address origSrcIp = ipv4.getHeader().getSrcAddr();
            Inet4Address origDstIp = ipv4.getHeader().getDstAddr();
            TcpPort origSrcPort = hdr.getSrcPort();
            TcpPort origDstPort = hdr.getDstPort();
            int payloadLen = tcp.getPayload() != null ? tcp.getPayload().length() : 0;
            int seqAdvance = hdr.getSyn() ? 1 : Math.max(1, payloadLen);

            // Inject RST+ACK back to the sender (e.g., hotspot phone) pretending to be the server
            TcpPacket.Builder rstToSender = new TcpPacket.Builder()
                    .srcPort(origDstPort)
                    .dstPort(origSrcPort)
                    .sequenceNumber(hdr.getAck() ? hdr.getAcknowledgmentNumber() : 0)
                    .acknowledgmentNumber(hdr.getSequenceNumber() + seqAdvance)
                    .dataOffset((byte) 5)
                    .rst(true)
                    .ack(true)
                    .window((short) 0)
                    .srcAddr(origDstIp)
                    .dstAddr(origSrcIp)
                    .correctChecksumAtBuild(true)
                    .correctLengthAtBuild(true);

            IpV4Packet.Builder ipBuilder = new IpV4Packet.Builder()
                    .version(IpVersion.IPV4)
                    .tos(IpV4Rfc791Tos.newInstance((byte) 0))
                    .identification((short) (System.nanoTime() & 0xFFFF))
                    .ttl((byte) 64)
                    .protocol(IpNumber.TCP)
                    .srcAddr(origDstIp)
                    .dstAddr(origSrcIp)
                    .correctChecksumAtBuild(true)
                    .correctLengthAtBuild(true)
                    .payloadBuilder(rstToSender);

            EthernetPacket rstFrame = new EthernetPacket.Builder()
                    .srcAddr(eth.getHeader().getDstAddr())
                    .dstAddr(eth.getHeader().getSrcAddr())
                    .type(eth.getHeader().getType())
                    .payloadBuilder(ipBuilder)
                    .paddingAtBuild(true)
                    .build();

            handle.sendPacket(rstFrame);
        } catch (Exception ignored) {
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
