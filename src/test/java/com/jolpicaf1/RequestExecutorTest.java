package com.jolpicaf1;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.exception.JolpicaApiException;
import com.jolpicaf1.exception.JolpicaParseException;
import com.jolpicaf1.model.JolpicaResponse;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequestExecutorTest {

    private MockWebServer server;
    private RequestExecutor executor;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        executor = new RequestExecutor(HttpClient.newHttpClient(), null, "test-agent");
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    private String loadFixture(String name) throws IOException {
        try (InputStream is = getClass().getResourceAsStream("/fixtures/" + name)) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void successfulResponse() throws IOException {
        server.enqueue(new MockResponse()
            .setBody(loadFixture("drivers.json"))
            .setHeader("Content-Type", "application/json"));

        JolpicaResponse response = executor.execute(server.url("/test").toString());
        assertThat(response.mrData()).isNotNull();
        assertThat(response.mrData().driverTable().drivers()).hasSize(1);
        assertThat(response.mrData().driverTable().drivers().get(0).driverId()).isEqualTo("max_verstappen");
    }

    @Test
    void http400ThrowsApiException() {
        server.enqueue(new MockResponse().setResponseCode(400).setBody("Bad Request"));

        assertThatThrownBy(() -> executor.execute(server.url("/test").toString()))
            .isInstanceOf(JolpicaApiException.class)
            .satisfies(e -> {
                JolpicaApiException ex = (JolpicaApiException) e;
                assertThat(ex.statusCode()).isEqualTo(400);
                assertThat(ex.responseBody()).isEqualTo("Bad Request");
            });
    }

    @Test
    void http404ThrowsApiException() {
        server.enqueue(new MockResponse().setResponseCode(404).setBody("Not Found"));

        assertThatThrownBy(() -> executor.execute(server.url("/test").toString()))
            .isInstanceOf(JolpicaApiException.class)
            .satisfies(e -> assertThat(((JolpicaApiException) e).statusCode()).isEqualTo(404));
    }

    @Test
    void http429RetriesThenThrows() {
        // 4 responses: initial + 3 retries
        for (int i = 0; i < 4; i++) {
            server.enqueue(new MockResponse().setResponseCode(429).setBody("Rate Limited")
                .setHeader("Retry-After", "0"));
        }

        assertThatThrownBy(() -> executor.execute(server.url("/test").toString()))
            .isInstanceOf(JolpicaApiException.class)
            .satisfies(e -> assertThat(((JolpicaApiException) e).statusCode()).isEqualTo(429));

        assertThat(server.getRequestCount()).isEqualTo(4); // 1 initial + 3 retries
    }

    @Test
    void http429RetriesAndSucceeds() throws IOException {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("Rate Limited")
            .setHeader("Retry-After", "0"));
        server.enqueue(new MockResponse()
            .setBody(loadFixture("drivers.json"))
            .setHeader("Content-Type", "application/json"));

        JolpicaResponse response = executor.execute(server.url("/test").toString());
        assertThat(response.mrData()).isNotNull();
        assertThat(server.getRequestCount()).isEqualTo(2);
    }

    @Test
    @org.junit.jupiter.api.Tag("slow")
    void http500RetriesThenThrows() {
        for (int i = 0; i < 3; i++) {
            server.enqueue(new MockResponse().setResponseCode(500).setBody("Server Error"));
        }

        assertThatThrownBy(() -> executor.execute(server.url("/test").toString()))
            .isInstanceOf(JolpicaApiException.class)
            .satisfies(e -> assertThat(((JolpicaApiException) e).statusCode()).isEqualTo(500));

        assertThat(server.getRequestCount()).isEqualTo(3); // 1 initial + 2 retries
    }

    @Test
    @org.junit.jupiter.api.Tag("slow")
    void http500RetriesAndSucceeds() throws IOException {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("Server Error"));
        server.enqueue(new MockResponse()
            .setBody(loadFixture("drivers.json"))
            .setHeader("Content-Type", "application/json"));

        JolpicaResponse response = executor.execute(server.url("/test").toString());
        assertThat(response.mrData()).isNotNull();
        assertThat(server.getRequestCount()).isEqualTo(2);
    }

    @Test
    void malformedJsonThrowsParseException() {
        server.enqueue(new MockResponse()
            .setBody("this is not json")
            .setHeader("Content-Type", "application/json"));

        assertThatThrownBy(() -> executor.execute(server.url("/test").toString()))
            .isInstanceOf(JolpicaParseException.class);
    }

    @Test
    void asyncSuccessfulResponse() throws Exception {
        server.enqueue(new MockResponse()
            .setBody(loadFixture("drivers.json"))
            .setHeader("Content-Type", "application/json"));

        JolpicaResponse response = executor.executeAsync(server.url("/test").toString()).get();
        assertThat(response.mrData()).isNotNull();
        assertThat(response.mrData().driverTable().drivers()).hasSize(1);
    }
}
