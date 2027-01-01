package io.quarkiverse.quarkus.resend.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.resend.Resend;
import com.resend.services.emails.model.CreateEmailOptions;
import com.sun.net.httpserver.HttpServer;

import io.quarkus.test.QuarkusExtensionTest;

public class ResendNamedProxyTest {

    @RegisterExtension
    static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest()
            .withApplicationRoot(jar -> {
            })
            .overrideConfigKey("quarkus.resend.api-key", "re_test")
            .overrideConfigKey("quarkus.resend.base-url", "http://resend.invalid")
            .overrideConfigKey("quarkus.resend.proxy-configuration-name", "my-proxy")
            .overrideConfigKey("quarkus.proxy.my-proxy.host", "localhost")
            .overrideConfigKey("quarkus.proxy.my-proxy.port", "18090");

    @Inject
    Resend resend;

    @Test
    void sends_through_the_named_proxy() throws Exception {
        AtomicReference<String> requested = new AtomicReference<>();
        HttpServer proxy = HttpServer.create(new InetSocketAddress("localhost", 18090), 0);
        proxy.createContext("/", exchange -> {
            requested.set(exchange.getRequestURI().toString());
            byte[] body = "{\"id\":\"123\"}".getBytes();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        proxy.start();

        try {
            resend.emails().send(CreateEmailOptions.builder()
                    .from("a@example.com")
                    .to("b@example.com")
                    .subject("hi")
                    .text("hi")
                    .build());

            assertEquals("http://resend.invalid/emails", requested.get());
        } finally {
            proxy.stop(0);
        }
    }
}