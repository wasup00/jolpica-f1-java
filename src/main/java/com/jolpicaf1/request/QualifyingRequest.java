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

public class QualifyingRequest extends BaseRequestBuilder<RaceResponse, QualifyingRequest> {

    public QualifyingRequest(RequestExecutor executor, UrlBuilder urlBuilder) {
        super(executor, urlBuilder);
    }

    @Override
    protected String endpoint() {
        return "qualifying";
    }

    @Override
    public RaceResponse fetch() {
        return RaceResponse.from(executor.execute(buildUrl()).mrData());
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
            RaceResponse pr = RaceResponse.from(executor.execute(url).mrData());
            result = result == null ? pr : result.merge(pr);
            if (!pr.hasMore()) break;
            currentOffset = pr.offset() + pr.limit();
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
                    RaceResponse pr = RaceResponse.from(executor.execute(urlBuilder.build(endpoint(), pageLimit, currentOffset)).mrData());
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
