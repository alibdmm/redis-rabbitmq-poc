INSERT INTO products (id, name, price, stock) VALUES
    (1, 'Klavye', 1500.00, 100),
    (2, 'Mouse', 750.00, 50),
    (3, 'Monitor', 9000.00, 5)
ON CONFLICT (id) DO NOTHING;
