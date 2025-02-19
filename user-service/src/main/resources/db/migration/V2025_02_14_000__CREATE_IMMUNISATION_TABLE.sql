CREATE TABLE immunisation_meta (
  id SERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  display_order INT4 NOT NULL,
  type VARCHAR(50) NOT NULL,
  value INT4 NOT NULL,
  dose_closure_weeks INT4 NOT NULL,
  created_by INT4 NOT NULL,
  updated_by INT4 NOT NULL,
  created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true NOT NULL,
  is_deleted BOOLEAN DEFAULT false NOT NULL
);

INSERT INTO public.immunisation_meta (name, display_order, type, value, dose_closure_weeks, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('BCG', 1, 'WEEK', 0, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('Polio-(OPV 0)', 2, 'WEEK', 0, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),

('Polio-(OPV 1)', 1, 'WEEK', 6, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('Penta 1', 2, 'WEEK', 6, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('PCV 1', 3, 'WEEK', 6, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('Rotavirus 1', 4, 'WEEK', 6, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),


('Polio-(OPV 2)', 1, 'WEEK', 10, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('Penta 2', 2, 'WEEK', 10, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('PCV 2', 3, 'WEEK', 10, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('Rotavirus 2', 4, 'WEEK', 10, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('IPTi1', 5, 'WEEK', 10, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),

('Polio-(OPV 3) + IPV', 1, 'WEEK', 14, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('Penta 3', 2, 'WEEK', 14, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('PCV 3', 3, 'WEEK', 14, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('IPTi2', 4, 'WEEK', 14, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),

('Vitamin A', 1, 'MONTH', 6, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),

('MR-1', 1, 'MONTH', 9, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('Yellow Fever', 2, 'MONTH', 9, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('IPTi3', 3, 'MONTH', 9, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),

('Vitamin A', 1, 'MONTH', 12, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('De-worming', 2, 'MONTH', 12, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),

('MR-2', 1, 'MONTH', 15, 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false);