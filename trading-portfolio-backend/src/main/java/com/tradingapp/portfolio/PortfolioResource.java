package com.tradingapp.portfolio;

import com.tradingapp.portfolio.PortfolioDtos.*;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import java.util.List;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/portfolios")
@Authenticated
public class PortfolioResource {
    @Inject PortfolioService service;
    @Inject JsonWebToken jwt;

    private Long userId() {
        return Long.valueOf(jwt.getSubject());
    }

    @GET
    public List<PortfolioResponse> list() {
        return service.list(userId());
    }

    @POST
    public Response create(@Valid @NotNull CreateRequest req) {
        return Response.status(201).entity(service.create(userId(), req)).build();
    }

    @DELETE @Path("/{id}")
    public void delete(@PathParam("id") Long id) {
        service.delete(userId(), id);
    }

    @GET @Path("/{id}/summary")
    public SummaryResponse summary(@PathParam("id") Long id) {
        return service.summary(userId(), id);
    }
}