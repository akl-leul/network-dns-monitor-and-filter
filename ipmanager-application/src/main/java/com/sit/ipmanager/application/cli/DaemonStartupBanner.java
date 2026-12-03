package com.sit.ipmanager.application.cli;

import com.sit.ipmanager.application.config.AppConfig;
import com.sit.ipmanager.core.model.Subnet;

import java.util.Objects;

/**
 * Formats the live hotspot/LAN startup banner showing active server ports,
 * sinkhole IP, upstream DNS, and client setup instructions.
 */
public final class DaemonStartupBanner {

    private DaemonStartupBanner() {
    }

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
