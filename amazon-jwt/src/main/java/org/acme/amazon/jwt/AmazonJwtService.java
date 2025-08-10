package org.acme.amazon.jwt;

import io.smallrye.jwt.build.Jwt;
import jakarta.inject.Singleton;

import java.util.*;
import java.util.stream.Collectors;

@Singleton
public class AmazonJwtService {

    public String generateJwt(List<String> roleList){
        Set<String> roles = roleList.stream().map(Objects::toString).collect(Collectors.toSet());
        //Set<String> roles = new HashSet<>(Arrays.asList("admin","writer","user"));
        long duration = System.currentTimeMillis() + 3600;
        return Jwt.issuer("amazon-jwt")
                .subject("amazon-jwt")
                .groups(roles)
                .expiresAt(duration)
                .sign();
    }
}
