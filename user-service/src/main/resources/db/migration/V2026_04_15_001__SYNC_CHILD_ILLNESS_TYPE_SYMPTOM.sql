-- ------------------------------------------------------------------
-- childIllnessType symptom migration
-- ------------------------------------------------------------------
CREATE TEMP TABLE tmp_child_illness_type_symptom (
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

COPY tmp_child_illness_type_symptom
(id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values)
FROM stdin;
251	Diarrhea	childIllnessType	\N	1	diarrhea	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "ডায়রিয়া"}
252	Pneumonia	childIllnessType	\N	2	pneumonia	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "নিউমোনিয়া"}
253	Convulsion	childIllnessType	\N	3	convulsion	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "খিঁচুনি"}
254	Rapid breathing / chest indrawing	childIllnessType	\N	4	rapidBreathing	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "দ্রুত শ্বাসপ্রশ্বাস / বুকের খাঁচা ডেবে যাওয়া"}
255	Fever or cold body	childIllnessType	\N	5	fever	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "জ্বর অথবা শরীর ঠান্ডা হয়ে যাওয়া"}
256	Lethargy	childIllnessType	\N	6	lethargy	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "নিস্তেজ ভাব"}
257	Unable to suck milk	childIllnessType	\N	7	unableToSuckMilk	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "দুধ টেনে খেতে না পারা"}
258	Red or swollen umbilicus	childIllnessType	\N	8	redUmbilicus	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "নাভি লাল হওয়া বা ফুলে যাওয়া"}
259	Skin rash	childIllnessType	\N	9	skinRash	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "ত্বকে ফুস্কুরি"}
260	Eye problem	childIllnessType	\N	10	eyeProblem	\N	1	1	2026-02-25 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "চোখের সমস্যা"}
317	Cannot stand or walk	childIllnessType	\N	3	cannotStandWalk	\N	1	1	2026-03-09 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "দাঁড়াতে বা হাঁটতে পারে না"}
318	Cannot maintain body balance	childIllnessType	\N	4	cannotBalance	\N	1	1	2026-03-09 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "শরীরের ভারসাম্য বজায় রাখতে পারছে না"}
319	Cannot speak two meaningful words	childIllnessType	\N	5	cannotSpeak	\N	1	1	2026-03-09 04:46:31.58+00	2026-04-15 12:00:00+00	t	f	{COMMUNITY}	\N	{"bn": "পরিষ্কার করে দুটি কথা বলতে পারে না"}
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
FROM tmp_child_illness_type_symptom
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

DROP TABLE tmp_child_illness_type_symptom;

SELECT setval(
    pg_get_serial_sequence('public.symptom', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.symptom), 1),
    true
);
