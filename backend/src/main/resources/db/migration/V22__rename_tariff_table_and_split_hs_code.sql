-- Introduce trade term type reference table
CREATE TABLE public.bilateral_trade_term_type (
    type VARCHAR(50) PRIMARY KEY
);

INSERT INTO public.bilateral_trade_term_type (type)
VALUES ('tariff');

-- Add type column to tariff table and backfill existing rows
ALTER TABLE public.tariff
    ADD COLUMN type VARCHAR(50) NOT NULL DEFAULT 'tariff';

ALTER TABLE public.tariff
    ADD COLUMN applies_to_all_hs_codes BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE public.tariff
    ADD CONSTRAINT tariff_type_fkey
        FOREIGN KEY (type) REFERENCES public.bilateral_trade_term_type (type);

-- Prepare for HS code split
ALTER TABLE public.tariff
    DROP CONSTRAINT IF EXISTS tariff_hs_code_fkey;

-- Rename tariff table and related database objects
ALTER TABLE public.tariff
    RENAME TO bilateral_trade_terms;

ALTER SEQUENCE public.tariff_tariff_id_seq
    RENAME TO bilateral_trade_terms_tariff_id_seq;

ALTER SEQUENCE public.bilateral_trade_terms_tariff_id_seq
    OWNED BY public.bilateral_trade_terms.tariff_id;

ALTER TABLE public.bilateral_trade_terms
    ALTER COLUMN tariff_id SET DEFAULT nextval('public.bilateral_trade_terms_tariff_id_seq');

ALTER TABLE public.bilateral_trade_terms
    RENAME CONSTRAINT tariff_pkey TO bilateral_trade_terms_pkey;

ALTER TABLE public.bilateral_trade_terms
    RENAME CONSTRAINT tariff_origin_country_id_fkey TO bilateral_trade_terms_origin_country_id_fkey;

ALTER TABLE public.bilateral_trade_terms
    RENAME CONSTRAINT tariff_destination_country_id_fkey TO bilateral_trade_terms_destination_country_id_fkey;

ALTER TABLE public.bilateral_trade_terms
    RENAME CONSTRAINT tariff_type_fkey TO bilateral_trade_terms_type_fkey;

-- Extract HS code relationship into its own table
CREATE TABLE public.bilateral_trade_term_hs_code (
    bilateral_trade_term_id INTEGER NOT NULL,
    hs_code VARCHAR(6) NOT NULL,
    PRIMARY KEY (bilateral_trade_term_id, hs_code),
    CONSTRAINT bilateral_trade_term_hs_code_term_id_fkey
        FOREIGN KEY (bilateral_trade_term_id)
        REFERENCES public.bilateral_trade_terms (tariff_id)
        ON DELETE CASCADE,
    CONSTRAINT bilateral_trade_term_hs_code_hs_code_fkey
        FOREIGN KEY (hs_code)
        REFERENCES public.hs_code (hs_code)
);

INSERT INTO public.bilateral_trade_term_hs_code (bilateral_trade_term_id, hs_code)
SELECT tariff_id, hs_code
FROM public.bilateral_trade_terms
WHERE hs_code IS NOT NULL;

UPDATE public.bilateral_trade_terms
SET applies_to_all_hs_codes = FALSE
WHERE EXISTS (
    SELECT 1
    FROM public.bilateral_trade_term_hs_code b
    WHERE b.bilateral_trade_term_id = public.bilateral_trade_terms.tariff_id
);

CREATE OR REPLACE FUNCTION public.sync_bilateral_trade_terms_hs_flag()
RETURNS trigger AS $$
BEGIN
    IF (TG_OP = 'UPDATE' AND NEW.bilateral_trade_term_id <> OLD.bilateral_trade_term_id) THEN
        UPDATE public.bilateral_trade_terms
        SET applies_to_all_hs_codes = NOT EXISTS (
            SELECT 1
            FROM public.bilateral_trade_term_hs_code b
            WHERE b.bilateral_trade_term_id = OLD.bilateral_trade_term_id
        )
        WHERE tariff_id = OLD.bilateral_trade_term_id;
    END IF;

    UPDATE public.bilateral_trade_terms
    SET applies_to_all_hs_codes = NOT EXISTS (
        SELECT 1
        FROM public.bilateral_trade_term_hs_code b
        WHERE b.bilateral_trade_term_id = COALESCE(NEW.bilateral_trade_term_id, OLD.bilateral_trade_term_id)
    )
    WHERE tariff_id = COALESCE(NEW.bilateral_trade_term_id, OLD.bilateral_trade_term_id);

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_sync_bilateral_trade_terms_hs_flag
AFTER INSERT OR UPDATE OR DELETE ON public.bilateral_trade_term_hs_code
FOR EACH ROW
EXECUTE FUNCTION public.sync_bilateral_trade_terms_hs_flag();

ALTER TABLE public.bilateral_trade_terms
    DROP COLUMN hs_code;
