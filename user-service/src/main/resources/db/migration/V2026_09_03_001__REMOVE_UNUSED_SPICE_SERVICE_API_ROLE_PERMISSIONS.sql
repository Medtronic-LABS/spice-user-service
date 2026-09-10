-- Remove API role permissions for spice-service endpoints confirmed unused by
-- the Android app, spice_web, and any cross-service caller (verified by audit),
-- and subsequently deleted from spice-service's controllers/services.
-- Companion to V2026_09_03_000, which covered the admin/user/notification/offline
-- endpoints from the same cleanup.

DELETE FROM public.api_role_permission
WHERE (api, service_name) IN (
    -- medical-review
    ('/medical-review/iccm-general/create', 'SPICE_SERVICE'),
    ('/medical-review/iccm-general/details', 'SPICE_SERVICE'),
    ('/medical-review/labour-mother-neonate/create', 'SPICE_SERVICE'),
    ('/medical-review/labour-mother-neonate/details', 'SPICE_SERVICE'),
    ('/medical-review/summary-create', 'SPICE_SERVICE'),
    ('/medical-review/iccm-under-2months/create', 'SPICE_SERVICE'),
    ('/medical-review/iccm-under-2months/details', 'SPICE_SERVICE'),
    ('/medical-review/anc-pregnancy/create', 'SPICE_SERVICE'),
    ('/medical-review/anc-pregnancy/details', 'SPICE_SERVICE'),
    ('/medical-review/pnc/create', 'SPICE_SERVICE'),
    ('/medical-review/pnc/details', 'SPICE_SERVICE'),
    ('/medical-review/weight', 'SPICE_SERVICE'),
    ('/medical-review/weight/create', 'SPICE_SERVICE'),
    ('/medical-review/bp', 'SPICE_SERVICE'),
    ('/medical-review/bp/create', 'SPICE_SERVICE'),
    ('/medical-review/iccm-under-5years/details', 'SPICE_SERVICE'),
    ('/medical-review/iccm-under-5years/create', 'SPICE_SERVICE'),
    ('/medical-review/history', 'SPICE_SERVICE'),
    ('/medical-review/birth-history', 'SPICE_SERVICE'),
    ('/medical-review/ncd/create', 'SPICE_SERVICE'),
    ('/medical-review/patient-status/create', 'SPICE_SERVICE'),
    ('/medical-review/ncd/history-list', 'SPICE_SERVICE'),
    ('/medical-review/get-instructions', 'SPICE_SERVICE'),
    ('/medical-review/count', 'SPICE_SERVICE'),
    ('/medical-review/update-view-status', 'SPICE_SERVICE'),
    ('/medical-review/patient-lifestyle-details', 'SPICE_SERVICE'),
    ('/medical-review/ncd/date/update', 'SPICE_SERVICE'),
    ('/medical-review/patient-status/details', 'SPICE_SERVICE'),
    ('/medical-review/height/create', 'SPICE_SERVICE'),
    ('/medical-review/height', 'SPICE_SERVICE'),
    ('/medical-review/bmi', 'SPICE_SERVICE'),
    ('/medical-review/bmi-history', 'SPICE_SERVICE'),
    ('/medical-review/tb/details', 'SPICE_SERVICE'),
    ('/medical-review/tb/create', 'SPICE_SERVICE'),
    ('/medical-review/patient-type/create', 'SPICE_SERVICE'),
    ('/medical-review/patient-type', 'SPICE_SERVICE'),
    ('/medical-review/bmi/create', 'SPICE_SERVICE'),
    ('/medical-review/family-planning/create', 'SPICE_SERVICE'),
    ('/medical-review/family-planning/details', 'SPICE_SERVICE'),
    ('/medical-review/emtct-visit/create', 'SPICE_SERVICE'),
    ('/medical-review/vital-details', 'SPICE_SERVICE'),
    ('/medical-review/who-clinical-stage/create', 'SPICE_SERVICE'),

    -- prescription-request / investigation
    ('/prescription-request/create', 'SPICE_SERVICE'),
    ('/prescription-request/remove', 'SPICE_SERVICE'),
    ('/prescription-request/history-list', 'SPICE_SERVICE'),
    ('/prescription-request/prediction', 'SPICE_SERVICE'),
    ('/prescription-request/regimen-list', 'SPICE_SERVICE'),
    ('/investigation/result/create', 'SPICE_SERVICE'),
    ('/investigation/prediction', 'SPICE_SERVICE'),
    ('/investigation/review', 'SPICE_SERVICE'),

    -- static-data
    ('/static-data/meta-data/iccm-abovefive', 'SPICE_SERVICE'),
    ('/static-data/meta-data/iccm-under-five-years', 'SPICE_SERVICE'),
    ('/static-data/meta-data/mother-neonate-anc', 'SPICE_SERVICE'),
    ('/static-data/meta-data/iccm-under-two-months', 'SPICE_SERVICE'),
    ('/static-data/meta-data/mother-neonate-pnc-mother', 'SPICE_SERVICE'),
    ('/static-data/meta-data/mother-neonate-pnc-baby', 'SPICE_SERVICE'),
    ('/static-data/meta-data/mother-delivery', 'SPICE_SERVICE'),
    ('/static-data/ncd-medical-review', 'SPICE_SERVICE'),
    ('/static-data/meta-data/hiv', 'SPICE_SERVICE'),
    ('/static-data/meta-data/family-planning', 'SPICE_SERVICE'),

    -- hiv (entire controller removed)
    ('/hiv/screening/create', 'SPICE_SERVICE'),
    ('/hiv/screening/detail', 'SPICE_SERVICE'),
    ('/hiv/medical-review/create', 'SPICE_SERVICE'),
    ('/hiv/medical-review/details', 'SPICE_SERVICE'),
    ('/hiv/opportunistic-infection-details', 'SPICE_SERVICE'),
    ('/hiv/cd4-details', 'SPICE_SERVICE'),
    ('/hiv/viral-load/recommendation', 'SPICE_SERVICE'),
    ('/hiv/viral-load/list', 'SPICE_SERVICE'),

    -- immunisation (entire controller removed)
    ('/immunisation/list', 'SPICE_SERVICE'),
    ('/immunisation/create', 'SPICE_SERVICE'),
    ('/immunisation/detail', 'SPICE_SERVICE'),
    ('/immunisation/summary-create', 'SPICE_SERVICE'),

    -- mentalhealth (entire controller removed)
    ('/mentalhealth/create', 'SPICE_SERVICE'),
    ('/mentalhealth/condition-create', 'SPICE_SERVICE'),
    ('/mentalhealth/details', 'SPICE_SERVICE'),
    ('/mentalhealth/condition-details', 'SPICE_SERVICE'),

    -- bplog / assessment
    ('/bplog/create', 'SPICE_SERVICE'),
    ('/assessment/glucose-log-create', 'SPICE_SERVICE'),

    -- patient
    ('/patient/patient-status', 'SPICE_SERVICE'),
    ('/patient/confirm-diagnosis', 'SPICE_SERVICE'),
    ('/patient/diagnosis-details', 'SPICE_SERVICE'),
    ('/patient/referral-tickets/create', 'SPICE_SERVICE'),
    ('/patient/get-diagnosis-details', 'SPICE_SERVICE'),
    ('/patient/pregnancy-anc-risk/update', 'SPICE_SERVICE'),
    ('/patient/calculate-wgs', 'SPICE_SERVICE'),
    ('/patient/delete', 'SPICE_SERVICE'),
    ('/patient/pregnancy-details', 'SPICE_SERVICE'),

    -- patient-transfer (entire controller removed)
    ('/patient-transfer/validate', 'SPICE_SERVICE'),
    ('/patient-transfer/create', 'SPICE_SERVICE'),
    ('/patient-transfer/list', 'SPICE_SERVICE'),
    ('/patient-transfer/notification-count', 'SPICE_SERVICE'),
    ('/patient-transfer/update', 'SPICE_SERVICE'),

    -- patient-treatment-plan
    ('/patient-treatment-plan/details', 'SPICE_SERVICE')
);
