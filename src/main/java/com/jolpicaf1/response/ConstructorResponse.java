package com.jolpicaf1.response;

import com.jolpicaf1.model.Constructor;
import com.jolpicaf1.model.MRData;

import java.util.ArrayList;
import java.util.List;

public record ConstructorResponse(
    List<Constructor> constructors,
    int limit,
    int offset,
    int total,
    String url
) {
    public boolean hasMore() {
        return offset + limit < total;
    }

    public static ConstructorResponse from(MRData data) {
        var table = data.constructorTable();
        return new ConstructorResponse(
            table != null && table.constructors() != null ? table.constructors() : List.of(),
            data.limitAsInt(), data.offsetAsInt(), data.totalAsInt(), data.url()
        );
    }

    public ConstructorResponse merge(ConstructorResponse other) {
        List<Constructor> merged = new ArrayList<>(this.constructors);
        merged.addAll(other.constructors);
        return new ConstructorResponse(merged, other.limit, other.offset, other.total, other.url);
    }
}
