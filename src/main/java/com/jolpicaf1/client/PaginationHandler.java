package com.jolpicaf1.client;

import com.jolpicaf1.model.JolpicaResponse;
import com.jolpicaf1.model.MRData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiFunction;
import java.util.function.Function;

public class PaginationHandler {

    private static final Logger log = LoggerFactory.getLogger(PaginationHandler.class);
    private static final int DEFAULT_MAX_PAGES = 50;

    private final int maxPages;

    public PaginationHandler() {
        this(DEFAULT_MAX_PAGES);
    }

    public PaginationHandler(int maxPages) {
        this.maxPages = maxPages;
    }

    /**
     * Fetches all pages by repeating requests with increasing offset.
     * Merges results into a single response.
     *
     * @param urlTemplate  URL pattern with placeholder for offset; uses the UrlBuilder + endpoint
     * @param limit        page size
     * @param startOffset  initial offset
     * @param executor     request executor
     * @param mapper       extracts typed response from MRData
     * @param merger       merges two typed responses into one
     * @param <T>          response type
     * @return merged response containing all pages
     */
    public <T> T fetchAll(
        Function<Integer, String> urlWithOffset,
        int limit,
        int startOffset,
        RequestExecutor executor,
        Function<MRData, T> mapper,
        BiFunction<T, T, T> merger
    ) {
        T result = null;
        int currentOffset = startOffset;

        for (int page = 0; page < maxPages; page++) {
            String url = urlWithOffset.apply(currentOffset);
            log.debug("Fetching page {} at offset {}", page + 1, currentOffset);

            JolpicaResponse response = executor.execute(url);
            MRData data = response.mrData();
            T pageResult = mapper.apply(data);

            result = result == null ? pageResult : merger.apply(result, pageResult);

            int total = data.totalAsInt();
            currentOffset += limit;
            if (currentOffset >= total) {
                break;
            }
        }

        return result;
    }
}
