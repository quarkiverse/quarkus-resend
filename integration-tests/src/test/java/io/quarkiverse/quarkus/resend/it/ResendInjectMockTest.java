package io.quarkiverse.quarkus.resend.it;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.resend.Resend;
import com.resend.services.emails.Emails;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class ResendInjectMockTest {

    @InjectMock
    Resend resend;

    @Test
    public void uses_mocked_client() throws Exception {
        Emails emails = mock(Emails.class);
        when(resend.emails()).thenReturn(emails);
        when(emails.send(any(CreateEmailOptions.class))).thenReturn(new CreateEmailResponse("mocked-email-id"));

        given()
                .queryParam("to", "someone@example.com")
                .when().post("/resend/emails")
                .then()
                .statusCode(200)
                .body(is("mocked-email-id"));
    }
}
