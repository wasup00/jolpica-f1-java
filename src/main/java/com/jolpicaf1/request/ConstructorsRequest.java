package com.jolpicaf1.request;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.client.UrlBuilder;
import com.jolpicaf1.model.Constructor;
import com.jolpicaf1.model.JolpicaResponse;
import com.jolpicaf1.response.ConstructorResponse;

import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class ConstructorsRequest extends BaseRequestBuilder<ConstructorResponse, ConstructorsRequest> {

    public ConstructorsRequest(RequestExecutor executor, UrlBuilder urlBuilder) {
        super(executor, urlBuilder);
    }

    @Override
    protected String endpoint() {
        return "constructors";
    }

    @Override
    public ConstructorResponse fetch() {
        JolpicaResponse response = executor.execute(buildUrl());
        return ConstructorResponse.from(response.mrData());
    }

    @Override
    public CompletableFuture<ConstructorResponse> fetchAsync() {
        return executor.executeAsync(buildUrl())
            .thenApply(r -> ConstructorResponse.from(r.mrData()));
    }

    @Override
    public ConstructorResponse fetchAll() {
        int pageLimit = limit != null ? limit : 100;
        int currentOffset = offset != null ? offset : 0;
        ConstructorResponse result = null;
        for (int page = 0; page < 50; page++) {
            String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
            JolpicaResponse response = executor.execute(url);
            ConstructorResponse pageResponse = ConstructorResponse.from(response.mrData());
            result = result == null ? pageResponse : result.merge(pageResponse);
            if (!pageResponse.hasMore()) break;
            currentOffset = pageResponse.offset() + pageResponse.limit();
        }
        return result;
    }

    @Override
    public Stream<Constructor> stream() {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<Constructor>(Long.MAX_VALUE, Spliterator.ORDERED) {
            private int currentOffset = offset != null ? offset : 0;
            private final int pageLimit = limit != null ? limit : 100;
            private java.util.Iterator<Constructor> currentPage;
            private boolean done = false;

            @Override
            public boolean tryAdvance(Consumer<? super Constructor> action) {
                if (done) return false;
                if (currentPage == null || !currentPage.hasNext()) {
                    String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
                    JolpicaResponse response = executor.execute(url);
                    ConstructorResponse pr = ConstructorResponse.from(response.mrData());
                    currentPage = pr.constructors().iterator();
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
