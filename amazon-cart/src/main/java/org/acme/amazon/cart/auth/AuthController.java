package org.acme.amazon.cart.auth;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;
import io.vertx.core.json.JsonObject;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.amazon.cart.*;
import org.acme.amazon.cart.Error;
import org.apache.commons.codec.binary.Base32;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

@Path("/auth")
@ApplicationScoped
public class AuthController {

    @Inject
    @RestClient
    JwtClient client;

    @POST
    @Path("/login")
    @PermitAll
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response login(LoginRequest request){
        ApiResponse apiResponse;
        System.out.println("Llamada: LOGIN");
        if(!request.getUsername().equals("juan") || !request.getPassword().equals("juan")){
            Error error = new Error(2,"Credenciales invalidas");
            apiResponse = new ApiResponse("error","Login error",error);
            return Response.status(Response.Status.UNAUTHORIZED).entity(apiResponse).build();
            //return Response.ok().entity(apiResponse).build();
        }
        JwtResponse jwtResponse = client.jwt();

        JsonObject data = new JsonObject();
        data.put("token",jwtResponse.getToken());
        apiResponse = new ApiResponse("success","Login success",data);

        return Response.ok(apiResponse).build();
    }

    @POST
    @Path("/signin")
    @PermitAll
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response signin(LoginRequest request){
        ApiResponse apiResponse;
        System.out.println("Llamada: SIGN_IN");
        if(!request.getUsername().equals("juan") || !request.getPassword().equals("juan")){
            Error error = new Error(2,"Credenciales invalidas");
            apiResponse = new ApiResponse("error","Login error",error);
            return Response.status(Response.Status.UNAUTHORIZED).entity(apiResponse).build();
        }
        JwtResponse jwtResponse = client.jwt();

        SigninResponse response = new SigninResponse();
        User user = new User(122, "juan", "juan", "mercado", "juan@gmail.com", 34);
        response.setUser(user);
        response.setToken(jwtResponse.getToken());
        apiResponse = new ApiResponse("success","Login success",response);
        return Response.ok(apiResponse).build();
    }

    @GET
    @Path("/profile")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response profile(){
        System.out.println("Llamada: PROFILE");
        //ProfileResponse response = new ProfileResponse("Juan", "Del Olmo", "juan@gamil.com",23);
        SigninResponse response = new SigninResponse();
        User user = new User();
        user.setId(998);
        user.setName("Juan");
        user.setLastname("Del Olmo");
        user.setEmail("juan@gmail.com");
        user.setAge(23);
        response.setUser(user);
        return Response.ok(response).build();
    }

    @POST
    @Path("/user")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response getUser(UserRequest userRequest){
        System.out.println("Llamada: GET_USER");
        ApiResponse apiResponse;
        UserResponse response = new UserResponse(11, userRequest.getUsername(), "Juan", "Del Olmo", "juan@gamil.com",23);
        apiResponse = new ApiResponse("success","Login success",response);
        return Response.ok(apiResponse).build();
    }

    @POST
    @Path("/verify")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response verifyCode(TotpRequest request) {
        System.out.println("Llamada: VERIFY_SECRET: " + request.code + " : " + request.secret);
        ApiResponse apiResponse;
        try {
            TimeBasedOneTimePasswordGenerator totp =
                    new TimeBasedOneTimePasswordGenerator(Duration.ofSeconds(30), 6);

            // Convertir secret base64 a SecretKey
            //byte[] secretBytes = Base64.getDecoder().decode(request.secret);
            //SecretKey secretKey = new SecretKeySpec(secretBytes, "HmacSHA1");
            Base32 base32 = new Base32();
            byte[] keyBytes = base32.decode(request.secret);
            SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA1");

            int generatedCode = totp.generateOneTimePassword(secretKey, Instant.now());
            System.out.println("generatedCode: " + generatedCode);

            boolean isValid = Integer.toString(generatedCode).equals(request.code);

            apiResponse = new ApiResponse("success","Verify success",new VerifyResponse(isValid));
            return Response.ok(apiResponse).build();
        } catch (Exception e) {
            Error error = new Error(2,"No se pudo validar el codigo");
            apiResponse = new ApiResponse("error","Verify error",error);
            return Response.ok().entity(apiResponse).build();
        }
    }

