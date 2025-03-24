CREATE TABLE public.rx_buddy (
    id SERIAL NOT NULL,
    name VARCHAR(255),
    relationship VARCHAR(100),
    phone_number VARCHAR(20),
    member_id VARCHAR(20),
    patient_member_id VARCHAR(20),
    household_id VARCHAR(20),
    village_id VARCHAR(20),
    is_monitor_sheet_provided BOOLEAN,
    next_visit_date TIMESTAMP,
    monitoring_sheet TIMESTAMP [],
    is_symptoms_getting_worse BOOLEAN,
    had_reaction_to_your_medications BOOLEAN,
    type VARCHAR(50),
    -- Audit fields
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);