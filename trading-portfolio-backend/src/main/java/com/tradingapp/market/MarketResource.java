package com.tradingapp.market;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import java.util.Locale;

@Path("/api/market")
@Authenticated
public class MarketResource {
    @Inject MarketDataService market;

    @GET @Path("/quotes/{symbol}")
    public QuoteResponse quote(@PathParam("symbol") String symbol) {
        return market.getQuote(symbol.toUpperCase(Locale.ROOT));
    }
}