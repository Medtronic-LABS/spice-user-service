--Add culture id
ALTER TABLE public.health_facility
ADD COLUMN culture_id BIGINT,
ADD CONSTRAINT fk_culture_id
FOREIGN KEY (culture_id) REFERENCES culture(id);