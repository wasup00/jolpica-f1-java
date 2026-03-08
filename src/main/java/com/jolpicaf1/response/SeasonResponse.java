package com.jolpicaf1.response;

import com.jolpicaf1.model.MRData;
import com.jolpicaf1.model.Season;

import java.util.ArrayList;
import java.util.List;

public record SeasonResponse(
    List<Season> seasons,
    Integer limit,
    Integer offset,
    Integer total,
    String url
) {
    public SeasonResponse {
        seasons = seasons == null ? List.of() : List.copyOf(seasons);
    }

    public boolean hasMore() {
        return offset + limit < total;
    }

    public static SeasonResponse from(MRData data) {
        var table = data.seasonTable();
        return new SeasonResponse(
            table != null ? table.seasons() : List.of(),
            data.limit(), data.offset(), data.total(), data.url()
        );
    }

    public SeasonResponse merge(SeasonResponse other) {
        List<Season> merged = new ArrayList<>(this.seasons);
        merged.addAll(other.seasons);
        return new SeasonResponse(merged, other.limit, other.offset, other.total, other.url);
    }
}
