-- V2026_03_16_002__SYNC_UHIS_FORM_META.sql
-- Purpose: Sync form_meta table with UHIS database dump
-- (uhis_db_2026-03-16_01-00-01.dump) for Bangladesh.
-- Idempotent: Safe to run multiple times without creating duplicates.

CREATE TEMP TABLE tmp_uhis_form_meta (
    id BIGINT,
    form_input TEXT,
    form_type VARCHAR,
    clinical_workflow_id BIGINT,
    is_active BOOLEAN,
    is_deleted BOOLEAN,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ,
    app_types VARCHAR[]
);

-- Insert form_meta records
INSERT INTO tmp_uhis_form_meta (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types)
VALUES
-- PNC Neonatal form (id=22, workflow=4 RMNCH)
(22, '{"formLayout":[{"familyOrder":0,"id":"pncNeonatal","orderId":1,"title":"PNC Visit - Neonate","viewType":"CardView"},{"id":"pncNeonateSigns","family":"pncNeonatal","fieldName":"pncNeonateSigns","orderId":2,"title":"Is the newborn baby experiencing any of these danger signs?","viewType":"DialogCheckbox","isMandatory":false,"isSummary":true,"titleSummary":"Danger Signs in newborn baby","hint":"Select Symptoms","localDataCache":"pncNeonateSigns","errorMessage":"Please select a valid option","visibility":"visible","condition":[{"eq":"Other","targetId":"otherPncNeonateSigns","visibility":"visible"}]},{"errorMessage":"Please enter a valid sign","family":"pncNeonatal","fieldName":"Other Signs","hint":"Enter Other Sign","id":"otherPncNeonateSigns","inputType":96,"isEnabled":true,"isMandatory":true,"isNeededDefault":true,"isNotDefault":false,"orderId":5,"isSummary":false,"title":"Other Signs","viewType":"EditText","isInfo":"gone","visibility":"gone"},{"family":"pncNeonatal","fieldName":"newbornReferredToSBCU","id":"newbornReferredToSBCU","condition":[],"orderId":4,"errorMessage":"Please select a valid option","isEnabled":true,"isMandatory":true,"isNeededDefault":true,"isSummary":true,"isBooleanAnswer":true,"optionsList":[{"id":true,"name":"Yes"},{"id":false,"name":"No"}],"optionType":"boolean","readOnly":true,"viewType":"SingleSelectionView","title":"Newborn referred to Special Baby Care Unit (SBCU)","visibility":"visible"},{"family":"pncNeonatal","fieldName":"lowBirthWeight","id":"lowBirthWeight","condition":[],"orderId":4,"errorMessage":"Please select a valid option","isEnabled":true,"isMandatory":true,"isNeededDefault":true,"isSummary":true,"isBooleanAnswer":true,"optionsList":[{"id":true,"name":"Yes"},{"id":false,"name":"No"}],"optionType":"boolean","readOnly":true,"viewType":"SingleSelectionView","title":"Low birth weight","visibility":"visible"},{"family":"pncNeonatal","fieldName":"deathOfNewborn","id":"deathOfNewborn","condition":[],"orderId":4,"errorMessage":"Please select a valid option","isEnabled":true,"isMandatory":true,"isNeededDefault":true,"isSummary":true,"isBooleanAnswer":true,"optionsList":[{"id":true,"name":"Yes"},{"id":false,"name":"No"}],"optionType":"boolean","readOnly":true,"viewType":"SingleSelectionView","title":"Death of newborn","visibility":"visible"}],"time":1658993682722}',
 'pncNeonatal', 4, true, false, NULL, NULL, '2024-06-11 09:45:45.116172+00', '2024-06-11 09:45:45.116172+00', ARRAY['COMMUNITY']::varchar[]);

-- Upsert form_meta from temp table
INSERT INTO public.form_meta
    (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted,
     created_by, updated_by, created_at, updated_at, app_types)
SELECT
    t.id,
    t.form_input,
    t.form_type,
    t.clinical_workflow_id,
    t.is_active,
    t.is_deleted,
    COALESCE(t.created_by, 1),
    COALESCE(t.updated_by, 1),
    COALESCE(t.created_at, CURRENT_TIMESTAMP),
    COALESCE(t.updated_at, CURRENT_TIMESTAMP),
    t.app_types
FROM tmp_uhis_form_meta t
ON CONFLICT (id) DO UPDATE
SET form_input           = EXCLUDED.form_input,
    form_type            = EXCLUDED.form_type,
    clinical_workflow_id = EXCLUDED.clinical_workflow_id,
    is_active            = EXCLUDED.is_active,
    is_deleted           = EXCLUDED.is_deleted,
    created_by           = COALESCE(form_meta.created_by, EXCLUDED.created_by),
    updated_by           = EXCLUDED.updated_by,
    created_at           = COALESCE(form_meta.created_at, EXCLUDED.created_at),
    updated_at           = CURRENT_TIMESTAMP,
    app_types            = EXCLUDED.app_types;

DROP TABLE tmp_uhis_form_meta;

-- Reset sequence
SELECT setval(
    pg_get_serial_sequence('public.form_meta', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.form_meta), 1),
    true
);
