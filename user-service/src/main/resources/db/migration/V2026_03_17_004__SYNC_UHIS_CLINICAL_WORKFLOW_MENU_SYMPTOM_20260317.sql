-- Final-state reconciliation for clinical_workflow, menu and symptom
-- based on uhis_db_2026-03-17_01-00-01.dump.
-- Maps dump-specific country_id=2 to Bangladesh by country name in target DB.
-- Idempotent: upserts by primary key id.

-- ------------------------------------------------------------------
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

-- ------------------------------------------------------------------
-- menu
-- ------------------------------------------------------------------
CREATE TEMP TABLE tmp_uhis_menu_20260317 (
    id BIGINT,
    role_name VARCHAR,
    menu JSONB,
    meta VARCHAR[],
    meta_forms VARCHAR[],
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ,
    is_active BOOLEAN,
    is_deleted BOOLEAN,
    country_id BIGINT,
    app_types VARCHAR[],
    json_display_values JSONB
);

COPY tmp_uhis_menu_20260317
(id, role_name, menu, meta, meta_forms, created_by, updated_by, created_at, updated_at, is_active, is_deleted, country_id, app_types, json_display_values)
FROM stdin;
11	HEALTH_FACILITY_ADMIN	[{"BY_HEALTH_FACILITY": [{"name": "HEALTH_FACILITY_SUMMARY", "order": 1, "route": "/health-facility/:healthFacilityId/:tenantId", "displayName": "Health Facility"}, {"name": "USERS_BY_HEALTH_FACILITY", "order": 2, "route": "/health-facility/:healthFacilityId/:tenantId/user", "displayName": "Users"}]}]	\N	\N	\N	\N	2024-08-22 04:14:38.03+00	2024-08-22 04:14:38.03+00	t	f	\N	{COMMUNITY}	\N
13	PEER_SUPERVISOR	[{"name": "PERFORMANCE MONITORING", "type": "main", "order": 10}]	{Symptoms}	\N	\N	\N	2024-08-08 16:23:31.027+00	2024-08-08 16:23:31.027+00	t	f	\N	{COMMUNITY}	\N
12	CHW	[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 3, "displayValue": "সেবা গ্রহণকারীা"}]	{Symptoms}	\N	\N	\N	2024-02-06 19:32:16.837+00	2024-02-06 19:32:16.837+00	t	f	\N	{COMMUNITY}	\N
14	SUPER_ADMIN	[{"BY_BRANCH": [{"name": "REGION", "order": 1, "route": "/region/:regionId/:tenantId", "displayName": "Region"}, {"name": "BRANCH", "order": 2, "route": "/region/:regionId/:tenantId/branch", "displayName": "Branch"}, {"name": "LAB_TEST_DATABASE_BY_REGION", "order": 3, "route": "/region/:regionId/:tenantId/lab-test", "displayName": "Lab/Imaging Database"}, {"name": "MEDICATION_DATABASE_BY_REGION", "order": 4, "route": "/region/:regionId/:tenantId/medication/list", "displayName": "Medication Database"}, {"name": "HEALTH_FACILITY_BY_REGION", "order": 5, "route": "/region/:regionId/:tenantId/health-facility", "displayName": "Health Facility"}, {"name": "USERS_BY_REGION", "order": 6, "route": "/region/:regionId/:tenantId/user", "displayName": "Users"}], "BY_REGION": [{"name": "REGION", "order": 1, "route": "/region/:regionId/:tenantId", "displayName": "Region"}, {"name": "BRANCH", "order": 2, "route": "/region/:regionId/:tenantId/branch", "displayName": "Branch"}, {"name": "LAB_TEST_DATABASE_BY_REGION", "order": 3, "route": "/region/:regionId/:tenantId/lab-test", "displayName": "Lab/Imaging Database"}, {"name": "MEDICATION_DATABASE_BY_REGION", "order": 4, "route": "/region/:regionId/:tenantId/medication/list", "displayName": "Medication Database"}, {"name": "HEALTH_FACILITY_BY_REGION", "order": 5, "route": "/region/:regionId/:tenantId/health-facility", "displayName": "Health Facility"}, {"name": "USERS_BY_REGION", "order": 6, "route": "/region/:regionId/:tenantId/user", "displayName": "Users"}], "BY_HEALTH_FACILITY": [{"name": "REGION", "order": 1, "route": "/region/:regionId/:tenantId", "displayName": "Region"}, {"name": "BRANCH", "order": 2, "route": "/region/:regionId/:tenantId/branch", "displayName": "Branch"}, {"name": "LAB_TEST_DATABASE_BY_REGION", "order": 3, "route": "/region/:regionId/:tenantId/lab-test", "displayName": "Lab/Imaging Database"}, {"name": "MEDICATION_DATABASE_BY_REGION", "order": 4, "route": "/region/:regionId/:tenantId/medication/list", "displayName": "Medication Database"}, {"name": "HEALTH_FACILITY_BY_REGION", "order": 5, "route": "/region/:regionId/:tenantId/health-facility", "displayName": "Health Facility"}, {"name": "USERS_BY_REGION", "order": 6, "route": "/region/:regionId/:tenantId/user", "displayName": "Users"}]}]	\N	\N	\N	\N	2024-08-22 04:14:38.03+00	2026-03-12 12:16:55.798583+00	t	f	\N	{COMMUNITY}	\N
15	SUPER_USER	[{"BY_BRANCH": [{"name": "REGION", "order": 1, "route": "/region/:regionId/:tenantId", "displayName": "Region"}, {"name": "BRANCH", "order": 2, "route": "/region/:regionId/:tenantId/branch", "displayName": "Branch"}, {"name": "LAB_TEST_DATABASE_BY_REGION", "order": 3, "route": "/region/:regionId/:tenantId/lab-test", "displayName": "Lab/Imaging Database"}, {"name": "MEDICATION_DATABASE_BY_REGION", "order": 4, "route": "/region/:regionId/:tenantId/medication/list", "displayName": "Medication Database"}, {"name": "HEALTH_FACILITY_BY_REGION", "order": 5, "route": "/region/:regionId/:tenantId/health-facility", "displayName": "Health Facility"}, {"name": "USERS_BY_REGION", "order": 6, "route": "/region/:regionId/:tenantId/user", "displayName": "Users"}], "BY_REGION": [{"name": "REGION", "order": 1, "route": "/region/:regionId/:tenantId", "displayName": "Region"}, {"name": "BRANCH", "order": 2, "route": "/region/:regionId/:tenantId/branch", "displayName": "Branch"}, {"name": "LAB_TEST_DATABASE_BY_REGION", "order": 3, "route": "/region/:regionId/:tenantId/lab-test", "displayName": "Lab/Imaging Database"}, {"name": "MEDICATION_DATABASE_BY_REGION", "order": 4, "route": "/region/:regionId/:tenantId/medication/list", "displayName": "Medication Database"}, {"name": "HEALTH_FACILITY_BY_REGION", "order": 5, "route": "/region/:regionId/:tenantId/health-facility", "displayName": "Health Facility"}, {"name": "USERS_BY_REGION", "order": 6, "route": "/region/:regionId/:tenantId/user", "displayName": "Users"}], "BY_HEALTH_FACILITY": [{"name": "REGION", "order": 1, "route": "/region/:regionId/:tenantId", "displayName": "Region"}, {"name": "BRANCH", "order": 2, "route": "/region/:regionId/:tenantId/branch", "displayName": "Branch"}, {"name": "LAB_TEST_DATABASE_BY_REGION", "order": 3, "route": "/region/:regionId/:tenantId/lab-test", "displayName": "Lab/Imaging Database"}, {"name": "MEDICATION_DATABASE_BY_REGION", "order": 4, "route": "/region/:regionId/:tenantId/medication/list", "displayName": "Medication Database"}, {"name": "HEALTH_FACILITY_BY_REGION", "order": 5, "route": "/region/:regionId/:tenantId/health-facility", "displayName": "Health Facility"}, {"name": "USERS_BY_REGION", "order": 6, "route": "/region/:regionId/:tenantId/user", "displayName": "Users"}]}]	\N	\N	\N	\N	2024-08-22 04:14:38.03+00	2026-03-12 12:16:55.798583+00	t	f	\N	{COMMUNITY}	\N
16	SHASTIYA_KORMI	[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 3, "displayValue": "সেবা গ্রহণকারীা"}]	{Symptoms}	\N	\N	\N	2024-02-06 19:32:16.837+00	2024-02-06 19:32:16.837+00	t	f	2	{COMMUNITY}	\N
\.

