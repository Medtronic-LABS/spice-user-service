DROP TABLE IF EXISTS community_based_surveillance;

CREATE TABLE public.inapp_notification (
	id SERIAL PRIMARY KEY,
	form_data_id varchar NOT NULL,
	form_data jsonb NOT NULL,
	form_type varchar(255) NOT NULL,
	user_id bigint NOT NULL,
	is_viewed bool DEFAULT false NULL,
	created_by bigint NULL,
	updated_by bigint NULL,
	created_at timestamptz DEFAULT CURRENT_TIMESTAMP NULL,
	updated_at timestamptz DEFAULT CURRENT_TIMESTAMP NULL,
	is_active bool DEFAULT true NULL,
	is_deleted bool DEFAULT false NULL,
	CONSTRAINT inapp_notification_pkey PRIMARY KEY (id)
);