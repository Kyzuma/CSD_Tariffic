-- Ensure VAT entries live in destination charges instead of country
INSERT INTO public.destination_charge_type (type)
VALUES ('VAT')
ON CONFLICT (type) DO NOTHING;

DROP TABLE IF EXISTS tmp_vat_data;
CREATE TEMP TABLE tmp_vat_data (
    isocode TEXT PRIMARY KEY,
    rate NUMERIC(5,2)
);

INSERT INTO tmp_vat_data (isocode, rate) VALUES
    ('AF', 0.00),
    ('AL', 20.00),
    ('DZ', 19.00),
    ('AR', 21.00),
    ('AU', 10.00),
    ('AT', 20.00),
    ('BD', 15.00),
    ('BE', 21.00),
    ('BR', 7.00),
    ('BG', 20.00),
    ('CA', 5.00),
    ('CL', 19.00),
    ('CN', 13.00),
    ('CO', 19.00),
    ('HR', 25.00),
    ('CZ', 21.00),
    ('DK', 25.00),
    ('EG', 14.00),
    ('EE', 20.00),
    ('FI', 24.00),
    ('FR', 20.00),
    ('DE', 19.00),
    ('GR', 24.00),
    ('HU', 27.00),
    ('IS', 24.00),
    ('IN', 18.00),
    ('ID', 10.00),
    ('IE', 23.00),
    ('IL', 17.00),
    ('IT', 22.00),
    ('JP', 10.00),
    ('KZ', 12.00),
    ('KE', 14.00),
    ('LV', 21.00),
    ('LT', 21.00),
    ('LU', 17.00),
    ('MY', 10.00),
    ('MX', 16.00),
    ('NL', 21.00),
    ('NZ', 15.00),
    ('NG', 7.50),
    ('NO', 25.00),
    ('PK', 18.00),
    ('PH', 12.00),
    ('PL', 23.00),
    ('PT', 23.00),
    ('RO', 19.00),
    ('RU', 20.00),
    ('SA', 5.00),
    ('SG', 9.00),
    ('SK', 0.00),
    ('SI', 22.00),
    ('ZA', 15.00),
    ('KR', 10.00),
    ('ES', 21.00),
    ('SE', 25.00),
    ('CH', 7.70),
    ('TH', 7.00),
    ('TR', 18.00),
    ('UA', 20.00),
    ('AE', 5.00),
    ('GB', 20.00);

UPDATE public.country c
SET vat_rate = t.rate
FROM tmp_vat_data t
WHERE t.isocode = c.isocode;

-- Insert VAT charge rows for countries that do not already have one
INSERT INTO public.destination_charges (country_id, tax_type, rate, applies_to_all_hs_codes)
SELECT c.id, 'VAT', COALESCE(t.rate, c.vat_rate, 0), TRUE
FROM public.country c
LEFT JOIN tmp_vat_data t ON t.isocode = c.isocode
WHERE NOT EXISTS (
    SELECT 1
    FROM public.destination_charges dc
    WHERE dc.country_id = c.id AND dc.tax_type = 'VAT'
);

-- Sync VAT rates for any existing destination charge entries
UPDATE public.destination_charges dc
SET rate = COALESCE(t.rate, c.vat_rate, 0)
FROM public.country c
LEFT JOIN tmp_vat_data t ON t.isocode = c.isocode
WHERE dc.country_id = c.id
  AND dc.tax_type = 'VAT';

DROP TABLE tmp_vat_data;

-- Remove VAT column from country after migration
ALTER TABLE public.country
    DROP COLUMN IF EXISTS vat_rate;

-- Drop the foreign key that ties destination charges to products
ALTER TABLE public.destination_charges
    DROP CONSTRAINT IF EXISTS destination_charges_product_id_fkey;

-- Remove the product reference from destination charges
ALTER TABLE public.destination_charges
    DROP COLUMN IF EXISTS product_id;

-- Drop the product table itself
DROP TABLE IF EXISTS public.product;
