CREATE TABLE restaurants (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL
);

-- One row per restaurant per day
CREATE TABLE daily_sales (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    restaurant_id  BIGINT NOT NULL REFERENCES restaurants (id),
    sale_date      DATE NOT NULL,
    cash_sales     NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (cash_sales >= 0),
    card_sales     NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (card_sales >= 0),
    delivery_sales NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (delivery_sales >= 0),
    UNIQUE (restaurant_id, sale_date)
);

-- One row per expense
CREATE TABLE expenses (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    restaurant_id BIGINT NOT NULL REFERENCES restaurants (id),
    expense_date  DATE NOT NULL,
    amount        NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    category      VARCHAR(20) NOT NULL
        CHECK (category IN ('FOOD', 'STAFF', 'RENT', 'UTILITIES', 'OTHER')),
    note          VARCHAR(255)
);

-- Helps find one restaurant's expenses quickly
CREATE INDEX idx_expenses_restaurant_date ON expenses (restaurant_id, expense_date);
