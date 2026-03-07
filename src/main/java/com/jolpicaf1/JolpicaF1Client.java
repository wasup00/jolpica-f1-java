package com.jolpicaf1;

/**
 * Main entry point for the Jolpica F1 API SDK.
 */
public class JolpicaF1Client implements AutoCloseable {

    JolpicaF1Client() {
    }

    public static JolpicaF1Client create() {
        return builder().build();
    }

    public static JolpicaF1ClientBuilder builder() {
        return new JolpicaF1ClientBuilder();
    }

    @Override
    public void close() {
    }
}
