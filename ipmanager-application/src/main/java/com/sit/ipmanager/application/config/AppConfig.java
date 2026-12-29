package com.sit.ipmanager.application.config;

import com.sit.ipmanager.core.model.IPAddress;

import java.time.Duration;
import java.util.Objects;

/**
 * Stores the configuration settings used when the Network IP Monitor
 * and DNS Filtering application starts.
 *
 * These settings control the DNS server, HTTP block-page server,
 * upstream DNS server, sinkhole address, rate limiting, and the time
 * used to detect devices that have gone offline.
 *
 * The configuration can be created using default values or customized
 * by passing command-line arguments when starting the application.
 *
 * As a record, this class automatically provides accessors for its
 * configuration values, along with standard equality and string methods.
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

    /**
     * Validates the configuration values whenever a new AppConfig
     * object is created.
     *
     * Both server ports must be within the valid port range. The upstream
     * port must also be greater than zero. Required values such as the
     * upstream host, sinkhole IP, rate-limit window, and offline threshold
     * must not be null.
     *
     * @throws IllegalArgumentException if a port number is outside its
     *                                  allowed range
     * @throws NullPointerException if a required configuration value is null
     */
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

    /**
     * Creates an application configuration using the default settings.
     *
     * The default configuration uses port 5353 for the DNS server and
     * port 8080 for the HTTP block-page server. It forwards DNS requests
     * to 8.8.8.8 on port 53 and uses 127.0.0.1 as the sinkhole address.
     *
     * It also sets the rate limit to 50 requests per 10-second window,
     * uses a five-minute offline threshold, and disables interactive
     * command-line mode by default.
     *
     * @return a new AppConfig object containing the default settings
     */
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

    /**
     * Creates an application configuration using command-line arguments.
     *
     * The method first loads the default settings. It then checks the
     * supplied arguments and replaces the corresponding values when
     * supported options are provided.
     *
     * Supported options include:
     * <ul>
     *     <li>{@code --cli} or {@code --interactive} to enable interactive mode.</li>
     *     <li>{@code --dns-port=} to change the DNS server port.</li>
     *     <li>{@code --http-port=} to change the HTTP block-page port.</li>
     *     <li>{@code --upstream=} to change the upstream DNS host.</li>
     *     <li>{@code --upstream-port=} to change the upstream DNS port.</li>
     *     <li>{@code --sinkhole=} to change the sinkhole IP address.</li>
     *     <li>{@code --rate-limit=} to change the request limit.</li>
     * </ul>
     *
     * Options that are not recognized are ignored. The final configuration
     * is validated when the new AppConfig object is created.
     *
     * @param args command-line arguments supplied when starting the application
     * @return application configuration containing the default values and
     *         any supported custom values from the arguments
     * @throws NumberFormatException if a supplied numeric option cannot
     *                               be converted into an integer
     * @throws IllegalArgumentException if a configuration value fails validation
     */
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