    public static class TotpRequest {
        public String code;
        public String secret;
    }

    public static class VerifyResponse {
        public boolean valid;

        public VerifyResponse(boolean valid) {
            this.valid = valid;
        }
    }

    @GET
    @Path("/setup")
    @Produces(MediaType.APPLICATION_JSON)
    public Response generateSecret(@QueryParam("userId") String userId,
                                   @QueryParam("issuer") @DefaultValue("MiApp") String issuer) {
        System.out.println("Llamada: GENERATE_SECRET");
        ApiResponse apiResponse;
        try {
            // 1. Generar secreto aleatorio en bytes
            byte[] buffer = new byte[20]; // 80 bits (tamaño estándar)
            new SecureRandom().nextBytes(buffer);

            // 2. Codificar en Base32 (formato requerido por Google Authenticator)
            Base32 base32 = new Base32();
            String secret = base32.encodeToString(buffer).replace("=", "");

            // 3. Crear la URL otpauth
            //String otpAuthUrl = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s&algorithm=SHA1&digits=6&period=30",issuer, email, secret, issuer);
            String otpAuthUrl = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s&digits=6&period=30",issuer, userId, secret, issuer);
            //String otpAuthUrl = String.format("otpauth://totp/%s?secret=%s&digits=6&period=30",issuer, secret);

            // 4. También puedes enviar el secreto codificado en base64 si lo necesitas en ese formato
            //String secretBase64 = Base64.getEncoder().encodeToString(secret.getBytes());

            System.out.println(secret + " : " + otpAuthUrl);
            apiResponse = new ApiResponse("success","Secret success",new SetupResponse(secret, otpAuthUrl));
            return Response.ok(apiResponse).build();

        } catch (Exception e) {
            Error error = new Error(2,"No se pudo generar el Secret");
            apiResponse = new ApiResponse("error","Secret error",error);
            return Response.ok().entity(apiResponse).build();
        }
    }

    public static class SetupResponse {
        public String secretBase32;
        public String otpAuthUrl;
        //public String secretBase64;

        public SetupResponse(String secretBase32, String otpAuthUrl) {
            this.secretBase32 = secretBase32;
            this.otpAuthUrl = otpAuthUrl;
        }
        /*public SetupResponse(String secretBase32, String otpAuthUrl, String secretBase64) {
            this.secretBase32 = secretBase32;
            this.otpAuthUrl = otpAuthUrl;
            this.secretBase64 = secretBase64;
        }*/
    }

    /*
    @GET
    @Path("/secret")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response getSecret() {
        String secret = generateBase32Secret();
        String qr = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s","MiApp4", "gmeruviarojas@gmail.com", secret, "MiApp4");

        JsonObject obj = new JsonObject();
        obj.put("secret", secret);
        obj.put("qr", qr);
        return Response.ok().entity(obj).build();
    }

    public static String generateBase32Secret() {
        byte[] buffer = new byte[20]; // 160 bits
        new SecureRandom().nextBytes(buffer);
        Base32 base32 = new Base32();
        return base32.encodeToString(buffer).replace("=", ""); // sin padding
    }

    public String generateBase64Secret() {
        byte[] buffer = new byte[20]; // 160 bits recomendado
        new java.security.SecureRandom().nextBytes(buffer);
        return Base64.getEncoder().encodeToString(buffer);
    }

    @POST
    @Path("/validate")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response validateCode2(@QueryParam("secret") String secret, @QueryParam("code") int code) throws Exception {
        boolean isValid = validateCode(secret, code);
        JsonObject obj = new JsonObject();
        obj.put("valid",isValid);
        return Response.ok().entity(obj).build();
    }

    public boolean validateCode(String base32Secret, int userCode) throws Exception {
        TimeBasedOneTimePasswordGenerator totp =
                new TimeBasedOneTimePasswordGenerator(Duration.ofSeconds(30), 6);
        Key key = decodeBase32Key(base32Secret);
        int currentCode = totp.generateOneTimePassword(key, Instant.now());
        return currentCode == userCode;
    }

    private Key decodeBase32Key(String base32Secret) {
        Base32 base32 = new Base32();
        byte[] keyBytes = base32.decode(base32Secret);
        return new SecretKeySpec(keyBytes, "HmacSHA1");
    }
    */
}
