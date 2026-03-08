package com.jolpicaf1.response;

import com.jolpicaf1.model.Circuit;
import com.jolpicaf1.model.MRData;

import java.util.ArrayList;
import java.util.List;

public record CircuitResponse(
    List<Circuit> circuits,
    Integer limit,
    Integer offset,
    Integer total,
    String url
) {
    public CircuitResponse {
        circuits = circuits == null ? List.of() : List.copyOf(circuits);
    }

    public boolean hasMore() {
        return offset + limit < total;
    }

    public static CircuitResponse from(MRData data) {
        var table = data.circuitTable();
        return new CircuitResponse(
            table != null ? table.circuits() : List.of(),
            data.limit(), data.offset(), data.total(), data.url()
        );
    }

    public CircuitResponse merge(CircuitResponse other) {
        List<Circuit> merged = new ArrayList<>(this.circuits);
        merged.addAll(other.circuits);
        return new CircuitResponse(merged, other.limit, other.offset, other.total, other.url);
    }
}
