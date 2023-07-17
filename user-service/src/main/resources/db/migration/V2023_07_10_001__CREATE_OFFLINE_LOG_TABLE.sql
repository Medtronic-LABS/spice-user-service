CREATE TABLE offline_log(
  id SERIAL PRIMARY KEY,
  type VARCHAR,
  app_version VARCHAR,
  status VARCHAR,
  message VARCHAR,
  country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
  site_id BIGINT, FOREIGN KEY (site_id) REFERENCES site(id),
  tenant_id BIGINT,
  details jsonb,
  logged_date_time TIMESTAMP WITH TIME ZONE,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_deleted BOOLEAN DEFAULT false,
  is_active BOOLEAN DEFAULT true
);

-- For McGovern
CREATE TABLE prediction_results (
    patient_track_id integer NOT NULL,
    screening_id integer,
    screen_enroll_score double precision,
    created_by bigint,
    updated_by bigint,
    created_at timestamp with time zone,
    updated_at timestamp with time zone
); 