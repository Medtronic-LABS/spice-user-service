CREATE TABLE public.rx_buddy_follow_up (
    id SERIAL PRIMARY KEY,
    rx_buddy_id INT,
    monitoring_sheet DATE [],
    is_symptoms_getting_worse BOOLEAN,
    had_reaction_to_your_medications BOOLEAN,
    latitude VARCHAR(20),
    longitude VARCHAR(20),
    followup_id BIGINT,
    next_visit_date TIMESTAMP WITH TIME ZONE,
    -- Audit fields
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    FOREIGN KEY (rx_buddy_id) REFERENCES rx_buddy(id)
);