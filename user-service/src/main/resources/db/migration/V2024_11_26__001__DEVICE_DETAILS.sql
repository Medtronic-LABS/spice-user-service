CREATE Table device_details (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  type varchar,
  model VARCHAR,
  version VARCHAR,
  aes_key VARCHAR,
  rsa_private_key VARCHAR,
  auth_tag VARCHAR,
  device_id VARCHAR,
  rsa_public_key VARCHAR,
  last_logged_in TIMESTAMP WITH TIME ZONE,
  ref_id varchar,
  user_id BIGINT ,FOREIGN KEY (user_id) REFERENCES "user"(id),
  tenant_id BIGINT,
  created_by BIGINT NOT NULL ,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE INDEX idx_device_id ON device_details (device_id);