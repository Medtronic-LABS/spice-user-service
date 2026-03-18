-- Pre-seed clinical_workflow IDs required by form_meta migrations (V2026_03_17_001/003).
-- Must run before form_meta sync scripts to satisfy FK form_meta_clinical_workflow_id_fkey.
-- Maps dump-specific country_id=2 to Bangladesh by country name in target DB.

-- clinical_workflow
-- ------------------------------------------------------------------
CREATE TEMP TABLE tmp_uhis_clinical_workflow_20260317 (
    id BIGINT,
    name VARCHAR,
    module_type VARCHAR,
    workflow_name VARCHAR,
    display_order BIGINT,
    conditions JSONB,
    country_id BIGINT,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ,
    is_active BOOLEAN,
    is_deleted BOOLEAN,
    group_name VARCHAR,
    app_types VARCHAR[],
    is_read_only BOOLEAN,
    view_screens VARCHAR[],
    json_display_values JSONB,
    has_initial_value BOOLEAN,
    display_values JSONB
);

COPY tmp_uhis_clinical_workflow_20260317
(id, name, module_type, workflow_name, display_order, conditions, country_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, group_name, app_types, is_read_only, view_screens, json_display_values, has_initial_value, display_values)
FROM stdin;
18	Diabetics	clinical	glucoseLog	2	[{"gender": "male", "category": "ncd", "groupName": "NCD", "moduleType": "assessment"}, {"gender": "female", "category": "ncd", "groupName": "NCD", "moduleType": "assessment"}]	\N	1	1	2024-08-05 15:14:06.656+00	2024-08-05 15:14:06.656+00	t	f	ncd	{NON_COMMUNITY}	t	\N	\N	t	\N
19	Hypertension	clinical	bpLog	1	[{"gender": "male", "category": "ncd", "groupName": "NCD", "moduleType": "assessment"}, {"gender": "female", "category": "ncd", "groupName": "NCD", "moduleType": "assessment"}]	\N	1	1	2024-08-05 15:14:06.656+00	2024-08-05 15:14:06.656+00	t	f	ncd	{NON_COMMUNITY}	t	\N	\N	t	\N
5	Above 5 (General) 	clinical	ABOVE 5Y(GENERAL)	1	[{"moduleType": "medicalreview"}]	\N	\N	\N	2024-05-08 11:23:48.939+00	2024-05-08 11:23:48.939+00	f	f	\N	{COMMUNITY}	f	\N	\N	t	\N
2	ICCM	clinical	iccm	1	[{"gender": "male", "maxAge": 60, "minAge": 0, "moduleType": "assessment"}, {"gender": "female", "maxAge": 60, "minAge": 0, "moduleType": "assessment"}]	\N	\N	\N	2024-02-29 11:18:53.058+00	2024-02-29 11:18:53.058+00	f	f	\N	{COMMUNITY}	f	\N	\N	t	\N
13	Mental Health	clinical	phq4	3	[{"gender": "male", "category": "mentalHealth", "groupName": "Mental Health", "moduleType": "assessment"}, {"gender": "female", "category": "mentalHealth", "groupName": "Mental Health", "moduleType": "assessment"}]	\N	1	1	2024-08-05 15:14:06.656+00	2024-08-05 15:14:06.656+00	f	f	\N	{NON_COMMUNITY}	f	\N	\N	t	\N
14	Substance Abuse	clinical	substanceAbuse	7	[{"gender": "male", "category": "mentalHealth", "groupName": "Mental Health", "moduleType": "assessment"}, {"gender": "female", "category": "mentalHealth", "groupName": "Mental Health", "moduleType": "assessment"}]	\N	1	1	2024-08-05 15:14:06.656+00	2024-08-05 15:14:06.656+00	f	f	mentalHealth	{NON_COMMUNITY}	f	\N	\N	t	\N
15	Suicide Screener	clinical	suicideScreener	6	[{"gender": "male", "category": "mentalHealth", "groupName": "Mental Health", "moduleType": "assessment"}, {"gender": "female", "category": "mentalHealth", "groupName": "Mental Health", "moduleType": "assessment"}]	\N	1	1	2024-08-05 15:14:06.656+00	2024-08-05 15:14:06.656+00	f	f	mentalHealth	{NON_COMMUNITY}	f	\N	\N	t	\N
16	Pregnancy	clinical	pregnancy	4	[{"gender": "female", "category": "maternalHealth", "groupName": "Maternal Health", "moduleType": "assessment"}]	\N	1	1	2024-08-05 15:14:06.656+00	2024-08-05 15:14:06.656+00	f	f	maternalHealth	{NON_COMMUNITY}	f	\N	\N	t	\N
17	Pregnancy ANC	clinical	pregnancyAnc	5	[{"gender": "female", "category": "maternalHealth", "groupName": "Maternal Health", "moduleType": "assessment"}]	\N	1	1	2024-08-05 15:14:06.656+00	2024-08-05 15:14:06.656+00	f	f	maternalHealth	{NON_COMMUNITY}	f	\N	\N	t	\N
8	Mother and Neonate 	clinical	MOTHER & NEONATE	2	[{"moduleType": "medicalreview"}]	\N	\N	\N	2024-05-08 11:23:48.939+00	2024-05-08 11:23:48.939+00	f	f	\N	{COMMUNITY}	f	\N	\N	t	\N
3	OTHER SYMPTOMS	clinical	other_symptoms	4	[{"gender": "male", "maxAge": null, "minAge": 60, "moduleType": "assessment"}, {"gender": "female", "maxAge": null, "minAge": 60, "moduleType": "assessment"}]	\N	\N	\N	2024-03-07 07:19:46.797+00	2024-03-07 07:19:46.797+00	f	f	\N	{COMMUNITY}	f	\N	\N	t	\N
7	Under 5 (Age 2 months to 5 years) 	clinical	UNDER 5Y (2M TO 5Y)	4	[{"moduleType": "medicalreview"}]	\N	\N	\N	2024-05-08 11:23:48.939+00	2024-05-08 11:23:48.939+00	f	f	\N	{COMMUNITY}	f	\N	\N	t	\N
6	Under 5 (Age upto 2 months) 	clinical	UNDER 5Y AGE < 2M	3	[{"moduleType": "medicalreview"}]	\N	\N	\N	2024-05-08 11:23:48.939+00	2024-05-08 11:23:48.939+00	f	f	\N	{COMMUNITY}	f	\N	\N	t	\N
46	EPI	clinical	EPI	9	[{"moduleType": "medicalreview"}]	\N	\N	\N	2025-01-31 07:30:29.487+00	2025-01-31 07:30:29.487+00	f	f	\N	{COMMUNITY}	f	{}	\N	t	\N
4	RMNCH	clinical	rmnch	2	[{"gender": "male", "maxAge": 25, "minAge": 0, "subModule": "childhoodVisit", "moduleType": "assessment"}, {"gender": "female", "maxAge": 25, "minAge": 0, "subModule": "childhoodVisit", "moduleType": "assessment"}, {"gender": "female", "maxAge": 661, "minAge": 168, "moduleType": "assessment"}]	\N	\N	\N	2024-02-29 11:18:53.058+00	2024-02-29 11:18:53.058+00	t	f	\N	{COMMUNITY}	f	\N	\N	t	\N
21	NCD	clinical	ncd	11	[{"gender": "male", "maxAge": 1560, "minAge": 360, "moduleType": "assessment"}, {"gender": "female", "maxAge": null, "minAge": null, "moduleType": "assessment"}]	\N	\N	\N	2026-02-26 11:41:46.574743+00	2026-02-26 11:41:46.574743+00	t	f	\N	{COMMUNITY}	f	\N	\N	t	{"bn": "এনসিডি"}
101	PW Profile	clinical	pwProfile	7	[{"gender": "female", "maxAge": 661, "minAge": 168, "moduleType": "assessment"}]	\N	1	\N	2026-02-23 04:30:30.183516+00	2026-02-23 04:30:30.183516+00	t	f	\N	{COMMUNITY}	f	{}	\N	t	{"bn": "গর্ভবতী প্রোফাইল"}
100	Family Planning	clinical	family_planning	6	[{"gender": "female", "maxAge": 661, "minAge": 168, "moduleType": "assessment"}]	\N	1	1	2025-03-04 11:56:17.693407+00	2025-03-04 11:56:17.693407+00	t	f	\N	{COMMUNITY}	f	\N	\N	t	{"bn": "পরিবার পরিকল্পনা"}
48	TB	clinical	TB	8	[{"gender": "male", "maxAge": null, "minAge": 60, "moduleType": "assessment"}, {"gender": "female", "maxAge": null, "minAge": 60, "moduleType": "assessment"}, {"moduleType": "medicalreview"}]	\N	1	1	\N	\N	f	f	\N	{COMMUNITY}	f	\N	\N	t	\N
20	HIV	clinical	HIV	10	[{"moduleType": "medicalreview"}]	\N	\N	\N	2025-05-16 11:35:14.887627+00	2025-05-16 11:35:14.887627+00	f	f	\N	{COMMUNITY}	f	\N	\N	t	\N
102	Pregnancy Outcome	clinical	pregnancyOutcome	10	[{"gender": "female", "maxAge": 661, "minAge": 168, "moduleType": "assessment"}]	\N	1	\N	2026-02-23 04:30:30.183+00	2026-02-23 04:30:30.183+00	t	f	\N	{COMMUNITY}	f	{}	\N	t	{"bn": "গর্ভধারণের ফলাফল"}
22	Eye Care	clinical	eye_care	12	[{"gender": "male", "maxAge": null, "minAge": null, "moduleType": "assessment"}, {"gender": "female", "maxAge": null, "minAge": null, "moduleType": "assessment"}]	\N	\N	\N	2026-03-02 07:59:42.663933+00	2026-03-02 07:59:42.663933+00	t	f	\N	{COMMUNITY}	f	\N	\N	t	{"bn": "চোখের যত্ন"}
23	Cataract	clinical	cataract	13	[{"gender": "male", "maxAge": null, "minAge": null, "moduleType": "assessment"}, {"gender": "female", "maxAge": null, "minAge": null, "moduleType": "assessment"}]	\N	\N	\N	2026-03-02 08:01:48.263485+00	2026-03-02 08:01:48.263485+00	t	f	\N	{COMMUNITY}	f	\N	\N	t	{"bn": "ছানি"}
\.

