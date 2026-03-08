package com.jolpicaf1.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.jolpicaf1.JolpicaConfig;
import com.jolpicaf1.exception.JolpicaApiException;
import com.jolpicaf1.exception.JolpicaNetworkException;
import com.jolpicaf1.exception.JolpicaParseException;
import com.jolpicaf1.model.JolpicaResponse;
import com.jolpicaf1.ratelimit.JolpicaRateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class RequestExecutor {

    private static final Logger log = LoggerFactory.getLogger(RequestExecutor.class);

    private final HttpClient httpClient;
    private final JolpicaRateLimiter rateLimiter;
    private final ObjectMapper objectMapper;
    private final String userAgent;

    public RequestExecutor(HttpClient httpClient, JolpicaRateLimiter rateLimiter, String userAgent) {
        this.httpClient = httpClient;
        this.rateLimiter = rateLimiter;
        this.userAgent = userAgent;
        this.objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public JolpicaResponse execute(String url) {
        if (rateLimiter != null) {
            rateLimiter.acquire();
        }
        return executeWithRetry(url, 0);
    }

    public CompletableFuture<JolpicaResponse> executeAsync(String url) {
        CompletableFuture<Void> rateLimitFuture = rateLimiter != null
            ? rateLimiter.acquireAsync()
            : CompletableFuture.completedFuture(null);

        return rateLimitFuture.thenCompose(ignored -> executeAsyncWithRetry(url, 0));
    }

    private JolpicaResponse executeWithRetry(String url, int attempt) {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("User-Agent", userAgent)
            .header("Accept", "application/json")
            .GET()
            .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            if (attempt < JolpicaConfig.MAX_RETRY_NETWORK) {
                log.warn("Network error (attempt {}), retrying: {}", attempt + 1, e.getMessage());
                sleep(1000L * (1 << attempt));
                return executeWithRetry(url, attempt + 1);
            }
            throw new JolpicaNetworkException("Network error after retries: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new JolpicaNetworkException("Request interrupted", e);
        }

        int statusCode = response.statusCode();

        if (statusCode == 429) {
            if (attempt < JolpicaConfig.MAX_RETRY_429) {
                long backoff = parseRetryAfter(response, 2000L * (1 << attempt));
                log.warn("Rate limited (429), retry after {}ms (attempt {})", backoff, attempt + 1);
                sleep(backoff);
                return executeWithRetry(url, attempt + 1);
            }
            throw new JolpicaApiException(429, response.body());
        }

        if (statusCode >= 500) {
            if (attempt < JolpicaConfig.MAX_RETRY_5XX) {
                long backoff = 1000L * (1 << attempt);
                log.warn("Server error {} (attempt {}), retrying after {}ms", statusCode, attempt + 1, backoff);
                sleep(backoff);
                return executeWithRetry(url, attempt + 1);
            }
            throw new JolpicaApiException(statusCode, response.body());
        }

        if (statusCode >= 400) {
            throw new JolpicaApiException(statusCode, response.body());
        }

        return parseResponse(response.body());
    }

    private CompletableFuture<JolpicaResponse> executeAsyncWithRetry(String url, int attempt) {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("User-Agent", userAgent)
            .header("Accept", "application/json")
            .GET()
            .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
            .thenCompose(response -> {
                int statusCode = response.statusCode();

                if (statusCode == 429 && attempt < JolpicaConfig.MAX_RETRY_429) {
                    long backoff = parseRetryAfter(response, 2000L * (1 << attempt));
                    log.warn("Rate limited (429), async retry after {}ms (attempt {})", backoff, attempt + 1);
                    return delayThen(backoff, () -> executeAsyncWithRetry(url, attempt + 1));
                }

                if (statusCode >= 500 && attempt < JolpicaConfig.MAX_RETRY_5XX) {
                    long backoff = 1000L * (1 << attempt);
                    log.warn("Server error {} (attempt {}), async retrying after {}ms", statusCode, attempt + 1, backoff);
                    return delayThen(backoff, () -> executeAsyncWithRetry(url, attempt + 1));
                }

                if (statusCode == 429 || statusCode >= 400) {
                    return CompletableFuture.<JolpicaResponse>failedFuture(
                        new JolpicaApiException(statusCode, response.body()));
                }

                try {
                    return CompletableFuture.completedFuture(parseResponse(response.body()));
                } catch (Exception e) {
                    return CompletableFuture.failedFuture(e);
                }
            })
            .exceptionallyCompose(ex -> {
                if (ex.getCause() instanceof IOException && attempt < JolpicaConfig.MAX_RETRY_NETWORK) {
                    log.warn("Async network error (attempt {}), retrying", attempt + 1);
                    return delayThen(1000L * (1 << attempt), () -> executeAsyncWithRetry(url, attempt + 1));
                }
                if (ex instanceof IOException && attempt < JolpicaConfig.MAX_RETRY_NETWORK) {
                    return delayThen(1000L * (1 << attempt), () -> executeAsyncWithRetry(url, attempt + 1));
                }
                return CompletableFuture.failedFuture(ex instanceof JolpicaApiException ? ex :
                    ex.getCause() instanceof JolpicaApiException ? ex.getCause() :
                    new JolpicaNetworkException("Network error: " + ex.getMessage(), ex));
            });
    }

    private JolpicaResponse parseResponse(String body) {
        try {
            return objectMapper.readValue(body, JolpicaResponse.class);
        } catch (Exception e) {
            throw new JolpicaParseException("Failed to parse API response: " + e.getMessage(), e);
        }
    }

    private long parseRetryAfter(HttpResponse<?> response, long defaultMs) {
        return response.headers().firstValue("Retry-After")
            .map(v -> {
                try {
                    return Long.parseLong(v) * 1000;
                } catch (NumberFormatException e) {
                    return defaultMs;
                }
            })
            .orElse(defaultMs);
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new JolpicaNetworkException("Interrupted during retry backoff", e);
        }
    }

    private <T> CompletableFuture<T> delayThen(long ms, java.util.function.Supplier<CompletableFuture<T>> action) {
        return CompletableFuture.runAsync(() -> sleep(ms))
            .thenCompose(ignored -> action.get());
    }

    public ObjectMapper objectMapper() {
        return objectMapper;
    }
}
