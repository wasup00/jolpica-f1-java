package com.jolpicaf1.request;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.client.UrlBuilder;
import com.jolpicaf1.model.StandingsList;
import com.jolpicaf1.response.StandingsResponse;

import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class ConstructorStandingsRequest extends BaseRequestBuilder<StandingsResponse, ConstructorStandingsRequest> {

    public ConstructorStandingsRequest(RequestExecutor executor, UrlBuilder urlBuilder) {
        super(executor, urlBuilder);
    }

    @Override
    protected String endpoint() {
        return "constructorstandings";
    }

    @Override
    public StandingsResponse fetch() {
        return StandingsResponse.from(executor.execute(buildUrl()).mrData());
    }

    @Override
    public CompletableFuture<StandingsResponse> fetchAsync() {
        return executor.executeAsync(buildUrl())
            .thenApply(r -> StandingsResponse.from(r.mrData()));
    }

    @Override
    public StandingsResponse fetchAll() {
        int pageLimit = limit != null ? limit : 100;
        int currentOffset = offset != null ? offset : 0;
        StandingsResponse result = null;
        for (int page = 0; page < 50; page++) {
            String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
            StandingsResponse pr = StandingsResponse.from(executor.execute(url).mrData());
            result = result == null ? pr : result.merge(pr);
            if (!pr.hasMore()) break;
            currentOffset = pr.offset() + pr.limit();
        }
        return result;
    }

    @Override
    public Stream<StandingsList> stream() {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<StandingsList>(Long.MAX_VALUE, Spliterator.ORDERED) {
            private int currentOffset = offset != null ? offset : 0;
            private final int pageLimit = limit != null ? limit : 100;
            private java.util.Iterator<StandingsList> currentPage;
            private boolean done = false;

            @Override
            public boolean tryAdvance(Consumer<? super StandingsList> action) {
                if (done) return false;
                if (currentPage == null || !currentPage.hasNext()) {
                    StandingsResponse pr = StandingsResponse.from(executor.execute(urlBuilder.build(endpoint(), pageLimit, currentOffset)).mrData());
                    currentPage = pr.standingsLists().iterator();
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
