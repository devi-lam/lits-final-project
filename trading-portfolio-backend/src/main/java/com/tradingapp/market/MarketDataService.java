package com.tradingapp.market;

import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.WebApplicationException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class MarketDataService {
    @Inject @RestClient FinnhubClient client;

    public BigDecimal getCurrentPrice(String symbol) {
        return getQuote(symbol.toUpperCase(Locale.ROOT)).price();
    }

    @CacheResult(cacheName = "quotes")
    public QuoteResponse getQuote(String symbol) {
        FinnhubClient.Quote q;
        try {
            q = client.quote(symbol);
        } catch (WebApplicationException | ProcessingException e) {
            throw new ServiceUnavailableException("Market API unavailable");
        }
        // Finnhub mengembalikan 0 untuk simbol tak dikenal
        if (q.c() == null || q.c().signum() <= 0) {
            throw new NotFoundException("Symbol not found");
        }
        return new QuoteResponse(symbol, q.c(), Instant.ofEpochSecond(q.t()));
    }
}