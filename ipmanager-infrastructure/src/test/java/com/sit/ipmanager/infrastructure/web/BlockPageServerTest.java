package com.sit.ipmanager.infrastructure.web;

import org.junit.jupiter.api.Test;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import static org.junit.jupiter.api.Assertions.*;

class BlockPageServerTest {

    @Test
    void servesBlockPageHtmlOverHttp() throws Exception {
        try (BlockPageServer server = new BlockPageServer(0)) {
            server.start();
            assertTrue(server.isRunning());
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder(
                    URI.create("http://127.0.0.1:" + server.getPort() + "/?domain=youtube.com")).GET().build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, resp.statusCode());
            assertTrue(resp.body().contains("youtube.com"));
        }
    }
}
