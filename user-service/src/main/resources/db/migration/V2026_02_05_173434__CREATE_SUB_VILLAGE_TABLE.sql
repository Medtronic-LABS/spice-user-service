CREATE TABLE sub_village(
    id SERIAL PRIMARY KEY,
    name VARCHAR,
    code VARCHAR,
    type VARCHAR,
    village_id BIGINT, FOREIGN KEY (village_id) REFERENCES village(id),
    country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
    district_id BIGINT, FOREIGN KEY (district_id) REFERENCES district(id),
    chiefdom_id BIGINT, FOREIGN KEY (chiefdom_id) REFERENCES chiefdom(id),
    tenant_id BIGINT,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

