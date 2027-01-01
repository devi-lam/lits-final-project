package com.tradingapp.trade;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.util.Map;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/portfolios/{portfolioId}/trades")
@Authenticated
public class TradeResource {
    @Inject TradingService service;
    @Inject JsonWebToken jwt;

    @POST @Path("/buy")
    public Response buy(@PathParam("portfolioId") Long portfolioId,
                        @Valid @NotNull TradeRequest req) {
        Long id = service.buy(Long.valueOf(jwt.getSubject()), portfolioId, req);
        return Response.status(201).entity(Map.of("transactionId", id)).build();
    }

    @POST @Path("/sell")
    public Response sell(@PathParam("portfolioId") Long portfolioId,
                         @Valid @NotNull TradeRequest req) {
        Long id = service.sell(Long.valueOf(jwt.getSubject()), portfolioId, req);
        return Response.status(201).entity(Map.of("transactionId", id)).build();
    }
}