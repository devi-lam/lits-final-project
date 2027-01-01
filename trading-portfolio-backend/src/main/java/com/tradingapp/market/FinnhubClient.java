package com.tradingapp.market;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import java.math.BigDecimal;
import org.eclipse.microprofile.rest.client.annotation.ClientHeaderParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "finnhub")
@ClientHeaderParam(name = "X-Finnhub-Token", value = "${market.api.key}")
public interface FinnhubClient {
    @GET @Path("/quote")
    Quote quote(@QueryParam("symbol") String symbol);

    // c = harga terkini, t = waktu (detik)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Quote(BigDecimal c, long t) {}
}