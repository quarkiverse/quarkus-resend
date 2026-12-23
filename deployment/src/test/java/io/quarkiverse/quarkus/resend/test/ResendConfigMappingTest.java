package io.quarkiverse.quarkus.resend.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.resend.Resend;
import com.resend.core.net.impl.HttpClient;
import com.resend.core.service.BaseService;

import io.quarkus.test.QuarkusExtensionTest;

public class ResendConfigMappingTest {

    @RegisterExtension
    static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest()
            .overrideConfigKey("quarkus.resend.api-key", "re_mapped")
            .overrideConfigKey("quarkus.resend.base-url", "http://localhost:9999")
            .overrideConfigKey("quarkus.resend.connect-timeout", "1s")
            .overrideConfigKey("quarkus.resend.read-timeout", "2s")
            .overrideConfigKey("quarkus.resend.write-timeout", "3s")
            .overrideConfigKey("quarkus.resend.call-timeout", "4s")
            .overrideConfigKey("quarkus.resend.max-retries", "5");

    @Inject
    Resend resend;

    @Test
    void maps_properties_to_sdk_builder() throws Exception {
        BaseService emails = resend.emails();
        HttpClient httpClient = (HttpClient) emails.getHttpClient();

        assertEquals("re_mapped", apiKey(emails));
        assertEquals("http://localhost:9999", httpClient.getBaseUrl());
        assertEquals(1000, httpClient.getOkHttpClient().connectTimeoutMillis());
        assertEquals(2000, httpClient.getOkHttpClient().readTimeoutMillis());
        assertEquals(3000, httpClient.getOkHttpClient().writeTimeoutMillis());
        assertEquals(4000, httpClient.getOkHttpClient().callTimeoutMillis());
        assertEquals(5, httpClient.getMaxRetries());
    }

    private static String apiKey(BaseService service) throws ReflectiveOperationException {
        Field field = BaseService.class.getDeclaredField("apiKey");
        field.setAccessible(true);
        return (String) field.get(service);
    }
}
