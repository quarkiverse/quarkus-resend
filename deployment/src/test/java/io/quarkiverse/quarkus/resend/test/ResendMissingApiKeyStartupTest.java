package io.quarkiverse.quarkus.resend.test;

import static org.junit.jupiter.api.Assertions.fail;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.resend.Resend;

import io.quarkus.runtime.configuration.ConfigurationException;
import io.quarkus.test.QuarkusExtensionTest;

public class ResendMissingApiKeyStartupTest {

    @RegisterExtension
    static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest()
            .withApplicationRoot(jar -> jar.addClasses(Mailer.class))
            .assertException(ResendMissingApiKeyStartupTest::assertMissingApiKey);

    @Test
    void fails_at_startup_when_client_is_injected_without_api_key() {
        fail("The application should not start without quarkus.resend.api-key");
    }

    private static void assertMissingApiKey(Throwable throwable) {
        for (Throwable cause = throwable; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConfigurationException && cause.getMessage().contains("quarkus.resend.api-key")) {
                return;
            }
        }
        throw new AssertionError("Expected a ConfigurationException about quarkus.resend.api-key", throwable);
    }

    @ApplicationScoped
    static class Mailer {

        @Inject
        Resend resend;
    }
}
