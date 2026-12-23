package io.quarkiverse.quarkus.resend.it;

import io.quarkus.test.junit.DisabledOnIntegrationTest;
import io.quarkus.test.junit.DisabledOnIntegrationTest.ArtifactType;
import io.quarkus.test.junit.QuarkusIntegrationTest;

@QuarkusIntegrationTest
@DisabledOnIntegrationTest(value = "Needs reflection for the SDK's Jackson models, see https://github.com/quarkiverse/quarkus-resend/issues/10", forArtifactTypes = ArtifactType.NATIVE_BINARY)
public class ResendResourceIT extends ResendResourceTest {
}
