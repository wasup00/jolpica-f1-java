package com.jolpicaf1.request;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.client.UrlBuilder;
import com.jolpicaf1.model.JolpicaResponse;
import com.jolpicaf1.model.Race;
import com.jolpicaf1.response.RaceResponse;

import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class ResultsRequest extends BaseRequestBuilder<RaceResponse, ResultsRequest> {

    public ResultsRequest(RequestExecutor executor, UrlBuilder urlBuilder) {
        super(executor, urlBuilder);
    }

    @Override
    protected String endpoint() {
        return "results";
    }

    @Override
    public RaceResponse fetch() {
        JolpicaResponse response = executor.execute(buildUrl());
        return RaceResponse.from(response.mrData());
    }

    @Override
    public CompletableFuture<RaceResponse> fetchAsync() {
        return executor.executeAsync(buildUrl())
            .thenApply(r -> RaceResponse.from(r.mrData()));
    }

    @Override
    public RaceResponse fetchAll() {
        int pageLimit = limit != null ? limit : 100;
        int currentOffset = offset != null ? offset : 0;
        RaceResponse result = null;
        for (int page = 0; page < 50; page++) {
            String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
            JolpicaResponse response = executor.execute(url);
            RaceResponse pageResponse = RaceResponse.from(response.mrData());
            result = result == null ? pageResponse : result.merge(pageResponse);
            if (!pageResponse.hasMore()) break;
            currentOffset = pageResponse.offset() + pageResponse.limit();
        }
        return result;
    }

    @Override
    public Stream<Race> stream() {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<Race>(Long.MAX_VALUE, Spliterator.ORDERED) {
            private int currentOffset = offset != null ? offset : 0;
            private final int pageLimit = limit != null ? limit : 100;
            private java.util.Iterator<Race> currentPage;
            private boolean done = false;

            @Override
            public boolean tryAdvance(Consumer<? super Race> action) {
                if (done) return false;
                if (currentPage == null || !currentPage.hasNext()) {
                    String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
                    JolpicaResponse response = executor.execute(url);
                    RaceResponse pr = RaceResponse.from(response.mrData());
                    currentPage = pr.races().iterator();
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
