package io.quarkiverse.quarkus.resend.test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusExtensionTest;

public class ResendUnknownProxyTest {

    @RegisterExtension
    static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest()
            .withApplicationRoot(jar -> {
            })
            .overrideConfigKey("quarkus.resend.api-key", "re_test")
            .overrideConfigKey("quarkus.resend.proxy-configuration-name", "missing-proxy")
            .assertException(t -> {
                StringBuilder messages = new StringBuilder();
                for (Throwable c = t; c != null; c = c.getCause()) {
                    messages.append(c.getMessage()).append('\n');
                }
                assertTrue(messages.toString().contains("missing-proxy"), messages.toString());
            });

    @Test
    void fails_at_startup() {
        fail("The application should not start with an unknown proxy name");
    }
}