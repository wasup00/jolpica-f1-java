package com.jolpicaf1;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.client.UrlBuilder;
import com.jolpicaf1.request.*;

/**
 * Main entry point for the Jolpica F1 API SDK.
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * try (JolpicaF1Client client = JolpicaF1Client.create()) {
 *     var drivers = client.drivers().season(2024).fetch();
 *     drivers.drivers().forEach(d ->
 *         System.out.println(d.givenName() + " " + d.familyName()));
 * }
 * }</pre>
 */
public class JolpicaF1Client implements AutoCloseable {

    private final String baseUrl;
    private final RequestExecutor executor;

    JolpicaF1Client(String baseUrl, RequestExecutor executor) {
        this.baseUrl = baseUrl;
        this.executor = executor;
    }

    public static JolpicaF1Client create() {
        return builder().build();
    }

    public static JolpicaF1ClientBuilder builder() {
        return new JolpicaF1ClientBuilder();
    }

    public DriversRequest drivers() {
        return new DriversRequest(executor, new UrlBuilder(baseUrl));
    }

    public ConstructorsRequest constructors() {
        return new ConstructorsRequest(executor, new UrlBuilder(baseUrl));
    }

    public CircuitsRequest circuits() {
        return new CircuitsRequest(executor, new UrlBuilder(baseUrl));
    }

    public RacesRequest races() {
        return new RacesRequest(executor, new UrlBuilder(baseUrl));
    }

    public ResultsRequest results() {
        return new ResultsRequest(executor, new UrlBuilder(baseUrl));
    }

    public QualifyingRequest qualifying() {
        return new QualifyingRequest(executor, new UrlBuilder(baseUrl));
    }

    public SprintRequest sprint() {
        return new SprintRequest(executor, new UrlBuilder(baseUrl));
    }

    public LapsRequest laps() {
        return new LapsRequest(executor, new UrlBuilder(baseUrl));
    }

    public PitStopsRequest pitStops() {
        return new PitStopsRequest(executor, new UrlBuilder(baseUrl));
    }

    public DriverStandingsRequest driverStandings() {
        return new DriverStandingsRequest(executor, new UrlBuilder(baseUrl));
    }

    public ConstructorStandingsRequest constructorStandings() {
        return new ConstructorStandingsRequest(executor, new UrlBuilder(baseUrl));
    }

    public SeasonsRequest seasons() {
        return new SeasonsRequest(executor, new UrlBuilder(baseUrl));
    }

    public StatusRequest status() {
        return new StatusRequest(executor, new UrlBuilder(baseUrl));
    }

    @Override
    public void close() {
    }
}
