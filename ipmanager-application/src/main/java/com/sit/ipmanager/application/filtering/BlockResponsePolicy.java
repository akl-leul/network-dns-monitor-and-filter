package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.IPAddress;
import java.util.Objects;

/**
 * Defines how the application responds to DNS queries that are blocked by
 * the filtering system.
 *
 * <p>The policy supports two response modes. In SINKHOLE mode, blocked
 * queries receive a configured IP address instead of the requested
 * destination. In NXDOMAIN mode, blocked queries receive a response
 * indicating that the requested domain does not exist.</p>
 *
 * <p>Queries that are not blocked are forwarded upstream, regardless of
 * the selected response mode.</p>
 */
public final class BlockResponsePolicy {

    /**
     * Defines the type of DNS response returned for blocked queries.
     */
    public enum Mode {

        /**
         * Redirects blocked queries to a configured sinkhole IP address.
         */
        SINKHOLE,

        /**
         * Returns an NXDOMAIN response for blocked queries, indicating
         * that the requested domain does not exist.
         */
        NXDOMAIN
    }

    /**
     * The response mode used when a DNS query is blocked.
     */
    private final Mode mode;

    /**
     * The IP address used to redirect blocked queries in SINKHOLE mode.
     * This value is null when NXDOMAIN mode is selected.
     */
    private final IPAddress sinkholeAddress;

    /**
     * Creates a response policy with the specified mode and sinkhole address.
     *
     * <p>A valid mode must always be provided. When SINKHOLE mode is selected,
     * a sinkhole IP address is also required. NXDOMAIN mode does not require
     * an address.</p>
     *
     * @param mode response mode to use for blocked DNS queries
     * @param sinkholeAddress IP address to return when using SINKHOLE mode
     * @throws NullPointerException if the mode is null
     * @throws IllegalArgumentException if SINKHOLE mode is selected
     *                                  without an address
     */
    public BlockResponsePolicy(Mode mode, IPAddress sinkholeAddress) {
        this.mode = Objects.requireNonNull(mode, "mode");
        if (mode == Mode.SINKHOLE && sinkholeAddress == null) {
            throw new IllegalArgumentException("Sinkhole mode requires an address");
        }
        this.sinkholeAddress = sinkholeAddress;
    }

    /**
     * Creates a response policy that redirects blocked DNS queries to
     * the given sinkhole IP address.
     *
     * @param address IP address to use for sinkhole responses
     * @return a response policy configured in SINKHOLE mode
     * @throws NullPointerException if the address is null, because
     *                              SINKHOLE mode requires an address
     */
    public static BlockResponsePolicy sinkhole(IPAddress address) {
        return new BlockResponsePolicy(Mode.SINKHOLE, address);
    }

    /**
     * Creates a response policy that returns NXDOMAIN for blocked DNS queries.
     *
     * @return a response policy configured in NXDOMAIN mode
     */
    public static BlockResponsePolicy nxdomain() {
        return new BlockResponsePolicy(Mode.NXDOMAIN, null);
    }

    /**
     * Returns the response mode configured for this policy.
     *
     * @return the configured response mode
     */
    public Mode mode() {
        return mode;
    }

    /**
     * Returns the sinkhole IP address configured for this policy.
     *
     * <p>This value is null when the policy uses NXDOMAIN mode.</p>
     *
     * @return the configured sinkhole address, or null if NXDOMAIN mode
     *         is being used
     */
    public IPAddress sinkholeAddress() {
        return sinkholeAddress;
    }

    /**
     * Creates the appropriate DNS answer based on the filtering decision.
     *
     * <p>If the query is allowed, it is forwarded upstream. If it is blocked,
     * the response depends on the configured mode: NXDOMAIN mode returns an
     * NXDOMAIN answer, while SINKHOLE mode returns an answer containing the
     * configured sinkhole address.</p>
     *
     * @param decision filtering result for the DNS query
     * @return DNS answer based on the filtering decision and configured mode
     * @throws NullPointerException if the filtering decision is null
     */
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
