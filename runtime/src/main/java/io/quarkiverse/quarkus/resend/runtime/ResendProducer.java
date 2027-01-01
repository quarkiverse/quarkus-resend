package io.quarkiverse.quarkus.resend.runtime;

import static io.quarkiverse.quarkus.resend.runtime.ResendApiKey.require;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.List;
import java.util.regex.Pattern;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Singleton;

import com.resend.Resend;
import com.resend.core.net.impl.HttpClient;

import io.quarkus.proxy.ProxyConfiguration;
import io.quarkus.proxy.ProxyConfigurationRegistry;
import io.quarkus.runtime.StartupEvent;
import okhttp3.Credentials;
import okhttp3.OkHttpClient;

@Singleton
public class ResendProducer {

    // fail at startup if the proxy name is unknown
    void validateProxy(@Observes StartupEvent event, ResendConfig config, ProxyConfigurationRegistry registry) {
        registry.get(config.proxyConfigurationName());
    }

    @Produces
    @ApplicationScoped
    @Reserve
    @Priority(0)
    Resend resend(ResendConfig config, ProxyConfigurationRegistry registry) {
        Resend.Builder builder = Resend.builder().apiKey(require(config));
        // "none" comes back as a configuration whose host is "none"
        var proxy = registry.get(config.proxyConfigurationName())
                .filter(p -> !"none".equals(p.host()));

        if (proxy.isPresent()) {
            // The SDK rejects baseUrl and timeouts together with a custom client
            builder.httpClient(new HttpClient(
                    proxiedClient(config, proxy.get()),
                    config.baseUrl().orElse("https://api.resend.com"),
                    config.maxRetries().orElse(0)));
        } else {
            config.baseUrl().ifPresent(builder::baseUrl);
            config.connectTimeout().ifPresent(builder::connectTimeout);
            config.readTimeout().ifPresent(builder::readTimeout);
            config.writeTimeout().ifPresent(builder::writeTimeout);
            config.callTimeout().ifPresent(builder::callTimeout);
            config.maxRetries().ifPresent(builder::maxRetries);
        }
        return builder.build();
    }

    private static OkHttpClient proxiedClient(ResendConfig config, ProxyConfiguration proxy) {
        OkHttpClient.Builder client = new OkHttpClient.Builder();

        Proxy.Type type = proxy.type().name().startsWith("SOCKS") ? Proxy.Type.SOCKS : Proxy.Type.HTTP;
        Proxy target = new Proxy(type, InetSocketAddress.createUnresolved(proxy.host(), proxy.port()));
        List<String> nonProxyHosts = proxy.nonProxyHosts().orElse(List.of());

        client.proxySelector(new ProxySelector() {
            @Override
            public List<Proxy> select(URI uri) {
                boolean direct = nonProxyHosts.stream().anyMatch(p -> matches(uri.getHost(), p));
                return List.of(direct ? Proxy.NO_PROXY : target);
            }

            @Override
            public void connectFailed(URI uri, SocketAddress address, IOException e) {
            }
        });

        if (proxy.username().isPresent() && proxy.password().isPresent()) {
            String credentials = Credentials.basic(proxy.username().get(), proxy.password().get());
            client.proxyAuthenticator((route, response) -> response.request().header("Proxy-Authorization") != null
                    ? null // already tried, don't loop
                    : response.request().newBuilder()
                            .header("Proxy-Authorization", credentials)
                            .build());
        }

        proxy.proxyConnectTimeout().ifPresent(client::connectTimeout);
        config.connectTimeout().ifPresent(client::connectTimeout);
        config.readTimeout().ifPresent(client::readTimeout);
        config.writeTimeout().ifPresent(client::writeTimeout);
        config.callTimeout().ifPresent(client::callTimeout);
        return client.build();
    }

    private static boolean matches(String host, String pattern) {
        String regex = Pattern.quote(pattern).replace("*", "\\E.*\\Q");
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(host).matches();
    }
}
