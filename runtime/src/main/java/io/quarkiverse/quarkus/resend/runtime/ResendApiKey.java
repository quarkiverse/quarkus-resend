package io.quarkiverse.quarkus.resend.runtime;

import static java.util.function.Predicate.not;

import io.quarkus.runtime.configuration.ConfigurationException;

public final class ResendApiKey {

    private ResendApiKey() {
    }

    public static String require(ResendConfig config) {
        return config.apiKey()
                .filter(not(String::isBlank))
                .orElseThrow(() -> new ConfigurationException(
                        "The Resend API key is not configured. Set the quarkus.resend.api-key property."));
    }
}
