package com.tradex.stock.dto;

import com.tradex.stock.StockStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStockStatusRequest(
        @NotNull(message = "Status is required")
        StockStatus status
) {
}