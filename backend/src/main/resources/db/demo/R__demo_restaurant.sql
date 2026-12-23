-- Made-up restaurant for local development
INSERT INTO restaurants (name)
SELECT 'Demo Restaurant'
WHERE NOT EXISTS (SELECT 1 FROM restaurants WHERE name = 'Demo Restaurant');
