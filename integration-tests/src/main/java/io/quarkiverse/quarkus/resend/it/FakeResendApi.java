package io.quarkiverse.quarkus.resend.it;

import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Stands in for the Resend API so the integration tests don't reach the real service.
 */
@Path("/fake-resend")
public class FakeResendApi {

    @POST
    @Path("/emails")
    @Produces(MediaType.APPLICATION_JSON)
    public Response sendEmail(@HeaderParam("Authorization") String authorization, String body) {
        if (!"Bearer re_integration_test".equals(authorization)) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("""
                            {"statusCode": 401, "name": "validation_error", "message": "API key is invalid"}
                            """)
                    .build();
        }
        if (!body.contains("""
                "to":["delivered@resend.dev"]""")) {
            return Response.status(422)
                    .entity("""
                            {"statusCode": 422, "name": "validation_error", "message": "Unexpected recipient"}
                            """)
                    .build();
        }
        return Response.ok("""
                {"id": "fake-email-id"}
                """).build();
    }
}
