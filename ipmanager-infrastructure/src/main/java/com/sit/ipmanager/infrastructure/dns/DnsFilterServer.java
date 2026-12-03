package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Live UDP DNS filtering server that intercepts client DNS queries, enforces
 * rate limiting and policy decisions (sinkhole, NXDOMAIN, or forward), and
 * forwards allowed queries to a configured upstream resolver.
 */
public class DnsFilterServer implements AutoCloseable {

    public sealed interface DnsDecision permits DnsDecision.Forward, DnsDecision.Sinkhole, DnsDecision.NxDomain {
        record Forward() implements DnsDecision {}
        record Sinkhole(IPAddress address) implements DnsDecision {
            public Sinkhole {
                Objects.requireNonNull(address, "sinkhole address must not be null");
            }
        }
        record NxDomain() implements DnsDecision {}
    }

    @FunctionalInterface
    public interface QueryEvaluator {
        DnsDecision evaluate(IPAddress clientIp, String domain);
    }

    @FunctionalInterface
    public interface UpstreamForwarder {
        byte[] forward(byte[] queryPacket) throws IOException;
    }

    private static final int MAX_UDP_PACKET = 4096;
    private static final int DEFAULT_TTL_SECONDS = 60;

    private final InetSocketAddress bindAddress;
    private final DnsPacketCodec packetCodec;
    private final QueryEvaluator queryEvaluator;
    private final ClientRateLimiter rateLimiter;
    private final UpstreamForwarder upstreamForwarder;

    private final AtomicBoolean running = new AtomicBoolean(false);
    private DatagramSocket socket;
    private ExecutorService workerPool;
    private Thread acceptThread;

    public DnsFilterServer(
            InetSocketAddress bindAddress,
            DnsPacketCodec packetCodec,
            QueryEvaluator queryEvaluator,
            ClientRateLimiter rateLimiter,
            UpstreamForwarder upstreamForwarder) {
        this.bindAddress = Objects.requireNonNull(bindAddress, "bindAddress must not be null");
        this.packetCodec = Objects.requireNonNull(packetCodec, "packetCodec must not be null");
        this.queryEvaluator = Objects.requireNonNull(queryEvaluator, "queryEvaluator must not be null");
        this.rateLimiter = Objects.requireNonNull(rateLimiter, "rateLimiter must not be null");
        this.upstreamForwarder = Objects.requireNonNull(upstreamForwarder, "upstreamForwarder must not be null");
    }

    public static UpstreamForwarder udpForwarder(String host, int port, int timeoutMillis) {
        return packet -> {
            try (DatagramSocket outSocket = new DatagramSocket()) {
                outSocket.setSoTimeout(Math.max(200, timeoutMillis));
                InetAddress addr = InetAddress.getByName(host);
                outSocket.send(new DatagramPacket(packet, packet.length, addr, port));
                byte[] buf = new byte[MAX_UDP_PACKET];
                DatagramPacket resp = new DatagramPacket(buf, buf.length);
                outSocket.receive(resp);
                return Arrays.copyOf(resp.getData(), resp.getLength());
            }
        };
    }

    public synchronized void start() throws SocketException {
        if (running.get()) {
            return;
        }
        socket = new DatagramSocket(bindAddress);
        workerPool = Executors.newVirtualThreadPerTaskExecutor();
        running.set(true);
        acceptThread = new Thread(this::receiveLoop, "dns-filter-server");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    public synchronized void stop() {
        running.set(false);
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        if (workerPool != null) {
            workerPool.shutdownNow();
            workerPool = null;
        }
        socket = null;
    }

    public int getLocalPort() {
        return socket != null ? socket.getLocalPort() : bindAddress.getPort();
    }

    public boolean isRunning() {
        return running.get();
    }

    @Override
    public void close() {
        stop();
    }

    private void receiveLoop() {
        byte[] buffer = new byte[MAX_UDP_PACKET];
        while (running.get() && socket != null && !socket.isClosed()) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                byte[] requestBytes = Arrays.copyOf(packet.getData(), packet.getLength());
                InetAddress clientAddr = packet.getAddress();
                int clientPort = packet.getPort();
                if (workerPool != null && !workerPool.isShutdown()) {
                    workerPool.submit(() -> handlePacket(requestBytes, clientAddr, clientPort));
                }
            } catch (IOException e) {
                if (!running.get()) {
                    break;
                }
            }
        }
    }

    private void handlePacket(byte[] requestBytes, InetAddress clientAddr, int clientPort) {
        try {
            IPAddress clientIp = parseClientIp(clientAddr);
            if (!rateLimiter.tryAcquire(clientIp)) {
                return;
            }
            DnsMessage query = packetCodec.decode(requestBytes);
            String domain = query.primaryDomain();
            if (domain.isBlank()) {
                return;
            }

            DnsDecision decision = queryEvaluator.evaluate(clientIp, domain);
            byte[] responseBytes = switch (decision) {
                case DnsDecision.Sinkhole s -> packetCodec.encodeSinkholeResponse(query, s.address(), DEFAULT_TTL_SECONDS);
                case DnsDecision.NxDomain ignored -> packetCodec.encodeNxDomainResponse(query);
                case DnsDecision.Forward ignored -> upstreamForwarder.forward(requestBytes);
            };

            if (socket != null && !socket.isClosed() && responseBytes != null && responseBytes.length > 0) {
                socket.send(new DatagramPacket(responseBytes, responseBytes.length, clientAddr, clientPort));
            }
        } catch (Exception ignored) {
            // Drop malformed DNS packets or transient upstream timeouts
        }
    }

    private IPAddress parseClientIp(InetAddress addr) {
        try {
            return IPAddress.parse(addr.getHostAddress());
        } catch (Exception e) {
            return IPAddress.parse("127.0.0.1");
        }
    }
}