WITH bangladesh AS (
    SELECT c.id
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
)
INSERT INTO public.clinical_workflow
(id, name, module_type, workflow_name, display_order, conditions, country_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, group_name, app_types, is_read_only, view_screens, json_display_values, has_initial_value, display_values)
SELECT
    cw.id,
    cw.name,
    cw.module_type,
    cw.workflow_name,
    cw.display_order,
    cw.conditions,
    CASE WHEN cw.country_id = 2 THEN b.id ELSE cw.country_id END AS country_id,
    COALESCE(cw.created_by, 1),
    COALESCE(cw.updated_by, COALESCE(cw.created_by, 1)),
    COALESCE(cw.created_at, CURRENT_TIMESTAMP),
    COALESCE(cw.updated_at, COALESCE(cw.created_at, CURRENT_TIMESTAMP)),
    COALESCE(cw.is_active, true),
    COALESCE(cw.is_deleted, false),
    cw.group_name,
    cw.app_types,
    cw.is_read_only,
    cw.view_screens,
    cw.json_display_values,
    cw.has_initial_value,
    cw.display_values
FROM tmp_uhis_clinical_workflow_20260317 cw
LEFT JOIN bangladesh b ON true
WHERE (cw.country_id IS NULL OR cw.country_id = 2 OR EXISTS (
      SELECT 1
      FROM public.country c
      WHERE c.id = cw.country_id
  ))
  AND (cw.country_id <> 2 OR b.id IS NOT NULL)
ON CONFLICT (id) DO UPDATE
SET name = EXCLUDED.name,
    module_type = EXCLUDED.module_type,
    workflow_name = EXCLUDED.workflow_name,
    display_order = EXCLUDED.display_order,
    conditions = EXCLUDED.conditions,
    country_id = EXCLUDED.country_id,
    created_by = EXCLUDED.created_by,
    updated_by = EXCLUDED.updated_by,
    created_at = EXCLUDED.created_at,
    updated_at = EXCLUDED.updated_at,
    is_active = EXCLUDED.is_active,
    is_deleted = EXCLUDED.is_deleted,
    group_name = EXCLUDED.group_name,
    app_types = EXCLUDED.app_types,
    is_read_only = EXCLUDED.is_read_only,
    view_screens = EXCLUDED.view_screens,
    json_display_values = EXCLUDED.json_display_values,
    has_initial_value = EXCLUDED.has_initial_value,
    display_values = EXCLUDED.display_values;

DROP TABLE tmp_uhis_clinical_workflow_20260317;

SELECT setval(
    pg_get_serial_sequence('public.clinical_workflow', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.clinical_workflow), 1),
    true
);
