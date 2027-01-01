package com.tradingapp.market;

import java.math.BigDecimal;
import java.time.Instant;

public record QuoteResponse(String symbol, BigDecimal price, Instant timestamp) {}