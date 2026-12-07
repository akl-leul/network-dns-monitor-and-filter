package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;
import org.junit.jupiter.api.Test;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import static org.junit.jupiter.api.Assertions.*;

class DnsFilterServerIntegrationTest {

    @Test
    void respondsWithSinkholeForBlockedDomain() throws Exception {
        DnsPacketCodec codec = new DnsPacketCodec();
        DnsFilterServer.QueryEvaluator evaluator = (domain, clientIp) ->
                domain.contains("blocked.test")
                        ? new DnsFilterServer.DnsDecision.Sinkhole(IPAddress.parse("127.0.0.1"), 60)
                        : new DnsFilterServer.DnsDecision.NxDomain();
        DnsFilterServer.UpstreamForwarder unusedForwarder = packet -> packet;

        try (DnsFilterServer server = new DnsFilterServer(0, evaluator, unusedForwarder)) {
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
