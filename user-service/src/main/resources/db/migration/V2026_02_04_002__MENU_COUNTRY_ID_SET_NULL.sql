-- UC/maintenance: reset menu.country_id to NULL (keeps the FK but removes existing assignments)
-- Safe to run multiple times.

UPDATE public.menu
SET country_id = NULL
WHERE country_id IS NOT NULL;


