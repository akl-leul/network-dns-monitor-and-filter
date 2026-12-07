package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DnsPacketCodecTest {

    @Test
    void encodesAndDecodesQueryAndSinkholeResponse() {
        DnsPacketCodec codec = new DnsPacketCodec();
        byte[] queryBytes = codec.encodeQuery(0x1234, "youtube.com", 1);
        DnsMessage decoded = codec.decode(queryBytes);

        assertEquals(0x1234, decoded.transactionId());
        assertEquals("youtube.com", decoded.question().domain());

        byte[] sinkhole = codec.encodeSinkholeResponse(decoded, IPAddress.parse("127.0.0.1"), 60);
        assertTrue(sinkhole.length > queryBytes.length);
    }
}
