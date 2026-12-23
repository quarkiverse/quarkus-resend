package io.quarkiverse.quarkus.resend.it;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class ResendResourceTest {

    @Test
    public void sends_email_through_configured_client() {
        given()
                .queryParam("to", "delivered@resend.dev")
                .when().post("/resend/emails")
                .then()
                .statusCode(200)
                .body(is("fake-email-id"));
    }
}
