-- Create Tariff table
CREATE TABLE tariff (
    tariff_id SERIAL PRIMARY KEY,
    rate DECIMAL NOT NULL,
    description VARCHAR(750) NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP,
    hs_code VARCHAR(6),
    origin_country_id INTEGER,
    destination_country_id INTEGER NOT NULL,
    FOREIGN KEY (hs_code) REFERENCES hs_codes (hs_code),
    FOREIGN KEY (origin_country_id) REFERENCES country (id),
    FOREIGN KEY (destination_country_id) REFERENCES country (id)
);
