package io.quarkiverse.quarkus.resend.test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.resend.Resend;

import io.quarkus.runtime.configuration.ConfigurationException;
import io.quarkus.test.QuarkusExtensionTest;

public class ResendMissingApiKeyLookupTest {

    @RegisterExtension
    static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest();

    @Inject
    Instance<Resend> resend;

    @Test
    void starts_without_api_key_and_fails_when_looked_up_client_is_used() {
        ConfigurationException exception = assertThrows(ConfigurationException.class, () -> resend.get().emails());
        assertTrue(exception.getMessage().contains("quarkus.resend.api-key"), exception.getMessage());
    }
}
