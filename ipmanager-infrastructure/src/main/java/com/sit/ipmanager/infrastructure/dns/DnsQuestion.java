package com.sit.ipmanager.infrastructure.dns;

import java.util.Objects;

/**
 * Represents a single question entry inside a DNS wire-format message.
 */
public record DnsQuestion(String qname, int qtype, int qclass) {

    public static final int TYPE_A = 1;
    public static final int TYPE_AAAA = 28;
    public static final int CLASS_IN = 1;

    public DnsQuestion {
        Objects.requireNonNull(qname, "qname must not be null");
    }
}
