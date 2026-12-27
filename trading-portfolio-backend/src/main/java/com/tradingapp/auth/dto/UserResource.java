package com.tradingapp.auth.dto;

import com.tradingapp.auth.UserRepository;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/users")
@Authenticated
public class UserResource {
    @Inject JsonWebToken jwt;
    @Inject
    UserRepository users;

    @GET @Path("/me")
    public UserResponse me() {
        return users.findByIdOptional(Long.valueOf(jwt.getSubject()))
                .map(UserResponse::from)
                .orElseThrow(NotFoundException::new);
    }
}