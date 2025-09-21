-- Fix foreign key type mismatch and table reference issues in tariff table
-- 1. Country table uses bigint for id, but tariff table uses integer for foreign keys
-- 2. hs_codes table was renamed to hs_code in V8, but foreign key still references old name

-- Drop all foreign key constraints first
ALTER TABLE tariff DROP CONSTRAINT IF EXISTS tariff_origin_country_id_fkey;
ALTER TABLE tariff DROP CONSTRAINT IF EXISTS tariff_destination_country_id_fkey;
ALTER TABLE tariff DROP CONSTRAINT IF EXISTS tariff_hs_code_fkey;

-- Change column types from INTEGER to BIGINT for country foreign keys
ALTER TABLE tariff ALTER COLUMN origin_country_id TYPE BIGINT;
ALTER TABLE tariff ALTER COLUMN destination_country_id TYPE BIGINT;

-- Re-add foreign key constraints with correct table references
ALTER TABLE tariff ADD CONSTRAINT tariff_hs_code_fkey
    FOREIGN KEY (hs_code) REFERENCES hs_code (hs_code);
ALTER TABLE tariff ADD CONSTRAINT tariff_origin_country_id_fkey
    FOREIGN KEY (origin_country_id) REFERENCES country (id);
ALTER TABLE tariff ADD CONSTRAINT tariff_destination_country_id_fkey
    FOREIGN KEY (destination_country_id) REFERENCES country (id);