package org.acme.amazon.cart;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.wildfly.security.password.Password;
import org.wildfly.security.password.PasswordFactory;
import org.wildfly.security.password.WildFlyElytronPasswordProvider;
import org.wildfly.security.password.interfaces.BCryptPassword;
import org.wildfly.security.password.util.ModularCrypt;

import java.util.ArrayList;
import java.util.List;

@Path("/api/cart")
@ApplicationScoped
public class AmazonCartResource {

    List<AmazonItem> items = new ArrayList<>();

    @GET
    @PermitAll
    @Produces(MediaType.APPLICATION_JSON)
    public Response getItems() throws Exception {
        String passenc = BcryptUtil.bcryptHash("juan123");
        System.out.println("PasswordEnc: "+passenc);
        String pass = "juan123";
        System.out.println("Password: "+pass);
        if(!verifyBCryptPassword(passenc,pass)){
            System.out.println("Constraseña incorrecta");
        }
        System.out.println("Constraseña correcta");
        return Response.ok(items).build();
    }

    public boolean verifyBCryptPassword(String bCryptPasswordHash, String passwordToVerify) throws Exception {

        WildFlyElytronPasswordProvider provider = new WildFlyElytronPasswordProvider();

        // 1. Create a BCrypt Password Factory
        PasswordFactory passwordFactory = PasswordFactory.getInstance(BCryptPassword.ALGORITHM_BCRYPT, provider);

        // 2. Decode the hashed user password
        Password userPasswordDecoded = ModularCrypt.decode(bCryptPasswordHash);

        // 3. Translate the decoded user password object to one which is consumable by this factory.
        Password userPasswordRestored = passwordFactory.translate(userPasswordDecoded);

        // Verify existing user password you want to verify
        return passwordFactory.verify(userPasswordRestored, passwordToVerify.toCharArray());

    }

    @POST
    @RolesAllowed({"admin","writer"})
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addItem(AmazonItem item){
        items.add(item);
        return Response.ok(items).build();
    }

    @Path("{id}")
    @DELETE
    @RolesAllowed({"admin"})
    public Response deleteItem(@PathParam("id") Long id){
        items.stream().filter(item -> item.getId().equals(id))
                .findFirst()
                .ifPresent(item -> items.remove(item));
        return Response.noContent().build();
    }
}
