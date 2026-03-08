package com.jolpicaf1.response;

import com.jolpicaf1.model.Driver;
import com.jolpicaf1.model.MRData;

import java.util.ArrayList;
import java.util.List;

public record DriverResponse(
    List<Driver> drivers,
    Integer limit,
    Integer offset,
    Integer total,
    String url
) {
    public DriverResponse {
        drivers = drivers == null ? List.of() : List.copyOf(drivers);
    }

    public boolean hasMore() {
        return offset + limit < total;
    }

    public static DriverResponse from(MRData data) {
        var table = data.driverTable();
        return new DriverResponse(
            table != null ? table.drivers() : List.of(),
            data.limit(), data.offset(), data.total(), data.url()
        );
    }

    public DriverResponse merge(DriverResponse other) {
        List<Driver> merged = new ArrayList<>(this.drivers);
        merged.addAll(other.drivers);
        return new DriverResponse(merged, other.limit, other.offset, other.total, other.url);
    }
}
