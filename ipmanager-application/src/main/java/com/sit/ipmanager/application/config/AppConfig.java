package com.sit.ipmanager.application.config;

import com.sit.ipmanager.core.model.IPAddress;

import java.time.Duration;
import java.util.Objects;

/**
 * Runtime configuration for the CLI daemon, DNS filter server, block-page server,
 * and subnet monitoring intervals, parsed from command-line arguments.
 */
public record AppConfig(
        int dnsPort,
        int httpBlockPort,
        String upstreamHost,
        int upstreamPort,
        IPAddress sinkholeIp,
        int rateLimitPerWindow,
        Duration rateLimitWindow,
        Duration offlineThreshold,
        boolean interactiveCli
) {

    public AppConfig {
        if (dnsPort < 0 || dnsPort > 65535) {
            throw new IllegalArgumentException("Invalid dnsPort: " + dnsPort);
        }
        if (httpBlockPort < 0 || httpBlockPort > 65535) {
            throw new IllegalArgumentException("Invalid httpBlockPort: " + httpBlockPort);
        }
        Objects.requireNonNull(upstreamHost, "upstreamHost must not be null");
        if (upstreamPort < 1 || upstreamPort > 65535) {
            throw new IllegalArgumentException("Invalid upstreamPort: " + upstreamPort);
        }
        Objects.requireNonNull(sinkholeIp, "sinkholeIp must not be null");
        Objects.requireNonNull(rateLimitWindow, "rateLimitWindow must not be null");
        Objects.requireNonNull(offlineThreshold, "offlineThreshold must not be null");
    }

    public static AppConfig defaults() {
        return new AppConfig(
                5353,
                8080,
                "8.8.8.8",
                53,
                IPAddress.parse("127.0.0.1"),
                50,
                Duration.ofSeconds(10),
                Duration.ofMinutes(5),
                false
        );
    }

    public static AppConfig fromArgs(String[] args) {
        AppConfig base = defaults();
        if (args == null || args.length == 0) {
            return base;
        }
        int dnsPort = base.dnsPort();
        int httpPort = base.httpBlockPort();
        String upstreamHost = base.upstreamHost();
        int upstreamPort = base.upstreamPort();
        IPAddress sinkholeIp = base.sinkholeIp();
        int rateLimit = base.rateLimitPerWindow();
        boolean interactive = base.interactiveCli();

        for (String arg : args) {
            if (arg == null) {
                continue;
            }
            if ("--cli".equalsIgnoreCase(arg) || "--interactive".equalsIgnoreCase(arg)) {
                interactive = true;
            } else if (arg.startsWith("--dns-port=")) {
                dnsPort = Integer.parseInt(arg.substring("--dns-port=".length()));
            } else if (arg.startsWith("--http-port=")) {
                httpPort = Integer.parseInt(arg.substring("--http-port=".length()));
            } else if (arg.startsWith("--upstream=")) {
                upstreamHost = arg.substring("--upstream=".length()).trim();
            } else if (arg.startsWith("--upstream-port=")) {
                upstreamPort = Integer.parseInt(arg.substring("--upstream-port=".length()));
            } else if (arg.startsWith("--sinkhole=")) {
                sinkholeIp = IPAddress.parse(arg.substring("--sinkhole=".length()).trim());
            } else if (arg.startsWith("--rate-limit=")) {
                rateLimit = Integer.parseInt(arg.substring("--rate-limit=".length()));
            }
        }
        return new AppConfig(
                dnsPort,
                httpPort,
                upstreamHost,
                upstreamPort,
                sinkholeIp,
                rateLimit,
                base.rateLimitWindow(),
                base.offlineThreshold(),
                interactive
        );
    }
}
