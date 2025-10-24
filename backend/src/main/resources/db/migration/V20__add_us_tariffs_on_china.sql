-- =====================================================
-- US Tariffs on Chinese Imports (2025)
-- Mapping to tariff table schema
-- =====================================================
-- Assumptions:
-- - origin_country_id for China
-- - destination_country_id for USA
-- - Replace with actual country IDs from your country table
-- - hs_code uses 6-digit format (first 6 digits of HS code)
-- =====================================================

-- Note: US tariffs on China are STACKED and extremely complex:
-- 1. MFN (baseline) tariff - Normal Trade Relations rate
-- 2. IEEPA Fentanyl tariff - 20% (imposed Feb/Mar 2025)
-- 3. Reciprocal tariff - 10% (temporary through Nov 10, 2025)
-- 4. Section 301 tariffs - 7.5%, 25%, 50%, or 100% depending on product list
-- 5. Section 232 tariffs - 50% on steel, aluminum, copper (applies to metal content only)
--
-- CURRENT US AVERAGE TARIFF ON CHINA: 57.6% (as of October 2025)

-- =====================================================
-- UNIVERSAL TARIFFS APPLYING TO ALL CHINESE GOODS
-- =====================================================

-- IEEPA Fentanyl Tariff (applies to ALL Chinese imports)
INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    20.0,
    'IEEPA fentanyl-related tariff on all Chinese imports',
    '2025-02-04 00:00:00',
    NULL,
    NULL, -- NULL = applies to all HS codes
    13, -- China
    63 -- US
);

-- Reciprocal Tariff (applies to ALL Chinese imports, temporary)
INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Reciprocal tariff on Chinese imports (Geneva Agreement - temporary)',
    '2025-05-14 00:00:00',
    '2025-11-10 23:59:59',
    NULL, -- NULL = applies to all HS codes
    13,
    63
);

-- =====================================================
-- 1. SOYBEANS (HS 1201.90) - Agricultural Product
-- =====================================================

-- MFN Baseline
-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on soybeans',
--     '2025-01-01 00:00:00',
--     NULL,
--     '120190',
--     13,
--     63
-- );

-- Section 301 List 1
INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 List 1 tariff on Chinese imports',
    '2018-07-06 00:00:00',
    NULL,
    '120190',
    13,
    63
);

-- =====================================================
-- 2. CORN/MAIZE (HS 1005.90) - Agricultural Product
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on corn/maize',
--     '2025-01-01 00:00:00',
--     NULL,
--     '100590',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 List 1 tariff on Chinese imports',
    '2018-07-06 00:00:00',
    NULL,
    '100590',
    13,
    63
);

-- =====================================================
-- 3. FROZEN PORK (HS 0203.29) - Agricultural Product
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on frozen pork',
--     '2025-01-01 00:00:00',
--     NULL,
--     '020329',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 List 1 tariff on Chinese imports',
    '2018-07-06 00:00:00',
    NULL,
    '020329',
    13,
    63
);

-- =====================================================
-- 4. BEEF (HS 0201.30 / 0202.30) - Agricultural Product
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     4.4,
--     'MFN baseline tariff on boneless beef (fresh/chilled)',
--     '2025-01-01 00:00:00',
--     NULL,
--     '020130',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 List 1 tariff on Chinese imports',
    '2018-07-06 00:00:00',
    NULL,
    '020130',
    13,
    63
);

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     4.4,
--     'MFN baseline tariff on boneless beef (frozen)',
--     '2025-01-01 00:00:00',
--     NULL,
--     '020230',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 List 1 tariff on Chinese imports',
    '2018-07-06 00:00:00',
    NULL,
    '020230',
    13,
    63
);

-- =====================================================
-- 5. ELECTRIC VEHICLES (HS 8703.80)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     2.5,
--     'MFN baseline tariff on electric vehicles',
--     '2025-01-01 00:00:00',
--     NULL,
--     '870380',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    100.0,
    'Section 301 tariff on Chinese electric vehicles (increased from 25%)',
    '2024-09-27 00:00:00',
    NULL,
    '870380',
    13,
    63
);

