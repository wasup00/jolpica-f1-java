package com.jolpicaf1.exception;

public sealed class JolpicaException extends RuntimeException
    permits JolpicaApiException, JolpicaNetworkException,
            JolpicaParseException, JolpicaRateLimitException {

    public JolpicaException(String message) {
        super(message);
    }

    public JolpicaException(String message, Throwable cause) {
        super(message, cause);
    }
}
