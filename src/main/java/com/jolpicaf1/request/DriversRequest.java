package com.jolpicaf1.request;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.client.UrlBuilder;
import com.jolpicaf1.model.Driver;
import com.jolpicaf1.model.JolpicaResponse;
import com.jolpicaf1.response.DriverResponse;

import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class DriversRequest extends BaseRequestBuilder<DriverResponse, DriversRequest> {

    public DriversRequest(RequestExecutor executor, UrlBuilder urlBuilder) {
        super(executor, urlBuilder);
    }

    @Override
    protected String endpoint() {
        return "drivers";
    }

    @Override
    public DriverResponse fetch() {
        JolpicaResponse response = executor.execute(buildUrl());
        return DriverResponse.from(response.mrData());
    }

    @Override
    public CompletableFuture<DriverResponse> fetchAsync() {
        return executor.executeAsync(buildUrl())
            .thenApply(r -> DriverResponse.from(r.mrData()));
    }

    @Override
    public DriverResponse fetchAll() {
        int pageLimit = limit != null ? limit : 100;
        int currentOffset = offset != null ? offset : 0;
        DriverResponse result = null;

        for (int page = 0; page < 50; page++) {
            String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
            JolpicaResponse response = executor.execute(url);
            DriverResponse pageResponse = DriverResponse.from(response.mrData());

            result = result == null ? pageResponse : result.merge(pageResponse);
            if (!pageResponse.hasMore()) break;
            currentOffset = pageResponse.offset() + pageResponse.limit();
        }
        return result;
    }

    @Override
    public Stream<Driver> stream() {
        return StreamSupport.stream(new DriverSpliterator(), false);
    }

    private class DriverSpliterator extends Spliterators.AbstractSpliterator<Driver> {
        private int currentOffset = offset != null ? offset : 0;
        private final int pageLimit = limit != null ? limit : 100;
        private java.util.Iterator<Driver> currentPage;
        private boolean done = false;

        DriverSpliterator() {
            super(Long.MAX_VALUE, Spliterator.ORDERED);
        }

        @Override
        public boolean tryAdvance(Consumer<? super Driver> action) {
            if (done) return false;
            if (currentPage == null || !currentPage.hasNext()) {
                String url = urlBuilder.build(endpoint(), pageLimit, currentOffset);
                JolpicaResponse response = executor.execute(url);
                DriverResponse pageResponse = DriverResponse.from(response.mrData());
                currentPage = pageResponse.drivers().iterator();
                if (!currentPage.hasNext()) { done = true; return false; }
                currentOffset = pageResponse.offset() + pageResponse.limit();
                if (!pageResponse.hasMore()) done = !currentPage.hasNext();
            }
            if (currentPage.hasNext()) {
                action.accept(currentPage.next());
                return true;
            }
            return false;
        }
    }
}
