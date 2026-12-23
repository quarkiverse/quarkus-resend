package io.quarkiverse.quarkus.resend.deployment;

import static io.quarkiverse.quarkus.resend.runtime.ResendApiKey.require;

import org.jboss.jandex.DotName;

import com.resend.Resend;

import io.quarkiverse.quarkus.resend.runtime.ResendConfig;
import io.quarkiverse.quarkus.resend.runtime.ResendProducer;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.deployment.BeanDiscoveryFinishedBuildItem;
import io.quarkus.arc.deployment.UnremovableBeanBuildItem;
import io.quarkus.core.Phase;
import io.quarkus.core.deployment.service.ServiceRegistrar;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.builditem.nativeimage.RuntimeInitializedClassBuildItem;

class ResendProcessor {

    private static final String FEATURE = "resend";
    private static final DotName RESEND = DotName.createSimple(Resend.class);
    private static final DotName RESEND_PRODUCER = DotName.createSimple(ResendProducer.class);
    private static final String API_KEY_VALIDATION = "io.quarkiverse.resend.api-key-validation";

    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    AdditionalBeanBuildItem producer() {
        return AdditionalBeanBuildItem.unremovableOf(ResendProducer.class);
    }

    // The holder builds the SDK's default OkHttpClient in a static initializer, and its SSL socket factory can't live in the image heap.
    @BuildStep
    RuntimeInitializedClassBuildItem runtimeInitializedDefaultHttpClient() {
        return new RuntimeInitializedClassBuildItem("com.resend.core.net.impl.HttpClient$DefaultHolder");
    }

    @BuildStep
    UnremovableBeanBuildItem unremovableClient() {
        return UnremovableBeanBuildItem.beanTypes(Resend.class);
    }

    @BuildStep
    void validateApiKeyAtStartup(BeanDiscoveryFinishedBuildItem beanDiscovery, ServiceRegistrar services) {
        boolean clientInjected = beanDiscovery.getInjectionPoints().stream()
                .anyMatch(ip -> !ip.isProgrammaticLookup() && ip.getRequiredType().name().equals(RESEND));

        boolean applicationProvidesClient = beanDiscovery.beanStream().withBeanType(RESEND)
                .stream()
                .anyMatch(bean -> !bean.isProducerMethod()
                        || !bean.getDeclaringBean().getBeanClass().equals(RESEND_PRODUCER));

        if (clientInjected && !applicationProvidesClient) {
            services.forService(API_KEY_VALIDATION)
                    .atPhase(Phase.CONFIG)
                    .require(ResendConfig.class)
                    .onStart((context, config) -> require(config));
        }
    }
}
