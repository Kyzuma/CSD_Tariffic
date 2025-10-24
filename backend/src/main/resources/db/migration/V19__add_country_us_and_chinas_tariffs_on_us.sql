-- =====================================================
-- China Tariffs on US Imports (2025)
-- Mapping to tariff table schema
-- =====================================================
-- Assumptions:
-- - origin_country_id for USA
-- - destination_country_id for China
-- - Replace with actual country IDs from your country table
-- - hs_code uses 6-digit format (first 6 digits of HS code)
-- =====================================================

-- Note: Each product may have MULTIPLE tariff rows because tariffs stack:
-- 1. MFN (baseline) tariff
-- 2. Reciprocal tariff (temporary, expires Nov 10, 2025)
-- 3. Product-specific tariffs (agricultural, Section 301, etc.)

-- =====================================================
-- 1. SOYBEANS (HS 1201.90)
-- =====================================================


-- making the dangerous assumption that id 63 is free.
INSERT INTO country (id, name, isocode, vat_rate) VALUES (
    63,
    'United States of America',
    'US',
    0
);

-- MFN Baseline
INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    3.0,
    'MFN baseline tariff on soybeans',
    '2025-01-01 00:00:00',
    NULL,
    '120190',
    63,
    13
);

-- Reciprocal Tariff (temporary)
INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '120190',
    63,
    13
);

-- Agricultural-specific tariff
INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Agricultural retaliation tariff targeting US farm exports',
    '2025-03-10 00:00:00',
    NULL,
    '120190',
    63,
    13
);

-- =====================================================
-- 2. CORN/MAIZE (HS 1005.90)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    1.0,
    'MFN baseline tariff on corn/maize',
    '2025-01-01 00:00:00',
    NULL,
    '100590',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '100590',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    15.0,
    'Agricultural retaliation tariff targeting US corn exports',
    '2025-03-10 00:00:00',
    NULL,
    '100590',
    63,
    13
);

-- =====================================================
-- 3. FROZEN PORK (HS 0203.29)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    12.0,
    'MFN baseline tariff on frozen pork',
    '2025-01-01 00:00:00',
    NULL,
    '020329',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '020329',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Agricultural retaliation tariff targeting US pork exports',
    '2025-03-10 00:00:00',
    NULL,
    '020329',
    63,
    13
);

-- =====================================================
-- 4. BONELESS BEEF - FRESH (HS 0201.30)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    12.0,
    'MFN baseline tariff on boneless beef (fresh/chilled)',
    '2025-01-01 00:00:00',
    NULL,
    '020130',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '020130',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Agricultural retaliation tariff targeting US beef exports',
    '2025-03-10 00:00:00',
    NULL,
    '020130',
    63,
    13
);

-- =====================================================
-- 5. BONELESS BEEF - FROZEN (HS 0202.30)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'MFN baseline tariff on boneless beef (frozen)',
    '2025-01-01 00:00:00',
    NULL,
    '020230',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '020230',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Agricultural retaliation tariff targeting US beef exports',
    '2025-03-10 00:00:00',
    NULL,
    '020230',
    63,
    13
);

-- =====================================================
-- 6. ELECTRIC VEHICLES (HS 8703.80)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    15.0,
    'MFN baseline tariff on electric vehicles',
    '2025-01-01 00:00:00',
    NULL,
    '870380',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '870380',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    15.0,
    'Section 301 retaliation tariff on US electric vehicles',
    '2018-07-06 00:00:00',
    NULL,
    '870380',
    63,
    13
);

-- =====================================================
-- 7. LITHIUM-ION BATTERIES (HS 8507.60)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    7.0,
    'MFN baseline tariff on lithium-ion batteries',
    '2025-01-01 00:00:00',
    NULL,
    '850760',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '850760',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Section 301 retaliation tariff on US batteries',
    '2018-09-24 00:00:00',
    NULL,
    '850760',
    63,
    13
);

