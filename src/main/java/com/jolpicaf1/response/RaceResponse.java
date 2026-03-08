package com.jolpicaf1.response;

import com.jolpicaf1.model.MRData;
import com.jolpicaf1.model.Race;

import java.util.ArrayList;
import java.util.List;

public record RaceResponse(
    List<Race> races,
    Integer limit,
    Integer offset,
    Integer total,
    String url
) {
    public RaceResponse {
        races = races == null ? List.of() : List.copyOf(races);
    }

    public boolean hasMore() {
        return offset + limit < total;
    }

    public static RaceResponse from(MRData data) {
        var table = data.raceTable();
        return new RaceResponse(
            table != null ? table.races() : List.of(),
            data.limit(), data.offset(), data.total(), data.url()
        );
    }

    public RaceResponse merge(RaceResponse other) {
        List<Race> merged = new ArrayList<>(this.races);
        merged.addAll(other.races);
        return new RaceResponse(merged, other.limit, other.offset, other.total, other.url);
    }
}
