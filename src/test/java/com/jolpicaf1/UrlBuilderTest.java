package com.jolpicaf1;

import com.jolpicaf1.client.UrlBuilder;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UrlBuilderTest {

    private static final String BASE = "https://api.jolpi.ca/ergast/f1/";

    @Test
    void simpleEndpoint() {
        String url = new UrlBuilder().build("drivers", null, null);
        assertThat(url).isEqualTo(BASE + "drivers.json");
    }

    @Test
    void withSeason() {
        String url = new UrlBuilder().season(2024).build("drivers", null, null);
        assertThat(url).isEqualTo(BASE + "2024/drivers.json");
    }

    @Test
    void withSeasonAndRound() {
        String url = new UrlBuilder().season(2024).round(5).build("results", null, null);
        assertThat(url).isEqualTo(BASE + "2024/5/results.json");
    }

    @Test
    void withCurrentSeason() {
        String url = new UrlBuilder().season("current").build("driverstandings", null, null);
        assertThat(url).isEqualTo(BASE + "current/driverstandings.json");
    }

    @Test
    void withLastRound() {
        String url = new UrlBuilder().season(2024).round("last").build("results", null, null);
        assertThat(url).isEqualTo(BASE + "2024/last/results.json");
    }

    @Test
    void withDriverFilter() {
        String url = new UrlBuilder().driver("hamilton").build("results", null, null);
        assertThat(url).isEqualTo(BASE + "drivers/hamilton/results.json");
    }

    @Test
    void withConstructorFilter() {
        String url = new UrlBuilder().constructor("ferrari").build("results", null, null);
        assertThat(url).isEqualTo(BASE + "constructors/ferrari/results.json");
    }

    @Test
    void withCircuitFilter() {
        String url = new UrlBuilder().circuit("monza").build("results", null, null);
        assertThat(url).isEqualTo(BASE + "circuits/monza/results.json");
    }

    @Test
    void withGridFilter() {
        String url = new UrlBuilder().grid(1).build("results", null, null);
        assertThat(url).isEqualTo(BASE + "grid/1/results.json");
    }

    @Test
    void withResultFilter() {
        String url = new UrlBuilder().result(1).build("results", null, null);
        assertThat(url).isEqualTo(BASE + "results/1/results.json");
    }

    @Test
    void withFastestFilter() {
        String url = new UrlBuilder().fastest(1).build("results", null, null);
        assertThat(url).isEqualTo(BASE + "fastest/1/results.json");
    }

    @Test
    void withStatusFilter() {
        String url = new UrlBuilder().status(1).build("results", null, null);
        assertThat(url).isEqualTo(BASE + "status/1/results.json");
    }

    @Test
    void withLimitAndOffset() {
        String url = new UrlBuilder().build("drivers", 100, 30);
        assertThat(url).isEqualTo(BASE + "drivers.json?limit=100&offset=30");
    }

    @Test
    void withLimitOnly() {
        String url = new UrlBuilder().build("drivers", 100, null);
        assertThat(url).isEqualTo(BASE + "drivers.json?limit=100");
    }

    @Test
    void withOffsetOnly() {
        String url = new UrlBuilder().build("drivers", null, 30);
        assertThat(url).isEqualTo(BASE + "drivers.json?offset=30");
    }

    @Test
    void complexFilterCombination() {
        String url = new UrlBuilder()
            .season(2024)
            .round(5)
            .driver("hamilton")
            .build("results", 100, 0);
        assertThat(url).isEqualTo(BASE + "2024/5/drivers/hamilton/results.json?limit=100&offset=0");
    }

    @Test
    void allFiltersCombined() {
        String url = new UrlBuilder()
            .season(2024)
            .round(1)
            .circuit("monza")
            .constructor("ferrari")
            .driver("hamilton")
            .grid(1)
            .result(1)
            .fastest(1)
            .status(1)
            .build("results", null, null);
        assertThat(url).isEqualTo(BASE + "2024/1/circuits/monza/constructors/ferrari/drivers/hamilton/grid/1/results/1/fastest/1/status/1/results.json");
    }

    @Test
    void filterOrderIsCorrect() {
        // Filters should be: circuits → constructors → drivers → grid → results → fastest → status
        String url = new UrlBuilder()
            .status(1)
            .driver("hamilton")
            .circuit("monza")
            .constructor("ferrari")
            .grid(1)
            .fastest(1)
            .result(1)
            .build("results", null, null);
        assertThat(url).isEqualTo(BASE + "circuits/monza/constructors/ferrari/drivers/hamilton/grid/1/results/1/fastest/1/status/1/results.json");
    }

    @Test
    void seasonWithDriverAndCircuit() {
        String url = new UrlBuilder()
            .season(2024)
            .driver("hamilton")
            .circuit("monza")
            .build("results", null, null);
        assertThat(url).isEqualTo(BASE + "2024/circuits/monza/drivers/hamilton/results.json");
    }

    @Test
    void customBaseUrl() {
        String url = new UrlBuilder("http://localhost:8080/api/f1/")
            .season(2024)
            .build("drivers", null, null);
        assertThat(url).isEqualTo("http://localhost:8080/api/f1/2024/drivers.json");
    }

    @Test
    void customBaseUrlWithoutTrailingSlash() {
        String url = new UrlBuilder("http://localhost:8080/api/f1")
            .season(2024)
            .build("drivers", null, null);
        assertThat(url).isEqualTo("http://localhost:8080/api/f1/2024/drivers.json");
    }

    @Test
    void lapsEndpoint() {
        String url = new UrlBuilder()
            .season(2024).round(1)
            .build("laps", 100, 0);
        assertThat(url).isEqualTo(BASE + "2024/1/laps.json?limit=100&offset=0");
    }

    @Test
    void pitStopsEndpoint() {
        String url = new UrlBuilder()
            .season(2024).round(1)
            .build("pitstops", null, null);
        assertThat(url).isEqualTo(BASE + "2024/1/pitstops.json");
    }
}
