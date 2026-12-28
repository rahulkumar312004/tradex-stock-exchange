package com.tradex.stock.dto;

import com.tradex.stock.Stock;
import com.tradex.stock.StockStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record StockResponse(
        UUID id,
        String symbol,
        String companyName,
        String sector,
        BigDecimal tickSize,
        StockStatus status,
        Instant createdAt
) {
    public static StockResponse from(Stock stock) {
        return new StockResponse(
                stock.getId(),
                stock.getSymbol(),
                stock.getCompanyName(),
                stock.getSector(),
                stock.getTickSize(),
                stock.getStatus(),
                stock.getCreatedAt()
        );
    }
}
