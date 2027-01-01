package com.tradingapp.trade;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(Long id, String symbol, TransactionType type,
                                  BigDecimal shares, BigDecimal price, Instant transactionDate, String notes) {}