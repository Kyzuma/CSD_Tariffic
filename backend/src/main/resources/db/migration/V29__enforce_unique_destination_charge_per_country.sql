DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints
        WHERE constraint_name = 'uk_destination_charge_type_country'
          AND table_name = 'destination_charges'
    ) THEN
        ALTER TABLE destination_charges
            ADD CONSTRAINT uk_destination_charge_type_country UNIQUE (tax_type, country_id);
    END IF;
END $$;
