package com.jolpicaf1.model.tables;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jolpicaf1.model.Constructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ConstructorTable(
    String season,
    String constructorId,
    @JsonProperty("Constructors") List<Constructor> constructors
) {
    public ConstructorTable {
        constructors = constructors == null ? List.of() : List.copyOf(constructors);
    }
}
