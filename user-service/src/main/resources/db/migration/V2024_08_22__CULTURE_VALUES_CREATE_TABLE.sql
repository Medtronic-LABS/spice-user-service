CREATE TABLE public.culture_values (
	id serial4 NOT NULL,
	form_data_id int8 NULL,
	form_name varchar NULL,
	culture_id int8 NULL,
	culture_value varchar NULL,
	created_by int8 NOT NULL,
	updated_by int8 NOT NULL,
	created_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
	updated_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
	is_active bool DEFAULT true NOT NULL,
	is_deleted bool DEFAULT false NOT NULL,
	json_culture_value jsonb NULL,
	CONSTRAINT culture_values_pkey PRIMARY KEY (id)
);

