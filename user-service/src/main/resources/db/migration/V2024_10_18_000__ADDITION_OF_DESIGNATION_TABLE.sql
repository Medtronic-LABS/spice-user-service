CREATE TABLE designation (
    id SERIAL PRIMARY KEY,
    name VARCHAR,
    country_id BIGINT,
    role_id BIGINT, FOREIGN KEY (role_id) REFERENCES role(id),
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false);

    ALTER TABLE "user"
        ADD COLUMN designation_id BIGINT;

    ALTER TABLE "user"
        ADD CONSTRAINT fk_designation
        FOREIGN KEY (designation_id)
        REFERENCES designation(id);
