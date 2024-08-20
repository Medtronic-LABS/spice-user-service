--Add country_id column to menu table
ALTER TABLE public.menu
ADD COLUMN country_id BIGINT,
ADD CONSTRAINT fk_country_id
FOREIGN KEY (country_id) REFERENCES country(id);