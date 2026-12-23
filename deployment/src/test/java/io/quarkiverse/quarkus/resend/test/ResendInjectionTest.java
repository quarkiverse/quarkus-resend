package io.quarkiverse.quarkus.resend.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.resend.Resend;
import com.resend.core.net.impl.HttpClient;

import io.quarkus.test.QuarkusExtensionTest;

public class ResendInjectionTest {

    @RegisterExtension
    static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest()
            .overrideConfigKey("quarkus.resend.api-key", "re_test");

    @Inject
    Resend resend;

    @Test
    void injects_client_with_sdk_defaults() {
        assertNotNull(resend);

        HttpClient httpClient = (HttpClient) resend.emails().getHttpClient();
        HttpClient sdkDefault = HttpClient.getDefault();
        assertEquals("https://api.resend.com", httpClient.getBaseUrl());
        assertEquals(sdkDefault.getMaxRetries(), httpClient.getMaxRetries());
        assertEquals(sdkDefault.getOkHttpClient().connectTimeoutMillis(),
                httpClient.getOkHttpClient().connectTimeoutMillis());
        assertEquals(sdkDefault.getOkHttpClient().readTimeoutMillis(),
                httpClient.getOkHttpClient().readTimeoutMillis());
        assertEquals(sdkDefault.getOkHttpClient().writeTimeoutMillis(),
                httpClient.getOkHttpClient().writeTimeoutMillis());
        assertEquals(sdkDefault.getOkHttpClient().callTimeoutMillis(),
                httpClient.getOkHttpClient().callTimeoutMillis());
    }
}
