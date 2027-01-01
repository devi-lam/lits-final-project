package com.tradingapp.portfolio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public class PortfolioDtos {
    public record CreateRequest(@NotBlank @Size(max = 100) String name,
                                @Size(max = 500) String description) {}
    public record PortfolioResponse(Long id, String name, String description) {}
    public record HoldingResponse(String symbol, String companyName, BigDecimal shares,
                                  BigDecimal averagePrice, BigDecimal currentPrice, BigDecimal value) {}
    public record SummaryResponse(Long id, String name, BigDecimal totalValue,
                                  BigDecimal totalCost, BigDecimal gainLoss, BigDecimal gainLossPercent,
                                  List<HoldingResponse> holdings) {}
}