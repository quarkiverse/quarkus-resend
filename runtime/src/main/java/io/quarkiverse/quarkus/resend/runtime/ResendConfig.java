package io.quarkiverse.quarkus.resend.runtime;

import java.time.Duration;
import java.util.Optional;
import java.util.OptionalInt;

import io.quarkus.runtime.annotations.ConfigPhase;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "quarkus.resend")
@ConfigRoot(phase = ConfigPhase.RUN_TIME)
public interface ResendConfig {

    /**
     * The Resend API key used to authenticate requests.
     * <p>
     * Required when the {@code Resend} client is used.
     */
    Optional<String> apiKey();

    /**
     * The base URL of the Resend API.
     * <p>
     * Defaults to the SDK default, {@code https://api.resend.com}.
     */
    Optional<String> baseUrl();

    /**
     * The name of the proxy configuration to use, from the Quarkus proxy registry.
     * <p>
     * If not set, the default proxy is used, if one is configured.
     * Set to {@code none} to disable the proxy.
     */
    Optional<String> proxyConfigurationName();

    /**
     * The timeout for establishing a connection to the Resend API.
     */
    Optional<Duration> connectTimeout();

    /**
     * The timeout for reading data from the Resend API.
     */
    Optional<Duration> readTimeout();

    /**
     * The timeout for writing data to the Resend API.
     */
    Optional<Duration> writeTimeout();

    /**
     * The timeout for each attempt of a call to the Resend API.
     */
    Optional<Duration> callTimeout();

    /**
     * The maximum number of times a failed request is retried.
     * <p>
     * Without an idempotency key, {@code POST} requests (such as sending an email) are only retried on HTTP 429.
     */
    OptionalInt maxRetries();
}
