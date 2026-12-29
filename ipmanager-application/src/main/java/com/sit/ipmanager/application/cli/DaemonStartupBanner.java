package com.sit.ipmanager.application.cli;

import com.sit.ipmanager.application.config.AppConfig;
import com.sit.ipmanager.core.model.Subnet;

import java.util.Objects;

/**
 * Creates the startup banner displayed when the Network IP Monitor and DNS
 * Filtering Daemon starts in command-line mode.
 *
 * The banner provides a quick overview of the network services and their
 * current status. It displays the active subnet, DNS server status, DNS port,
 * upstream DNS server, HTTP block-page status, HTTP port, and sinkhole IP.
 *
 * It also gives users a simple instruction explaining which DNS address
 * connected hotspot or LAN clients should use.
 *
 * This class is a utility class. It only formats the startup information
 * into a readable banner and does not start or stop any network services.
 */
public final class DaemonStartupBanner {

    /**
     * Prevents this utility class from being instantiated.
     */
    private DaemonStartupBanner() {
    }

    /**
     * Builds the startup banner using the application's network configuration
     * and the current status of the DNS and HTTP services.
     *
     * The method checks that the configuration and active subnet are not null,
     * then inserts the supplied network details into a fixed text layout.
     * Each service is displayed as either RUNNING or STOPPED based on its
     * corresponding status value.
     *
     * @param config application configuration containing upstream DNS details
     *               and the sinkhole IP address
     * @param activeSubnet subnet currently selected for network monitoring
     * @param boundDnsPort port currently assigned to the DNS server
     * @param boundHttpPort port currently assigned to the HTTP block-page server
     * @param dnsRunning indicates whether the DNS service is running
     * @param httpRunning indicates whether the HTTP block-page service is running
     * @return formatted startup banner containing the current network and
     *         service information
     * @throws NullPointerException if config or activeSubnet is null
     */
    public static String render(
            AppConfig config,
            Subnet activeSubnet,
            int boundDnsPort,
            int boundHttpPort,
            boolean dnsRunning,
            boolean httpRunning) {
        Objects.requireNonNull(config, "config must not be null");
        Objects.requireNonNull(activeSubnet, "activeSubnet must not be null");

        return """
                +------------------------------------------------------------------+
                |      NETWORK IP MONITOR & DNS FILTERING DAEMON (CLI MODE)        |
                +------------------------------------------------------------------+
                  Active Subnet    : %s (%s)
                  UDP DNS Server   : %s (port=%d, upstream=%s:%d)
                  HTTP Block Page  : %s (port=%d, sinkhole=%s)
                  Client DNS Tip   : Point hotspot/LAN client DNS to %s
                +------------------------------------------------------------------+"""
                .formatted(
                        activeSubnet.getName(),
                        activeSubnet.getCidr(),
                        dnsRunning ? "RUNNING" : "STOPPED",
                        boundDnsPort,
                        config.upstreamHost(),
                        config.upstreamPort(),
                        httpRunning ? "RUNNING" : "STOPPED",
                        boundHttpPort,
                        config.sinkholeIp(),
                        config.sinkholeIp()
                );
    }
}
