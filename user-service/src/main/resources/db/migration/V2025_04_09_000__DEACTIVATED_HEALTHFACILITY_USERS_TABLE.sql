CREATE TABLE public.deactivated_healthfacility_users (
	id serial PRIMARY KEY,
	health_facility_id int8 NOT NULL,
	users _int8 NULL,
	report_users _int8 NULL,
	insight_users _int8 NULL,
	created_by INT8 NOT NULL,
    updated_by INT8 NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);