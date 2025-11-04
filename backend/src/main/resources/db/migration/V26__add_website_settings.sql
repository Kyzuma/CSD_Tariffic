CREATE TABLE IF NOT EXISTS setting (
    id SERIAL PRIMARY KEY,
    setting_key VARCHAR(255) NOT NULL UNIQUE,
    setting_value TEXT NOT NULL
);

INSERT INTO setting (setting_key, setting_value) VALUES (
    'notification_days_in_advance',
    '3'
);
