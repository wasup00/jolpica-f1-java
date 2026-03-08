package com.jolpicaf1.request;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.client.UrlBuilder;
import com.jolpicaf1.model.Status;
import com.jolpicaf1.response.StatusResponse;

import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class StatusRequest extends BaseRequestBuilder<StatusResponse, StatusRequest> {

    public StatusRequest(RequestExecutor executor, UrlBuilder urlBuilder) {
        super(executor, urlBuilder);
    }

    @Override
    protected String endpoint() {
        return "status";
    }

    @Override
    public StatusResponse fetch() {
        return StatusResponse.from(executor.execute(buildUrl()).mrData());
    }

    @Override
    public CompletableFuture<StatusResponse> fetchAsync() {
        return executor.executeAsync(buildUrl())
            .thenApply(r -> StatusResponse.from(r.mrData()));
    }

    @Override
    public StatusResponse fetchAll() {
        int pageLimit = limit != null ? limit : 100;
        int currentOffset = offset != null ? offset : 0;
        StatusResponse result = null;
        for (int page = 0; page < 50; page++) {
            String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
            StatusResponse pr = StatusResponse.from(executor.execute(url).mrData());
            result = result == null ? pr : result.merge(pr);
            if (!pr.hasMore()) break;
            currentOffset = pr.offset() + pr.limit();
        }
        return result;
    }

    @Override
    public Stream<Status> stream() {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<Status>(Long.MAX_VALUE, Spliterator.ORDERED) {
            private int currentOffset = offset != null ? offset : 0;
            private final int pageLimit = limit != null ? limit : 100;
            private java.util.Iterator<Status> currentPage;
            private boolean done = false;

            @Override
            public boolean tryAdvance(Consumer<? super Status> action) {
                if (done) return false;
                if (currentPage == null || !currentPage.hasNext()) {
                    StatusResponse pr = StatusResponse.from(executor.execute(urlBuilder.build(endpoint(), pageLimit, currentOffset)).mrData());
                    currentPage = pr.status().iterator();
                    if (!currentPage.hasNext()) { done = true; return false; }
                    currentOffset = pr.offset() + pr.limit();
                    if (!pr.hasMore()) done = !currentPage.hasNext();
                }
                if (currentPage.hasNext()) { action.accept(currentPage.next()); return true; }
                return false;
            }
        }, false);
    }
}
