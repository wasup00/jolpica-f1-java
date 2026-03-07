package com.jolpicaf1;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jolpicaf1.model.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

class DeserializationTest {

    private static ObjectMapper mapper;

    @BeforeAll
    static void setup() {
        mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    private JolpicaResponse load(String fixture) throws IOException {
        try (InputStream is = getClass().getResourceAsStream("/fixtures/" + fixture)) {
            assertThat(is).as("Fixture %s not found", fixture).isNotNull();
            return mapper.readValue(is, JolpicaResponse.class);
        }
    }

    @Test
    void deserializeDrivers() throws IOException {
        JolpicaResponse response = load("drivers.json");
        MRData data = response.mrData();

        assertThat(data.series()).isEqualTo("f1");
        assertThat(data.limit()).isEqualTo("30");
        assertThat(data.limitAsInt()).isEqualTo(30);
        assertThat(data.offset()).isEqualTo("0");
        assertThat(data.total()).isEqualTo("26");
        assertThat(data.totalAsInt()).isEqualTo(26);

        assertThat(data.driverTable()).isNotNull();
        assertThat(data.driverTable().season()).isEqualTo("2024");
        assertThat(data.driverTable().drivers()).hasSize(1);

        Driver driver = data.driverTable().drivers().get(0);
        assertThat(driver.driverId()).isEqualTo("max_verstappen");
        assertThat(driver.permanentNumber()).isEqualTo("33");
        assertThat(driver.code()).isEqualTo("VER");
        assertThat(driver.givenName()).isEqualTo("Max");
        assertThat(driver.familyName()).isEqualTo("Verstappen");
        assertThat(driver.dateOfBirth()).isEqualTo("1997-09-30");
        assertThat(driver.nationality()).isEqualTo("Dutch");
    }

    @Test
    void deserializeResults() throws IOException {
        JolpicaResponse response = load("results.json");
        MRData data = response.mrData();

        assertThat(data.raceTable()).isNotNull();
        assertThat(data.raceTable().season()).isEqualTo("2021");
        assertThat(data.raceTable().round()).isEqualTo("9");
        assertThat(data.raceTable().races()).hasSize(1);

        Race race = data.raceTable().races().get(0);
        assertThat(race.raceName()).isEqualTo("Austrian Grand Prix");
        assertThat(race.date()).isEqualTo("2021-07-04");

        Circuit circuit = race.circuit();
        assertThat(circuit.circuitId()).isEqualTo("red_bull_ring");
        assertThat(circuit.circuitName()).isEqualTo("Red Bull Ring");
        assertThat(circuit.location().lat()).isEqualTo("47.2197");
        assertThat(circuit.location().lng()).isEqualTo("14.7647");
        assertThat(circuit.location().locality()).isEqualTo("Spielberg");
        assertThat(circuit.location().country()).isEqualTo("Austria");

        assertThat(race.results()).hasSize(1);
        RaceResult result = race.results().get(0);
        assertThat(result.position()).isEqualTo("1");
        assertThat(result.points()).isEqualTo("26");
        assertThat(result.driver().driverId()).isEqualTo("max_verstappen");
        assertThat(result.constructor().constructorId()).isEqualTo("red_bull");
        assertThat(result.constructor().name()).isEqualTo("Red Bull");
        assertThat(result.grid()).isEqualTo("1");
        assertThat(result.laps()).isEqualTo("71");
        assertThat(result.status()).isEqualTo("Finished");
        assertThat(result.time().millis()).isEqualTo("5765723");
        assertThat(result.time().time()).isEqualTo("1:36:05.723");

        FastestLap fl = result.fastestLap();
        assertThat(fl.rank()).isEqualTo("3");
        assertThat(fl.lap()).isEqualTo("58");
        assertThat(fl.time().time()).isEqualTo("1:07.058");
        assertThat(fl.averageSpeed().units()).isEqualTo("kph");
        assertThat(fl.averageSpeed().speed()).isEqualTo("230.034");
    }

    @Test
    void deserializeLaps() throws IOException {
        JolpicaResponse response = load("laps.json");
        MRData data = response.mrData();

        assertThat(data.totalAsInt()).isEqualTo(1140);
        assertThat(data.raceTable().races()).hasSize(1);

        Race race = data.raceTable().races().get(0);
        assertThat(race.laps()).hasSize(1);

        Lap lap = race.laps().get(0);
        assertThat(lap.number()).isEqualTo("1");
        assertThat(lap.timings()).hasSize(2);
        assertThat(lap.timings().get(0).driverId()).isEqualTo("max_verstappen");
        assertThat(lap.timings().get(0).position()).isEqualTo("1");
        assertThat(lap.timings().get(1).driverId()).isEqualTo("leclerc");
    }

    @Test
    void deserializePitStops() throws IOException {
        JolpicaResponse response = load("pitstops.json");
        Race race = response.mrData().raceTable().races().get(0);

        assertThat(race.pitStops()).hasSize(1);
        PitStop ps = race.pitStops().get(0);
        assertThat(ps.driverId()).isEqualTo("max_verstappen");
        assertThat(ps.lap()).isEqualTo("15");
        assertThat(ps.stop()).isEqualTo("1");
        assertThat(ps.duration()).isEqualTo("24.127");
    }

    @Test
    void deserializeDriverStandings() throws IOException {
        JolpicaResponse response = load("driverstandings.json");
        MRData data = response.mrData();

        assertThat(data.standingsTable()).isNotNull();
        assertThat(data.standingsTable().season()).isEqualTo("2024");
        assertThat(data.standingsTable().standingsLists()).hasSize(1);

        StandingsList sl = data.standingsTable().standingsLists().get(0);
        assertThat(sl.season()).isEqualTo("2024");
        assertThat(sl.round()).isEqualTo("24");
        assertThat(sl.driverStandings()).hasSize(1);

        DriverStanding ds = sl.driverStandings().get(0);
        assertThat(ds.position()).isEqualTo("1");
        assertThat(ds.points()).isEqualTo("437");
        assertThat(ds.wins()).isEqualTo("9");
        assertThat(ds.driver().driverId()).isEqualTo("max_verstappen");
        assertThat(ds.constructors()).hasSize(1);
        assertThat(ds.constructors().get(0).constructorId()).isEqualTo("red_bull");
    }

    @Test
    void deserializeConstructorStandings() throws IOException {
        JolpicaResponse response = load("constructorstandings.json");
        StandingsList sl = response.mrData().standingsTable().standingsLists().get(0);

        assertThat(sl.constructorStandings()).hasSize(1);
        ConstructorStanding cs = sl.constructorStandings().get(0);
        assertThat(cs.position()).isEqualTo("1");
        assertThat(cs.points()).isEqualTo("666");
        assertThat(cs.wins()).isEqualTo("14");
        assertThat(cs.constructor().constructorId()).isEqualTo("mclaren");
        assertThat(cs.constructor().name()).isEqualTo("McLaren");
    }

    @Test
    void deserializeQualifying() throws IOException {
        JolpicaResponse response = load("qualifying.json");
        Race race = response.mrData().raceTable().races().get(0);

        assertThat(race.qualifyingResults()).hasSize(1);
        QualifyingResult qr = race.qualifyingResults().get(0);
        assertThat(qr.position()).isEqualTo("1");
        assertThat(qr.driver().driverId()).isEqualTo("max_verstappen");
        assertThat(qr.constructor().constructorId()).isEqualTo("red_bull");
        assertThat(qr.q1()).isEqualTo("1:30.031");
        assertThat(qr.q2()).isEqualTo("1:29.174");
        assertThat(qr.q3()).isEqualTo("1:29.179");
    }

    @Test
    void mrDataIntParsersHandleNulls() {
        MRData data = new MRData(null, null, null, null, null, null,
            null, null, null, null, null, null, null);
        assertThat(data.limitAsInt()).isEqualTo(30);
        assertThat(data.offsetAsInt()).isEqualTo(0);
        assertThat(data.totalAsInt()).isEqualTo(0);
    }
}
