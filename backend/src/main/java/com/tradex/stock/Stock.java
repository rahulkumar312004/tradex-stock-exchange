package com.tradex.stock;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stocks")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 16)
    private String symbol;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(nullable = false, length = 60)
    private String sector;

    @Column(name = "tick_size", nullable = false, precision = 19, scale = 4)
    private BigDecimal tickSize = new BigDecimal("0.0500");

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StockStatus status = StockStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Stock() {
        // JPA ko default constructor chahiye
    }

    public Stock(String symbol, String companyName, String sector, BigDecimal tickSize) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.sector = sector;
        this.tickSize = tickSize != null ? tickSize : new BigDecimal("0.0500");
        this.status = StockStatus.ACTIVE;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getSymbol() { return symbol; }
    public String getCompanyName() { return companyName; }
    public String getSector() { return sector; }
    public BigDecimal getTickSize() { return tickSize; }
    public StockStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setStatus(StockStatus status) {
        this.status = status;
    }
}