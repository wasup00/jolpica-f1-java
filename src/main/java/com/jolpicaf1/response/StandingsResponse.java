package com.jolpicaf1.response;

import com.jolpicaf1.model.MRData;
import com.jolpicaf1.model.StandingsList;

import java.util.ArrayList;
import java.util.List;

public record StandingsResponse(
    List<StandingsList> standingsLists,
    Integer limit,
    Integer offset,
    Integer total,
    String url
) {
    public StandingsResponse {
        standingsLists = standingsLists == null ? List.of() : List.copyOf(standingsLists);
    }

    public boolean hasMore() {
        return offset + limit < total;
    }

    public static StandingsResponse from(MRData data) {
        var table = data.standingsTable();
        return new StandingsResponse(
            table != null ? table.standingsLists() : List.of(),
            data.limit(), data.offset(), data.total(), data.url()
        );
    }

    public StandingsResponse merge(StandingsResponse other) {
        List<StandingsList> merged = new ArrayList<>(this.standingsLists);
        merged.addAll(other.standingsLists);
        return new StandingsResponse(merged, other.limit, other.offset, other.total, other.url);
    }
}
