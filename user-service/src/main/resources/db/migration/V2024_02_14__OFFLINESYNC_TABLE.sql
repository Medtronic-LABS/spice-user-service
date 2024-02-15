CREATE TABLE public.offline_sync (
	id serial4 NOT NULL,
	request_data jsonb NULL,
	"type" varchar NULL,
	request_id varchar NULL,
	fhir_id varchar NULL,
	created_by int8 NOT NULL,
	updated_by int8 NOT NULL,
	created_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
	updated_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
	is_active bool DEFAULT true NULL,
	is_deleted bool DEFAULT false NULL,
	status varchar NULL,
	retry_attempts int4 DEFAULT 0 NULL,
	error_message varchar NULL,
	token varchar NULL,
	CONSTRAINT offline_sync_pkey PRIMARY KEY (id)
);