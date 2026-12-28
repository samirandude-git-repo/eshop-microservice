INSERT INTO products (id, name, price)
SELECT product_id,
       'Load test product ' || product_id,
       round((random() * 100)::numeric, 2)
FROM generate_series(1, 10000) AS product_id
ON CONFLICT (id) DO NOTHING;
