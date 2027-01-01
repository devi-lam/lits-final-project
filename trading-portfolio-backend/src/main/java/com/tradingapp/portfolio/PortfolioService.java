package com.tradingapp.portfolio;

import com.tradingapp.auth.UserRepository;
import com.tradingapp.market.MarketDataService;
import com.tradingapp.portfolio.PortfolioDtos.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@ApplicationScoped
public class PortfolioService<PortfolioRepository> {
    @Inject PortfolioRepository portfolios;
    @Inject HoldingRepository holdings;
    @Inject UserRepository users;
    @Inject MarketDataService market;

    public List<PortfolioResponse> list(Long userId) {
        return portfolios.list("user.id", userId).stream()
                .map(p -> new PortfolioResponse(p.id, p.name, p.description)).toList();
    }

    @Transactional
    public PortfolioResponse create(Long userId, CreateRequest req) {
        Portfolio p = new Portfolio();
        p.user = users.findById(userId);
        p.name = req.name();
        p.description = req.description();
        portfolios.persist(p);
        return new PortfolioResponse(p.id, p.name, p.description);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        portfolios.delete(owned(userId, id));
    }

    public SummaryResponse summary(Long userId, Long id) {
        Portfolio p = owned(userId, id);
        List<HoldingResponse> items = holdings.list("portfolio.id", id).stream().map(h -> {
            BigDecimal price = market.getCurrentPrice(h.symbol);
            return new HoldingResponse(h.symbol, h.companyName, h.shares,
                    h.averagePrice, price, price.multiply(h.shares));
        }).toList();

        BigDecimal value = items.stream().map(HoldingResponse::value)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cost = items.stream().map(i -> i.averagePrice().multiply(i.shares()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal gain = value.subtract(cost);
        BigDecimal percent = cost.signum() == 0 ? BigDecimal.ZERO
                : gain.multiply(BigDecimal.valueOf(100)).divide(cost, 2, RoundingMode.HALF_UP);

        return new SummaryResponse(p.id, p.name, value, cost, gain, percent, items);
    }

    private Portfolio owned(Long userId, Long id) {
        return portfolios.find("id = ?1 and user.id = ?2", id, userId)
                .firstResultOptional().orElseThrow(NotFoundException::new);
    }
}