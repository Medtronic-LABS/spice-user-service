CREATE TABLE public.community_profile (
    id SERIAL PRIMARY KEY,
    description VARCHAR,
    register_completed TIMESTAMP,
    village_id VARCHAR,
    latitude VARCHAR(20),
    longitude VARCHAR(20),

    -- JSONB fields
    water_and_sanitation_facilities JSONB,
    infrastructure JSONB,
    emergency_management_plan JSONB,

    -- Audit fields
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);