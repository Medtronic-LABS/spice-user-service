WITH bangladesh AS (
    SELECT id AS country_id,
           tenant_id
    FROM country
    WHERE lower(name) = 'bangladesh'
      AND is_active = true
      AND is_deleted = false
    LIMIT 1
),
community_cultures AS (
    SELECT id AS culture_id
    FROM culture
    WHERE is_active = true
      AND is_deleted = false
      AND app_types && ARRAY['COMMUNITY']::varchar[]
),
target_rows AS (
    SELECT b.country_id,
           COALESCE(b.tenant_id, b.country_id) AS tenant_id,
           c.culture_id,
           t.type,
           cfg.category,
           cfg.form_input
    FROM bangladesh b
    CROSS JOIN community_cultures c
    CROSS JOIN (VALUES ('screening'), ('enrollment'), ('assessment')) AS t(type)
    CROSS JOIN (
        VALUES
            ('Input_form', '{"formLayout":[]}'),
            ('Consent_form', '')
    ) AS cfg(category, form_input)
)
INSERT INTO country_customization (
    form_input,
    type,
    category,
    is_default,
    tenant_id,
    country_id,
    created_by,
    updated_by,
    created_at,
    updated_at,
    is_deleted,
    is_active,
    culture_id,
    clinical_workflow_id
)
SELECT
    tr.form_input,
    tr.type,
    tr.category,
    false,
    tr.tenant_id,
    tr.country_id,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    false,
    true,
    tr.culture_id,
    NULL
FROM target_rows tr
WHERE NOT EXISTS (
    SELECT 1
    FROM country_customization cc
    WHERE cc.country_id = tr.country_id
      AND cc.culture_id = tr.culture_id
      AND lower(cc.category) = lower(tr.category)
      AND lower(cc.type) = lower(tr.type)
      AND cc.is_deleted = false
);
