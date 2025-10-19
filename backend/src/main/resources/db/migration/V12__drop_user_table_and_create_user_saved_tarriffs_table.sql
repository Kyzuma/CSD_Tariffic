DROP TABLE IF EXISTS "user";

CREATE TABLE IF NOT EXISTS "user_saved_tariffs"(
    id SERIAL PRIMARY KEY,
    tariff_name TEXT NOT NULL,
    product_price DECIMAL NOT NULL,
    import_price DECIMAL NOT NULL,
    tariff_id INTEGER,
    uuid TEXT NOT NULL,
    FOREIGN KEY (tariff_id) REFERENCES tariff (tariff_id)
    );