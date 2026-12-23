package io.quarkiverse.quarkus.resend.runtime;

import static io.quarkiverse.quarkus.resend.runtime.ResendApiKey.require;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Singleton;

import com.resend.Resend;

@Singleton
public class ResendProducer {

    @Produces
    @ApplicationScoped
    @Reserve
    @Priority(0)
    Resend resend(ResendConfig config) {
        Resend.Builder builder = Resend.builder().apiKey(require(config));
        config.baseUrl().ifPresent(builder::baseUrl);
        config.connectTimeout().ifPresent(builder::connectTimeout);
        config.readTimeout().ifPresent(builder::readTimeout);
        config.writeTimeout().ifPresent(builder::writeTimeout);
        config.callTimeout().ifPresent(builder::callTimeout);
        config.maxRetries().ifPresent(builder::maxRetries);
        return builder.build();
    }
}
