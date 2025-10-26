
CREATE TABLE IF NOT EXISTS "user_tariff_subscriptions"(
    user_id TEXT NOT NULL,
    tariff_id INTEGER NOT NULL,
    subscription_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, tariff_id),
    FOREIGN KEY (tariff_id) REFERENCES tariff (tariff_id)
    );