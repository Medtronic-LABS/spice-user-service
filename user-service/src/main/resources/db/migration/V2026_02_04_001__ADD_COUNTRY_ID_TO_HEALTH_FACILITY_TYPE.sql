-- Add country_id column to health_facility_type table
ALTER TABLE public.health_facility_type
ADD COLUMN IF NOT EXISTS country_id BIGINT;

-- Add foreign key constraint
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_health_facility_type_country_id'
    ) THEN
        ALTER TABLE public.health_facility_type
            ADD CONSTRAINT fk_health_facility_type_country_id
            FOREIGN KEY (country_id) REFERENCES public.country(id);
    END IF;
END $$;