WITH bangladesh AS (
    SELECT c.id
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
)
INSERT INTO public.menu
(id, role_name, menu, meta, meta_forms, created_by, updated_by, created_at, updated_at, is_active, is_deleted, country_id, app_types, json_display_values)
SELECT
    m.id,
    m.role_name,
    m.menu,
    m.meta,
    m.meta_forms,
    COALESCE(m.created_by, 1),
    COALESCE(m.updated_by, COALESCE(m.created_by, 1)),
    COALESCE(m.created_at, CURRENT_TIMESTAMP),
    COALESCE(m.updated_at, COALESCE(m.created_at, CURRENT_TIMESTAMP)),
    COALESCE(m.is_active, true),
    COALESCE(m.is_deleted, false),
    CASE WHEN m.country_id = 2 THEN b.id ELSE m.country_id END AS country_id,
    m.app_types,
    m.json_display_values
FROM tmp_uhis_menu_20260317 m
LEFT JOIN bangladesh b ON true
WHERE (m.country_id IS NULL OR m.country_id = 2 OR EXISTS (
      SELECT 1
      FROM public.country c
      WHERE c.id = m.country_id
  ))
  AND (m.country_id <> 2 OR b.id IS NOT NULL)
ON CONFLICT (id) DO UPDATE
SET role_name = EXCLUDED.role_name,
    menu = EXCLUDED.menu,
    meta = EXCLUDED.meta,
    meta_forms = EXCLUDED.meta_forms,
    created_by = EXCLUDED.created_by,
    updated_by = EXCLUDED.updated_by,
    created_at = EXCLUDED.created_at,
    updated_at = EXCLUDED.updated_at,
    is_active = EXCLUDED.is_active,
    is_deleted = EXCLUDED.is_deleted,
    country_id = EXCLUDED.country_id,
    app_types = EXCLUDED.app_types,
    json_display_values = EXCLUDED.json_display_values;

DROP TABLE tmp_uhis_menu_20260317;

