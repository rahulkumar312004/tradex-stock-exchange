package com.tradex.stock.service;

import com.tradex.common.exception.ApiException;
import com.tradex.stock.Stock;
import com.tradex.stock.StockRepository;
import com.tradex.stock.StockStatus;
import com.tradex.stock.dto.CreateStockRequest;
import com.tradex.stock.dto.StockResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;

    @Transactional
    public StockResponse createStock(CreateStockRequest request) {
        String normalizedSymbol = request.symbol().trim().toUpperCase(Locale.ROOT);

        if (stockRepository.existsBySymbolIgnoreCase(normalizedSymbol)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "STOCK_ALREADY_EXISTS",
                    "Stock with symbol '" + normalizedSymbol + "' already exists"
            );
        }

        Stock stock = new Stock(
                normalizedSymbol,
                request.companyName().trim(),
                request.sector().trim(),
                request.tickSize()
        );

        Stock saved = stockRepository.save(stock);
        return StockResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<StockResponse> getActiveStocks() {
        return stockRepository.findByStatusOrderBySymbolAsc(StockStatus.ACTIVE)
                .stream()
                .map(StockResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public StockResponse getStockBySymbol(String symbol) {
        Stock stock = findOrThrow(symbol);
        return StockResponse.from(stock);
    }

    @Transactional
    public StockResponse updateStockStatus(String symbol, StockStatus newStatus) {
        Stock stock = findOrThrow(symbol);
        stock.setStatus(newStatus);
        Stock saved = stockRepository.save(stock);
        return StockResponse.from(saved);
    }

    private Stock findOrThrow(String symbol) {
        String normalized = symbol.trim().toUpperCase(Locale.ROOT);
        return stockRepository.findBySymbolIgnoreCase(normalized)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "STOCK_NOT_FOUND",
                        "Stock not found: " + normalized
                ));
    }
}
