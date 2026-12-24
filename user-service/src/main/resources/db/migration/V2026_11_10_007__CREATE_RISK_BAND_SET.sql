-- UHIS-3413: the risk thresholds (blood pressure, glucose) as data, one row per domain, so the server's risk calculation
-- and the handset read the same numbers and an admin can change them without a release. The seeded values are the
-- numbers the code had before, so nothing changes until someone edits a row. Where the server and the app used different
-- numbers for one boundary, each has its own name (server*, app*) until the clinical team decides. Mental-health bands
-- are not seeded: UHIS does not use them. Idempotent: the table is created if missing and a row is never overwritten.
CREATE TABLE IF NOT EXISTS public.risk_band_set (
    id         serial PRIMARY KEY,
    domain     varchar(64) NOT NULL UNIQUE,
    thresholds jsonb NOT NULL,
    version    integer NOT NULL DEFAULT 1,
    created_by bigint,
    updated_by bigint,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    is_active  boolean DEFAULT true,
    is_deleted boolean DEFAULT false
);

INSERT INTO public.risk_band_set (domain, thresholds, version, created_by, updated_by)
VALUES
    ('bloodPressure',
     '{"crisisSystolic":180,"crisisDiastolic":110,"hypotensionSystolic":90,"hypotensionDiastolic":60,"highSystolic":160,"highDiastolic":100,"raisedSystolic":140,"raisedDiastolic":90}'::jsonb,
     1, 1, 1),
    ('glucose',
     '{"hypoglycemia":3.9,"moderateFrom":13.9,"higherModerateFrom":16.7,"highAbove":27.8,"serverLowFrom":4.4,"serverFbsLowTo":7.2,"serverFbsRaisedFrom":7.3,"serverRbsLowTo":9.9,"serverRbsRaisedFrom":10.0,"appLowBandTo":4.5,"appFbsRaisedFrom":7.0,"appRbsRaisedAbove":9.9}'::jsonb,
     1, 1, 1)
ON CONFLICT (domain) DO NOTHING;
