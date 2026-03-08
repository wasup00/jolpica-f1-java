package com.jolpicaf1.response;

import com.jolpicaf1.model.MRData;
import com.jolpicaf1.model.Status;

import java.util.ArrayList;
import java.util.List;

public record StatusResponse(
    List<Status> status,
    Integer limit,
    Integer offset,
    Integer total,
    String url
) {
    public StatusResponse {
        status = status == null ? List.of() : List.copyOf(status);
    }

    public boolean hasMore() {
        return offset + limit < total;
    }

    public static StatusResponse from(MRData data) {
        var table = data.statusTable();
        return new StatusResponse(
            table != null ? table.status() : List.of(),
            data.limit(), data.offset(), data.total(), data.url()
        );
    }

    public StatusResponse merge(StatusResponse other) {
        List<Status> merged = new ArrayList<>(this.status);
        merged.addAll(other.status);
        return new StatusResponse(merged, other.limit, other.offset, other.total, other.url);
    }
}
