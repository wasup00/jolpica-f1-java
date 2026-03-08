package com.jolpicaf1.response;

import com.jolpicaf1.model.Circuit;
import com.jolpicaf1.model.MRData;

import java.util.ArrayList;
import java.util.List;

public record CircuitResponse(
    List<Circuit> circuits,
    int limit,
    int offset,
    int total,
    String url
) {
    public boolean hasMore() {
        return offset + limit < total;
    }

    public static CircuitResponse from(MRData data) {
        var table = data.circuitTable();
        return new CircuitResponse(
            table != null && table.circuits() != null ? table.circuits() : List.of(),
            data.limitAsInt(), data.offsetAsInt(), data.totalAsInt(), data.url()
        );
    }

    public CircuitResponse merge(CircuitResponse other) {
        List<Circuit> merged = new ArrayList<>(this.circuits);
        merged.addAll(other.circuits);
        return new CircuitResponse(merged, other.limit, other.offset, other.total, other.url);
    }
}
