package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * {@link DnsFilterServer.UpstreamForwarder} decorator that checks {@link DnsCache}
 * before forwarding allowed DNS A-record queries to {@link UpstreamResolver}.
 */
public class CachingUpstreamForwarder implements DnsFilterServer.UpstreamForwarder {

    private static final int CACHE_RESPONSE_TTL_SECONDS = 60;

    private final DnsCache dnsCache;
    private final DnsPacketCodec packetCodec;
    private final UpstreamResolver upstreamResolver;

    public CachingUpstreamForwarder(
            DnsCache dnsCache,
            DnsPacketCodec packetCodec,
            UpstreamResolver upstreamResolver) {
        this.dnsCache = Objects.requireNonNull(dnsCache, "dnsCache must not be null");
        this.packetCodec = Objects.requireNonNull(packetCodec, "packetCodec must not be null");
        this.upstreamResolver = Objects.requireNonNull(upstreamResolver, "upstreamResolver must not be null");
    }

    @Override
    public byte[] forward(byte[] queryPacket) throws IOException {
        DnsMessage query = packetCodec.decode(queryPacket);
        if (query.primaryQType() == DnsQuestion.TYPE_A && !query.primaryDomain().isBlank()) {
            Optional<List<IPAddress>> cached = dnsCache.get(query.primaryDomain());
            if (cached.isPresent() && !cached.get().isEmpty()) {
                return packetCodec.encodeSinkholeResponse(query, cached.get().get(0), CACHE_RESPONSE_TTL_SECONDS);
            }
        }
        return upstreamResolver.forward(queryPacket);
    }
}
