package com.jolpicaf1;

/**
 * Configuration constants for the Jolpica F1 SDK.
 */
public final class JolpicaConfig {

    public static final String DEFAULT_BASE_URL = "https://api.jolpi.ca/ergast/f1/";
    public static final String DEFAULT_USER_AGENT = "jolpica-f1-java/1.0.0";
    public static final int DEFAULT_LIMIT = 30;
    public static final int MAX_LIMIT = 1000;
    public static final int BURST_REQUESTS_PER_SECOND = 4;
    public static final int SUSTAINED_REQUESTS_PER_HOUR = 500;
    public static final int MAX_RETRY_429 = 3;
    public static final int MAX_RETRY_5XX = 2;
    public static final int MAX_RETRY_NETWORK = 2;

    private JolpicaConfig() {
    }
}