-- =====================================================
-- 6. LITHIUM-ION BATTERIES (HS 8507.60)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     3.4,
--     'MFN baseline tariff on lithium-ion batteries',
--     '2025-01-01 00:00:00',
--     NULL,
--     '850760',
--     13,
--     63
-- );

-- EV Batteries - 25% as of Sept 2024
INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 tariff on lithium-ion EV batteries',
    '2024-09-27 00:00:00',
    NULL,
    '850760',
    13,
    63
);

-- =====================================================
-- 7. SEMICONDUCTOR PROCESSORS (HS 8542.31)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on semiconductor processors',
--     '2025-01-01 00:00:00',
--     NULL,
--     '854231',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    50.0,
    'Section 301 tariff on semiconductors (increased from 25% on Jan 1, 2025)',
    '2025-01-01 00:00:00',
    NULL,
    '854231',
    13,
    63
);

-- =====================================================
-- 8. SEMICONDUCTOR MEMORY CHIPS (HS 8542.32)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on memory chips',
--     '2025-01-01 00:00:00',
--     NULL,
--     '854232',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    50.0,
    'Section 301 tariff on semiconductors (increased from 25% on Jan 1, 2025)',
    '2025-01-01 00:00:00',
    NULL,
    '854232',
    13,
    63
);

-- =====================================================
-- 9. SOLAR PANELS (HS 8541.43)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on photovoltaic cells in modules',
--     '2025-01-01 00:00:00',
--     NULL,
--     '854143',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    50.0,
    'Section 301 tariff on solar cells (increased from 25%)',
    '2024-08-01 00:00:00',
    NULL,
    '854143',
    13,
    63
);

-- =====================================================
-- 10. STEEL PRODUCTS (HS 7208 - Flat-rolled steel)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on flat-rolled steel products',
--     '2025-01-01 00:00:00',
--     NULL,
--     '720810',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 tariff on Chinese steel products',
    '2024-08-01 00:00:00',
    NULL,
    '720810',
    13,
    63
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    50.0,
    'Section 232 national security tariff on steel (applies to steel content only)',
    '2025-03-12 00:00:00',
    NULL,
    '720810',
    13,
    63
);

-- =====================================================
-- 11. ALUMINUM PRODUCTS (HS 7601 - Unwrought aluminum)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on unwrought aluminum',
--     '2025-01-01 00:00:00',
--     NULL,
--     '760110',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    7.5,
    'Section 301 List 3 tariff on Chinese aluminum products',
    '2018-09-24 00:00:00',
    NULL,
    '760110',
    13,
    63
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    50.0,
    'Section 232 national security tariff on aluminum (applies to aluminum content only)',
    '2025-03-12 00:00:00',
    NULL,
    '760110',
    13,
    63
);

-- =====================================================
-- 12. SHIP-TO-SHORE CRANES (HS 8426.91)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on portal/pedestal jib cranes',
--     '2025-01-01 00:00:00',
--     NULL,
--     '842691',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    100.0,
    'Section 301 tariff on ship-to-shore cranes (increased from 0%)',
    '2024-09-27 00:00:00',
    NULL,
    '842691',
    13,
    63
);

-- =====================================================
-- 13. COPPER PRODUCTS (HS 7403 - Refined copper unwrought)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     1.0,
--     'MFN baseline tariff on refined copper unwrought',
--     '2025-01-01 00:00:00',
--     NULL,
--     '740311',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 List 1 tariff on Chinese copper products',
    '2018-07-06 00:00:00',
    NULL,
    '740311',
    13,
    63
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    50.0,
    'Section 232 national security tariff on copper (applies to copper content only)',
    '2025-08-01 00:00:00',
    NULL,
    '740311',
    13,
    63
);

-- =====================================================
-- 14. FURNITURE (HS 9403 - Other furniture)
-- =====================================================
--
-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on wooden furniture',
--     '2025-01-01 00:00:00',
--     NULL,
--     '940310',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Section 301 List 3 tariff on Chinese furniture',
    '2018-09-24 00:00:00',
    NULL,
    '940310',
    13,
    63
);

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    25.0,
    'Additional tariff on kitchen cabinets and upholstered furniture',
    '2025-10-14 00:00:00',
    NULL,
    '940310',
    13,
    63
);

