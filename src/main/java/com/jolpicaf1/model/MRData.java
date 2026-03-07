package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jolpicaf1.model.tables.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MRData(
    String xmlns,
    String series,
    String url,
    String limit,
    String offset,
    String total,
    @JsonProperty("DriverTable") DriverTable driverTable,
    @JsonProperty("RaceTable") RaceTable raceTable,
    @JsonProperty("CircuitTable") CircuitTable circuitTable,
    @JsonProperty("ConstructorTable") ConstructorTable constructorTable,
    @JsonProperty("StandingsTable") StandingsTable standingsTable,
    @JsonProperty("SeasonTable") SeasonTable seasonTable,
    @JsonProperty("StatusTable") StatusTable statusTable
) {
    public int limitAsInt() {
        return limit != null ? Integer.parseInt(limit) : 30;
    }

    public int offsetAsInt() {
        return offset != null ? Integer.parseInt(offset) : 0;
    }

    public int totalAsInt() {
        return total != null ? Integer.parseInt(total) : 0;
    }
}
