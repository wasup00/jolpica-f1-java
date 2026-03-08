package com.jolpicaf1.request;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.client.UrlBuilder;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public abstract class BaseRequestBuilder<T, SELF extends BaseRequestBuilder<T, SELF>> {

    protected final RequestExecutor executor;
    protected final UrlBuilder urlBuilder;
    protected Integer limit;
    protected Integer offset;

    protected BaseRequestBuilder(RequestExecutor executor, UrlBuilder urlBuilder) {
        this.executor = executor;
        this.urlBuilder = urlBuilder;
    }

    @SuppressWarnings("unchecked")
    protected SELF self() {
        return (SELF) this;
    }

    public SELF limit(int limit) {
        this.limit = limit;
        return self();
    }

    public SELF offset(int offset) {
        this.offset = offset;
        return self();
    }

    public SELF season(int year) {
        urlBuilder.season(year);
        return self();
    }

    public SELF season(String season) {
        urlBuilder.season(season);
        return self();
    }

    public SELF round(int round) {
        urlBuilder.round(round);
        return self();
    }

    public SELF round(String round) {
        urlBuilder.round(round);
        return self();
    }

    public SELF circuit(String circuitId) {
        urlBuilder.circuit(circuitId);
        return self();
    }

    public SELF constructor(String constructorId) {
        urlBuilder.constructor(constructorId);
        return self();
    }

    public SELF driver(String driverId) {
        urlBuilder.driver(driverId);
        return self();
    }

    public SELF grid(int position) {
        urlBuilder.grid(position);
        return self();
    }

    public SELF result(int position) {
        urlBuilder.result(position);
        return self();
    }

    public SELF fastest(int rank) {
        urlBuilder.fastest(rank);
        return self();
    }

    public SELF status(int statusId) {
        urlBuilder.status(statusId);
        return self();
    }

    protected abstract String endpoint();

    public abstract T fetch();

    public abstract CompletableFuture<T> fetchAsync();

    public abstract T fetchAll();

    public abstract Stream<?> stream();

    protected String buildUrl() {
        return urlBuilder.build(endpoint(), limit, offset);
    }

    protected String buildUrl(int overrideOffset) {
        return urlBuilder.build(endpoint(), limit, overrideOffset);
    }
}