-- =====================================================
-- 15. SOFTWOOD TIMBER/LUMBER (HS 4407 - Wood sawn lengthwise)
-- =====================================================

-- INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
-- VALUES (
--     0.0,
--     'MFN baseline tariff on softwood timber',
--     '2025-01-01 00:00:00',
--     NULL,
--     '440700',
--     13,
--     63
-- );

INSERT INTO tariff (rate, description, start_date, end_date, hs_code, origin_country_id, destination_country_id)
VALUES (
    10.0,
    'Tariff on softwood timber and lumber products',
    '2025-10-14 00:00:00',
    NULL,
    '440711',
    13,
    63
);

-- =====================================================
-- EXAMPLE TARIFF CALCULATION QUERIES
-- =====================================================

-- Query to calculate TOTAL tariff on a specific product from China to USA:
-- This will sum all active tariffs for a given product and date

-- Example: Calculate total tariff on Chinese semiconductors (HS 854231) as of today
-- 
-- SELECT 
--   hs_code,
--   SUM(rate) as total_tariff_rate,
--   STRING_AGG(description, ' + ') as tariff_breakdown
-- FROM tariff
-- WHERE (hs_code = '854231' OR hs_code IS NULL)  -- Include universal tariffs (NULL hs_code)
--   AND origin_country_id = 2  -- China
--   AND destination_country_id = 63
--   AND start_date <= CURRENT_TIMESTAMP
--   AND (end_date IS NULL OR end_date >= CURRENT_TIMESTAMP)
-- GROUP BY hs_code;
--
-- Expected result for semiconductors (as of Oct 2025):
-- - MFN: 0%
-- - IEEPA Fentanyl: 20%
-- - Reciprocal: 10%
-- - Section 301: 50%
-- TOTAL: 80%

-- =====================================================
-- IMPORTANT NOTES FOR YOUR APP:
-- =====================================================
-- 1. UNIVERSAL TARIFFS (NULL hs_code):
--    - IEEPA Fentanyl (20%) applies to ALL Chinese imports
--    - Reciprocal (10%) applies to ALL Chinese imports (temporary)
--    Your query MUST include "OR hs_code IS NULL" to capture these
--
-- 2. SECTION 232 TARIFFS (Steel/Aluminum/Copper):
--    These apply ONLY to the metal content of products
--    Example: A $100 product with $40 of steel content:
--    - Section 232 (50%) applies to $40 = $20
--    - Other tariffs apply to full $100
--    You may need additional logic to handle this
--
-- 3. TARIFF STACKING:
--    US tariffs on China can reach 100%+ due to stacking:
--    Example for furniture:
--    - MFN: 0%
--    - IEEPA: 20%
--    - Reciprocal: 10%
--    - Section 301: 25%
--    - Additional furniture tariff: 25%
--    TOTAL: 80%
--
-- 4. EXEMPTIONS AND EXCLUSIONS:
--    Some products are exempt from reciprocal tariffs:
--    - Smartphones, computers, electronics (added April 11, 2025)
--    - These are tracked separately and not in this data
--
-- 5. EXPIRATION ON NOVEMBER 10, 2025:
--    The 10% reciprocal tariff expires. After that:
--    - May revert to 34% or even 125%
--    - Or may be extended by executive order
--    - Monitor news and update accordingly
--
-- 6. AVERAGE US TARIFF ON CHINA: 57.6% (as of Oct 2025)
--    This is the weighted average across all products
--
-- 7. FOR ACCURATE CALCULATIONS:
--    Always query by:
--    - Specific HS code
--    - Include NULL hs_code (universal tariffs)
--    - Filter by current date
--    - SUM all active tariff rates
--
-- 8. SECTION 301 LISTS:
--    Section 301 has 4 lists with different rates:
--    - List 1: 25% (imposed July 2018) - $34B of goods
--    - List 2: 25% (imposed Aug 2018) - $16B of goods
--    - List 3: 7.5% (imposed Sep 2018) - $200B of goods
--    - List 4: 7.5% (imposed Sep 2019) - $300B of goods
--    Each HS code may be on different lists
--    This data shows examples; expand as needed
