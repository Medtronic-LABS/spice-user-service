-- ------------------------------------------------------------------
-- childIllnessType other symptom migration
-- ------------------------------------------------------------------
CREATE TEMP TABLE tmp_child_illness_type_other_symptom (
    id BIGINT,
    name VARCHAR,
    type VARCHAR,
    category VARCHAR,
    display_order BIGINT,
    value VARCHAR,
    disease_type VARCHAR,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ,
    is_active BOOLEAN,
    is_deleted BOOLEAN,
    app_types VARCHAR[],
    categories JSONB,
    display_values JSONB
);

COPY tmp_child_illness_type_other_symptom
(id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values)
FROM stdin;
320	Other	childIllnessType	\N	11	other	\N	1	1	2026-04-16 12:00:00+00	2026-04-16 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "অন্যান্য"}
\.

INSERT INTO public.symptom
(id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values)
SELECT
    id, name, type, category, display_order, value, disease_type,
    COALESCE(created_by, 1),
    COALESCE(updated_by, COALESCE(created_by, 1)),
    COALESCE(created_at, CURRENT_TIMESTAMP),
    COALESCE(updated_at, COALESCE(created_at, CURRENT_TIMESTAMP)),
    COALESCE(is_active, true),
    COALESCE(is_deleted, false),
    app_types, categories, display_values
FROM tmp_child_illness_type_other_symptom
ON CONFLICT (id) DO UPDATE
SET name = EXCLUDED.name,
    type = EXCLUDED.type,
    category = EXCLUDED.category,
    display_order = EXCLUDED.display_order,
    value = EXCLUDED.value,
    disease_type = EXCLUDED.disease_type,
    created_by = EXCLUDED.created_by,
    updated_by = EXCLUDED.updated_by,
    created_at = EXCLUDED.created_at,
    updated_at = EXCLUDED.updated_at,
    is_active = EXCLUDED.is_active,
    is_deleted = EXCLUDED.is_deleted,
    app_types = EXCLUDED.app_types,
    categories = EXCLUDED.categories,
    display_values = EXCLUDED.display_values;

DROP TABLE tmp_child_illness_type_other_symptom;

SELECT setval(
    pg_get_serial_sequence('public.symptom', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.symptom), 1),
    true
);