-- =====================================================
-- 8. SEMICONDUCTOR PROCESSORS (HS 8542.31)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    0.0,
    'MFN baseline tariff on semiconductor processors',
    '2025-01-01 00:00:00',
    NULL,
    '854231',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '854231',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 retaliation tariff on US semiconductors',
    '2018-09-24 00:00:00',
    NULL,
    '854231',
    63,
    13
);

-- =====================================================
-- 9. SEMICONDUCTOR MEMORY CHIPS (HS 8542.32)
-- =====================================================
INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    0.0,
    'MFN baseline tariff on memory chips',
    '2025-01-01 00:00:00',
    NULL,
    '854232',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '854232',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 retaliation tariff on US semiconductors',
    '2018-09-24 00:00:00',
    NULL,
    '854232',
    63,
    13
);

-- =====================================================
-- 10. SOLAR PANELS (HS 8541.43)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    5.0,
    'MFN baseline tariff on photovoltaic cells in modules',
    '2025-01-01 00:00:00',
    NULL,
    '854143',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '854143',
    63,
    13
);

-- =====================================================
-- 11. STEEL PRODUCTS (HS 7208 - Flat-rolled steel)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    0.0,
    'MFN baseline tariff on flat-rolled steel products',
    '2025-01-01 00:00:00',
    NULL,
    '720810',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '720810',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    15.0,
    'Section 232 retaliation tariff on US steel',
    '2018-04-02 00:00:00',
    NULL,
    '720810',
    63,
    13
);

-- =====================================================
-- 12. ALUMINUM PRODUCTS (HS 7601 - Unwrought aluminum)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    0.0,
    'MFN baseline tariff on unwrought aluminum',
    '2025-01-01 00:00:00',
    NULL,
    '760110',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '760110',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    15.0,
    'Section 232 retaliation tariff on US aluminum',
    '2018-04-02 00:00:00',
    NULL,
    '760110',
    63,
    13
);

-- =====================================================
-- 13. SHIP-TO-SHORE CRANES (HS 8426.91)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    5.0,
    'MFN baseline tariff on portal/pedestal jib cranes',
    '2025-01-01 00:00:00',
    NULL,
    '842691',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '842691',
    63,
    13
);

-- =====================================================
-- 14. COPPER PRODUCTS (HS 7403 - Refined copper unwrought)
-- =====================================================

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    2.0,
    'MFN baseline tariff on refined copper unwrought',
    '2025-01-01 00:00:00',
    NULL,
    '740311',
    63,
    13
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on US imports (Geneva Agreement - temporary)',
    '2025-04-15 00:00:00',
    '2025-11-10 23:59:59',
    '740311',
    63,
    13
);

-- =====================================================
-- IMPORTANT NOTES FOR YOUR APP: (Thank you claude!!)
-- =====================================================
-- 1. To calculate TOTAL tariff, your app should SUM all active tariffs
--    for a given hs_code + origin + destination + current_date
-- 
-- 2. Query example:
--    SELECT SUM(rate) as total_tariff_rate
--    FROM tariff
--    WHERE hs_code = '120190'
--      AND origin_country_id = 1
--      AND destination_country_id = 2
--      AND start_date <= CURRENT_TIMESTAMP
--      AND (end_date IS NULL OR end_date >= CURRENT_TIMESTAMP);
--
-- 3. The 10% reciprocal tariff expires on Nov 10, 2025
--    After that date, you'll need to add a NEW row with 34% rate
--
-- 4. Rare earth minerals (HS 2805.30) are NOT included because
--    they use EXPORT CONTROLS (licensing) rather than import tariffs
--
-- 5. Port fees are NOT percentage-based tariffs - they're specific tariffs
--    You may need a separate table for unit-based fees (yuan/ton, $/ton, etc.)
--
-- 6. Replace country IDs (1, 2) with actual IDs from your country table
--
-- 7. Some HS codes may need to be expanded to more specific 8 or 10 digit codes
--    depending on your app's granularity requirements
