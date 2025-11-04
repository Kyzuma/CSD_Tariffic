
CREATE TABLE IF NOT EXISTS public.user_tariff_subscriptions (
    user_id TEXT NOT NULL,
    tariff_id INTEGER NOT NULL,
    subscription_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, tariff_id),
    CONSTRAINT user_tariff_subscriptions_tariff_fk
        FOREIGN KEY (tariff_id)
        REFERENCES public.bilateral_trade_terms (tariff_id)
        ON DELETE CASCADE
);
