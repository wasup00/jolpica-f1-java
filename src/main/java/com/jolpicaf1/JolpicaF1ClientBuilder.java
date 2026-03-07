package com.jolpicaf1;

/**
 * Builder for configuring and creating {@link JolpicaF1Client} instances.
 */
public class JolpicaF1ClientBuilder {

    JolpicaF1ClientBuilder() {
    }

    public JolpicaF1Client build() {
        return new JolpicaF1Client();
    }
}
