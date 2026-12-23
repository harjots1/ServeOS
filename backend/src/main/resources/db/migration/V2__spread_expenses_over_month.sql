-- TRUE means the cost is shared across every day of its month, like rent
ALTER TABLE expenses ADD COLUMN spread_over_month BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE expenses SET spread_over_month = TRUE WHERE category = 'RENT';
