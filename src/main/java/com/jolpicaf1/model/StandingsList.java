package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StandingsList(
    String season,
    String round,
    @JsonProperty("DriverStandings") List<DriverStanding> driverStandings,
    @JsonProperty("ConstructorStandings") List<ConstructorStanding> constructorStandings
) {
    public StandingsList {
        driverStandings = driverStandings == null ? List.of() : List.copyOf(driverStandings);
        constructorStandings = constructorStandings == null ? List.of() : List.copyOf(constructorStandings);
    }
}
