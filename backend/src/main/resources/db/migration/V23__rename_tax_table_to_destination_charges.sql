-- Introduce destination charge type reference table
CREATE TABLE public.destination_charge_type (
    type VARCHAR(50) PRIMARY KEY
);

INSERT INTO public.destination_charge_type (type)
SELECT DISTINCT tax_type
FROM public.tax;

-- Ensure tax_type values reference the lookup table
ALTER TABLE public.tax
    ADD CONSTRAINT tax_tax_type_fkey
        FOREIGN KEY (tax_type) REFERENCES public.destination_charge_type (type);

ALTER TABLE public.tax
    ADD COLUMN applies_to_all_hs_codes BOOLEAN NOT NULL DEFAULT TRUE;

-- Rename tax table and related sequence/constraints
ALTER TABLE public.tax
    RENAME TO destination_charges;

ALTER SEQUENCE public.tax_id_seq
    RENAME TO destination_charges_id_seq;

ALTER SEQUENCE public.destination_charges_id_seq
    OWNED BY public.destination_charges.id;

ALTER TABLE public.destination_charges
    ALTER COLUMN id SET DEFAULT nextval('public.destination_charges_id_seq');

ALTER TABLE public.destination_charges
    RENAME CONSTRAINT tax_pkey TO destination_charges_pkey;

ALTER TABLE public.destination_charges
    RENAME CONSTRAINT tax_country_id_fkey TO destination_charges_country_id_fkey;

ALTER TABLE public.destination_charges
    RENAME CONSTRAINT tax_product_id_fkey TO destination_charges_product_id_fkey;

ALTER TABLE public.destination_charges
    RENAME CONSTRAINT tax_tax_type_fkey TO destination_charges_tax_type_fkey;

-- Establish HS code linkage table (one-to-many)
CREATE TABLE public.destination_charge_hs_code (
    destination_charge_id BIGINT NOT NULL,
    hs_code VARCHAR(6) NOT NULL,
    PRIMARY KEY (destination_charge_id, hs_code),
    CONSTRAINT destination_charge_hs_code_destination_charge_id_fkey
        FOREIGN KEY (destination_charge_id)
        REFERENCES public.destination_charges (id)
        ON DELETE CASCADE,
    CONSTRAINT destination_charge_hs_code_hs_code_fkey
        FOREIGN KEY (hs_code)
        REFERENCES public.hs_code (hs_code)
);

UPDATE public.destination_charges
SET applies_to_all_hs_codes = FALSE
WHERE EXISTS (
    SELECT 1
    FROM public.destination_charge_hs_code c
    WHERE c.destination_charge_id = public.destination_charges.id
);

CREATE OR REPLACE FUNCTION public.sync_destination_charges_hs_flag()
RETURNS trigger AS $$
BEGIN
    IF (TG_OP = 'UPDATE' AND NEW.destination_charge_id <> OLD.destination_charge_id) THEN
        UPDATE public.destination_charges
        SET applies_to_all_hs_codes = NOT EXISTS (
            SELECT 1
            FROM public.destination_charge_hs_code c
            WHERE c.destination_charge_id = OLD.destination_charge_id
        )
        WHERE id = OLD.destination_charge_id;
    END IF;

    UPDATE public.destination_charges
    SET applies_to_all_hs_codes = NOT EXISTS (
        SELECT 1
        FROM public.destination_charge_hs_code c
        WHERE c.destination_charge_id = COALESCE(NEW.destination_charge_id, OLD.destination_charge_id)
    )
    WHERE id = COALESCE(NEW.destination_charge_id, OLD.destination_charge_id);

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_sync_destination_charges_hs_flag
AFTER INSERT OR UPDATE OR DELETE ON public.destination_charge_hs_code
FOR EACH ROW
EXECUTE FUNCTION public.sync_destination_charges_hs_flag();
