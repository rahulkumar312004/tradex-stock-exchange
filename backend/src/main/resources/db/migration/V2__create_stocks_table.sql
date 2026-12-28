CREATE TABLE stocks (
    id UUID PRIMARY KEY,
    symbol VARCHAR(16) NOT NULL UNIQUE,
    company_name VARCHAR(150) NOT NULL,
    sector VARCHAR(60) NOT NULL,
    tick_size NUMERIC(19, 4) NOT NULL DEFAULT 0.0500,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_stocks_tick_size_positive CHECK (tick_size > 0),
    CONSTRAINT chk_stocks_status CHECK (status IN ('ACTIVE', 'HALTED', 'DELISTED'))
);

CREATE INDEX idx_stocks_status ON stocks (status);