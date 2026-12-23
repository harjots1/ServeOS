-- What exactly was paid for inside the category, such as 'Electricity' inside UTILITIES.
-- Empty means the whole category, such as one total for all groceries.
ALTER TABLE expenses ADD COLUMN item VARCHAR(60);
