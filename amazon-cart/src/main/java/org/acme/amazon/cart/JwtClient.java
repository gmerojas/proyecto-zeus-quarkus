package org.acme.amazon.cart;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/auth") // este es el path en el microservicio destino
@RegisterRestClient(configKey = "saludo-api")
@RegisterProvider(LoggingClientRequestFilter.class)
public interface JwtClient {

    @GET
    @Path("/jwt")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    JwtResponse jwt();
}
