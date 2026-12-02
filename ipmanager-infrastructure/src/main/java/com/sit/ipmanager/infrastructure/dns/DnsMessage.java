package com.sit.ipmanager.infrastructure.dns;

import java.util.List;
import java.util.Objects;

/**
 * Immutable representation of a decoded DNS header and its question section.
 */
public record DnsMessage(int transactionId, int flags, List<DnsQuestion> questions) {

    public DnsMessage {
        questions = questions != null ? List.copyOf(questions) : List.of();
    }

    public boolean isQuery() {
        return (flags & 0x8000) == 0;
    }

    public boolean isResponse() {
        return (flags & 0x8000) != 0;
    }

    public String primaryDomain() {
        return questions.isEmpty() ? "" : questions.get(0).qname();
    }

    public int primaryQType() {
        return questions.isEmpty() ? DnsQuestion.TYPE_A : questions.get(0).qtype();
    }

    public int primaryQClass() {
        return questions.isEmpty() ? DnsQuestion.CLASS_IN : questions.get(0).qclass();
    }
}
