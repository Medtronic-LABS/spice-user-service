-- Set country_id for Bangladesh community facility types created in V2026_02_04_000
-- Assumes country with id=2 exists.

UPDATE public.health_facility_type
SET country_id = 2
WHERE id IN (4, 5)
  AND (country_id IS NULL OR country_id <> 2)
  AND EXISTS (SELECT 1 FROM public.country WHERE id = 2);


