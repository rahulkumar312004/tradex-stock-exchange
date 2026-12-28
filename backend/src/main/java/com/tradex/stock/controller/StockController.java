package com.tradex.stock.controller;

import com.tradex.stock.dto.CreateStockRequest;
import com.tradex.stock.dto.StockResponse;
import com.tradex.stock.dto.UpdateStockStatusRequest;
import com.tradex.stock.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping
    public List<StockResponse> getActiveStocks() {
        return stockService.getActiveStocks();
    }

    @GetMapping("/{symbol}")
    public StockResponse getStockBySymbol(@PathVariable String symbol) {
        return stockService.getStockBySymbol(symbol);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public StockResponse createStock(@Valid @RequestBody CreateStockRequest request) {
        return stockService.createStock(request);
    }

    @PatchMapping("/{symbol}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public StockResponse updateStockStatus(
            @PathVariable String symbol,
            @Valid @RequestBody UpdateStockStatusRequest request
    ) {
        return stockService.updateStockStatus(symbol, request.status());
    }
}
