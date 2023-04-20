CREATE TABLE inventory (
    id SERIAL PRIMARY KEY,
    medication_name VARCHAR NOT NULL,
    fill_prescription VARCHAR NOT NULL,
    inventory_id VARCHAR NOT NULL,
    product_number VARCHAR NOT NULL,
    notes VARCHAR,
    dispensed_quantity BIGINT NOT NULL,
    dispensed_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint NOT NULL,
    updated_by bigint NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE medication_country_detail ADD COLUMN product_number VARCHAR;

ALTER TABLE site ADD COLUMN is_qualipharm_enabled_site BOOLEAN;

ALTER TABLE site ADD COLUMN mfl_code VARCHAR;

ALTER TABLE country ADD COLUMN is_qualipharm_enabled BOOLEAN;
