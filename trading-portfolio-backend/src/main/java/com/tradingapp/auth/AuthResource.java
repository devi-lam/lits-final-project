package com.tradingapp.auth;

import com.tradingapp.auth.dto.*;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/api/auth")
public class AuthResource {
    @Inject AuthService auth;

    @POST @Path("/register")
    public Response register(@Valid @NotNull RegisterRequest req) {
        return Response.status(201).entity(auth.register(req)).build();
    }

    @POST @Path("/login")
    public LoginResponse login(@Valid @NotNull LoginRequest req) {
        return auth.login(req);
    }
}