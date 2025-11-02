-- Ensure VAT entries live in destination charges instead of country
INSERT INTO public.destination_charge_type (type)
VALUES ('VAT')
ON CONFLICT (type) DO NOTHING;

-- Insert VAT charge rows for countries that do not already have one
INSERT INTO public.destination_charges (country_id, tax_type, rate, applies_to_all_hs_codes)
SELECT c.id, 'VAT', COALESCE(c.vat_rate, 0), TRUE
FROM public.country c
WHERE NOT EXISTS (
    SELECT 1
    FROM public.destination_charges dc
    WHERE dc.country_id = c.id AND dc.tax_type = 'VAT'
);

-- Sync VAT rates for any existing destination charge entries
UPDATE public.destination_charges dc
SET rate = COALESCE(c.vat_rate, 0)
FROM public.country c
WHERE dc.country_id = c.id
  AND dc.tax_type = 'VAT';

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
