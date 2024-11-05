alter table "user" add column is_terms_and_conditions_accepted BOOLEAN DEFAULT false;

CREATE TABLE user_terms_and_conditions (
    id SERIAL PRIMARY KEY,
    form_input VARCHAR,
    country_id BIGINT, FOREIGN KEY(country_id) REFERENCES country(id),
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true
);