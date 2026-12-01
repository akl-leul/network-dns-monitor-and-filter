package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.IPAddress;
import java.util.Objects;

/**
 * Turns a filter decision into the DNS reply described in ADR 0007.
 *
 * <p>Allowed queries are forwarded upstream. Blocked queries are answered with
 * either a configured sinkhole address or NXDOMAIN.
 */
public final class BlockResponsePolicy {

    public enum Mode {
        SINKHOLE,
        NXDOMAIN
    }

    private final Mode mode;
    private final IPAddress sinkholeAddress;

    public BlockResponsePolicy(Mode mode, IPAddress sinkholeAddress) {
        this.mode = Objects.requireNonNull(mode, "mode");
        if (mode == Mode.SINKHOLE && sinkholeAddress == null) {
            throw new IllegalArgumentException("Sinkhole mode requires an address");
        }
        this.sinkholeAddress = sinkholeAddress;
    }

    public static BlockResponsePolicy sinkhole(IPAddress address) {
        return new BlockResponsePolicy(Mode.SINKHOLE, address);
    }

    public static BlockResponsePolicy nxdomain() {
        return new BlockResponsePolicy(Mode.NXDOMAIN, null);
    }

    public Mode mode() {
        return mode;
    }

    public IPAddress sinkholeAddress() {
        return sinkholeAddress;
    }

    public DnsAnswer answer(FilterDecision decision) {
        Objects.requireNonNull(decision, "decision");
        if (!decision.blocked()) {
            return DnsAnswer.forward(decision.domain());
        }
        if (mode == Mode.NXDOMAIN) {
            return DnsAnswer.nxdomain(decision.domain(), decision.matchedRule());
        }
        return DnsAnswer.sinkhole(decision.domain(), decision.matchedRule(), sinkholeAddress);
    }
}
