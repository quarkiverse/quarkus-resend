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

public class ResendProxyCredentialsTest {

    @RegisterExtension
    static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest()
            .withApplicationRoot(jar -> {
            })
            .overrideConfigKey("quarkus.resend.api-key", "re_test")
            .overrideConfigKey("quarkus.resend.base-url", "http://resend.invalid")
            .overrideConfigKey("quarkus.proxy.host", "localhost")
            .overrideConfigKey("quarkus.proxy.port", "18092")
            .overrideConfigKey("quarkus.proxy.username", "user")
            .overrideConfigKey("quarkus.proxy.password", "secret");

    @Inject
    Resend resend;

    @Test
    void sends_proxy_credentials() throws Exception {
        AtomicReference<String> authorization = new AtomicReference<>();
        HttpServer proxy = HttpServer.create(new InetSocketAddress("localhost", 18092), 0);
        proxy.createContext("/", exchange -> {
            String header = exchange.getRequestHeaders().getFirst("Proxy-Authorization");
            if (header == null) {
                // ask the client to log in
                exchange.getResponseHeaders().add("Proxy-Authenticate", "Basic realm=\"proxy\"");
                exchange.sendResponseHeaders(407, -1);
            } else {
                authorization.set(header);
                byte[] body = "{\"id\":\"123\"}".getBytes();
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            }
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

            // "user:secret" in Base64
            assertEquals("Basic dXNlcjpzZWNyZXQ=", authorization.get());
        } finally {
            proxy.stop(0);
        }
    }
}