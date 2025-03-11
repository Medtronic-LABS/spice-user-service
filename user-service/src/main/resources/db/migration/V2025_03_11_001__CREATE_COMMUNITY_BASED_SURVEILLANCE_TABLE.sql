CREATE TABLE community_based_surveillance (
    id BIGSERIAL PRIMARY KEY,
    member_id VARCHAR(255),
    village_id BIGINT,
    notifiable_conditions VARCHAR[],
    chw_id BIGINT,
    peer_supervisor_id BIGINT NOT NULL,
    is_viewed BOOLEAN NOT NULL DEFAULT false,
    other_notifiable_conditions VARCHAR,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);