package com.jolpicaf1;

import com.jolpicaf1.client.RequestExecutor;
import com.jolpicaf1.ratelimit.JolpicaRateLimiter;

import java.net.http.HttpClient;

/**
 * Builder for configuring and creating {@link JolpicaF1Client} instances.
 */
public class JolpicaF1ClientBuilder {

    private String baseUrl = JolpicaConfig.DEFAULT_BASE_URL;
    private HttpClient httpClient;
    private JolpicaRateLimiter rateLimiter;
    private boolean noRateLimiting = false;
    private String userAgent = JolpicaConfig.DEFAULT_USER_AGENT;

    JolpicaF1ClientBuilder() {
    }

    public JolpicaF1ClientBuilder baseUrl(String url) {
        this.baseUrl = url;
        return this;
    }

    public JolpicaF1ClientBuilder httpClient(HttpClient client) {
        this.httpClient = client;
        return this;
    }

    public JolpicaF1ClientBuilder rateLimiter(JolpicaRateLimiter limiter) {
        this.rateLimiter = limiter;
        return this;
    }

    public JolpicaF1ClientBuilder noRateLimiting() {
        this.noRateLimiting = true;
        return this;
    }

    public JolpicaF1ClientBuilder userAgent(String agent) {
        this.userAgent = agent;
        return this;
    }

    public JolpicaF1Client build() {
        HttpClient client = httpClient != null ? httpClient : HttpClient.newHttpClient();
        JolpicaRateLimiter limiter = noRateLimiting ? null
            : (rateLimiter != null ? rateLimiter : new JolpicaRateLimiter());
        RequestExecutor executor = new RequestExecutor(client, limiter, userAgent);
        return new JolpicaF1Client(baseUrl, executor);
    }
}
