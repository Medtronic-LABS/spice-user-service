CREATE TABLE public.rx_buddy (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    relationship VARCHAR(100),
    other_relationship VARCHAR(100),
    phone_number VARCHAR(20),
    member_id VARCHAR(20),
    patient_member_id VARCHAR(20),
    household_id VARCHAR(20),
    village_id VARCHAR(20),
    is_monitor_sheet_provided BOOLEAN,
    next_visit_date TIMESTAMP,
    type VARCHAR(50),
    latitude VARCHAR(20),
    longitude VARCHAR(20),
    followup_id BIGINT,
    -- Audit fields
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);