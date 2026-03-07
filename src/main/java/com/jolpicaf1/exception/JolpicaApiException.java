package com.jolpicaf1.exception;

public final class JolpicaApiException extends JolpicaException {

    private final int statusCode;
    private final String responseBody;

    public JolpicaApiException(int statusCode, String responseBody) {
        super("HTTP " + statusCode + ": " + responseBody);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int statusCode() {
        return statusCode;
    }

    public String responseBody() {
        return responseBody;
    }
}
