package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;
import org.junit.jupiter.api.Test;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class DnsFilterServerIntegrationTest {

    @Test
    void respondsWithSinkholeForBlockedDomain() throws Exception {
        DnsPacketCodec codec = new DnsPacketCodec();
        DnsFilterServer.QueryEvaluator evaluator = (clientIp, domain) ->
                domain.contains("blocked.test")
                        ? new DnsFilterServer.DnsDecision.Sinkhole(IPAddress.parse("127.0.0.1"))
                        : new DnsFilterServer.DnsDecision.NxDomain();
        DnsFilterServer.UpstreamForwarder unusedForwarder = packet -> packet;
        ClientRateLimiter rateLimiter = new ClientRateLimiter(100, Duration.ofSeconds(10));

        try (DnsFilterServer server = new DnsFilterServer(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), 0),
                codec,
                evaluator,
                rateLimiter,
                unusedForwarder)) {
            server.start();
            assertTrue(server.isRunning());
            byte[] req = codec.encodeQuery(42, "blocked.test", 1);
            try (DatagramSocket client = new DatagramSocket()) {
                client.setSoTimeout(3000);
                client.send(new DatagramPacket(req, req.length, InetAddress.getLoopbackAddress(), server.getLocalPort()));
                byte[] buf = new byte[512];
                DatagramPacket resp = new DatagramPacket(buf, buf.length);
                client.receive(resp);
                assertTrue(resp.getLength() > 0);
            }
        }
    }
}
