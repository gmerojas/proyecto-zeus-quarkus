package org.acme.amazon.jwt;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.ArrayList;
import java.util.List;

@Path("/auth")
@ApplicationScoped
public class AmazonJwtResource {

    @Inject
    AmazonJwtService service;

    @GET
    @Path("/jwt")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getJwt(){
        List<String> roleList = new ArrayList<>();
        roleList.add("admin");
        roleList.add("writer");
        roleList.add("user");
        String jwt = service.generateJwt(roleList);
        JwtResponse response = new JwtResponse(jwt);
        return Response.ok(response).build();
    }
}
