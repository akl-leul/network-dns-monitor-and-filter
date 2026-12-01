package com.sit.ipmanager.application.filtering;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sit.ipmanager.core.model.IPAddress;
import org.junit.jupiter.api.Test;

class BlockResponsePolicyTest {

    private static final IPAddress SINKHOLE = IPAddress.parse("192.168.1.2");

    @Test
    void allowedQueryIsForwarded() {
        BlockResponsePolicy policy = BlockResponsePolicy.sinkhole(SINKHOLE);

        DnsAnswer answer = policy.answer(FilterDecision.allow("docs.example.com", "example.com"));

        assertEquals(DnsAnswer.Kind.FORWARD, answer.kind());
        assertEquals("docs.example.com", answer.domain());
        assertNull(answer.address());
        assertNull(answer.matchedRule());
    }

    @Test
    void unmatchedQueryIsForwarded() {
        DnsAnswer answer = BlockResponsePolicy.nxdomain().answer(FilterDecision.noMatch("wikipedia.org"));

        assertEquals(DnsAnswer.Kind.FORWARD, answer.kind());
        assertEquals("wikipedia.org", answer.domain());
    }

    @Test
    void blockedQueryUsesSinkholeAddress() {
        DnsAnswer answer = BlockResponsePolicy.sinkhole(SINKHOLE)
                .answer(FilterDecision.block("ads.example.com", "example.com"));

        assertEquals(DnsAnswer.Kind.SINKHOLE, answer.kind());
        assertEquals(SINKHOLE, answer.address());
        assertEquals("example.com", answer.matchedRule());
    }

    @Test
    void blockedQueryCanReturnNxdomain() {
        DnsAnswer answer = BlockResponsePolicy.nxdomain()
                .answer(FilterDecision.block("ads.example.com", "example.com"));

        assertEquals(DnsAnswer.Kind.NXDOMAIN, answer.kind());
        assertNull(answer.address());
        assertEquals("example.com", answer.matchedRule());
    }

    @Test
    void sinkholeModeRequiresAnAddress() {
        assertThrows(IllegalArgumentException.class,
                () -> new BlockResponsePolicy(BlockResponsePolicy.Mode.SINKHOLE, null));
    }

    @Test
    void nullDecisionIsRejected() {
        BlockResponsePolicy policy = BlockResponsePolicy.nxdomain();
        assertThrows(NullPointerException.class, () -> policy.answer(null));
    }
}
