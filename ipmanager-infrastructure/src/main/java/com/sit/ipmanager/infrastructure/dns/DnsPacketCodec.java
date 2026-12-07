package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * RFC 1035 DNS wire-format encoder and decoder for UDP DNS queries,
 * sinkhole A-record responses, and NXDOMAIN responses.
 */
public class DnsPacketCodec {

    private static final int HEADER_SIZE = 12;

    public DnsMessage decode(byte[] packet) {
        Objects.requireNonNull(packet, "packet must not be null");
        if (packet.length < HEADER_SIZE) {
            throw new IllegalArgumentException("DNS packet shorter than 12-byte header");
        }

        ByteBuffer buf = ByteBuffer.wrap(packet);
        int txId = buf.getShort() & 0xFFFF;
        int flags = buf.getShort() & 0xFFFF;
        int qdCount = buf.getShort() & 0xFFFF;
        buf.getShort(); // anCount
        buf.getShort(); // nsCount
        buf.getShort(); // arCount

        List<DnsQuestion> questions = new ArrayList<>(qdCount);
        for (int i = 0; i < qdCount; i++) {
            String qname = readName(buf);
            int qtype = buf.getShort() & 0xFFFF;
            int qclass = buf.getShort() & 0xFFFF;
            questions.add(new DnsQuestion(qname, qtype, qclass));
        }
        return new DnsMessage(txId, flags, questions);
    }

    /** Extracts IPv4 A-record addresses from the Answer section of a DNS response packet. */
    public List<String> extractAnswerIpv4s(byte[] packet) {
        if (packet == null || packet.length < HEADER_SIZE) {
            return List.of();
        }
        try {
            ByteBuffer buf = ByteBuffer.wrap(packet);
            buf.getShort(); // txId
            buf.getShort(); // flags
            int qdCount = buf.getShort() & 0xFFFF;
            int anCount = buf.getShort() & 0xFFFF;
            buf.getShort(); // nsCount
            buf.getShort(); // arCount

            for (int i = 0; i < qdCount; i++) {
                readName(buf);
                if (buf.remaining() < 4) return List.of();
                buf.getShort(); // qtype
                buf.getShort(); // qclass
            }

            List<String> ips = new ArrayList<>();
            for (int i = 0; i < anCount; i++) {
                readName(buf);
                if (buf.remaining() < 10) break;
                int type = buf.getShort() & 0xFFFF;
                buf.getShort(); // class
                buf.getInt();   // ttl
                int rdLength = buf.getShort() & 0xFFFF;
                if (buf.remaining() < rdLength) break;
                if (type == DnsQuestion.TYPE_A && rdLength == 4) {
                    int b0 = buf.get() & 0xFF;
                    int b1 = buf.get() & 0xFF;
                    int b2 = buf.get() & 0xFF;
                    int b3 = buf.get() & 0xFF;
                    ips.add(b0 + "." + b1 + "." + b2 + "." + b3);
                } else {
                    buf.position(buf.position() + rdLength);
                }
            }
            return ips;
        } catch (Exception ex) {
            return List.of();
        }
    }

    public byte[] encodeQuery(int transactionId, String domain, int qtype) {
        Objects.requireNonNull(domain, "domain must not be null");
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(baos);
            out.writeShort(transactionId & 0xFFFF);
            out.writeShort(0x0100); // Standard query with recursion desired
            out.writeShort(1);      // QDCOUNT
            out.writeShort(0);      // ANCOUNT
            out.writeShort(0);      // NSCOUNT
            out.writeShort(0);      // ARCOUNT
            writeName(out, domain);
            out.writeShort(qtype & 0xFFFF);
            out.writeShort(DnsQuestion.CLASS_IN);
            out.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to encode DNS query", e);
        }
    }

    public byte[] encodeSinkholeResponse(DnsMessage query, IPAddress sinkholeIp, int ttlSeconds) {
        Objects.requireNonNull(query, "query must not be null");
        Objects.requireNonNull(sinkholeIp, "sinkholeIp must not be null");
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(baos);
            out.writeShort(query.transactionId() & 0xFFFF);
            out.writeShort(0x8180); // Standard response, recursion available, NOERROR
            out.writeShort(1);      // QDCOUNT
            out.writeShort(1);      // ANCOUNT
            out.writeShort(0);      // NSCOUNT
            out.writeShort(0);      // ARCOUNT

            String domain = query.primaryDomain();
            writeName(out, domain);
            out.writeShort(DnsQuestion.TYPE_A);
            out.writeShort(DnsQuestion.CLASS_IN);

            // Answer RR pointing to question name via compression pointer 0xC00C
            out.writeShort(0xC00C);
            out.writeShort(DnsQuestion.TYPE_A);
            out.writeShort(DnsQuestion.CLASS_IN);
            out.writeInt(Math.max(0, ttlSeconds));
            out.writeShort(4); // RDLENGTH for IPv4
            long ipVal = sinkholeIp.toLong();
            out.writeByte((int) ((ipVal >>> 24) & 0xFF));
            out.writeByte((int) ((ipVal >>> 16) & 0xFF));
            out.writeByte((int) ((ipVal >>> 8) & 0xFF));
            out.writeByte((int) (ipVal & 0xFF));
            out.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to encode sinkhole response", e);
        }
    }

    public byte[] encodeNxDomainResponse(DnsMessage query) {
        Objects.requireNonNull(query, "query must not be null");
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(baos);
            out.writeShort(query.transactionId() & 0xFFFF);
            out.writeShort(0x8183); // Standard response, RCODE=3 (NXDOMAIN)
            out.writeShort(1);
            out.writeShort(0);
            out.writeShort(0);
            out.writeShort(0);
            writeName(out, query.primaryDomain());
            out.writeShort(query.primaryQType());
            out.writeShort(query.primaryQClass());
            out.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to encode NXDOMAIN response", e);
        }
    }

    private String readName(ByteBuffer buf) {
        List<String> labels = new ArrayList<>();
        while (buf.hasRemaining()) {
            int len = buf.get() & 0xFF;
            if (len == 0) {
                break;
            }
            if ((len & 0xC0) == 0xC0) {
                if (!buf.hasRemaining()) {
                    throw new IllegalArgumentException("Truncated DNS compression pointer");
                }
                int pointer = ((len & 0x3F) << 8) | (buf.get() & 0xFF);
                ByteBuffer slice = buf.duplicate();
                slice.position(pointer);
                labels.add(readName(slice));
                break;
            }
            if (buf.remaining() < len) {
                throw new IllegalArgumentException("Truncated DNS label");
            }
            byte[] labelBytes = new byte[len];
            buf.get(labelBytes);
            labels.add(new String(labelBytes, StandardCharsets.US_ASCII));
        }
        return String.join(".", labels);
    }

    private void writeName(DataOutputStream out, String domain) throws IOException {
        if (domain.isBlank()) {
            out.writeByte(0);
            return;
        }
        String[] labels = domain.split("\\.");
        for (String label : labels) {
            if (label.isEmpty()) {
                continue;
            }
            byte[] bytes = label.getBytes(StandardCharsets.US_ASCII);
            out.writeByte(bytes.length);
            out.write(bytes);
        }
        out.writeByte(0);
    }
}
