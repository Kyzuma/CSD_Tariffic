-- Creates/updates the plain view and the materialized view together.
-- Safe for Flyway's default transactional mode (no CONCURRENTLY used here).

SET LOCAL search_path = public;

-------------------------------
-- 1) Plain view (read-through)
-------------------------------
CREATE OR REPLACE VIEW public.hs_code_flat AS
SELECT
  co.hs_code,                                   -- e.g. 010190
  co.hs_sub_code,                               -- e.g. 90
  co.description            AS item_desc,       -- e.g. "Other:"
  c.hs_cat_code             AS chapter_code,    -- e.g. 01
  c.description             AS chapter_desc,    -- e.g. "Live animals"
  h.hs_head_code            AS heading_code,    -- e.g. 01
  h.description             AS heading_desc,    -- e.g. "Live horses, asses, mules and hinnies:"
  -- safer concatenation that doesn't null-out if any piece is NULL
  concat(c.hs_cat_code, h.hs_head_code)                 AS chapter_heading_code, -- 0101
  concat(c.hs_cat_code, h.hs_head_code, co.hs_sub_code) AS full_code,            -- 010190
  -- Display helpers (pad sub to 2 digits just in case)
  format('%s%s.%s', c.hs_cat_code, h.hs_head_code, lpad(co.hs_sub_code, 2, '0')) AS display_code,
  -- Neat combined description
  trim(both ' ' from concat_ws(' ',
    nullif(h.description,''),
    nullif(co.description,'')
  )) AS combined_desc
FROM public.hs_code      co
JOIN public.hs_heading   h ON h.hs_cat_code  = co.hs_cat_code
                          AND h.hs_head_code = co.hs_head_code
JOIN public.hs_category  c ON c.hs_cat_code  = co.hs_cat_code
ORDER BY c.hs_cat_code, h.hs_head_code, co.hs_sub_code;

COMMENT ON VIEW public.hs_code_flat IS
'Harmonized System flattened view: joins hs_category (chapter), hs_heading (heading), and hs_code (item).';

------------------------------------------------------
-- 2) Materialized view (fast reads / keyset paging)
------------------------------------------------------
DROP MATERIALIZED VIEW IF EXISTS public.mv_hs_code_flat;

CREATE MATERIALIZED VIEW public.mv_hs_code_flat AS
SELECT *
FROM public.hs_code_flat
WITH NO DATA;  -- create structure first; populate after indexes if you like

COMMENT ON MATERIALIZED VIEW public.mv_hs_code_flat IS
'Materialized snapshot of hs_code_flat for low-latency reads and cursor pagination.';

--------------------------------
-- 3) Indexes on the MV
--------------------------------
-- Unique index enables REFRESH MATERIALIZED VIEW CONCURRENTLY in the future
CREATE UNIQUE INDEX mv_hs_code_flat_full_code_uidx
  ON public.mv_hs_code_flat (full_code);

-- (Optional) If you’ll add FTS later, create a tsv column + GIN index in a separate migration.

--------------------------------
-- 4) Initial populate
--------------------------------
REFRESH MATERIALIZED VIEW public.mv_hs_code_flat;

-- (Optional) Grants
-- GRANT SELECT ON public.hs_code_flat         TO app_readonly;
-- GRANT SELECT ON public.mv_hs_code_flat      TO app_readonly;
-- GRANT USAGE  ON SCHEMA public               TO app_readonly;
