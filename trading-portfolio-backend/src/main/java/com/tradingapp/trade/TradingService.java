package com.tradingapp.trade;

import com.tradingapp.market.MarketDataService;
import com.tradingapp.portfolio.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;

@ApplicationScoped
public class TradingService<PortfolioRepository, HoldingRepository, TransactionRepository> {
    @Inject PortfolioRepository portfolios;
    @Inject HoldingRepository holdings;
    @Inject TransactionRepository transactions;
    @Inject MarketDataService market;

    @Transactional
    public Long buy(Long userId, Long portfolioId, TradeRequest req) {
        String symbol = req.symbol().toUpperCase(Locale.ROOT);
        BigDecimal price = market.getCurrentPrice(symbol);
        Portfolio p = lockOwned(userId, portfolioId);

        Holding h = find(portfolioId, symbol);
        if (h == null) {
            h = new Holding();
            h.portfolio = p;
            h.symbol = symbol;
            h.companyName = req.companyName();
            h.shares = BigDecimal.ZERO;
            h.averagePrice = BigDecimal.ZERO;
        }
        BigDecimal total = h.shares.add(req.shares());
        h.averagePrice = h.averagePrice.multiply(h.shares)
                .add(price.multiply(req.shares()))
                .divide(total, 4, RoundingMode.HALF_UP);
        h.shares = total;
        holdings.persist(h);
        return record(p, symbol, TransactionType.BUY, price, req);
    }

    @Transactional
    public Long sell(Long userId, Long portfolioId, TradeRequest req) {
        String symbol = req.symbol().toUpperCase(Locale.ROOT);
        BigDecimal price = market.getCurrentPrice(symbol);
        Portfolio p = lockOwned(userId, portfolioId);

        Holding h = find(portfolioId, symbol);
        if (h == null || h.shares.compareTo(req.shares()) < 0) {
            throw new BadRequestException("Insufficient shares");
        }
        h.shares = h.shares.subtract(req.shares());
        if (h.shares.signum() == 0) {
            holdings.delete(h);
        }
        return record(p, symbol, TransactionType.SELL, price, req);
    }

    // lock baris portfolio agar transaksi bersamaan antre
    private Portfolio lockOwned(Long userId, Long id) {
        return portfolios.find("id = ?1 and user.id = ?2", id, userId)
                .withLock(LockModeType.PESSIMISTIC_WRITE)
                .firstResultOptional().orElseThrow(NotFoundException::new);
    }

    private Holding find(Long portfolioId, String symbol) {
        return holdings.find("portfolio.id = ?1 and symbol = ?2", portfolioId, symbol)
                .firstResult();
    }

    private Long record(Portfolio p, String symbol, TransactionType type,
                        BigDecimal price, TradeRequest req) {
        Transaction t = new Transaction();
        t.portfolio = p;
        t.symbol = symbol;
        t.type = type;
        t.shares = req.shares();
        t.price = price;
        t.transactionDate = Instant.now();
        t.notes = req.notes();
        transactions.persist(t);
        return t.id;
    }
}