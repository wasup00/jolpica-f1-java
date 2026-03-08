package com.jolpicaf1;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.response.*;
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

class ClientIntegrationTest {

    private MockWebServer server;
    private JolpicaF1Client client;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        client = JolpicaF1Client.builder()
            .baseUrl(server.url("/ergast/f1/").toString())
            .noRateLimiting()
            .build();
    }

    @AfterEach
    void tearDown() throws IOException {
        client.close();
        server.shutdown();
    }

    private String loadFixture(String name) throws IOException {
        try (InputStream is = getClass().getResourceAsStream("/fixtures/" + name)) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void enqueue(String fixture) throws IOException {
        server.enqueue(new MockResponse()
            .setBody(loadFixture(fixture))
            .setHeader("Content-Type", "application/json"));
    }

    @Test
    void driversEndpoint() throws IOException {
        enqueue("drivers.json");
        DriverResponse response = client.drivers().season(2024).fetch();
        assertThat(response.drivers()).hasSize(1);
        assertThat(response.drivers().getFirst().driverId()).isEqualTo("max_verstappen");
        assertThat(response.total()).isEqualTo(26);
    }

    @Test
    void resultsEndpoint() throws IOException {
        enqueue("results.json");
        RaceResponse response = client.results().season(2021).round(9).fetch();
        assertThat(response.races()).hasSize(1);
        assertThat(response.races().getFirst().results()).hasSize(1);
        assertThat(response.races().getFirst().results().getFirst().driver().driverId()).isEqualTo("max_verstappen");
    }

    @Test
    void qualifyingEndpoint() throws IOException {
        enqueue("qualifying.json");
        RaceResponse response = client.qualifying().season(2024).fetch();
        assertThat(response.races()).hasSize(1);
        assertThat(response.races().getFirst().qualifyingResults()).hasSize(1);
        assertThat(response.races().getFirst().qualifyingResults().getFirst().q3()).isEqualTo("1:29.179");
    }

    @Test
    void lapsEndpoint() throws IOException {
        enqueue("laps.json");
        RaceResponse response = client.laps().season(2024).round(1).limit(100).fetch();
        assertThat(response.races()).hasSize(1);
        assertThat(response.races().getFirst().laps()).hasSize(1);
        assertThat(response.races().getFirst().laps().getFirst().timings()).hasSize(2);
    }

    @Test
    void pitStopsEndpoint() throws IOException {
        enqueue("pitstops.json");
        RaceResponse response = client.pitStops().season(2024).round(1).fetch();
        assertThat(response.races()).hasSize(1);
        assertThat(response.races().getFirst().pitStops()).hasSize(1);
    }

    @Test
    void driverStandingsEndpoint() throws IOException {
        enqueue("driverstandings.json");
        StandingsResponse response = client.driverStandings().season(2024).fetch();
        assertThat(response.standingsLists()).hasSize(1);
        assertThat(response.standingsLists().getFirst().driverStandings()).hasSize(1);
        assertThat(response.standingsLists().getFirst().driverStandings().getFirst().points()).isEqualTo(437.0);
    }

    @Test
    void constructorStandingsEndpoint() throws IOException {
        enqueue("constructorstandings.json");
        StandingsResponse response = client.constructorStandings().season(2024).fetch();
        assertThat(response.standingsLists()).hasSize(1);
        assertThat(response.standingsLists().getFirst().constructorStandings()).hasSize(1);
        assertThat(response.standingsLists().getFirst().constructorStandings().getFirst().constructor().name()).isEqualTo("McLaren");
    }

    @Test
    void asyncDriversFetch() throws Exception {
        enqueue("drivers.json");
        DriverResponse response = client.drivers().season(2024).fetchAsync().get();
        assertThat(response.drivers()).hasSize(1);
    }

    @Test
    void fetchAllPagination() throws IOException {
        // Page 1: offset=0, total=2, limit=1
        server.enqueue(new MockResponse()
            .setBody("""
                {"MRData":{"limit":"1","offset":"0","total":"2","DriverTable":{"Drivers":[
                    {"driverId":"verstappen","givenName":"Max","familyName":"Verstappen"}
                ]}}}
                """)
            .setHeader("Content-Type", "application/json"));

        // Page 2: offset=1, total=2, limit=1
        server.enqueue(new MockResponse()
            .setBody("""
                {"MRData":{"limit":"1","offset":"1","total":"2","DriverTable":{"Drivers":[
                    {"driverId":"hamilton","givenName":"Lewis","familyName":"Hamilton"}
                ]}}}
                """)
            .setHeader("Content-Type", "application/json"));

        DriverResponse response = client.drivers().limit(1).fetchAll();
        assertThat(response.drivers()).hasSize(2);
        assertThat(response.drivers().getFirst().driverId()).isEqualTo("verstappen");
        assertThat(response.drivers().get(1).driverId()).isEqualTo("hamilton");
    }

    @Test
    void streamDrivers() throws IOException {
        server.enqueue(new MockResponse()
            .setBody("""
                {"MRData":{"limit":"2","offset":"0","total":"2","DriverTable":{"Drivers":[
                    {"driverId":"verstappen","givenName":"Max","familyName":"Verstappen"},
                    {"driverId":"hamilton","givenName":"Lewis","familyName":"Hamilton"}
                ]}}}
                """)
            .setHeader("Content-Type", "application/json"));

        var drivers = client.drivers().limit(2).stream().toList();
        assertThat(drivers).hasSize(2);
    }

    @Test
    void fluentApiChaining() throws Exception {
        enqueue("results.json");
        RaceResponse response = client.results()
            .season(2021)
            .round(9)
            .driver("max_verstappen")
            .fetch();
        assertThat(response.races()).isNotEmpty();

        // Verify the URL was constructed with filters
        String path = server.takeRequest().getPath();
        assertThat(path).contains("2021").contains("9").contains("drivers/max_verstappen");
    }

    @Test
    void hasMorePagination() {
        var response = new DriverResponse(java.util.List.of(), 30, 0, 100, "");
        assertThat(response.hasMore()).isTrue();

        var complete = new DriverResponse(java.util.List.of(), 30, 90, 100, "");
        assertThat(complete.hasMore()).isFalse();
    }
}
