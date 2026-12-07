package com.sit.ipmanager.infrastructure.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.Executors;

/**
 * Embedded HTTP server listening on the sinkhole IP address to serve a clear
 * "Access Blocked" HTML page when clients attempt to visit filtered domains.
 */
public class BlockPageServer implements AutoCloseable {

    private static final String DEFAULT_TEMPLATE = """
            <!DOCTYPE html>
            <html lang="en">
            <head><meta charset="UTF-8"><title>Access Blocked</title></head>
            <body style="font-family:sans-serif;background:#0f172a;color:#e2e8f0;padding:2rem;">
              <h1 style="color:#f87171;">{{customMessage}}</h1>
              <p>The requested domain <strong>{{domain}}</strong> is blocked by network DNS policy.</p>
              <p>Client IP: {{clientIp}}</p>
            </body>
            </html>
            """;

    private final InetSocketAddress bindAddress;
    private final String template;
    private volatile String customMessage = "SIT doesn't allow you to access this website/app";
    private HttpServer server;

    public BlockPageServer(InetSocketAddress bindAddress) {
        this.bindAddress = Objects.requireNonNull(bindAddress, "bindAddress must not be null");
        this.template = loadTemplate();
    }

    public BlockPageServer(int port) {
        this(new InetSocketAddress(port));
    }

    public synchronized void start() throws IOException {
        if (server != null) {
            return;
        }
        server = HttpServer.create(bindAddress, 0);
        server.createContext("/", this::handleRequest);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
    }

    public synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    public synchronized int getPort() {
        return server != null ? server.getAddress().getPort() : bindAddress.getPort();
    }

    public synchronized boolean isRunning() {
        return server != null;
    }

    @Override
    public void close() {
        stop();
    }

    private void handleRequest(HttpExchange exchange) throws IOException {
        String host = exchange.getRequestHeaders().getFirst("Host");
        String domain = host != null && !host.isBlank() ? host : "blocked-domain";
        String clientIp = exchange.getRemoteAddress() != null && exchange.getRemoteAddress().getAddress() != null
                ? exchange.getRemoteAddress().getAddress().getHostAddress()
                : "unknown";

        String html = renderHtml(domain, clientIp);
        byte[] body = html.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(403, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    public void setCustomMessage(String customMessage) {
        if (customMessage != null && !customMessage.isBlank()) {
            this.customMessage = customMessage.trim();
        }
    }

    public String getCustomMessage() {
        return customMessage;
    }

    public String renderHtml(String domain, String clientIp) {
        return template
                .replace("{{customMessage}}", escapeHtml(customMessage))
                .replace("{{domain}}", escapeHtml(domain))
                .replace("{{clientIp}}", escapeHtml(clientIp));
    }

    private String loadTemplate() {
        try (InputStream in = BlockPageServer.class.getResourceAsStream("/web/block-page.html")) {
            if (in != null) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException ignored) {
        }
        return DEFAULT_TEMPLATE;
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
