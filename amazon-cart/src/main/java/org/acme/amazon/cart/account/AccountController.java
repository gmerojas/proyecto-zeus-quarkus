package org.acme.amazon.cart.account;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.amazon.cart.ApiResponse;
import org.acme.amazon.cart.SigninResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Path("/account")
@ApplicationScoped
public class AccountController {

    List<Account> accountList = new ArrayList<>();
    List<Bank> bankList = new ArrayList<>();

    public AccountController(){
        accountList.add(new Account("10000025643567","BUN","Banco Unión",0,"Juan Arana","H"));
        accountList.add(new Account("200565656","BCP","Banco de Crédito",1,"Luis Gutierrez","I"));
        accountList.add(new Account("8347-3445-67","BNB","Banco Nacional de Bolivia",2,"Marcela Claure","H"));

        bankList.add(new Bank("BUN","Banco Unión"));
        bankList.add(new Bank("BCP","Banco de Crédito"));
        bankList.add(new Bank("BNB","Banco Nacional de Bolivia"));
        bankList.add(new Bank("MSC","Banco Mercantil Santa Cruz"));
    }

    @GET
    @Path("/list")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response accountList(){
        System.out.println("Llamada: ACCOUNT_LIST");
        List<Account> accountsActive = accountList.stream().filter(a -> a.getStatus().equals("H")).toList();
        return Response.ok(accountsActive).build();
    }

    @GET
    @Path("/bank/list")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response bankList(){
        ApiResponse apiResponse;
        System.out.println("Llamada: BANK_LIST");
        List<Bank> banks = bankList.stream().toList();
        apiResponse = new ApiResponse("success","Login success",banks);
        return Response.ok(apiResponse).build();
    }

    @POST
    @Path("/add")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response accountAdd(Account account){
        System.out.println("Llamada: ACCOUNT_ADD");
        accountList.add(account);
        List<Account> accountsActive = accountList.stream().filter(a -> a.getStatus().equals("H")).toList();
        return Response.ok(accountsActive).build();
    }

    @POST
    @Path("/del")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response accountDel(Account account){
        System.out.println("Llamada: ACCOUNT_DEL");
        Account accountFind = accountList.stream()
                        .filter(a -> a.getAccountNumber().equals(account.getAccountNumber()) && a.getStatus().equals("H"))
                                .findFirst()
                                        .orElse(null);
        if(accountFind != null)
            accountFind.setStatus("I");
        List<Account> accountsActive = accountList.stream().filter(a -> a.getStatus().equals("H")).toList();
        return Response.ok(accountsActive).build();
    }
}
