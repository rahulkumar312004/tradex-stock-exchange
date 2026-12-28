package com.tradex.stock.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateStockRequest(
        @NotBlank(message = "Symbol is required")
        @Size(max = 16, message = "Symbol must be at most 16 characters")
        String symbol,

        @NotBlank(message = "Company name is required")
        @Size(max = 150, message = "Company name must be at most 150 characters")
        String companyName,

        @NotBlank(message = "Sector is required")
        @Size(max = 60, message = "Sector must be at most 60 characters")
        String sector,

        @DecimalMin(value = "0.0001", message = "Tick size must be positive")
        BigDecimal tickSize
) {
}
