package com.sit.ipmanager.infrastructure.dns;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Forwards allowed DNS wire-format queries over UDP to configured upstream resolvers
 * (e.g., 8.8.8.8 or 1.1.1.1) with automatic fallback and bounded socket timeouts.
 */
public class UpstreamResolver {

    public static final int DEFAULT_DNS_PORT = 53;
    private static final int MAX_UDP_PACKET_SIZE = 4096;

    private final List<InetSocketAddress> upstreams;
    private final int timeoutMillis;

    public UpstreamResolver(List<InetSocketAddress> upstreams, Duration timeout) {
        if (upstreams == null || upstreams.isEmpty()) {
            throw new IllegalArgumentException("At least one upstream DNS server is required");
        }
        this.upstreams = List.copyOf(upstreams);
        Objects.requireNonNull(timeout, "timeout must not be null");
        this.timeoutMillis = Math.max(200, (int) timeout.toMillis());
    }

    public UpstreamResolver() {
        this(
                List.of(
                        new InetSocketAddress("8.8.8.8", DEFAULT_DNS_PORT),
                        new InetSocketAddress("1.1.1.1", DEFAULT_DNS_PORT)
                ),
                Duration.ofSeconds(2)
        );
    }

    public static UpstreamResolver single(String host, int port, Duration timeout) {
        return new UpstreamResolver(List.of(new InetSocketAddress(host, port)), timeout);
    }

    public byte[] forward(byte[] queryPacket) throws IOException {
        Objects.requireNonNull(queryPacket, "queryPacket must not be null");
        if (queryPacket.length == 0) {
            throw new IllegalArgumentException("queryPacket must not be empty");
        }

        IOException lastFailure = null;
        for (InetSocketAddress upstream : upstreams) {
            try {
                return sendToUpstream(queryPacket, upstream);
            } catch (IOException ex) {
                lastFailure = ex;
            }
        }
        throw lastFailure != null ? lastFailure : new IOException("No upstream DNS servers responded");
    }

    private byte[] sendToUpstream(byte[] queryPacket, InetSocketAddress upstream) throws IOException {
        InetAddress targetAddr = upstream.getAddress() != null
                ? upstream.getAddress()
                : InetAddress.getByName(upstream.getHostString());

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(timeoutMillis);
            DatagramPacket request = new DatagramPacket(queryPacket, queryPacket.length, targetAddr, upstream.getPort());
            socket.send(request);

            byte[] buffer = new byte[MAX_UDP_PACKET_SIZE];
            DatagramPacket response = new DatagramPacket(buffer, buffer.length);
            socket.receive(response);
            return Arrays.copyOf(response.getData(), response.getLength());
        }
    }

    public List<InetSocketAddress> getUpstreams() {
        return upstreams;
    }
}
