package com.jolpicaf1.model.tables;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jolpicaf1.model.Driver;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DriverTable(
    String season,
    String driverId,
    @JsonProperty("Drivers") List<Driver> drivers
) {
    public DriverTable {
        drivers = drivers == null ? List.of() : List.copyOf(drivers);
    }
}
