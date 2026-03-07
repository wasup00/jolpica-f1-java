package com.jolpicaf1.client;

import com.jolpicaf1.JolpicaConfig;

public class UrlBuilder {

    private final String baseUrl;
    private String season;
    private String round;
    private String circuitId;
    private String constructorId;
    private String driverId;
    private String gridPosition;
    private String resultPosition;
    private String fastestRank;
    private String statusId;

    public UrlBuilder() {
        this(JolpicaConfig.DEFAULT_BASE_URL);
    }

    public UrlBuilder(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    public UrlBuilder season(String season) {
        this.season = season;
        return this;
    }

    public UrlBuilder season(int year) {
        this.season = String.valueOf(year);
        return this;
    }

    public UrlBuilder round(String round) {
        this.round = round;
        return this;
    }

    public UrlBuilder round(int round) {
        this.round = String.valueOf(round);
        return this;
    }

    public UrlBuilder circuit(String circuitId) {
        this.circuitId = circuitId;
        return this;
    }

    public UrlBuilder constructor(String constructorId) {
        this.constructorId = constructorId;
        return this;
    }

    public UrlBuilder driver(String driverId) {
        this.driverId = driverId;
        return this;
    }

    public UrlBuilder grid(int position) {
        this.gridPosition = String.valueOf(position);
        return this;
    }

    public UrlBuilder result(int position) {
        this.resultPosition = String.valueOf(position);
        return this;
    }

    public UrlBuilder fastest(int rank) {
        this.fastestRank = String.valueOf(rank);
        return this;
    }

    public UrlBuilder status(int statusId) {
        this.statusId = String.valueOf(statusId);
        return this;
    }

    public String build(String endpoint, Integer limit, Integer offset) {
        StringBuilder sb = new StringBuilder(baseUrl);

        if (season != null) {
            sb.append(season).append('/');
            if (round != null) {
                sb.append(round).append('/');
            }
        }

        // Filters in order: circuits → constructors → drivers → grid → results → fastest → status
        if (circuitId != null) {
            sb.append("circuits/").append(circuitId).append('/');
        }
        if (constructorId != null) {
            sb.append("constructors/").append(constructorId).append('/');
        }
        if (driverId != null) {
            sb.append("drivers/").append(driverId).append('/');
        }
        if (gridPosition != null) {
            sb.append("grid/").append(gridPosition).append('/');
        }
        if (resultPosition != null) {
            sb.append("results/").append(resultPosition).append('/');
        }
        if (fastestRank != null) {
            sb.append("fastest/").append(fastestRank).append('/');
        }
        if (statusId != null) {
            sb.append("status/").append(statusId).append('/');
        }

        sb.append(endpoint).append(".json");

        // Query parameters
        String separator = "?";
        if (limit != null) {
            sb.append(separator).append("limit=").append(limit);
            separator = "&";
        }
        if (offset != null) {
            sb.append(separator).append("offset=").append(offset);
        }

        return sb.toString();
    }

    public UrlBuilder copy() {
        UrlBuilder copy = new UrlBuilder(baseUrl);
        copy.season = this.season;
        copy.round = this.round;
        copy.circuitId = this.circuitId;
        copy.constructorId = this.constructorId;
        copy.driverId = this.driverId;
        copy.gridPosition = this.gridPosition;
        copy.resultPosition = this.resultPosition;
        copy.fastestRank = this.fastestRank;
        copy.statusId = this.statusId;
        return copy;
    }
}
