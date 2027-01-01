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

public class ResendNoneProxyTest {

    @RegisterExtension
    static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest()
            .withApplicationRoot(jar -> {
            })
            .overrideConfigKey("quarkus.resend.api-key", "re_test")
            .overrideConfigKey("quarkus.resend.base-url", "http://localhost:18091")
            .overrideConfigKey("quarkus.resend.proxy-configuration-name", "none")
            .overrideConfigKey("quarkus.proxy.host", "localhost")
            .overrideConfigKey("quarkus.proxy.port", "1");

    @Inject
    Resend resend;

    @Test
    void ignores_the_default_proxy() throws Exception {
        AtomicReference<String> requested = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 18091), 0);
        server.createContext("/", exchange -> {
            requested.set(exchange.getRequestURI().toString());
            byte[] body = "{\"id\":\"123\"}".getBytes();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();

        try {
            resend.emails().send(CreateEmailOptions.builder()
                    .from("a@example.com")
                    .to("b@example.com")
                    .subject("hi")
                    .text("hi")
                    .build());

            // a direct request has only the path, a proxied one has the full URL
            assertEquals("/emails", requested.get());
        } finally {
            server.stop(0);
        }
    }
}