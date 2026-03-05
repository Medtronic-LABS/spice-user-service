-- PostgreSQL 16 SQL file generated from CSV
-- Table: dosage_form

delete from public.dosage_form;

INSERT INTO dosage_form (id, name, display_order, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types, display_values) VALUES (1, 'Tablet', 1, True, False, 1, 1, '2023-03-07 20:28:22.711445+05:30', '2023-03-07 20:28:22.711445+05:30', NULL, '{"bn": "টেবলেট"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, display_order = EXCLUDED.display_order, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, app_types = EXCLUDED.app_types, display_values = EXCLUDED.display_values;
INSERT INTO dosage_form (id, name, display_order, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types, display_values) VALUES (3, 'Capsule', 104, True, False, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', NULL, '{"bn": "ক্যাপসুল"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, display_order = EXCLUDED.display_order, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, app_types = EXCLUDED.app_types, display_values = EXCLUDED.display_values;
INSERT INTO dosage_form (id, name, display_order, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types, display_values) VALUES (4, 'Liquid', 102, True, False, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', NULL, '{"bn": "তরল"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, display_order = EXCLUDED.display_order, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, app_types = EXCLUDED.app_types, display_values = EXCLUDED.display_values;
INSERT INTO dosage_form (id, name, display_order, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types, display_values) VALUES (5, 'Injection', 101, True, False, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', NULL, '{"bn": "ইঞ্জেকশন"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, display_order = EXCLUDED.display_order, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, app_types = EXCLUDED.app_types, display_values = EXCLUDED.display_values;
INSERT INTO dosage_form (id, name, display_order, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types, display_values) VALUES (6, 'Other', 105, True, False, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', NULL, '{"bn": "অন্যান্য"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, display_order = EXCLUDED.display_order, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, app_types = EXCLUDED.app_types, display_values = EXCLUDED.display_values;

INSERT INTO public.nutrition_lifestyle (id, name, display_order, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value)
VALUES
(1, 'Nutrition', 1, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'nutrition'),
(2, 'Hypertension Education', 3, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'hypertensionEducation'),
(3, 'Alcohol Counseling', 7, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'alcoholCounseling'),
(4, 'Tobacco Cessation', 6, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'tobaccoCessation'),
(5, 'Stress Management', 8, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'stressManagement'),
(6, 'Diabetes Education', 2, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'diabetesEducation'),
(7, 'Self-Care Management', 4, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'selfcareManagement'),
(8, 'Physical Activity', 5, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'physicalActivity'),
(9, 'Nutrition', 1, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'nutrition'),
(10, 'Hypertension Education', 3, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'hypertensionEducation'),
(11, 'Alcohol Counseling', 7, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'alcoholCounseling'),
(12, 'Tobacco Cessation', 6, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'tobaccoCessation'),
(13, 'Stress Management', 8, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'stressManagement'),
(14, 'Diabetes Education', 2, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'diabetesEducation'),
(15, 'Self-Care Management', 4, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'selfcareManagement'),
(16, 'Physical Activity', 5, '{}'::jsonb, 1, 1, '2021-12-06 14:35:33.748+00', '2021-12-06 14:35:33.748+00', true, false, '{COMMUNITY}', 'physicalActivity') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, display_order = EXCLUDED.display_order, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;

-- PostgreSQL 16 SQL file generated from CSV
-- Table: symptom

INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (261, 'Severe unplanned weight loss', 'Diabetes', 'RED_RISK', 8, 'severeUnplannedWeightLoss', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "হঠাৎ অতিরিক্ত ওজন কমে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (262, 'Blurry vision, Double vision, or sudden vision loss(One or both eyes)', 'Hypertension', 'RED_RISK', 6, 'blurryVisionDoubleVisionOrSuddenVisionLossoneOrBothEyes', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "ঝাপসা দৃষ্টি, একটি জিনিস দুইটি দেখা, বা হঠাৎ দৃষ্টিশক্তি হ্রাস (এক বা উভয় চোখ)"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (263, 'Shortness of breath', 'Hypertension', 'RED_RISK', 1, 'shortnessOfBreath', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "শ্বাসকষ্ট"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (264, 'New onset or worsened chest pain or heart palpitations', 'Hypertension', 'RED_RISK', 7, 'newOnsetOrWorsenedChestPainOrHeartPalpitations', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "বুকে ব্যথা হওয়া বা ব্যথার তীব্রতা বাড়া বা বুক ধড়ফড় করা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (265, 'No symptoms', 'Diabetes', 'NON_RED_RISK', 18, 'noSymptoms', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "কোনো লক্ষণ নেই "}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (266, 'Lightheadedness/dizziness/fainting', 'Hypertension', 'RED_RISK', 2, 'lightheadednessdizzinessfainting', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "মাথা ঘোরা বা অজ্ঞান হয়ে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (267, 'No symptoms', 'Hypertension', 'NON_RED_RISK', 15, 'noSymptoms', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "কোনো লক্ষণ নেই "}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (268, 'Lightheadedness/dizziness/fainting', 'Hypertension', 'RED_RISK', 2, 'lightheadednessdizzinessfainting', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "মাথা ঘোরা বা অজ্ঞান হয়ে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (269, 'Frequent urination or excessive thirst', 'Diabetes', 'RED_RISK', 11, 'frequentUrinationOrExcessiveThirst', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "ঘন ঘন প্রসাবের বেগ আসা বা অতিরিক্ত তৃষ্ণাভাব"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (270, 'New focal weakness or numbness(new weakness or numbness in a specific body region)', 'Hypertension', 'RED_RISK', 12, 'newFocalWeaknessOrNumbnessnewWeaknessOrNumbnessInASpecificBodyRegion', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "শরীরের অন্য নির্দিষ্ট কোন অঙ্গে অসাড়তা বা দুর্বলতা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (271, 'Significant fatigue', 'Diabetes', 'RED_RISK', 9, 'significantFatigue', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "অতিরিক্ত ক্লান্তিভাব "}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (272, 'Swelling of limbs', 'Hypertension', 'RED_RISK', 4, 'swellingOfLimbs', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "অঙ্গ-প্রত্যঙ্গ ফুলে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (273, 'Any new or worsening symptoms', 'Diabetes', 'RED_RISK', 17, 'anyNewOrWorseningSymptoms', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "নতুন লক্ষণ প্রকাশ পাওয়া বা পুর্বের লক্ষণের তীব্রতা বৃদ্ধি পাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (274, 'Any new or worsening symptoms', 'Hypertension', 'RED_RISK', 14, 'anyNewOrWorseningSymptoms', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "নতুন লক্ষণ প্রকাশ পাওয়া বা পুর্বের লক্ষণের তীব্রতা বৃদ্ধি পাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (275, 'New onset or worsened chest pain or heart palpitations', 'Hypertension', 'RED_RISK', 7, 'newOnsetOrWorsenedChestPainOrHeartPalpitations', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "বুকে ব্যথা হওয়া বা ব্যথার তীব্রতা বাড়া বা বুক ধড়ফড় করা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (276, 'Frequent urination or excessive thirst', 'Diabetes', 'RED_RISK', 11, 'frequentUrinationOrExcessiveThirst', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "ঘন ঘন প্রসাবের বেগ আসা বা অতিরিক্ত তৃষ্ণাভাব"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (277, 'Slow healing foot wound/diabetic foot', 'Diabetes', 'RED_RISK', 15, 'slowHealingFootWounddiabeticFoot', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "পায়ে বা যে কোন ক্ষত খুবই ধীরে শুকানো"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (278, 'Seizures', 'Hypertension', 'RED_RISK', 5, 'seizures', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "খিঁচুনি"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (279, 'Foot numbness', 'Diabetes', 'RED_RISK', 16, 'footNumbness', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "পা অসাড় হয়ে আসা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (280, 'Swelling of tongue or lips', 'Hypertension', 'RED_RISK', 3, 'swellingOfTongueOrLips', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "জিহ্বা বা ঠোঁট ফুলে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (281, 'Significant hunger or weakness to point of shaking', 'Diabetes', 'RED_RISK', 10, 'significantHungerOrWeaknessToPointOfShaking', NULL, 1.0, 1.0, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "অতিরিক্ত ক্ষুধা বা দুর্বলতা, এমনকি হাত-পায়ে কাঁপুনি সৃষ্টি হওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (282, 'Significant fatigue', 'Hypertension', 'RED_RISK', 10, 'significantFatigue', NULL, 1.0, 1.0, '2023-03-19 19:38:10.42+05:30', '2023-03-19 19:38:10.42+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "অতিরিক্ত ক্লান্তিভাব "}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (283, 'Lightheadedness/dizziness/fainting', 'Diabetes', 'RED_RISK', 2, 'lightheadednessdizzinessfainting', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "মাথা ঘোরা বা অজ্ঞান হয়ে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (284, 'Seizures', 'Diabetes', 'RED_RISK', 4, 'seizures', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "খিঁচুনি"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (285, 'Blurry vision, Double vision, or sudden vision loss(One or both eyes)', 'Diabetes', 'RED_RISK', 5, 'blurryVisionDoubleVisionOrSuddenVisionLossoneOrBothEyes', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "ঝাপসা দৃষ্টি, একটি জিনিস দুইটি দেখা, বা হঠাৎ দৃষ্টিশক্তি হ্রাস (এক বা উভয় চোখ)"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (286, 'New onset or worsened chest pain or heart palpitations', 'Diabetes', 'RED_RISK', 6, 'newOnsetOrWorsenedChestPainOrHeartPalpitations', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "বুকে ব্যথা হওয়া বা ব্যথার তীব্রতা বাড়া বা বুক ধড়ফড় করা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (287, 'Nausea/vomiting', 'Hypertension', 'RED_RISK', 8, 'nauseavomiting', NULL, 1.0, 1.0, '2023-03-19 19:38:10.42+05:30', '2023-03-19 19:38:10.42+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "বমি বমি ভাব"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (288, 'Nosebleeds', 'Hypertension', 'RED_RISK', 9, 'nosebleeds', NULL, 1.0, 1.0, '2023-03-19 19:38:10.42+05:30', '2023-03-19 19:38:10.42+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "নাক দিয়ে রক্ত পড়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (289, 'Shortness of breath', 'Diabetes', 'RED_RISK', 1, 'shortnessOfBreath', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "শ্বাসকষ্ট"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (290, 'Swelling of the tongue or lips', 'Diabetes', 'RED_RISK', 3, 'swellingOfTheTongueOrLips', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "জিহ্বা বা ঠোঁট ফুলে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (291, 'Nausea/vomiting', 'Diabetes', 'RED_RISK', 7, 'nauseavomiting', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "বমি বমি ভাব"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (292, 'Confusion, unable to speak, or coma', 'Diabetes', 'RED_RISK', 12, 'confusionUnableToSpeakOrComa', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "চোখে ধাঁধা দেখা, কথা বলতে না পারা না কোমায় চলে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (293, 'Rapid breathing', 'Diabetes', 'RED_RISK', 13, 'rapidBreathing', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "দ্রুত শ্বাস - প্রশ্বাস"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (294, 'Fruity odor on breath', 'Diabetes', 'RED_RISK', 14, 'fruityOdorOnBreath', NULL, 1.0, 1.0, '2023-03-19 19:44:45.348+05:30', '2023-03-19 19:44:45.348+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "নিঃশ্বাসে মিষ্টি গন্ধ পাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (295, 'Confusion, unable to speak, or coma', 'Hypertension', 'RED_RISK', 11, 'confusionUnableToSpeakOrComa', NULL, 1.0, 1.0, '2023-03-23 12:57:37.068+05:30', '2023-03-23 12:57:37.068+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "চোখে ধাঁধা দেখা, কথা বলতে না পারা না কোমায় চলে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (296, 'Worst headache of life or severe, worsening headache', 'Hypertension', 'RED_RISK', 13, 'worstHeadacheOfLifeOrSevereWorseningHeadache', NULL, 1.0, 1.0, '2023-03-23 12:57:37.068+05:30', '2023-03-23 12:57:37.068+05:30', False, True, '{COMMUNITY}', NULL, '{"bn": "প্রচন্ড মাথাব্যথা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (297, 'Shortness of breath', 'ncdSymptom', 'RED_RISK', 1, 'shortnessOfBreath', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "শ্বাসকষ্ট"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (298, 'Dizziness/Fainting', 'ncdSymptom', 'RED_RISK', 2, 'dizzinessfainting', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "মাথা ঘোরা/ অজ্ঞ্যান হয়ে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (299, 'Unable to speak, Slurred speech', 'ncdSymptom', 'RED_RISK', 3, 'unableToSpeakSlurredSpeech', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "কথা বলতে না পারা,  কথা অস্পষ্ট হয়ে যাওয়া বা কথা জড়িয়ে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (300, 'Swelling of leg', 'ncdSymptom', 'RED_RISK', 4, 'swellingOfLeg', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "পা ফুলে যাওয়া/ পায়ে পানি আসা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (301, 'Blurry vision, Double vision', 'ncdSymptom', 'RED_RISK', 5, 'blurryVisionDoubleVision', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "দৃষ্টির সমস্যা (ঝাপসা দেখা, দ্বিগুণ দেখা)"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (302, 'Palpitations, Chest pain', 'ncdSymptom', 'RED_RISK', 6, 'palpitationsChestPain', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "বুক ধড়পড় করা, বুকে ব্যথা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (303, 'Any history of bleeding', 'ncdSymptom', 'RED_RISK', 7, 'anyHistoryOfBleeding', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "দুর্ঘটনা ছাড়া আপনার কি আগে কখনো রক্তক্ষরণ হয়েছে"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (304, 'Headache', 'ncdSymptom', 'RED_RISK', 8, 'headache', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "মাথাব্যথা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (305, 'Nausea/Vomiting', 'ncdSymptom', 'RED_RISK', 9, 'nauseavomiting', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "বমিভাব/বমি"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (306, 'Generalized weakness and fatigue', 'ncdSymptom', 'RED_RISK', 10, 'generalizedWeaknessAndFatigue', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "দুর্বলতা ও ক্লান্তি"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (307, 'Tingling and numbness', 'ncdSymptom', 'RED_RISK', 11, 'tinglingAndNumbness', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "ঝিনঝিন ও অসাড় লাগা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (308, 'Weight loss', 'ncdSymptom', 'RED_RISK', 12, 'weightLoss', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "ওজন কমে যাওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (309, 'Significant hunger', 'ncdSymptom', 'RED_RISK', 13, 'significantHunger', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "আগের তুলনায় ক্ষুধা বৃদ্ধি"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (310, 'Frequent urination', 'ncdSymptom', 'RED_RISK', 14, 'frequentUrination', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "বারবার/ঘন ঘন প্রস্রাব হওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (311, 'Rapid breathing', 'ncdSymptom', 'RED_RISK', 15, 'rapidBreathing', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "দ্রুত/ঘন ঘন শ্বাস-প্রশ্বাস নেওয়া"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (312, 'Fruity odor on breathing', 'ncdSymptom', 'RED_RISK', 16, 'fruityOdorOnBreathing', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "শ্বাসে ফলের/মিষ্টি গন্ধ"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (313, 'Slow healing wound', 'ncdSymptom', 'RED_RISK', 17, 'slowHealingWound', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "ধীরে ধীরে ক্ষত সারা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (314, 'Diabetic foot', 'ncdSymptom', 'RED_RISK', 18, 'diabeticFoot', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "ডায়াবেটিক ফুট"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (315, 'Excessive thirst', 'ncdSymptom', 'RED_RISK', 19, 'excessiveThirst', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "অতিরিক্ত তৃষ্ণা"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;
INSERT INTO symptom (id, name, type, category, display_order, value, disease_type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, categories, display_values) VALUES (316, 'Any new or worsening symptoms', 'ncdSymptom', 'RED_RISK', 20, 'anyNewOrWorseningSymptoms', NULL, 1.0, 1.0, '2025-02-04 21:08:32.150203+05:30', '2025-02-04 21:08:32.150203+05:30', True, False, '{COMMUNITY}', NULL, '{"bn": "নতুন বা আগের তুলনায় বেড়ে যাওয়া উপসর্গ"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, category = EXCLUDED.category, display_order = EXCLUDED.display_order, value = EXCLUDED.value, disease_type = EXCLUDED.disease_type, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, categories = EXCLUDED.categories, display_values = EXCLUDED.display_values;

-- PostgreSQL 16 SQL file generated from CSV
-- Table: medical_compliance

INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (19, 'Missed a lot of medication', False, 3, True, '{"bn": "অনেক ঔষধ খাওয়া হয়নি"}', NULL, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'missedALotOfMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (1, 'Medication caused side effects', False, 1, False, '{"bn": "ঔষধ খেলে পার্শ্ব প্রতিক্রিয়া হয়"}', 19.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'medicationCausedSideEffects') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (2, 'Started taking medication but stopped', False, 2, False, '{"bn": "ঔষধ খেতে শুরু করেছিলেন কিন্তু বন্ধ করে দিয়েছেন"}', 19.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'startedTakingMedicationButStopped') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (3, 'Took all medication', False, 1, False, '{"bn": "সব ঔষধ খাওয়া হয়েছে"}', NULL, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'tookAllMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (12, 'Missed some medication', False, 2, True, '{"bn": "কিছু ঔষধ খাওয়া হয়নি"}', NULL, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'missedSomeMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (4, 'Could not afford/pay for medication', False, 4, False, '{"bn": "ঔষধের খরচ যোগাতে অপারগ/মেটাতে অক্ষম"}', 12.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'couldNotAffordpayForMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (5, 'Other', False, 6, False, '{"bn": "অন্যন্য"}', 19.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'other') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (20, 'Didn’t take any medication', False, 4, True, '{"bn": "কোনো ঔষধ খাওয়া হয়নি"}', NULL, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'didntTakeAnyMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (6, 'Could not afford/pay for medication', False, 4, False, '{"bn": "ঔষধের খরচ যোগাতে অপারগ/মেটাতে অক্ষম"}', 20.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'couldNotAffordpayForMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (7, 'Not prescribed any medication', False, 5, False, '{"bn": "কোনো ঔষধ প্রদান করা হয়নি "}', 20.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'notPrescribedAnyMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (8, 'Other', False, 6, False, '{"bn": "অন্যন্য"}', 12.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'other') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (9, 'Not prescribed any medication', False, 5, False, '{"bn": "কোনো ঔষধ প্রদান করা হয়নি "}', 12.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'notPrescribedAnyMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (10, 'Started taking medication but stopped', False, 2, False, '{"bn": "ঔষধ খেতে শুরু করেছিলেন কিন্তু বন্ধ করে দিয়েছেন"}', 20.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'startedTakingMedicationButStopped') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (11, 'Medication caused side effects', False, 1, False, '{"bn": "ঔষধ খেলে পার্শ্ব প্রতিক্রিয়া হয়"}', 20.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'medicationCausedSideEffects') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (13, 'Could not afford/pay for medication', False, 4, False, '{"bn": "ঔষধের খরচ যোগাতে অপারগ/মেটাতে অক্ষম"}', 19.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'couldNotAffordpayForMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (14, 'Ran out of medication', False, 3, False, '{"bn": "ঔষধ শেষ হয়ে গেছে"}', 12.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'ranOutOfMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (15, 'Other', False, 6, False, '{"bn": "অন্যন্য"}', 20.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'other') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (16, 'Ran out of medication', False, 3, False, '{"bn": "ঔষধ শেষ হয়ে গেছে"}', 19.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'ranOutOfMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (17, 'Ran out of medication', False, 3, False, '{"bn": "ঔষধ শেষ হয়ে গেছে"}', 20.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'ranOutOfMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (18, 'Started taking medication but stopped', False, 2, False, '{"bn": "ঔষধ খেতে শুরু করেছিলেন কিন্তু বন্ধ করে দিয়েছেন"}', 12.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'startedTakingMedicationButStopped') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (21, 'Not prescribed any medication', False, 5, False, '{"bn": "কোনো ঔষধ প্রদান করা হয়নি "}', 19.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'notPrescribedAnyMedication') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (22, 'Medication caused side effects', False, 1, False, '{"bn": "ঔষধ খেলে পার্শ্ব প্রতিক্রিয়া হয়"}', 12.0, 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'medicationCausedSideEffects') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (23, 'Yes', False, 1, False, '{"bn": "হ্যাঁ"}', NULL, 1, 1, '2025-02-04 21:15:51.572992+05:30', '2025-02-04 21:15:51.572992+05:30', True, False, '{COMMUNITY}', 'yes') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (24, 'Need basis (When feel unwell)', False, 2, False, '{"bn": "প্রয়োজন হলে (খারাপ বোধ করলে)"}', NULL, 1, 1, '2025-02-04 21:15:51.572992+05:30', '2025-02-04 21:15:51.572992+05:30', True, True, '{COMMUNITY}', 'needBasisWhenFeelUnwell') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO medical_compliance (id, name, status, display_order, is_child_exists, display_values, parent_compliance_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (25, 'No', False, 3, False, '{"bn": "না"}', NULL, 1, 1, '2025-02-04 21:15:51.572992+05:30', '2025-02-04 21:15:51.572992+05:30', True, False, '{COMMUNITY}', 'no') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status, display_order = EXCLUDED.display_order, is_child_exists = EXCLUDED.is_child_exists, display_values = EXCLUDED.display_values, parent_compliance_id = EXCLUDED.parent_compliance_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;


delete from public.diagnosis;

-- PostgreSQL 16 SQL file generated from CSV
-- Table: diagnosis

INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (1, 'Pre-Hypertension', 'Pre-Hypertension', 10, 'Hypertension', 'Both', '{"bn": "প্রি-হাইপারটেনশন"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'prehypertension') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (2, 'Depression', 'Depression', 8, 'Mental Health', 'Both', '{"bn": "হতাশা"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'depression') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (3, 'Anxiety', 'Anxiety', 7, 'Mental Health', 'Both', '{"bn": "দুশ্চিন্তা"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'anxiety') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (4, 'Eclampsia', 'Eclampsia', 3, 'Pregnancy', 'Female', '{"bn": "এক্লাম্পসিয়া"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'eclampsia') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (5, 'Other', 'Other', 12, NULL, NULL, '{"bn": "অন্যান্য"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'other') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (6, 'Diabetes Mellitus Type 2', 'Diabetes Mellitus Type 2', 2, 'Diabetes', 'Both', '{"bn": " ডায়াবেটিস মেলাইটাস টাইপ ২"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'diabetesMellitusType2') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (7, 'Hypertension', 'Hypertension', 9, 'Hypertension', 'Both', '{"bn": "উচ্চ রক্তচাপ"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'hypertension') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (8, 'Diabetes Mellitus Type 1', 'Diabetes Mellitus Type 1', 5, 'Diabetes', 'Both', '{"bn": "ডায়াবেটিস মেলাইটাস টাইপ ১"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'diabetesMellitusType1') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (9, 'Pre-Eclampsia', 'Pre-Eclampsia', 4, 'Pregnancy', 'Female', '{"bn": "প্রি-এক্ল্যাম্পসিয়া"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'preeclampsia') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (11, 'Pre-Diabetes', 'Pre-Diabetes', 6, 'Diabetes', 'Both', '{"bn": "প্রি-ডায়াবেটিস"}', 1, 1, '2022-04-18 20:39:27.877+05:30', '2022-04-18 20:39:27.877+05:30', False, True, '{COMMUNITY}', 'prediabetes') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (12, 'Gestational Diabetes(GDM)', 'Gestational Diabetes(GDM)', 1, 'Diabetes', 'Female', '{"bn": "জেস্টেশনাল ডাবেটিস"}', 1, 1, '2023-02-02 20:39:27.877+05:30', '2023-02-02 20:39:27.877+05:30', True, False, '{COMMUNITY}', 'gestationalDiabetesgdm') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO diagnosis (id, name, description, display_order, type, gender, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (13, 'None', 'None', 13, NULL, NULL, '{"bn": "কোনোটিই নয়"}', 1, 1, '2025-02-18 16:15:45.256224+05:30', '2025-02-18 16:15:45.256224+05:30', True, False, '{COMMUNITY}', NULL) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, display_order = EXCLUDED.display_order, type = EXCLUDED.type, gender = EXCLUDED.gender, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;

delete from public.reason;

-- PostgreSQL 16 SQL file generated from CSV
-- Table: reason

INSERT INTO reason (id, name, type, display_order, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (1, 'Patient Cannot Afford', 'REFILL', 4, '{"bn": "রোগী এ্যাফোর্ড করতে পারে না"}', 1, 1, '2024-10-24 18:14:15.776+05:30', '2024-10-24 18:14:15.776+05:30', True, False, '{NON_COMMUNITY}', NULL) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, display_order = EXCLUDED.display_order, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO reason (id, name, type, display_order, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (2, 'Extra Stock with Patient', 'REFILL', 2, '{"bn": "রোগীর অতিরিক্ত স্টক"}', 1, 1, '2024-10-24 18:15:37.869+05:30', '2024-10-24 18:15:37.869+05:30', True, False, '{NON_COMMUNITY}', NULL) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, display_order = EXCLUDED.display_order, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO reason (id, name, type, display_order, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (3, 'Stock Shortage', 'REFILL', 1, '{"bn": "এক মাস সময় সীমা"}', 1, 1, '2024-10-24 18:15:37.869+05:30', '2024-10-24 18:15:37.869+05:30', True, False, '{NON_COMMUNITY}', NULL) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, display_order = EXCLUDED.display_order, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO reason (id, name, type, display_order, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (4, 'One Month Limit', 'REFILL', 3, '{"bn": "স্থানান্তরিত হয়েছে"}', 1, 1, '2024-10-24 18:15:37.869+05:30', '2024-10-24 18:15:37.869+05:30', True, False, '{NON_COMMUNITY}', NULL) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, display_order = EXCLUDED.display_order, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO reason (id, name, type, display_order, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (5, 'Transferred/Relocated', 'PATIENT_DELETE', 2, '{"bn": "রোগীর সংখ্যা কমে গেছে"}', 1, 1, '2024-11-05 21:18:03.181+05:30', '2024-11-05 21:18:03.181+05:30', True, False, '{NON_COMMUNITY}', NULL) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, display_order = EXCLUDED.display_order, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO reason (id, name, type, display_order, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (6, 'Patient Deceased', 'PATIENT_DELETE', 1, '{"bn": "অন্যান্য"}', 1, 1, '2024-11-05 21:18:03.181+05:30', '2024-11-05 21:18:03.181+05:30', True, False, '{NON_COMMUNITY}', NULL) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, display_order = EXCLUDED.display_order, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO reason (id, name, type, display_order, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (7, 'Other', 'PATIENT_DELETE', 4, '{"bn": "অন্যান্য"}', 1, 1, '2024-11-05 21:18:03.181+05:30', '2024-11-05 21:18:03.181+05:30', True, False, '{NON_COMMUNITY}', NULL) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, display_order = EXCLUDED.display_order, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;
INSERT INTO reason (id, name, type, display_order, display_values, created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, value) VALUES (8, 'Patient not Interested', 'PATIENT_DELETE', 3, '{"bn": "রোগী আগ্রহী নয়"}', 1, 1, '2024-11-05 21:18:03.181+05:30', '2024-11-05 21:18:03.181+05:30', True, False, '{NON_COMMUNITY}', NULL) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, display_order = EXCLUDED.display_order, display_values = EXCLUDED.display_values, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, app_types = EXCLUDED.app_types, value = EXCLUDED.value;

UPDATE dosage_frequency SET app_types = '{COMMUNITY}';

-- PostgreSQL 16 SQL file generated from CSV
-- Table: public.clinical_workflow

ALTER TABLE clinical_workflow ADD COLUMN IF NOT EXISTS display_values JSONB;

INSERT INTO public.clinical_workflow (id, name, module_type, workflow_name, display_order, conditions, country_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, group_name, app_types, is_read_only, view_screens, json_display_values, has_initial_value, display_values) VALUES (21, 'NCD', 'clinical', 'ncd', 11, '[{"gender": "male", "maxAge": null, "minAge": null, "moduleType": "assessment"}, {"gender": "female", "maxAge": null, "minAge": null, "moduleType": "assessment"}]', NULL, NULL, NULL, '2026-02-26 17:11:46.574743+05:30', '2026-02-26 17:11:46.574743+05:30', True, False, NULL, '{COMMUNITY}', False, NULL, NULL, True, '{"bn": "এনসিডি"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, module_type = EXCLUDED.module_type, workflow_name = EXCLUDED.workflow_name, display_order = EXCLUDED.display_order, conditions = EXCLUDED.conditions, country_id = EXCLUDED.country_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, group_name = EXCLUDED.group_name, app_types = EXCLUDED.app_types, is_read_only = EXCLUDED.is_read_only, view_screens = EXCLUDED.view_screens, json_display_values = EXCLUDED.json_display_values, has_initial_value = EXCLUDED.has_initial_value, display_values = EXCLUDED.display_values;
INSERT INTO public.clinical_workflow (id, name, module_type, workflow_name, display_order, conditions, country_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, group_name, app_types, is_read_only, view_screens, json_display_values, has_initial_value, display_values) VALUES (22, 'Eye Care', 'clinical', 'eye_care', 12, '[{"gender": "male", "maxAge": null, "minAge": null, "moduleType": "assessment"}, {"gender": "female", "maxAge": null, "minAge": null, "moduleType": "assessment"}]', NULL, NULL, NULL, '2026-03-02 13:29:42.663933+05:30', '2026-03-02 13:29:42.663933+05:30', True, False, NULL, '{COMMUNITY}', False, NULL, NULL, True, '{"bn": "চোখের যত্ন"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, module_type = EXCLUDED.module_type, workflow_name = EXCLUDED.workflow_name, display_order = EXCLUDED.display_order, conditions = EXCLUDED.conditions, country_id = EXCLUDED.country_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, group_name = EXCLUDED.group_name, app_types = EXCLUDED.app_types, is_read_only = EXCLUDED.is_read_only, view_screens = EXCLUDED.view_screens, json_display_values = EXCLUDED.json_display_values, has_initial_value = EXCLUDED.has_initial_value, display_values = EXCLUDED.display_values;
INSERT INTO public.clinical_workflow (id, name, module_type, workflow_name, display_order, conditions, country_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted, group_name, app_types, is_read_only, view_screens, json_display_values, has_initial_value, display_values) VALUES (23, 'Cataract', 'clinical', 'cataract', 13, '[{"gender": "male", "maxAge": null, "minAge": null, "moduleType": "assessment"}, {"gender": "female", "maxAge": null, "minAge": null, "moduleType": "assessment"}]', NULL, NULL, NULL, '2026-03-02 13:31:48.263485+05:30', '2026-03-02 13:31:48.263485+05:30', True, False, NULL, '{COMMUNITY}', False, NULL, NULL, True, '{"bn": "ছানি"}') ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, module_type = EXCLUDED.module_type, workflow_name = EXCLUDED.workflow_name, display_order = EXCLUDED.display_order, conditions = EXCLUDED.conditions, country_id = EXCLUDED.country_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, group_name = EXCLUDED.group_name, app_types = EXCLUDED.app_types, is_read_only = EXCLUDED.is_read_only, view_screens = EXCLUDED.view_screens, json_display_values = EXCLUDED.json_display_values, has_initial_value = EXCLUDED.has_initial_value, display_values = EXCLUDED.display_values;

-- PostgreSQL 16 SQL file generated from CSV
-- Table: public.form_meta

INSERT INTO public.form_meta (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types) VALUES (25, '{
  "formLayout": [
    {
      "familyOrder": 1.0,
      "viewType": "CardView",
      "id": "symptomsLog",
      "title": "Symptoms",
      "titleCulture": "লক্ষণ"
    },
    {
      "orientation": 0.0,
      "fieldName": "Has the Patient had any symptoms since the last follow up?",
      "visibility": "visible",
      "orderId": 0.0,
      "errorMessage": "Please select a valid option",
      "isSummary": false,
      "isNeededDefault": true,
      "title": "Has the Patient had any symptoms since the last follow up?",
      "titleCulture": "শেষ ফলোআপের পর থেকে রোগীর কি কোনও লক্ষণ দেখা দিয়েছে?",
      "optionType": "boolean",
      "condition": [
        {
          "targetId": "ncdSymptom",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "newWorseningSymptoms",
          "visibility": "gone",
          "eq": "No"
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": true
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": false
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "hasSymptoms",
      "family": "symptomsLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Select Symptoms",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please select the symptoms",
      "isNeededDefault": true,
      "title": "Select Symptoms",
      "titleCulture": "লক্ষণ নির্বাচন করুন",
      "condition": [],
      "optionsList": [],
      "isEnabled": true,
      "viewType": "DialogCheckbox",
      "id": "ncdSymptom",
      "family": "symptomsLog",
      "isMandatory": true
    },
    {
      "isNotDefault": false,
      "fieldName": "Any new or worsening symptoms",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please enter valid comments",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Any new or worsening symptoms",
      "hintCulture": "আপনার মন্তব্য লিখুন",
      "titleCulture": "নতুন বা আগের তুলনায় বেড়ে যাওয়া উপসর্গ",
      "condition": [],
      "hint": "Type your comments",
      "isEnabled": true,
      "onlyAlphabets": true,
      "viewType": "EditText",
      "inputType": 96.0,
      "id": "newWorseningSymptoms",
      "নতুন বা খারাপ লক্ষণ": "নতুন বা খারাপ লক্ষণ",
      "family": "symptomsLog",
      "isMandatory": true
    },
    {
      "fieldName": "Are you taking medication regularly?",
      "visibility": "visible",
      "orderId": 2.0,
      "errorMessage": "Please select the medication",
      "isNeededDefault": true,
      "title": "Are you taking medication regularly?",
      "titleCulture": "আপনি কি নিয়মিত ঔষধ খাচ্ছেন?",
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "compliance",
      "family": "symptomsLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে ঔষধ নির্বাচন করুন"
    },
    {
      "familyOrder": 2.0,
      "viewType": "CardView",
      "isDefaultVisible": true,
      "id": "bpLog",
      "title": "Blood Pressure & Vitals",
      "titleCulture": "রক্তচাপের গুরুত্বপূর্ণ উপাদান"
    },
    {
      "isNotDefault": true,
      "fieldName": "Height",
      "visibility": "visible",
      "maxValue": 300.0,
      "errorMessage": "Height is required and must be in a range from 50 to 300",
      "isNeededDefault": true,
      "title": "Height (in cm)",
      "hintCulture": "উচ্চতা লিখুন",
      "titleCulture": "উচ্চতা (সেন্টিমিটারে)",
      "condition": [],
      "minValue": 50.0,
      "hint": "Enter Height",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "height",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "উচ্চতা প্রয়োজন এবং ৫০ থেকে ১০০ রেঞ্জের মধ্যে হতে হবে"
    },
    {
      "fieldName": "Weight (in kg)",
      "visibility": "visible",
      "maxValue": 400.0,
      "errorMessage": "Weight is required and must be in a range from 10 to 400",
      "isNeededDefault": true,
      "title": "Weight (in kg)",
      "hintCulture": "ওজন লিখুন",
      "titleCulture": "ওজন (কিলোগ্রামে)",
      "condition": [],
      "minValue": 10.0,
      "hint": "Enter Weight",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "weight",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "ওজন প্রয়োজন এবং ৫০ থেকে ১০০ রেঞ্জের মধ্যে হতে হবে"
    },
    {
      "viewType": "InformationLabel",
      "id": "bmi",
      "family": "bpLog",
      "title": "BMI",
      "titleCulture": "বিএমআই"
    },
    {
      "instructions": [
        "Ensure participant has rested for at least 5 minutes before capturing readings.",
        "Ensure participant is sitting calmly on a chair/stool with their feet flat on the floor, their back upright and supported.",
        "Rest the participant''s arm on a flat surface at heart level.",
        "Place the bottom of the cuff above the bend of the elbow.",
        "Take at least 2 readings (on separate arms of the participant) with a gap/break of 1 minute between the two readings and record both results."
      ],
      "fieldName": "Blood Pressure",
      "pulseMaxValue": 300.0,
      "visibility": "visible",
      "maxValue": 300.0,
      "errorMessage": "Please enter a blood pressure value",
      "isDefaultVisible": true,
      "mandatoryCount": 1.0,
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Blood Pressure",
      "totalCount": 3.0,
      "titleCulture": "রক্তচাপ",
      "minValue": 30.0,
      "instructionsCulture": [
        "নিশ্চিত করুন যে অংশগ্রহণকারী রিডিং ক্যাপচার করার আগে কমপক্ষে 5 মিনিটের জন্য বিশ্রাম নিয়েছে।",
        "নিশ্চিত করুন যে অংশগ্রহণকারী একটি চেয়ার/স্টুলে তাদের পা মেঝেতে সমতল রেখে শান্তভাবে বসে আছে এবং তাদের পিঠ সোজা এবং সমর্থিত।",
        "হার্ট লেভেলে সমতল পৃষ্ঠে অংশগ্রহণকারীর বাহু বিশ্রাম করুন।",
        "কাফের নীচের অংশটি কনুইয়ের বাঁকের উপরে রাখুন।",
        "দুটি রিডিংয়ের মধ্যে 1 মিনিটের ব্যবধান/ব্রেক সহ কমপক্ষে 2টি রিডিং নিন (অংশগ্রহণকারীর পৃথক বাহুতে) এবং উভয় ফলাফল রেকর্ড করুন।"
      ],
      "isEnabled": true,
      "viewType": "BP",
      "id": "bpLogDetails",
      "pulseMinValue": 35.0,
      "family": "bpLog",
      "isMandatory": true,
      "maxLength": 3.0,
      "cultureErrorMessage": "অনুগ্রহ করে রক্তচাপের ভ্যালু লিখুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Are you a regular smoker or have you been a regular smoker in the past 12 months?",
      "visibility": "visible",
      "errorMessage": "Please select a valid option",
      "isDefaultVisible": true,
      "isSummary": false,
      "isNeededDefault": true,
      "title": "Are you a regular smoker or have you been a regular smoker in the past 12 months?",
      "titleCulture": "আপনি কি নিয়মিত ধূমপায়ী অথবা আপনি গত ১২ বছরে নিয়মিত ধূমপায়ী ছিলেন?",
      "optionType": "boolean",
      "condition": [],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": true
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": false
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "isRegularSmoker",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "familyOrder": 3.0,
      "viewType": "CardView",
      "isDefaultVisible": true,
      "id": "glucoseLog",
      "title": "Blood Glucose",
      "titleCulture": "ব্লাড গ্লুকোজ"
    },
    {
      "orientation": 0.0,
      "fieldName": "Name of Investigation",
      "visibility": "visible",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isDefaultVisible": true,
      "isSummary": false,
      "isNeededDefault": false,
      "title": "Name of Investigation",
      "titleCulture": "পরীক্ষার নাম",
      "condition": [
        {
          "targetId": "glucose",
          "visibility": "visible",
          "eqList": [
            "fbs",
            "rbs"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "FBS (Before Meal)",
          "cultureValue": "এফবিএস (খালি পেটে)",
          "id": "fbs"
        },
        {
          "name": "RBS (After Meal)",
          "cultureValue": "আরবিএস (ভরা পেটে)",
          "id": "rbs"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "glucoseType",
      "family": "glucoseLog",
      "isMandatory": false,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Blood Glucose",
      "visibility": "gone",
      "maxValue": 33.0,
      "errorMessage": "Please select a valid option",
      "title": "Blood Glucose",
      "hintCulture": "গ্লুকোজ রিডিং লিখুন",
      "titleCulture": "ব্লাড গ্লুকোজ",
      "condition": [],
      "minValue": 0.6,
      "unitMeasurement": "mmol/L",
      "hint": "Enter Glucose Reading",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "glucose",
      "family": "glucoseLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "HbA1c",
      "visibility": "visible",
      "maxValue": 50.0,
      "errorMessage": "",
      "title": "HbA1c",
      "hintCulture": "HbA1c রিডিং লিখুন",
      "titleCulture": "HbA1c",
      "condition": [],
      "minValue": 1.0,
      "unitMeasurement": "%",
      "hint": "Enter HbA1c Reading",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "hba1c",
      "family": "glucoseLog",
      "isMandatory": false
    }
  ],
  "time": 1.678841138701E12
}
', 'ncd', 21, True, False, NULL, NULL, '2026-02-26 17:12:42.401382+05:30', '2026-02-26 17:12:42.401382+05:30', '{COMMUNITY}') ON CONFLICT (id) DO UPDATE SET form_input = EXCLUDED.form_input, form_type = EXCLUDED.form_type, clinical_workflow_id = EXCLUDED.clinical_workflow_id, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, app_types = EXCLUDED.app_types;
INSERT INTO public.form_meta (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types) VALUES (26, '{
  "formLayout": [
    {
      "familyOrder": 8.0,
      "viewType": "CardView",
      "isDefaultVisible": true,
      "id": "eyeCare",
      "title": "Eye Care",
      "titleCulture": "চোখ পরীক্ষা"
    },
    {
      "fieldName": "Eye Test Outcome",
      "visibility": "visible",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isDefaultVisible": true,
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Eye Test Outcome",
      "titleCulture": "চোখ পরীক্ষার ফলাফল",
      "condition": [
        {
          "targetId": "referPlace",
          "visibility": "visible",
          "eqList": [
            "Cataracts",
            "Myopia",
            "Other Problem"
          ]
        },
        {
          "targetId": "glassPower",
          "visibility": "visible",
          "eq": "Presbyopia"
        }
      ],
      "optionsList": [
        {
          "name": "Cataracts",
          "cultureValue": "ছানি",
          "id": "Cataracts"
        },
        {
          "name": "Myopia",
          "cultureValue": "দূরদৃষ্টি সমস্যা",
          "id": "Myopia"
        },
        {
          "name": "Presbyopia",
          "cultureValue": "প্রেসবায়োপিয়া বা নিকট দৃষ্টি সমস্যা",
          "id": "Presbyopia"
        },
        {
          "name": "Other Problem",
          "cultureValue": "অন্যান্য সমস্যা",
          "id": "Other Problem"
        },
        {
          "name": "No Problem",
          "cultureValue": "সমস্যা নেই",
          "id": "No Problem"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "eyeTestOutcome",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Glass Power",
      "visibility": "gone",
      "orderId": 2.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Glass Power",
      "titleCulture": "পাওয়ার",
      "condition": [
        {
          "targetId": "haveTheGlassesBeenSold",
          "visibility": "visible",
          "eqList": [
            "+1.00",
            "+1.50",
            "+2.00",
            "+2.50",
            "+3.00"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "+1.00",
          "id": "+1.00"
        },
        {
          "name": "+1.50",
          "id": "+1.50"
        },
        {
          "name": "+2.00",
          "id": "+2.00"
        },
        {
          "name": "+2.50",
          "id": "+2.50"
        },
        {
          "name": "+3.00",
          "id": "+3.00"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "glassPower",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Have the glasses been sold?",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Have the glasses been sold?",
      "titleCulture": "চশমা দেয়া হয়েছে কি",
      "condition": [
        {
          "targetId": "typeOfGlass",
          "visibility": "visible",
          "eq": "Yes"
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "haveTheGlassesBeenSold",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Type of Glass",
      "visibility": "gone",
      "orderId": 4.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Type of Glass",
      "titleCulture": "চশমার ধরণ",
      "condition": [
        {
          "targetId": "typeOfFrame",
          "visibility": "visible",
          "eqList": [
            "Bi Focal",
            "Single Vision"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Bi Focal",
          "cultureValue": "বাই-ফোকাল",
          "id": "Bi Focal"
        },
        {
          "name": "Single Vision",
          "cultureValue": "সিঙ্গেল ভিশন",
          "id": "Single Vision"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "typeOfGlass",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Type of Frame",
      "visibility": "gone",
      "orderId": 5.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Type of Frame",
      "titleCulture": "ফ্রেমের ধরণ",
      "condition": [
        {
          "targetId": "firstTimeUser",
          "visibility": "visible",
          "eqList": [
            "Metal",
            "Plastic"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Metal",
          "cultureValue": "মেটাল",
          "id": "Metal"
        },
        {
          "name": "Plastic",
          "cultureValue": "প্লাস্টিক",
          "id": "Plastic"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "typeOfFrame",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "First time user?",
      "visibility": "gone",
      "orderId": 6.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "First time user?",
      "titleCulture": "প্রথম চশমা ব্যবহারকারী কিনা",
      "condition": [
        {
          "targetId": "otherEyeTestOutcome",
          "visibility": "visible",
          "eq": "Other Problem"
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "firstTimeUser",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Refer Place",
      "visibility": "gone",
      "orderId": 7.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Refer Place",
      "titleCulture": "রেফারের স্থান",
      "condition": [],
      "optionsList": [
        {
          "name": "Vision Center",
          "cultureValue": "ভিশন সেন্টার",
          "id": "Vision Center"
        },
        {
          "name": "PSP Camp",
          "cultureValue": "পিএসপি ক্যাম্প",
          "id": "PSP Camp"
        },
        {
          "name": "Medical College Hospital",
          "cultureValue": "মেডিকেল কলেজ হাসপাতাল",
          "id": "Medical College Hospital"
        },
        {
          "name": "Govt/Private Specialized Hospital",
          "cultureValue": "সরকারি/বেসরকারি বিশেষায়িত হাসপাতাল",
          "id": "Govt/Private Specialized Hospital"
        },
        {
          "name": "Others",
          "cultureValue": "অন্যান্য",
          "id": "Others"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "referPlace",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    }
  ],
  "time": 1.678841138701E12
}', 'eye_care', 22, True, False, NULL, NULL, '2026-03-02 13:20:53.780667+05:30', '2026-03-02 13:20:53.780667+05:30', '{COMMUNITY}') ON CONFLICT (id) DO UPDATE SET form_input = EXCLUDED.form_input, form_type = EXCLUDED.form_type, clinical_workflow_id = EXCLUDED.clinical_workflow_id, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, app_types = EXCLUDED.app_types;
INSERT INTO public.form_meta (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types) VALUES (27, '{
  "formLayout": [
    {
      "familyOrder": 2.0,
      "viewType": "CardView",
      "id": "bioMetrics",
      "title": "Biometrics",
      "titleCulture": "বায়োমেট্রিক্স"
    },
    {
      "isNotDefault": true,
      "fieldName": "Height",
      "visibility": "gone",
      "orderId": 3.0,
      "maxValue": 300.0,
      "errorMessage": "Height is required and must be in a range from 50 to 300",
      "isSummary": false,
      "title": "Height (in cm)",
      "hintCulture": "উচ্চতা লিখুন",
      "titleCulture": "উচ্চতা (সেন্টিমিটারে)",
      "condition": [],
      "minValue": 50.0,
      "hint": "Enter Height",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "height",
      "family": "bioMetrics",
      "isMandatory": true,
      "cultureErrorMessage": "উচ্চতা প্রয়োজন এবং ৫০ থেকে ৩০০ রেঞ্জের মধ্যে হতে হবে"
    },
    {
      "isNotDefault": false,
      "fieldName": "Weight",
      "visibility": "gone",
      "orderId": 4.0,
      "maxValue": 400.0,
      "errorMessage": "Weight is required and must be in a range from 10 to 400",
      "isSummary": false,
      "title": "Weight (in kg)",
      "hintCulture": "ওজন লিখুন",
      "titleCulture": "ওজন (কিলোগ্রামে)",
      "condition": [],
      "minValue": 10.0,
      "hint": "Enter Weight",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "weight",
      "family": "bioMetrics",
      "isMandatory": true,
      "cultureErrorMessage": "ওজন প্রয়োজন এবং ১০ থেকে ৪০০ রেঞ্জের মধ্যে হতে হবে"
    },
    {
      "visibility": "gone",
      "viewType": "InformationLabel",
      "id": "bmi",
      "family": "bioMetrics",
      "title": "BMI",
      "titleCulture": "বিএমআই"
    },
    {
      "familyOrder": 3.0,
      "viewType": "CardView",
      "id": "cataract",
      "title": "Eye Problems",
      "titleCulture": "চোখের সমস্যা সমূহ"
    },
    {
      "fieldName": "Types of Eye Diseases",
      "visibility": "visible",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Types of Eye Diseases",
      "titleCulture": "চোখের রোগের ধরন",
      "condition": [
        {
          "targetId": "historyOfOtherDiseases",
          "visibility": "visible",
          "eqList": [
            "Cataracts",
            "Lecrimal (Tear Duct) Problem",
            "Pterygium",
            "Glaucoma"
          ]
        },
        {
          "targetId": "referPlace",
          "visibility": "visible",
          "eqList": [
            "Myopia",
            "Other Problem"
          ]
        },
        {
          "targetId": "glassPower",
          "visibility": "visible",
          "eq": "Presbyopia"
        },
        {
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eq": "Other Problem"
        }
      ],
      "optionsList": [
        {
          "name": "Cataracts",
          "cultureValue": "ছানি",
          "id": "Cataracts"
        },
        {
          "name": "Lecrimal (Tear Duct) Problem",
          "cultureValue": "নেত্রনালীর সমস্যা",
          "id": "Lecrimal (Tear Duct) Problem"
        },
        {
          "name": "Pterygium",
          "cultureValue": "টেরিজিয়াম/মাংসবৃদ্ধি",
          "id": "Pterygium"
        },
        {
          "name": "Glaucoma",
          "cultureValue": "গ্লুকোমা",
          "id": "Glaucoma"
        },
        {
          "name": "Myopia",
          "cultureValue": "দূরদৃষ্টি সমস্যা",
          "id": "Myopia"
        },
        {
          "name": "Presbyopia",
          "cultureValue": "প্রেসবায়োপিয়া বা নিকট দৃষ্টি সমস্যা",
          "id": "Presbyopia"
        },
        {
          "name": "Other Problem",
          "cultureValue": "অন্যান্য সমস্যা",
          "id": "Other Problem"
        }
      ],
      "isEnabled": true,
      "viewType": "MultiSelectSpinner",
      "id": "eyeDisease",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Glass Power",
      "visibility": "gone",
      "orderId": 2.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Glass Power",
      "titleCulture": "পাওয়ার",
      "condition": [
        {
          "targetId": "haveTheGlassesBeenSold",
          "visibility": "visible",
          "eqList": [
            "+1.00",
            "+1.50",
            "+2.00",
            "+2.50",
            "+3.00"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "+1.00",
          "id": "+1.00"
        },
        {
          "name": "+1.50",
          "id": "+1.50"
        },
        {
          "name": "+2.00",
          "id": "+2.00"
        },
        {
          "name": "+2.50",
          "id": "+2.50"
        },
        {
          "name": "+3.00",
          "id": "+3.00"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "glassPower",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Have the glasses been sold?",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Have the glasses been sold?",
      "titleCulture": "চশমা দেয়া হয়েছে কি",
      "condition": [
        {
          "targetId": "typeOfGlass",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eq": "No"
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "haveTheGlassesBeenSold",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Type of Glass",
      "visibility": "gone",
      "orderId": 4.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Type of Glass",
      "titleCulture": "চশমার ধরণ",
      "condition": [
        {
          "targetId": "typeOfFrame",
          "visibility": "visible",
          "eqList": [
            "Bi Focal",
            "Single Vision"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Bi Focal",
          "cultureValue": "বাই-ফোকাল",
          "id": "Bi Focal"
        },
        {
          "name": "Single Vision",
          "cultureValue": "সিঙ্গেল ভিশন",
          "id": "Single Vision"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "typeOfGlass",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Type of Frame",
      "visibility": "gone",
      "orderId": 5.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Type of Frame",
      "titleCulture": "ফ্রেমের ধরণ",
      "condition": [
        {
          "targetId": "firstTimeUser",
          "visibility": "visible",
          "eqList": [
            "Metal",
            "Plastic"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Metal",
          "cultureValue": "মেটাল",
          "id": "Metal"
        },
        {
          "name": "Plastic",
          "cultureValue": "প্লাস্টিক",
          "id": "Plastic"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "typeOfFrame",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "First time user?",
      "visibility": "gone",
      "orderId": 6.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "First time user?",
      "titleCulture": "প্রথম চশমা ব্যবহারকারী কিনা",
      "condition": [
        {
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "No"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "firstTimeUser",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Refer place",
      "visibility": "gone",
      "orderId": 2.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Refer place",
      "titleCulture": "রেফারের স্থান",
      "condition": [
        {
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eqList": [
            "Upazila Health Complex",
            "District Hospital",
            "Medical College Hospital",
            "Govt/Private Specialized Hospital",
            "Others"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Upazila Health Complex",
          "cultureValue": "উপজেলা স্বাস্থ্য কমপ্লেক্স",
          "id": "Upazila Health Complex"
        },
        {
          "name": "District Hospital",
          "cultureValue": "জেলা সদর হাসপাতাল",
          "id": "District Hospital"
        },
        {
          "name": "Medical College Hospital",
          "cultureValue": "মেডিকেল কলেজ হাসপাতাল",
          "id": "Medical College Hospital"
        },
        {
          "name": "Govt/Private Specialized Hospital",
          "cultureValue": "সরকারি/বেসরকারি বিশেষায়িত হাসপাতাল",
          "id": "Govt/Private Specialized Hospital"
        },
        {
          "name": "Others",
          "cultureValue": "অন্যান্য",
          "id": "Others"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "referPlace",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "History of other Diseases",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "History of other Diseases",
      "titleCulture": "অন্যান্য রোগের ইতিহাস ",
      "condition": [
        {
          "targetId": "patientReferredForOperation",
          "visibility": "visible",
          "eqList": [
            "Diabetes",
            "Hypertension",
            "Asthma",
            "Heart Disease",
            "Eye Pressure",
            "No Problem"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Diabetes",
          "cultureValue": "ডায়াবেটিস",
          "id": "Diabetes"
        },
        {
          "name": "Hypertension",
          "cultureValue": "উচ্চ রক্তচাপ",
          "id": "Hypertension"
        },
        {
          "name": "Asthma",
          "cultureValue": "হাপানি",
          "id": "Asthma"
        },
        {
          "name": "Heart Disease",
          "cultureValue": "হৃদরোগ",
          "id": "Heart Disease"
        },
        {
          "name": "Eye Pressure",
          "cultureValue": "চোঁখের প্রেসার",
          "id": "Eye Pressure"
        },
        {
          "name": "No Problem",
          "reset": true,
          "cultureValue": "সমস্যা নেই",
          "id": "No Problem"
        }
      ],
      "isEnabled": true,
      "viewType": "MultiSelectSpinner",
      "id": "historyOfOtherDiseases",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Has the patient is referred for operation?",
      "visibility": "gone",
      "orderId": 2.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Has the patient is referred for operation?",
      "titleCulture": "রোগী অপারেশনের জন্য রেফার করা হয়েছে কিনা?",
      "optionType": "string",
      "condition": [
        {
          "targetId": "operationName",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "reason",
          "visibility": "visible",
          "eq": "No"
        }
      ],
      "isEditable": true,
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "patientReferredForOperation",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Operation Name",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Operation Name",
      "titleCulture": "অপারেশনের নাম",
      "condition": [
        {
          "targetId": "pseudophakiaPostCataractSurgery",
          "visibility": "visible",
          "eqList": [
            "Cataracts",
            "DCT",
            "DCR",
            "Pterygium",
            "Other"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Cataracts",
          "cultureValue": "ছানি",
          "id": "Cataracts"
        },
        {
          "name": "DCT",
          "cultureValue": "ডিসিটি/নেত্রনালী",
          "id": "DCT"
        },
        {
          "name": "DCR",
          "cultureValue": "ডিসিআর/নেত্রনালী",
          "id": "DCR"
        },
        {
          "name": "Pterygium",
          "cultureValue": "টেরিজিয়াম/মাংসবৃদ্ধি",
          "id": "Pterygium"
        },
        {
          "name": "Other",
          "cultureValue": "অন্যান্য",
          "id": "Other"
        }
      ],
      "isEnabled": true,
      "viewType": "MultiSelectSpinner",
      "id": "operationName",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Reason",
      "visibility": "gone",
      "orderId": 4.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Reason",
      "titleCulture": "কারণ",
      "condition": [
        {
          "targetId": "pseudophakiaPostCataractSurgery",
          "visibility": "visible",
          "eqList": [
            "Diabetes",
            "Hypertension",
            "High IOP",
            "Heart Disease",
            "Lecrimal Duct Problem",
            "Financial issue",
            "No Problem"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Diabetes",
          "cultureValue": "ডায়াবেটিস",
          "id": "Diabetes"
        },
        {
          "name": "Hypertension",
          "cultureValue": "উচ্চ রক্তচাপ",
          "id": "Hypertension"
        },
        {
          "name": "High IOP",
          "cultureValue": "হাই আইওপি",
          "id": "High IOP"
        },
        {
          "name": "Heart Disease",
          "cultureValue": "হৃদরোগ",
          "id": "Heart Disease"
        },
        {
          "name": "Lecrimal Duct Problem",
          "cultureValue": "নেত্রনালীর সমস্যা",
          "id": "Lecrimal Duct Problem"
        },
        {
          "name": "Financial issue",
          "cultureValue": "আর্থিক সমস্যা",
          "id": "Financial issue"
        },
        {
          "name": "No Problem",
          "cultureValue": "সমস্যা নেই",
          "id": "No Problem"
        }
      ],
      "isEnabled": true,
      "viewType": "MultiSelectSpinner",
      "id": "reason",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Pseudophakia/ Post-cataract surgery ",
      "visibility": "gone",
      "orderId": 5.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Pseudophakia/ Post-cataract surgery ",
      "titleCulture": "সিওডোফাকিয়া বা পূর্বে একচোখ অপারেশন হয়েছে",
      "optionType": "string",
      "condition": [
        {
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "No"
          ]
        }
      ],
      "isEditable": true,
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "pseudophakiaPostCataractSurgery",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Has NCD service been provided?",
      "visibility": "gone",
      "orderId": 6.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Has NCD service been provided?",
      "titleCulture": "এনসিডি সার্ভিস দেওয়া হয়েছে কি?",
      "optionType": "string",
      "condition": [
        {
          "targetId": "bpLog",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "isBeforeHtnDiagnosis",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "bpLogDetails",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "isRegularSmoker",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "glucoseLog",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "isBeforeDiabetesDiagnosis",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "glucoseType",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "glucose",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "height",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "weight",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "bmi",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "referralInformation",
          "visibility": "visible",
          "eq": "No"
        },
        {
          "targetId": "whoReferredThisPerson",
          "visibility": "visible",
          "eq": "No"
        }
      ],
      "isEditable": true,
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "ncdServiceProvided",
      "multipleParents": {
        "referPlace": [
          "Upazila Health Complex",
          "District Hospital",
          "Medical College Hospital",
          "Govt/Private Specialized Hospital",
          "Others"
        ],
        "pseudophakiaPostCataractSurgery": [
          "Yes",
          "No"
        ],
        "eyeDisease": [
          "Other Problem"
        ],
        "firstTimeUser": [
          "Yes",
          "No"
        ],
        "haveTheGlassesBeenSold": [
          "No"
        ]
      },
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
  {
      "familyOrder": 4.0,
      "visibility": "gone",
      "viewType": "CardView",
      "id": "bpLog",
      "title": "Blood Pressure",
      "titleCulture": "রক্তচাপ"
    },
    {
      "orientation": 0.0,
      "fieldName": "Have you been diagnosed with High Blood Pressure or Hypertension before?",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": false,
      "isNeededDefault": true,
      "title": "Have you been diagnosed with High Blood Pressure or Hypertension before?",
      "titleCulture": "আগে আপনার কি কখনও উচ্চ রক্তচাপ বা হাইপারটেনশন রোগ নির্ণয় হয়েছিল?",
      "optionType": "boolean",
      "condition": [
        {
          "targetId": "medicationFrequencyBp",
          "visibility": "visible",
          "eq": "Yes"
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": true
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": false
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "isBeforeHtnDiagnosis",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "localDataCache": "conditions",
      "fieldName": "Are you taking medication regularly?",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select the medication",
      "isNeededDefault": true,
      "title": "Are you taking medication regularly?",
      "titleCulture": "আপনি কি নিয়মিত ঔষধ খাচ্ছেন?",
      "condition": [
        {
          "targetId": "medicationTakenDaysBp",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "Need basis (When feel unwell)"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "medicationFrequencyBp",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে ঔষধ নির্বাচন করুন"
    },
    {
      "instructions": [
        "Ensure participant has rested for at least 5 minutes before capturing readings.",
        "Ensure participant is sitting calmly on a chair/stool with their feet flat on the floor, their back upright and supported.",
        "Rest the participant''s arm on a flat surface at heart level.",
        "Place the bottom of the cuff above the bend of the elbow.",
        "Take at least 2 readings (on separate arms of the participant) with a gap/break of 1 minute between the two readings and record both results."
      ],
      "fieldName": "Blood Pressure",
      "pulseMaxValue": 300.0,
      "visibility": "gone",
      "orderId": 2.0,
      "maxValue": 300.0,
      "errorMessage": "Please enter a blood pressure value",
      "mandatoryCount": 1.0,
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Blood Pressure",
      "totalCount": 2.0,
      "titleCulture": "রক্তচাপ",
      "minValue": 30.0,
      "instructionsCulture": [
        "নিশ্চিত করুন যে অংশগ্রহণকারী রিডিং ক্যাপচার করার আগে কমপক্ষে 5 মিনিটের জন্য বিশ্রাম নিয়েছে।",
        "নিশ্চিত করুন যে অংশগ্রহণকারী একটি চেয়ার/স্টুলে তাদের পা মেঝেতে সমতল রেখে শান্তভাবে বসে আছে এবং তাদের পিঠ সোজা এবং সমর্থিত।",
        "হার্ট লেভেলে সমতল পৃষ্ঠে অংশগ্রহণকারীর বাহু বিশ্রাম করুন।",
        "কাফের নীচের অংশটি কনুইয়ের বাঁকের উপরে রাখুন।",
        "দুটি রিডিংয়ের মধ্যে 1 মিনিটের ব্যবধান/ব্রেক সহ কমপক্ষে 2টি রিডিং নিন (অংশগ্রহণকারীর পৃথক বাহুতে) এবং উভয় ফলাফল রেকর্ড করুন।"
      ],
      "isEnabled": true,
      "viewType": "BP",
      "id": "bpLogDetails",
      "pulseMinValue": 35.0,
      "family": "bpLog",
      "isMandatory": true,
      "maxLength": 3.0,
      "cultureErrorMessage": "অনুগ্রহ করে রক্তচাপের ভ্যালু লিখুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Are you smoking or consuming tobacco in the past 12 months?",
      "visibility": "gone",
      "orderId": 5.0,
      "errorMessage": "Please select a valid option",
      "isSummary": false,
      "isNeededDefault": true,
      "title": "Are you smoking or consuming tobacco in the past 12 months?",
      "titleCulture": "আপনি কি নিয়মিত ধূমপায়ী অথবা গত ১২ মাসে ধূমপান বা তামাক জাতীয় দ্রব্য সেবন করেছেন?",
      "optionType": "boolean",
      "condition": [
        {
          "targetId": "smokerTypes",
          "visibility": "visible",
          "eq": "Yes"
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": true
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": false
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "isRegularSmoker",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
     {
      "familyOrder": 4.0,
      "visibility": "gone",
      "viewType": "CardView",
      "id": "glucoseLog",
      "title": "Blood Glucose",
      "titleCulture": "ব্লাড গ্লুকোজ"
    },
    {
      "orientation": 0.0,
      "fieldName": "Have you been diagnosed with High Blood Sugar or Diabetes before?",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": false,
      "isNeededDefault": true,
      "title": "Have you been diagnosed with High Blood Sugar or Diabetes before?",
      "titleCulture": "আগে আপনার কি কখনও উচ্চ ব্লাড সুগার বা ডায়াবেটিস রোগ নির্ণয় হয়েছিল?",
      "optionType": "boolean",
      "condition": [
        {
          "targetId": "medicationFrequencyBg",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "referralInformation",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "No"
          ]
        },
        {
          "targetId": "whoReferredThisPerson",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "No"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": true
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": false
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "isBeforeDiabetesDiagnosis",
      "family": "glucoseLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Are you taking medication regularly?",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select the medication",
      "isNeededDefault": true,
      "title": "Are you taking medication regularly?",
      "titleCulture": "আপনি কি নিয়মিত ঔষধ খাচ্ছেন?",
      "condition": [
        {
          "targetId": "medicationTakenDaysBg",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "Need basis (When feel unwell)"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "Yes"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "No"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "medicationFrequencyBg",
      "family": "glucoseLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে ঔষধ নির্বাচন করুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Name of Investigation",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": false,
      "isNeededDefault": false,
      "title": "Name of Investigation",
      "titleCulture": "পরীক্ষার নাম",
      "optionType": "boolean",
      "condition": [
        {
          "targetId": "glucose",
          "visibility": "visible",
          "eqList": [
            "fbs",
            "rbs"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "FBS (Before Meal)",
          "cultureValue": "এফবিএস (খালি পেটে)",
          "id": "fbs"
        },
        {
          "name": "RBS (After Meal)",
          "cultureValue": "আরবিএস (ভরা পেটে)",
          "id": "rbs"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "glucoseType",
      "family": "glucoseLog",
      "isMandatory": false,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "isNotDefault": false,
      "fieldName": "Blood Glucose",
      "visibility": "gone",
      "orderId": 2.0,
      "maxValue": 33.0,
      "errorMessage": "",
      "isSummary": false,
      "title": "Blood Glucose",
      "hintCulture": "গ্লুকোজ রিডিং লিখুন",
      "titleCulture": "ব্লাড গ্লুকোজ",
      "condition": [],
      "minValue": 0.6,
      "unitMeasurement": "mmol/L",
      "hint": "Enter Glucose Reading",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "glucose",
      "family": "glucoseLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "familyOrder": 6.0,
      "visibility": "gone",
      "viewType": "CardView",
      "id": "referralInformation",
      "multipleParents": {
        "ncdServiceProvided": [
          "No"
        ],
        "isBeforeDiabetesDiagnosis": [
          "Yes",
          "No"
        ]
      },
      "title": "Referral Information",
      "titleCulture": "রেফারেল তথ্য"
    },
    {
      "orientation": 0.0,
      "fieldName": "Who referred this person",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Who referred this person",
      "titleCulture": "এই ব্যক্তিকে কে রেফার করেছে",
      "optionType": "string",
      "condition": [],
      "isEditable": true,
      "optionsList": [
        {
          "name": "SK",
          "cultureValue": "স্বাস্থ্যকর্মী",
          "id": "SK"
        },
        {
          "name": "SS",
          "cultureValue": "স্বাস্থ্য সেবিকা",
          "id": "SS"
        },
        {
          "name": "Patient to Patient",
          "cultureValue": "পেশেন্ট টু পেশেন্ট",
          "id": "Patient to Patient"
        },
        {
          "name": "Volunteer",
          "cultureValue": "ভলান্টিয়ার",
          "id": "Volunteer"
        },
        {
          "name": "Other",
          "cultureValue": "অন্যান্য",
          "id": "Other"
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "whoReferredThisPerson",
      "multipleParents": {
        "ncdServiceProvided": [
          "No"
        ],
        "isBeforeDiabetesDiagnosis": [
          "Yes",
          "No"
        ]
      },
      "family": "referralInformation",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    }
  ],
  "time": 1.678841138701E12
}', 'cataract', 23, True, False, NULL, NULL, '2026-03-02 13:26:11.305661+05:30', '2026-03-02 13:26:11.305661+05:30', '{COMMUNITY}') ON CONFLICT (id) DO UPDATE SET form_input = EXCLUDED.form_input, form_type = EXCLUDED.form_type, clinical_workflow_id = EXCLUDED.clinical_workflow_id, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, app_types = EXCLUDED.app_types;


