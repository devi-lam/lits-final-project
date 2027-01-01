package com.tradingapp.trade;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TradeRequest(
        @NotBlank String symbol,
        String companyName,
        @NotNull @Positive @Digits(integer = 12, fraction = 4) BigDecimal shares,
        String notes) {}