package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jolpicaf1.model.tables.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MRData(
    String xmlns,
    String series,
    String url,
    Integer limit,
    Integer offset,
    Integer total,
    @JsonProperty("DriverTable") DriverTable driverTable,
    @JsonProperty("RaceTable") RaceTable raceTable,
    @JsonProperty("CircuitTable") CircuitTable circuitTable,
    @JsonProperty("ConstructorTable") ConstructorTable constructorTable,
    @JsonProperty("StandingsTable") StandingsTable standingsTable,
    @JsonProperty("SeasonTable") SeasonTable seasonTable,
    @JsonProperty("StatusTable") StatusTable statusTable
) {}