-- ------------------------------------------------------------------
-- symptom
-- ------------------------------------------------------------------
CREATE TEMP TABLE tmp_uhis_symptom_20260317 (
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

COPY tmp_uhis_symptom_20260317
(id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values)
FROM stdin;
105	None	Mother	LabourDelivery	1	none	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
106	Anemia	Mother	LabourDelivery	2	anemia	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
107	Eclampsia	Mother	LabourDelivery	3	eclampsia	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
108	Other	Mother	LabourDelivery	4	other	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
109	Delayed crying	Neonate	LabourDelivery	1	delayedCrying	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
110	Difficulty breathing	Neonate	LabourDelivery	2	difficultyBreathing	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
111	Breast-fed within 1 hour	Neonate	LabourDelivery	3	breast-FedWithin1Hour	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
112	HIV Exposed	Neonate	LabourDelivery	4	hivExposed	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
114	Still alive after 24 hours	Neonate	LabourDelivery	5	stillAliveAfter24Hours	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
115	If HIV exposed, nevirapine syrup administered	Neonate	LabourDelivery	6	ifHivExposed,NevirapineSyrupAdministered	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
116	Rescussitated (only shown if delayed and/or difficult breathing present)	Neonate	LabourDelivery	7	rescussitated	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
117	Kangaroo mother care initiated	Neonate	LabourDelivery	8	kangarooMotherCareInitiated	\N	\N	\N	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
119	Chest pain or discomfort	Hypertension	RED_RISK	6	chestPainOrDiscomfort	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
120	Frequent urination	Diabetes	RED_RISK	11	frequentUrination	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
121	Slow healing or infected foot wound	Diabetes	RED_RISK	14	slowHealingOrInfectedFootWound	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
122	Seizures	Hypertension	RED_RISK	2	seizures	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
123	Foot numbness, tingling, and/ or pain	Diabetes	RED_RISK	15	footNumbness,Tingling,And/OrPain	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
124	Swelling of tongue or lips	Hypertension	RED_RISK	7	swellingOfTongueOrLips	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
125	Significant hunger	Diabetes	RED_RISK	13	significantHunger	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
126	No symptoms	Hypertension	NON_RED_RISK	10	noSymptoms	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
127	No symptoms	Diabetes	NON_RED_RISK	18	noSymptoms	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
141	Swelling of limbs	Hypertension	RED_RISK	4	swellingOfLimbs	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
142	Unplanned weight loss	Diabetes	RED_RISK	17	unplannedWeightLoss	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
143	Blurry vision, Sudden vision loss	Hypertension	RED_RISK	3	blurryVision,SuddenVisionLoss	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
144	Shortness of breath with usual activities	Hypertension	RED_RISK	9	shortnessOfBreathWithUsualActivities	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
145	Palpitations or irregular heart beats	Hypertension	RED_RISK	8	palpitationsOrIrregularHeartBeats	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
146	Dizziness upon standing up	Hypertension	RED_RISK	5	dizzinessUponStandingUp	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
147	Fainting	Hypertension	RED_RISK	1	fainting	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
148	Excessive thirst	Diabetes	RED_RISK	12	excessiveThirst	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
1	Other	diarrhoeaSigns	\N	13	other	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
170	None	illness	\N	11	none	\N	\N	\N	2026-02-23 06:12:01.667909+00	2026-02-23 06:12:01.667909+00	t	f	{COMMUNITY}	\N	\N
128	Convulsions	PregnancySymptoms	\N	2	convulsions	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
129	Headache	PregnancySymptoms	\N	3	headache	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
130	Blurred vision/difficulty seeing clearly	PregnancySymptoms	\N	4	blurredVision/DifficultySeeingClearly	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
131	Reduced/absent baby movements	PregnancySymptoms	\N	5	reduced/AbsentBabyMovements	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
132	Fatigue/feeling tired/feeling ill/weak	PregnancySymptoms	\N	6	fatigue/FeelingTired/FeelingIll/Weak	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
133	Difficulty breathing/fast breathing/cough/chest pain	PregnancySymptoms	\N	7	difficultyBreathing/FastBreathing/Cough/ChestPain	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
134	Breaking of water	PregnancySymptoms	\N	8	breakingOfWater	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
135	Pain in the abdomen	PregnancySymptoms	\N	9	painInTheAbdomen	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
136	Fever/hotness of body	PregnancySymptoms	\N	10	fever/HotnessOfBody	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
137	Swelling of the legs/hands/face	PregnancySymptoms	\N	11	swellingOfTheLegs/Hands/Face	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
138	Painful/burning feeling when passing urine	PregnancySymptoms	\N	12	painful/BurningFeelingWhenPassingUrine	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
139	Vaginal discharge/itchiness	PregnancySymptoms	\N	13	vaginalDischarge/Itchiness	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
140	No symptoms	PregnancySymptoms	\N	14	noSymptoms	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
149	Numbness on side of body/limb	Hypertension	RED_RISK	4	numbnessOnSideOfBody/Limb	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
150	Significant fatigue or weakness	Diabetes	RED_RISK	16	significantFatigueOrWeakness	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
151	Other	Diabetes	RED_RISK	19	other	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
152	Other	Hypertension	RED_RISK	11	other	\N	1	1	\N	\N	t	f	{NON_COMMUNITY}	\N	\N
2	No symptoms	diarrhoeaSigns	\N	12	noSymptoms	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
3	Body swelling	otherSymptoms	\N	4	bodySwelling	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
4	Chest pain	otherSymptoms	\N	3	chestPain	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
5	Difficulty in breathing	otherSymptoms	\N	2	difficultyInBreathing	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
6	Burns	otherSymptoms	\N	9	burns	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
7	Pain on passing urine	otherSymptoms	\N	12	painOnPassingUrine	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
8	Other	otherSymptoms	\N	15	other	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
9	Body swelling	general symptoms	\N	1	bodySwelling	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
10	Chest pain	general symptoms	\N	2	chestPain	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
11	Severe headache	ncd	\N	1	severeHeadache	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
12	Bleeding	ncd	\N	2	bleeding	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
13	Other	general symptoms	\N	4	other	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
14	Other	ncd	\N	4	other	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
15	No symptoms	general symptoms	\N	3	noSymptoms	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
16	No symptoms	ncd	\N	3	noSymptoms	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
17	Sunken eyes	diarrhoeaSigns	\N	1	sunkenEyes	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
18	No tears when crying	diarrhoeaSigns	\N	2	noTearsWhenCrying	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
19	Unable to or drinking poorly	diarrhoeaSigns	\N	5	unableToOrDrinkingPoorly	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
20	Little or no urine	diarrhoeaSigns	\N	3	littleOrNoUrine	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
21	Unusually sleepy or unconscious	diarrhoeaSigns	\N	4	unusuallySleepyOrUnconscious	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
22	Skin pinch going back very slowly	diarrhoeaSigns	\N	6	skinPinchGoingBackVerySlowly	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
23	Very thirsty	diarrhoeaSigns	\N	7	veryThirsty	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
24	Abdominal pain	otherSymptoms	\N	1	abdominalPain	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
25	Vaginal bleeding	ancSigns	\N	1	vaginalBleeding	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
26	Convulsions	ancSigns	\N	2	convulsions	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
27	Headache	ancSigns	\N	3	headache	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
28	No symptoms	otherSymptoms	\N	14	noSymptoms	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
29	Cord stump swollen or red	pncNeonateSigns	\N	7	cordStumpSwollenOrRed	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
30	Yellow soles	pncNeonateSigns	\N	8	yellowSoles	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
31	Body feels hot or cold	pncNeonateSigns	\N	9	bodyFeelsHotOrCold	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
32	No symptoms	pncNeonateSigns	\N	10	noSymptoms	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
33	Breaking of water	ancSigns	\N	8	breakingOfWater	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
34	Pain in the abdomen	ancSigns	\N	9	painInTheAbdomen	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
35	Other	ancSigns	\N	15	other	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
36	No symptoms	ancSigns	\N	14	noSymptoms	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
37	Convulsions	childhoodVisitSigns	\N	1	convulsions	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
38	Drowsy or difficult to awaken	childhoodVisitSigns	\N	2	drowsyOrDifficultToAwaken	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
39	Vomiting everything	childhoodVisitSigns	\N	4	vomitingEverything	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
40	No symptoms	childhoodVisitSigns	\N	5	noSymptoms	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
41	Other	childhoodVisitSigns	\N	6	other	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
42	Too much bleeding	pncMotherSigns	\N	1	tooMuchBleeding	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
43	Fever and chills	pncMotherSigns	\N	2	feverAndChills	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
44	Headache	pncMotherSigns	\N	3	headache	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
45	Convulsions or not conscious	pncMotherSigns	\N	4	convulsionsOrNotConscious	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
46	Breast swollen or has pus	pncMotherSigns	\N	5	breastSwollenOrHasPus	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
47	Leaking of urine or stools	pncMotherSigns	\N	6	leakingOfUrineOrStools	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
48	Other	pncMotherSigns	\N	8	other	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
50	Blurred vision / Difficulty seeing	ancSigns	\N	4	blurredVisionOrDifficultySeeing	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
51	Drinks eagerly, thirsty	diarrhoeaSigns	\N	9	drinksEagerlyAndThirsty	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
52	Dry mouth / Tongue	diarrhoeaSigns	\N	11	dryMouthOrTongue	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
53	Ear pain / Itchiness / Discharge / Difficulty hearing	otherSymptoms	\N	7	earPainOrItchinessOrDischargeOrDifficultyHearing	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
54	Eye pain / Discharge / Itchiness / Difficulty seeing	otherSymptoms	\N	6	eyePainOrDischargeOrItchinessOrDifficultySeeing	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
55	Sunken fontanelle (<18 months)	diarrhoeaSigns	\N	10	sunkenFontanelleLessThan18Months	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
56	Reduced / Absent baby movements	ancSigns	\N	5	reducedOrAbsentBabyMovements	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
57	Restless, Irritable	diarrhoeaSigns	\N	8	restlessAndIrritable	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
58	Pus in eyes	pncNeonateSigns	\N	2	pusInEyes	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
59	Joint / Back ache	otherSymptoms	\N	5	jointOrBackAche	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
60	Not breastfeeding	pncNeonateSigns	\N	4	notBreastfeeding	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
61	No symptoms	pncMotherSigns	\N	7	noSymptoms	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
62	Other	pncNeonateSigns	\N	11	other	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
63	Unable or refusing to breastfeed	childhoodVisitSigns	\N	3	unableOrRefusingToBreastfeed	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
64	Measles in the last three months	feverSigns	UNDER_FIVE_YEARS	1	measlesInTheLastThreeMonths	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
65	Generalized rash of measles	feverSigns	UNDER_FIVE_YEARS	3	generalizedRashOfMeasles	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
67	Skin pinch going back slowly	diarrhoeaSigns	UNDER_FIVE_YEARS	6	skinPinchGoingBackSlowly	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
68	Lethargic or unconscious	diarrhoeaSigns	UNDER_FIVE_YEARS	1	lethargicOrUnconscious	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
69	Weak to drink	diarrhoeaSigns	UNDER_FIVE_YEARS	4	weakToDrink	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
70	Pitting oedema of both feet	malnutritionSigns	UNDER_FIVE_YEARS	1	pittingOedemaOfBothFeet	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
71	Injury / Cut / Bruise	otherSymptoms	\N	8	injuryOrCutOrBruise	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
72	Skin rash / Itchiness	otherSymptoms	\N	10	skinRashOrItchiness	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
74	Palmar / Pallor	malnutritionSigns	UNDER_FIVE_YEARS	4	palmarOrPallor	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
75	Anemia	Mother	MOTHER_DELIVERY_REVIEW	2	anemia	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
76	Eclampsia	Mother	MOTHER_DELIVERY_REVIEW	3	eclampsia	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
77	Other	Mother	MOTHER_DELIVERY_REVIEW	4	other	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
78	Delayed crying	Neonate	MOTHER_DELIVERY_REVIEW	1	delayedCrying	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
79	Breast-fed within 1 hour	Neonate	MOTHER_DELIVERY_REVIEW	3	breastFedWithin1Hour	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
80	Fast breathing or Chest in-drawing	pncNeonateSigns	\N	5	fastBreathingOrChestInDrawing	BREATHING	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
81	Still alive after 24 hours	Neonate	MOTHER_DELIVERY_REVIEW	5	stillAliveAfter24Hours	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
82	Kangaroo mother care initiated	Neonate	MOTHER_DELIVERY_REVIEW	8	kangarooMotherCareInitiated	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
83	HIV exposed	Neonate	MOTHER_DELIVERY_REVIEW	4	hivExposed	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
84	Difficulty breathing	Neonate	MOTHER_DELIVERY_REVIEW	2	difficultyBreathing	BREATHING	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
85	Cough / Runny nose / Red eyes	feverSigns	UNDER_FIVE_YEARS	4	coughOrRunnyNoseOrRedEyes	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
86	Difficulty breathing / Fast breathing \n / Cough / Chest pain	ancSigns	\N	7	difficultyBreathingOrFastBreathingOrCoughOrChestPain	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
87	Eager / Thirsty	diarrhoeaSigns	UNDER_FIVE_YEARS	5	eagerOrThirsty	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
88	Fatigue / Feeling tired / Feeling ill / Weak	ancSigns	\N	6	fatigueOrFeelingTiredOrFeelingIllOrWeak	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
89	Fever / Hotness of body	ancSigns	\N	10	feverOrHotnessOfBody	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
90	If HIV exposed, nevirapine syrup administered	Neonate	MOTHER_DELIVERY_REVIEW	6	ifHivExposedAndNevirapineSyrupAdministered	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
91	Mouth ulcer / Pus draining eyes / Corneal clouding	feverSigns	UNDER_FIVE_YEARS	5	mouthUlcerORPusDrainingEyesOrCornealClouding	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
92	Painful / Burning feeling when passing urine	ancSigns	\N	11	painfulOrBurningFeelingWhenPassingUrine	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
93	Pneumonia / Fever	malnutritionSigns	UNDER_FIVE_YEARS	2	pneumoniaOrFever	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
94	Rescussitated (only shown if delayed and/or difficult breathing present)	Neonate	MOTHER_DELIVERY_REVIEW	7	rescussitatedForDelayedAndOrDifficultBreathing	BREATHING	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
95	Severe palmar / Pallor	malnutritionSigns	UNDER_FIVE_YEARS	5	severePalmarOrPallor	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
113	Other	PregnancySymptoms	\N	15	other	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
96	Skin rash / Pustules	pncNeonateSigns	\N	6	skinRashOrPustules	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
97	Stiff neck / Bulging fontanelle	feverSigns	UNDER_FIVE_YEARS	2	stiffNeckOrBulgingFontanelle	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
98	Swelling of the legs / Hands / Face	ancSigns	\N	13	swellingOfTheLegsOrHandsOrFace	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
99	Vaginal discharge / Itchiness	ancSigns	\N	12	vaginalDischargeOrItchiness	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
100	Watery diarrhoea / Dysentery	malnutritionSigns	UNDER_FIVE_YEARS	3	wateryDiarrhoeaOrDysentery	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
101	Lethargic / Drowsy	pncNeonateSigns	\N	3	lethargicOrDrowsy	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
102	Rigid / Convulsing	pncNeonateSigns	\N	1	rigidOrConvulsing	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
103	Toothache / Gum swelling	otherSymptoms	\N	13	toothAcheOrGumSwelling	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
104	Genital pain / Swelling / Discharge / Bleeding	otherSymptoms	\N	11	genitalPainOrSwellingOrDischargeOrBleeding	\N	\N	\N	2024-10-24 08:27:23.317509+00	2024-10-24 08:27:23.317509+00	t	f	{COMMUNITY}	\N	\N
244	Pills	familyPlanningMethods	Permanent Method	1	pills	\N	1	1	2025-03-14 09:21:37.132238+00	2025-03-14 09:21:37.132238+00	t	f	{COMMUNITY}	\N	\N
153	Injectables	familyPlanningMethods	Permanent Method	2	injectables	\N	\N	\N	2026-02-18 08:40:54.072322+00	2026-02-18 08:40:54.072322+00	t	f	{COMMUNITY}	\N	\N
154	Implant	familyPlanningMethods	Permanent Method	3	implant	\N	\N	\N	2026-02-18 08:40:54.212082+00	2026-02-18 08:40:54.212082+00	t	f	{COMMUNITY}	\N	\N
155	IUD	familyPlanningMethods	Permanent Method	4	iud	\N	\N	\N	2026-02-18 08:40:54.28453+00	2026-02-18 08:40:54.28453+00	t	f	{COMMUNITY}	\N	\N
156	Condoms	familyPlanningMethods	Permanent Method	5	condoms	\N	\N	\N	2026-02-18 08:40:54.400466+00	2026-02-18 08:40:54.400466+00	t	f	{COMMUNITY}	\N	\N
157	Sterilization (F)	familyPlanningMethods	Permanent Method	6	sterilizationFemale	\N	\N	\N	2026-02-18 08:40:54.436531+00	2026-02-18 08:40:54.436531+00	t	f	{COMMUNITY}	\N	\N
158	Sterilization (M)	familyPlanningMethods	Permanent Method	7	sterilizationMale	\N	\N	\N	2026-02-18 08:40:54.472925+00	2026-02-18 08:40:54.472925+00	t	f	{COMMUNITY}	\N	\N
159	None	familyPlanningMethods	Permanent Method	8	none	\N	\N	\N	2026-02-18 08:40:54.510714+00	2026-02-18 08:40:54.510714+00	t	f	{COMMUNITY}	\N	\N
160	HTN	illness	\N	1	htn	\N	\N	\N	2026-02-23 06:12:01.32132+00	2026-02-23 06:12:01.32132+00	t	f	{COMMUNITY}	\N	\N
161	DM	illness	\N	2	dm	\N	\N	\N	2026-02-23 06:12:01.377445+00	2026-02-23 06:12:01.377445+00	t	f	{COMMUNITY}	\N	\N
162	Heart Disease	illness	\N	3	heartDisease	\N	\N	\N	2026-02-23 06:12:01.411826+00	2026-02-23 06:12:01.411826+00	t	f	{COMMUNITY}	\N	\N
163	Tuberculosis	illness	\N	4	tuberculosis	\N	\N	\N	2026-02-23 06:12:01.442709+00	2026-02-23 06:12:01.442709+00	t	f	{COMMUNITY}	\N	\N
164	Asthma	illness	\N	5	asthma	\N	\N	\N	2026-02-23 06:12:01.474327+00	2026-02-23 06:12:01.474327+00	t	f	{COMMUNITY}	\N	\N
165	Thyroid disease	illness	\N	6	thyroidDisease	\N	\N	\N	2026-02-23 06:12:01.510879+00	2026-02-23 06:12:01.510879+00	t	f	{COMMUNITY}	\N	\N
166	Epilepsy	illness	\N	7	epilepsy	\N	\N	\N	2026-02-23 06:12:01.543664+00	2026-02-23 06:12:01.543664+00	t	f	{COMMUNITY}	\N	\N
167	Kidney Disease	illness	\N	8	kidneyDisease	\N	\N	\N	2026-02-23 06:12:01.573196+00	2026-02-23 06:12:01.573196+00	t	f	{COMMUNITY}	\N	\N
168	Liver Disease	illness	\N	9	liverDisease	\N	\N	\N	2026-02-23 06:12:01.603469+00	2026-02-23 06:12:01.603469+00	t	f	{COMMUNITY}	\N	\N
169	Autoimmune Disease	illness	\N	10	autoimmuneDisease	\N	\N	\N	2026-02-23 06:12:01.636293+00	2026-02-23 06:12:01.636293+00	t	f	{COMMUNITY}	\N	\N
118	Vaginal bleeding	PregnancySymptoms	\N	1	vaginalBleeding	\N	1	1	\N	\N	t	f	{COMMUNITY}	\N	\N
245	Mother's breast milk	childFeedLast24Hrs	\N	1	mothersBreastMilk	\N	1	1	2026-02-25 04:46:31.580935+00	2026-02-25 04:46:31.580935+00	t	f	{COMMUNITY}	\N	\N
251	Diarrhea	childIllnessType	\N	1	diarrhea	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
260	Eye problem	childIllnessType	\N	10	eyeProblem	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
259	Skin rash	childIllnessType	\N	9	skinRash	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
258	Red or swollen umbilicus	childIllnessType	\N	8	redUmbilicus	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
257	Unable to suck milk	childIllnessType	\N	7	unableToSuckMilk	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
256	Lethargy	childIllnessType	\N	6	lethargy	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
255	Fever or cold body	childIllnessType	\N	5	fever	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
254	Rapid breathing / chest indrawing	childIllnessType	\N	4	rapidBreathing	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
253	Convulsion	childIllnessType	\N	3	convulsion	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
252	Pneumonia	childIllnessType	\N	2	pneumonia	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
250	Other	childFeedLast24Hrs	\N	6	other	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
249	Rice powder	childFeedLast24Hrs	\N	5	ricePowder	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
248	Semolina	childFeedLast24Hrs	\N	4	semolina	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
247	Formula milk	childFeedLast24Hrs	\N	3	formulaMilk	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
246	Cow/Goat milk	childFeedLast24Hrs	\N	2	cowgoatMilk	\N	1	1	2026-02-25 04:46:31.58+00	2026-02-25 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
261	Severe unplanned weight loss	Diabetes	RED_RISK	8	severeUnplannedWeightLoss	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "হঠাৎ অতিরিক্ত ওজন কমে যাওয়া"}
262	Blurry vision, Double vision, or sudden vision loss(One or both eyes)	Hypertension	RED_RISK	6	blurryVisionDoubleVisionOrSuddenVisionLossoneOrBothEyes	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "ঝাপসা দৃষ্টি, একটি জিনিস দুইটি দেখা, বা হঠাৎ দৃষ্টিশক্তি হ্রাস (এক বা উভয় চোখ)"}
263	Shortness of breath	Hypertension	RED_RISK	1	shortnessOfBreath	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "শ্বাসকষ্ট"}
264	New onset or worsened chest pain or heart palpitations	Hypertension	RED_RISK	7	newOnsetOrWorsenedChestPainOrHeartPalpitations	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "বুকে ব্যথা হওয়া বা ব্যথার তীব্রতা বাড়া বা বুক ধড়ফড় করা"}
265	No symptoms	Diabetes	NON_RED_RISK	18	noSymptoms	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "কোনো লক্ষণ নেই "}
266	Lightheadedness/dizziness/fainting	Hypertension	RED_RISK	2	lightheadednessdizzinessfainting	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "মাথা ঘোরা বা অজ্ঞান হয়ে যাওয়া"}
267	No symptoms	Hypertension	NON_RED_RISK	15	noSymptoms	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "কোনো লক্ষণ নেই "}
268	Lightheadedness/dizziness/fainting	Hypertension	RED_RISK	2	lightheadednessdizzinessfainting	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "মাথা ঘোরা বা অজ্ঞান হয়ে যাওয়া"}
269	Frequent urination or excessive thirst	Diabetes	RED_RISK	11	frequentUrinationOrExcessiveThirst	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "ঘন ঘন প্রসাবের বেগ আসা বা অতিরিক্ত তৃষ্ণাভাব"}
270	New focal weakness or numbness(new weakness or numbness in a specific body region)	Hypertension	RED_RISK	12	newFocalWeaknessOrNumbnessnewWeaknessOrNumbnessInASpecificBodyRegion	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "শরীরের অন্য নির্দিষ্ট কোন অঙ্গে অসাড়তা বা দুর্বলতা"}
271	Significant fatigue	Diabetes	RED_RISK	9	significantFatigue	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "অতিরিক্ত ক্লান্তিভাব "}
272	Swelling of limbs	Hypertension	RED_RISK	4	swellingOfLimbs	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "অঙ্গ-প্রত্যঙ্গ ফুলে যাওয়া"}
273	Any new or worsening symptoms	Diabetes	RED_RISK	17	anyNewOrWorseningSymptoms	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "নতুন লক্ষণ প্রকাশ পাওয়া বা পুর্বের লক্ষণের তীব্রতা বৃদ্ধি পাওয়া"}
274	Any new or worsening symptoms	Hypertension	RED_RISK	14	anyNewOrWorseningSymptoms	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "নতুন লক্ষণ প্রকাশ পাওয়া বা পুর্বের লক্ষণের তীব্রতা বৃদ্ধি পাওয়া"}
275	New onset or worsened chest pain or heart palpitations	Hypertension	RED_RISK	7	newOnsetOrWorsenedChestPainOrHeartPalpitations	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "বুকে ব্যথা হওয়া বা ব্যথার তীব্রতা বাড়া বা বুক ধড়ফড় করা"}
276	Frequent urination or excessive thirst	Diabetes	RED_RISK	11	frequentUrinationOrExcessiveThirst	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "ঘন ঘন প্রসাবের বেগ আসা বা অতিরিক্ত তৃষ্ণাভাব"}
277	Slow healing foot wound/diabetic foot	Diabetes	RED_RISK	15	slowHealingFootWounddiabeticFoot	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "পায়ে বা যে কোন ক্ষত খুবই ধীরে শুকানো"}
278	Seizures	Hypertension	RED_RISK	5	seizures	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "খিঁচুনি"}
279	Foot numbness	Diabetes	RED_RISK	16	footNumbness	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "পা অসাড় হয়ে আসা"}
280	Swelling of tongue or lips	Hypertension	RED_RISK	3	swellingOfTongueOrLips	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "জিহ্বা বা ঠোঁট ফুলে যাওয়া"}
281	Significant hunger or weakness to point of shaking	Diabetes	RED_RISK	10	significantHungerOrWeaknessToPointOfShaking	\N	1	1	2022-04-18 15:09:27.877+00	2022-04-18 15:09:27.877+00	f	t	{COMMUNITY}	\N	{"bn": "অতিরিক্ত ক্ষুধা বা দুর্বলতা, এমনকি হাত-পায়ে কাঁপুনি সৃষ্টি হওয়া"}
282	Significant fatigue	Hypertension	RED_RISK	10	significantFatigue	\N	1	1	2023-03-19 14:08:10.42+00	2023-03-19 14:08:10.42+00	f	t	{COMMUNITY}	\N	{"bn": "অতিরিক্ত ক্লান্তিভাব "}
283	Lightheadedness/dizziness/fainting	Diabetes	RED_RISK	2	lightheadednessdizzinessfainting	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "মাথা ঘোরা বা অজ্ঞান হয়ে যাওয়া"}
284	Seizures	Diabetes	RED_RISK	4	seizures	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "খিঁচুনি"}
285	Blurry vision, Double vision, or sudden vision loss(One or both eyes)	Diabetes	RED_RISK	5	blurryVisionDoubleVisionOrSuddenVisionLossoneOrBothEyes	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "ঝাপসা দৃষ্টি, একটি জিনিস দুইটি দেখা, বা হঠাৎ দৃষ্টিশক্তি হ্রাস (এক বা উভয় চোখ)"}
286	New onset or worsened chest pain or heart palpitations	Diabetes	RED_RISK	6	newOnsetOrWorsenedChestPainOrHeartPalpitations	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "বুকে ব্যথা হওয়া বা ব্যথার তীব্রতা বাড়া বা বুক ধড়ফড় করা"}
287	Nausea/vomiting	Hypertension	RED_RISK	8	nauseavomiting	\N	1	1	2023-03-19 14:08:10.42+00	2023-03-19 14:08:10.42+00	f	t	{COMMUNITY}	\N	{"bn": "বমি বমি ভাব"}
288	Nosebleeds	Hypertension	RED_RISK	9	nosebleeds	\N	1	1	2023-03-19 14:08:10.42+00	2023-03-19 14:08:10.42+00	f	t	{COMMUNITY}	\N	{"bn": "নাক দিয়ে রক্ত পড়া"}
289	Shortness of breath	Diabetes	RED_RISK	1	shortnessOfBreath	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "শ্বাসকষ্ট"}
290	Swelling of the tongue or lips	Diabetes	RED_RISK	3	swellingOfTheTongueOrLips	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "জিহ্বা বা ঠোঁট ফুলে যাওয়া"}
291	Nausea/vomiting	Diabetes	RED_RISK	7	nauseavomiting	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "বমি বমি ভাব"}
292	Confusion, unable to speak, or coma	Diabetes	RED_RISK	12	confusionUnableToSpeakOrComa	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "চোখে ধাঁধা দেখা, কথা বলতে না পারা না কোমায় চলে যাওয়া"}
293	Rapid breathing	Diabetes	RED_RISK	13	rapidBreathing	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "দ্রুত শ্বাস - প্রশ্বাস"}
294	Fruity odor on breath	Diabetes	RED_RISK	14	fruityOdorOnBreath	\N	1	1	2023-03-19 14:14:45.348+00	2023-03-19 14:14:45.348+00	f	t	{COMMUNITY}	\N	{"bn": "নিঃশ্বাসে মিষ্টি গন্ধ পাওয়া"}
295	Confusion, unable to speak, or coma	Hypertension	RED_RISK	11	confusionUnableToSpeakOrComa	\N	1	1	2023-03-23 07:27:37.068+00	2023-03-23 07:27:37.068+00	f	t	{COMMUNITY}	\N	{"bn": "চোখে ধাঁধা দেখা, কথা বলতে না পারা না কোমায় চলে যাওয়া"}
296	Worst headache of life or severe, worsening headache	Hypertension	RED_RISK	13	worstHeadacheOfLifeOrSevereWorseningHeadache	\N	1	1	2023-03-23 07:27:37.068+00	2023-03-23 07:27:37.068+00	f	t	{COMMUNITY}	\N	{"bn": "প্রচন্ড মাথাব্যথা"}
297	Shortness of breath	ncdSymptom	RED_RISK	1	shortnessOfBreath	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "শ্বাসকষ্ট"}
298	Dizziness/Fainting	ncdSymptom	RED_RISK	2	dizzinessfainting	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "মাথা ঘোরা/ অজ্ঞ্যান হয়ে যাওয়া"}
299	Unable to speak, Slurred speech	ncdSymptom	RED_RISK	3	unableToSpeakSlurredSpeech	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "কথা বলতে না পারা,  কথা অস্পষ্ট হয়ে যাওয়া বা কথা জড়িয়ে যাওয়া"}
300	Swelling of leg	ncdSymptom	RED_RISK	4	swellingOfLeg	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "পা ফুলে যাওয়া/ পায়ে পানি আসা"}
301	Blurry vision, Double vision	ncdSymptom	RED_RISK	5	blurryVisionDoubleVision	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "দৃষ্টির সমস্যা (ঝাপসা দেখা, দ্বিগুণ দেখা)"}
302	Palpitations, Chest pain	ncdSymptom	RED_RISK	6	palpitationsChestPain	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "বুক ধড়পড় করা, বুকে ব্যথা"}
303	Any history of bleeding	ncdSymptom	RED_RISK	7	anyHistoryOfBleeding	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "দুর্ঘটনা ছাড়া আপনার কি আগে কখনো রক্তক্ষরণ হয়েছে"}
304	Headache	ncdSymptom	RED_RISK	8	headache	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "মাথাব্যথা"}
305	Nausea/Vomiting	ncdSymptom	RED_RISK	9	nauseavomiting	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "বমিভাব/বমি"}
306	Generalized weakness and fatigue	ncdSymptom	RED_RISK	10	generalizedWeaknessAndFatigue	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "দুর্বলতা ও ক্লান্তি"}
307	Tingling and numbness	ncdSymptom	RED_RISK	11	tinglingAndNumbness	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "ঝিনঝিন ও অসাড় লাগা"}
308	Weight loss	ncdSymptom	RED_RISK	12	weightLoss	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "ওজন কমে যাওয়া"}
309	Significant hunger	ncdSymptom	RED_RISK	13	significantHunger	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "আগের তুলনায় ক্ষুধা বৃদ্ধি"}
310	Frequent urination	ncdSymptom	RED_RISK	14	frequentUrination	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "বারবার/ঘন ঘন প্রস্রাব হওয়া"}
311	Rapid breathing	ncdSymptom	RED_RISK	15	rapidBreathing	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "দ্রুত/ঘন ঘন শ্বাস-প্রশ্বাস নেওয়া"}
312	Fruity odor on breathing	ncdSymptom	RED_RISK	16	fruityOdorOnBreathing	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "শ্বাসে ফলের/মিষ্টি গন্ধ"}
313	Slow healing wound	ncdSymptom	RED_RISK	17	slowHealingWound	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "ধীরে ধীরে ক্ষত সারা"}
314	Diabetic foot	ncdSymptom	RED_RISK	18	diabeticFoot	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "ডায়াবেটিক ফুট"}
315	Excessive thirst	ncdSymptom	RED_RISK	19	excessiveThirst	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "অতিরিক্ত তৃষ্ণা"}
316	Any new or worsening symptoms	ncdSymptom	RED_RISK	20	anyNewOrWorseningSymptoms	\N	1	1	2025-02-04 15:38:32.150203+00	2025-02-04 15:38:32.150203+00	t	f	{COMMUNITY}	\N	{"bn": "নতুন বা আগের তুলনায় বেড়ে যাওয়া উপসর্গ"}
317	Cannot stand or walk	childIllnessType	\N	3	cannotStandWalk	\N	1	1	2026-03-09 04:46:31.58+00	2026-03-09 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
318	Cannot maintain body balance	childIllnessType	\N	4	cannotBalance	\N	1	1	2026-03-09 04:46:31.58+00	2026-03-09 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
319	Cannot speak two meaningful words	childIllnessType	\N	5	cannotSpeak	\N	1	1	2026-03-09 04:46:31.58+00	2026-03-09 04:46:31.58+00	t	f	{COMMUNITY}	\N	\N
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
FROM tmp_uhis_symptom_20260317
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

DROP TABLE tmp_uhis_symptom_20260317;

SELECT setval(
    pg_get_serial_sequence('public.clinical_workflow', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.clinical_workflow), 1),
    true
);

SELECT setval(
    pg_get_serial_sequence('public.menu', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.menu), 1),
    true
);

SELECT setval(
    pg_get_serial_sequence('public.symptom', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.symptom), 1),
    true
);
