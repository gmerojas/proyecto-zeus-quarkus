package org.acme.amazon.cart;

import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

@Provider
public class LoggingClientRequestFilter implements ClientRequestFilter {

    @Override
    public void filter(ClientRequestContext requestContext) throws IOException {
        System.out.println("[CLIENT] URL: " + requestContext.getUri());
        System.out.println("[CLIENT] Method: " + requestContext.getMethod());
    }
}