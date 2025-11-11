DELETE FROM bilateral_trade_term_hs_code;
DELETE FROM bilateral_trade_terms;
DELETE FROM hs_code;
DELETE FROM hs_heading;
DELETE FROM hs_category;
DELETE FROM bilateral_trade_term_type;
DELETE FROM country;

INSERT INTO hs_category (hs_cat_code, description) VALUES
('84', 'Nuclear reactors, boilers, machinery and mechanical appliances; parts thereof'),
('85', 'Electrical machinery and equipment and parts thereof; sound recorders and reproducers');

INSERT INTO hs_heading (hs_cat_code, hs_head_code, description) VALUES
('84', '71', 'Automatic data processing machines and units thereof'),
('85', '17', 'Telephone sets, including telephones for cellular networks'),
('85', '44', 'Insulated wire, cable and other insulated electric conductors');

INSERT INTO hs_code (hs_code, hs_sub_code, description, hs_cat_code, hs_head_code) VALUES
('847130', '30', 'Portable automatic data processing machines', '84', '71'),
('851712', '12', 'Telephones for cellular networks or for other wireless networks', '85', '17'),
('851770', '70', 'Parts of telephone sets', '85', '17'),
('854411', '11', 'Winding wire of copper', '85', '44'),
('854430', '30', 'Ignition wiring sets', '85', '44'),
('854449', '49', 'Other electric conductors, for a voltage not exceeding 1,000 V', '85', '44');

CREATE VIEW IF NOT EXISTS hs_code_flat AS
SELECT
    co.hs_code AS hs_code,
    co.hs_sub_code AS hs_sub_code,
    co.description AS item_desc,
    c.hs_cat_code AS chapter_code,
    c.description AS chapter_desc,
    h.hs_head_code AS heading_code,
    h.description AS heading_desc,
    CONCAT(c.hs_cat_code, h.hs_head_code) AS chapter_heading_code,
    CONCAT(c.hs_cat_code, h.hs_head_code, co.hs_sub_code) AS full_code,
    CONCAT(c.hs_cat_code, h.hs_head_code, '.', co.hs_sub_code) AS display_code
FROM hs_code co
JOIN hs_heading h ON h.hs_cat_code = co.hs_cat_code AND h.hs_head_code = co.hs_head_code
JOIN hs_category c ON c.hs_cat_code = co.hs_cat_code
ORDER BY c.hs_cat_code, h.hs_head_code, co.hs_sub_code;

INSERT INTO country (id, name, isocode) VALUES
(1, 'United States', 'US'),
(2, 'China', 'CN');

INSERT INTO bilateral_trade_term_type (type) VALUES ('tariff');
INSERT INTO bilateral_trade_term_type (type) VALUES ('tax');

INSERT INTO bilateral_trade_terms (tariff_id, rate, description, start_date, end_date, type, applies_to_all_hs_codes, origin_country_id, destination_country_id) VALUES
(1, 0.2, '20% tariff on specific Chinese electronics', '2025-01-01 00:00:00', NULL, 'tariff', FALSE, 2, 1), -- ID:1
(2, 1.0, '100% tariff on specific Chinese electronics', '2025-01-01 00:00:00', NULL, 'tariff', FALSE, 2, 1), -- ID:2
(3, 4.0, 'Expired 400% tariff on all Chinese goods', '2025-01-01 00:00:00', '2025-02-02 00:00:00', 'tariff', TRUE, 2, 1), -- ID:3
(4, 0.5, '50% tariff on all Chinese goods', '2025-01-01 00:00:00', NULL, 'tariff', TRUE, 2, 1), -- ID:4
(5, 0.05, '5% tax on all Chinese goods', '2025-01-01 00:00:00', NULL, 'tax', TRUE, 2, 1); -- ID:5

INSERT INTO bilateral_trade_term_hs_code (bilateral_trade_term_id, hs_code) VALUES
(1, '851712'),
(1, '854411'),
(2, '851712'),
(2, '854430');
