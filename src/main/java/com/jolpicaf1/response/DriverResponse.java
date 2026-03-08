package com.jolpicaf1.response;

import com.jolpicaf1.model.Driver;
import com.jolpicaf1.model.MRData;

import java.util.ArrayList;
import java.util.List;

public record DriverResponse(
    List<Driver> drivers,
    int limit,
    int offset,
    int total,
    String url
) {
    public boolean hasMore() {
        return offset + limit < total;
    }

    public static DriverResponse from(MRData data) {
        var table = data.driverTable();
        return new DriverResponse(
            table != null && table.drivers() != null ? table.drivers() : List.of(),
            data.limitAsInt(), data.offsetAsInt(), data.totalAsInt(), data.url()
        );
    }

    public DriverResponse merge(DriverResponse other) {
        List<Driver> merged = new ArrayList<>(this.drivers);
        merged.addAll(other.drivers);
        return new DriverResponse(merged, other.limit, other.offset, other.total, other.url);
    }
}
