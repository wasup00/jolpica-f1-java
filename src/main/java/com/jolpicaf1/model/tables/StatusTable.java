package com.jolpicaf1.model.tables;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jolpicaf1.model.Status;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StatusTable(
    @JsonProperty("Status") List<Status> status
) {
    public StatusTable {
        status = status == null ? List.of() : List.copyOf(status);
    }
}
