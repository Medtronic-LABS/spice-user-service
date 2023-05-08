CREATE TABLE public.frequency_type (
	id SERIAL PRIMARY KEY,
	type varchar NULL,
	culture_id int8 NULL,
	culture_value varchar NULL,
	created_by int8 NOT NULL,
	updated_by int8 NOT NULL,
	created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
	is_active bool NOT NULL DEFAULT true,
	is_deleted bool NOT NULL DEFAULT false
);