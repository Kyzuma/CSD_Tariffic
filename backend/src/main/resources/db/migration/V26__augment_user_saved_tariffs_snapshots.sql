ALTER TABLE public.user_saved_tariffs
    ADD COLUMN origin_country_name TEXT,
    ADD COLUMN origin_country_iso VARCHAR(3),
    ADD COLUMN destination_country_name TEXT,
    ADD COLUMN destination_country_iso VARCHAR(3),
    ADD COLUMN hs_code_label TEXT,
    ADD COLUMN tariff_rate NUMERIC(19, 4);

UPDATE public.user_saved_tariffs ust
SET
    origin_country_name = oc.name,
    origin_country_iso = oc.isocode,
    destination_country_name = dc.name,
    destination_country_iso = dc.isocode,
    tariff_rate = bt.rate,
    hs_code_label = CASE
        WHEN bt.applies_to_all_hs_codes THEN 'All HS codes'
        ELSE (
            SELECT STRING_AGG(hs.hs_code, ', ' ORDER BY hs.hs_code)
            FROM public.bilateral_trade_term_hs_code bthc
            JOIN public.hs_code hs ON hs.hs_code = bthc.hs_code
            WHERE bthc.bilateral_trade_term_id = bt.tariff_id
        )
    END
FROM public.bilateral_trade_terms bt
LEFT JOIN public.country oc ON oc.id = bt.origin_country_id
LEFT JOIN public.country dc ON dc.id = bt.destination_country_id
WHERE bt.tariff_id = ust.tariff_id;

UPDATE public.user_saved_tariffs
SET hs_code_label = 'All HS codes'
WHERE hs_code_label IS NULL;
