ALTER TABLE IF EXISTS public.user_saved_tariffs
    DROP CONSTRAINT IF EXISTS user_saved_tariffs_tariff_id_fkey;

ALTER TABLE IF EXISTS public.user_saved_tariffs
    DROP COLUMN IF EXISTS tariff_id;
