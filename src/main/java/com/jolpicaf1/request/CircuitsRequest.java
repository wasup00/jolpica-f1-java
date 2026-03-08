package com.jolpicaf1.request;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.client.UrlBuilder;
import com.jolpicaf1.model.Circuit;
import com.jolpicaf1.model.JolpicaResponse;
import com.jolpicaf1.response.CircuitResponse;

import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class CircuitsRequest extends BaseRequestBuilder<CircuitResponse, CircuitsRequest> {

    public CircuitsRequest(RequestExecutor executor, UrlBuilder urlBuilder) {
        super(executor, urlBuilder);
    }

    @Override
    protected String endpoint() {
        return "circuits";
    }

    @Override
    public CircuitResponse fetch() {
        JolpicaResponse response = executor.execute(buildUrl());
        return CircuitResponse.from(response.mrData());
    }

    @Override
    public CompletableFuture<CircuitResponse> fetchAsync() {
        return executor.executeAsync(buildUrl())
            .thenApply(r -> CircuitResponse.from(r.mrData()));
    }

    @Override
    public CircuitResponse fetchAll() {
        int pageLimit = limit != null ? limit : 100;
        int currentOffset = offset != null ? offset : 0;
        CircuitResponse result = null;
        for (int page = 0; page < 50; page++) {
            String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
            JolpicaResponse response = executor.execute(url);
            CircuitResponse pageResponse = CircuitResponse.from(response.mrData());
            result = result == null ? pageResponse : result.merge(pageResponse);
            if (!pageResponse.hasMore()) break;
            currentOffset = pageResponse.offset() + pageResponse.limit();
        }
        return result;
    }

    @Override
    public Stream<Circuit> stream() {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<Circuit>(Long.MAX_VALUE, Spliterator.ORDERED) {
            private int currentOffset = offset != null ? offset : 0;
            private final int pageLimit = limit != null ? limit : 100;
            private java.util.Iterator<Circuit> currentPage;
            private boolean done = false;

            @Override
            public boolean tryAdvance(Consumer<? super Circuit> action) {
                if (done) return false;
                if (currentPage == null || !currentPage.hasNext()) {
                    String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
                    JolpicaResponse response = executor.execute(url);
                    CircuitResponse pr = CircuitResponse.from(response.mrData());
                    currentPage = pr.circuits().iterator();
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
