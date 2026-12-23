package io.quarkiverse.quarkus.resend.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.resend.Resend;
import com.resend.core.net.impl.HttpClient;

import io.quarkus.test.QuarkusExtensionTest;

public class ResendCustomBeanTest {

    @RegisterExtension
    static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest()
            .withApplicationRoot(jar -> jar.addClasses(CustomClient.class));

    @Inject
    Resend resend;

    @Test
    void uses_application_bean_without_api_key() {
        HttpClient httpClient = (HttpClient) resend.emails().getHttpClient();
        assertEquals("http://custom", httpClient.getBaseUrl());
    }

    public static class CustomClient {

        @Produces
        @ApplicationScoped
        Resend custom() {
            return Resend.builder().apiKey("re_custom").baseUrl("http://custom").build();
        }
    }
}
