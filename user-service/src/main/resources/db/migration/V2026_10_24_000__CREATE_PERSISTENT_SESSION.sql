-- UHIS-2851: server-managed "Remember me" sessions. Only the SHA-256 of the opaque cookie token is stored.
CREATE TABLE IF NOT EXISTS persistent_session (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    family_id VARCHAR(36) NOT NULL,
    client VARCHAR,
    user_agent VARCHAR(512),
    ip_address VARCHAR(64),
    last_used_at TIMESTAMP WITH TIME ZONE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE,
    replaced_by BIGINT,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_persistent_session_token_hash ON persistent_session (token_hash);
CREATE INDEX IF NOT EXISTS ix_persistent_session_user_id ON persistent_session (user_id);
CREATE INDEX IF NOT EXISTS ix_persistent_session_family_id ON persistent_session (family_id);
CREATE INDEX IF NOT EXISTS ix_persistent_session_expires_at ON persistent_session (expires_at);

-- /refresh is called without an AuthCookie (it is what mints one), so it must be an open URI.
-- Both spellings of the service name exist in earlier migrations, so register both.
INSERT INTO api_role_permission (method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at)
SELECT 'POST', '/refresh', ARRAY[]::VARCHAR[], 'OPEN_URI', v.service_name, true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM (VALUES ('auth-service'), ('AUTH_SERVICE')) AS v(service_name)
WHERE NOT EXISTS (
    SELECT 1 FROM api_role_permission a
    WHERE a.method = 'POST' AND a.api = '/refresh' AND a.type = 'OPEN_URI' AND a.service_name = v.service_name
);
