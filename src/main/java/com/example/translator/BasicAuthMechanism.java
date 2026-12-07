package com.example.translator;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class BasicAuthMechanism implements ContainerRequestFilter {

    private static final String REALM = "DarijaTranslator";
    private static final String EXPECTED_USER = "student";
    private static final String EXPECTED_PASS = "darija123";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            return;
        }

        String authHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            abortUnauthorized(requestContext, "Missing or invalid Basic Authorization header");
            return;
        }

        String base64Credentials = authHeader.substring("Basic ".length()).trim();
        String decodedCredentials;
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);
            decodedCredentials = new String(decodedBytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            abortUnauthorized(requestContext, "Malformed Base64 credentials");
            return;
        }

        int colonIndex = decodedCredentials.indexOf(':');
        if (colonIndex < 0) {
            abortUnauthorized(requestContext, "Invalid credentials format");
            return;
        }

        String username = decodedCredentials.substring(0, colonIndex);
        String password = decodedCredentials.substring(colonIndex + 1);

        if (!EXPECTED_USER.equals(username) || !EXPECTED_PASS.equals(password)) {
            abortUnauthorized(requestContext, "Invalid username or password");
        }
    }

    private void abortUnauthorized(ContainerRequestContext requestContext, String message) {
        String safeMessage = message.replace("\"", "\\\"");
        Response response = Response.status(Response.Status.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"" + REALM + "\"")
                .type(MediaType.APPLICATION_JSON)
                .entity("{\"error\":\"" + safeMessage + "\"}")
                .build();
        requestContext.abortWith(response);
    }
}