-- V2026_03_16_004__SYNC_UHIS_SYMPTOMS.sql
-- Purpose: Sync symptom table with UHIS database dump
-- (uhis_db_2026-03-16_01-00-01.dump) for Bangladesh.
-- Idempotent: Safe to run multiple times without creating duplicates.

WITH bangladesh AS (
    SELECT id AS country_id
    FROM country
    WHERE lower(name) = 'bangladesh'
      AND is_active = true
      AND is_deleted = false
    LIMIT 1
),
seed (
    id, name, type, category, display_order, value, disease_type,
    created_by, updated_by, created_at, updated_at, app_types, categories, display_values
) AS (
    VALUES
    -- Mother symptoms (LabourDelivery)
    (105, 'None', 'Mother', 'LabourDelivery', 1, 'none', NULL::VARCHAR, NULL::BIGINT, NULL::BIGINT, NULL::TIMESTAMPTZ, NULL::TIMESTAMPTZ, ARRAY['NON_COMMUNITY']::varchar[], NULL::jsonb, NULL::jsonb),
    (106, 'Anemia', 'Mother', 'LabourDelivery', 2, 'anemia', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (107, 'Eclampsia', 'Mother', 'LabourDelivery', 3, 'eclampsia', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (108, 'Other', 'Mother', 'LabourDelivery', 4, 'other', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    
    -- Neonate symptoms (LabourDelivery)
    (109, 'Delayed crying', 'Neonate', 'LabourDelivery', 1, 'delayedCrying', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (110, 'Difficulty breathing', 'Neonate', 'LabourDelivery', 2, 'difficultyBreathing', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (111, 'Breast-fed within 1 hour', 'Neonate', 'LabourDelivery', 3, 'breast-FedWithin1Hour', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (112, 'HIV Exposed', 'Neonate', 'LabourDelivery', 4, 'hivExposed', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (114, 'Still alive after 24 hours', 'Neonate', 'LabourDelivery', 5, 'stillAliveAfter24Hours', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (115, 'If HIV exposed, nevirapine syrup administered', 'Neonate', 'LabourDelivery', 6, 'ifHivExposed,NevirapineSyrupAdministered', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (116, 'Rescussitated (only shown if delayed and/or difficult breathing present)', 'Neonate', 'LabourDelivery', 7, 'rescussitated', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (117, 'Kangaroo mother care initiated', 'Neonate', 'LabourDelivery', 8, 'kangarooMotherCareInitiated', NULL, NULL, NULL, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    
    -- Hypertension symptoms (NON_COMMUNITY)
    (119, 'Chest pain or discomfort', 'Hypertension', 'RED_RISK', 6, 'chestPainOrDiscomfort', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (122, 'Seizures', 'Hypertension', 'RED_RISK', 2, 'seizures', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (124, 'Swelling of tongue or lips', 'Hypertension', 'RED_RISK', 7, 'swellingOfTongueOrLips', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (126, 'No symptoms', 'Hypertension', 'NON_RED_RISK', 10, 'noSymptoms', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (141, 'Swelling of limbs', 'Hypertension', 'RED_RISK', 4, 'swellingOfLimbs', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (143, 'Blurry vision, Sudden vision loss', 'Hypertension', 'RED_RISK', 3, 'blurryVision,SuddenVisionLoss', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (144, 'Shortness of breath with usual activities', 'Hypertension', 'RED_RISK', 9, 'shortnessOfBreathWithUsualActivities', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (145, 'Palpitations or irregular heart beats', 'Hypertension', 'RED_RISK', 8, 'palpitationsOrIrregularHeartBeats', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (146, 'Dizziness upon standing up', 'Hypertension', 'RED_RISK', 5, 'dizzinessUponStandingUp', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (147, 'Fainting', 'Hypertension', 'RED_RISK', 1, 'fainting', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (149, 'Numbness on side of body/limb', 'Hypertension', 'RED_RISK', 4, 'numbnessOnSideOfBody/Limb', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (152, 'Other', 'Hypertension', 'RED_RISK', 11, 'other', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    
    -- Diabetes symptoms (NON_COMMUNITY)
    (120, 'Frequent urination', 'Diabetes', 'RED_RISK', 11, 'frequentUrination', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (121, 'Slow healing or infected foot wound', 'Diabetes', 'RED_RISK', 14, 'slowHealingOrInfectedFootWound', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (123, 'Foot numbness, tingling, and/ or pain', 'Diabetes', 'RED_RISK', 15, 'footNumbness,Tingling,And/OrPain', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (125, 'Significant hunger', 'Diabetes', 'RED_RISK', 13, 'significantHunger', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (127, 'No symptoms', 'Diabetes', 'NON_RED_RISK', 18, 'noSymptoms', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (142, 'Unplanned weight loss', 'Diabetes', 'RED_RISK', 17, 'unplannedWeightLoss', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (148, 'Excessive thirst', 'Diabetes', 'RED_RISK', 12, 'excessiveThirst', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (150, 'Significant fatigue or weakness', 'Diabetes', 'RED_RISK', 16, 'significantFatigueOrWeakness', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    (151, 'Other', 'Diabetes', 'RED_RISK', 19, 'other', NULL, 1, 1, NULL, NULL, ARRAY['NON_COMMUNITY']::varchar[], NULL, NULL),
    
    -- PregnancySymptoms (COMMUNITY)
    (118, 'Vaginal bleeding', 'PregnancySymptoms', NULL, 1, 'vaginalBleeding', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (128, 'Convulsions', 'PregnancySymptoms', NULL, 2, 'convulsions', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (129, 'Headache', 'PregnancySymptoms', NULL, 3, 'headache', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (130, 'Blurred vision/difficulty seeing clearly', 'PregnancySymptoms', NULL, 4, 'blurredVision/DifficultySeeingClearly', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (131, 'Reduced/absent baby movements', 'PregnancySymptoms', NULL, 5, 'reduced/AbsentBabyMovements', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (132, 'Fatigue/feeling tired/feeling ill/weak', 'PregnancySymptoms', NULL, 6, 'fatigue/FeelingTired/FeelingIll/Weak', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (133, 'Difficulty breathing/fast breathing/cough/chest pain', 'PregnancySymptoms', NULL, 7, 'difficultyBreathing/FastBreathing/Cough/ChestPain', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (134, 'Breaking of water', 'PregnancySymptoms', NULL, 8, 'breakingOfWater', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (135, 'Pain in the abdomen', 'PregnancySymptoms', NULL, 9, 'painInTheAbdomen', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (136, 'Fever/hotness of body', 'PregnancySymptoms', NULL, 10, 'fever/HotnessOfBody', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (137, 'Swelling of the legs/hands/face', 'PregnancySymptoms', NULL, 11, 'swellingOfTheLegs/Hands/Face', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (138, 'Painful/burning feeling when passing urine', 'PregnancySymptoms', NULL, 12, 'painful/BurningFeelingWhenPassingUrine', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (139, 'Vaginal discharge/itchiness', 'PregnancySymptoms', NULL, 13, 'vaginalDischarge/Itchiness', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (140, 'No symptoms', 'PregnancySymptoms', NULL, 14, 'noSymptoms', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (113, 'Other', 'PregnancySymptoms', NULL, 15, 'other', NULL, 1, 1, NULL, NULL, ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    
    -- NCD Symptoms (COMMUNITY) with Bengali translations
    (297, 'Shortness of breath', 'ncdSymptom', 'RED_RISK', 1, 'shortnessOfBreath', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "শ্বাসকষ্ট"}'::jsonb),
    (298, 'Dizziness/Fainting', 'ncdSymptom', 'RED_RISK', 2, 'dizzinessfainting', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "মাথা ঘোরা/ অজ্ঞ্যান হয়ে যাওয়া"}'::jsonb),
    (299, 'Unable to speak, Slurred speech', 'ncdSymptom', 'RED_RISK', 3, 'unableToSpeakSlurredSpeech', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "কথা বলতে না পারা,  কথা অস্পষ্ট হয়ে যাওয়া বা কথা জড়িয়ে যাওয়া"}'::jsonb),
    (300, 'Swelling of leg', 'ncdSymptom', 'RED_RISK', 4, 'swellingOfLeg', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "পা ফুলে যাওয়া/ পায়ে পানি আসা"}'::jsonb),
    (301, 'Blurry vision, Double vision', 'ncdSymptom', 'RED_RISK', 5, 'blurryVisionDoubleVision', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "দৃষ্টির সমস্যা (ঝাপসা দেখা, দ্বিগুণ দেখা)"}'::jsonb),
    (302, 'Palpitations, Chest pain', 'ncdSymptom', 'RED_RISK', 6, 'palpitationsChestPain', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "বুক ধড়পড় করা, বুকে ব্যথা"}'::jsonb),
    (303, 'Any history of bleeding', 'ncdSymptom', 'RED_RISK', 7, 'anyHistoryOfBleeding', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "দুর্ঘটনা ছাড়া আপনার কি আগে কখনো রক্তক্ষরণ হয়েছে"}'::jsonb),
    (304, 'Headache', 'ncdSymptom', 'RED_RISK', 8, 'headache', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "মাথাব্যথা"}'::jsonb),
    (305, 'Nausea/Vomiting', 'ncdSymptom', 'RED_RISK', 9, 'nauseavomiting', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "বমিভাব/বমি"}'::jsonb),
    (306, 'Generalized weakness and fatigue', 'ncdSymptom', 'RED_RISK', 10, 'generalizedWeaknessAndFatigue', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "দুর্বলতা ও ক্লান্তি"}'::jsonb),
    (307, 'Tingling and numbness', 'ncdSymptom', 'RED_RISK', 11, 'tinglingAndNumbness', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "ঝিনঝিন ও অসাড় লাগা"}'::jsonb),
    (308, 'Weight loss', 'ncdSymptom', 'RED_RISK', 12, 'weightLoss', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "ওজন কমে যাওয়া"}'::jsonb),
    (309, 'Significant hunger', 'ncdSymptom', 'RED_RISK', 13, 'significantHunger', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "আগের তুলনায় ক্ষুধা বৃদ্ধি"}'::jsonb),
    (310, 'Frequent urination', 'ncdSymptom', 'RED_RISK', 14, 'frequentUrination', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "বারবার/ঘন ঘন প্রস্রাব হওয়া"}'::jsonb),
    (311, 'Rapid breathing', 'ncdSymptom', 'RED_RISK', 15, 'rapidBreathing', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "দ্রুত/ঘন ঘন শ্বাস-প্রশ্বাস নেওয়া"}'::jsonb),
    (312, 'Fruity odor on breathing', 'ncdSymptom', 'RED_RISK', 16, 'fruityOdorOnBreathing', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "শ্বাসে ফলের/মিষ্টি গন্ধ"}'::jsonb),
    (313, 'Slow healing wound', 'ncdSymptom', 'RED_RISK', 17, 'slowHealingWound', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "ধীরে ধীরে ক্ষত সারা"}'::jsonb),
    (314, 'Diabetic foot', 'ncdSymptom', 'RED_RISK', 18, 'diabeticFoot', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "ডায়াবেটিক ফুট"}'::jsonb),
    (315, 'Excessive thirst', 'ncdSymptom', 'RED_RISK', 19, 'excessiveThirst', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "অতিরিক্ত তৃষ্ণা"}'::jsonb),
    (316, 'Any new or worsening symptoms', 'ncdSymptom', 'RED_RISK', 20, 'anyNewOrWorseningSymptoms', NULL, 1, 1, '2025-02-04 15:38:32.150203+00', '2025-02-04 15:38:32.150203+00', ARRAY['COMMUNITY']::varchar[], NULL, '{"bn": "নতুন বা আগের তুলনায় বেড়ে যাওয়া উপসর্গ"}'::jsonb),
    
    -- diarrhoeaSigns (COMMUNITY)
    (1, 'Other', 'diarrhoeaSigns', NULL, 13, 'other', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (2, 'No symptoms', 'diarrhoeaSigns', NULL, 12, 'noSymptoms', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (17, 'Sunken eyes', 'diarrhoeaSigns', NULL, 1, 'sunkenEyes', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (18, 'No tears when crying', 'diarrhoeaSigns', NULL, 2, 'noTearsWhenCrying', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (19, 'Unable to or drinking poorly', 'diarrhoeaSigns', NULL, 5, 'unableToOrDrinkingPoorly', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (20, 'Little or no urine', 'diarrhoeaSigns', NULL, 3, 'littleOrNoUrine', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (21, 'Unusually sleepy or unconscious', 'diarrhoeaSigns', NULL, 4, 'unusuallySleepyOrUnconscious', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (22, 'Skin pinch going back very slowly', 'diarrhoeaSigns', NULL, 6, 'skinPinchGoingBackVerySlowly', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (23, 'Very thirsty', 'diarrhoeaSigns', NULL, 7, 'veryThirsty', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (51, 'Drinks eagerly, thirsty', 'diarrhoeaSigns', NULL, 9, 'drinksEagerlyAndThirsty', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (52, 'Dry mouth / Tongue', 'diarrhoeaSigns', NULL, 11, 'dryMouthOrTongue', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (55, 'Sunken fontanelle (<18 months)', 'diarrhoeaSigns', NULL, 10, 'sunkenFontanelleLessThan18Months', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (57, 'Restless, Irritable', 'diarrhoeaSigns', NULL, 8, 'restlessAndIrritable', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    
    -- otherSymptoms (COMMUNITY)
    (3, 'Body swelling', 'otherSymptoms', NULL, 4, 'bodySwelling', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (4, 'Chest pain', 'otherSymptoms', NULL, 3, 'chestPain', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (5, 'Difficulty in breathing', 'otherSymptoms', NULL, 2, 'difficultyInBreathing', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (6, 'Burns', 'otherSymptoms', NULL, 9, 'burns', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (7, 'Pain on passing urine', 'otherSymptoms', NULL, 12, 'painOnPassingUrine', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (8, 'Other', 'otherSymptoms', NULL, 15, 'other', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (24, 'Abdominal pain', 'otherSymptoms', NULL, 1, 'abdominalPain', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (28, 'No symptoms', 'otherSymptoms', NULL, 14, 'noSymptoms', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (53, 'Ear pain / Itchiness / Discharge / Difficulty hearing', 'otherSymptoms', NULL, 7, 'earPainOrItchinessOrDischargeOrDifficultyHearing', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (54, 'Eye pain / Discharge / Itchiness / Difficulty seeing', 'otherSymptoms', NULL, 6, 'eyePainOrDischargeOrItchinessOrDifficultySeeing', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (59, 'Joint / Back ache', 'otherSymptoms', NULL, 5, 'jointOrBackAche', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    
    -- ancSigns (COMMUNITY)
    (25, 'Vaginal bleeding', 'ancSigns', NULL, 1, 'vaginalBleeding', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (26, 'Convulsions', 'ancSigns', NULL, 2, 'convulsions', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (27, 'Headache', 'ancSigns', NULL, 3, 'headache', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (33, 'Breaking of water', 'ancSigns', NULL, 8, 'breakingOfWater', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (34, 'Pain in the abdomen', 'ancSigns', NULL, 9, 'painInTheAbdomen', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (35, 'Other', 'ancSigns', NULL, 15, 'other', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (36, 'No symptoms', 'ancSigns', NULL, 14, 'noSymptoms', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (50, 'Blurred vision / Difficulty seeing', 'ancSigns', NULL, 4, 'blurredVisionOrDifficultySeeing', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (56, 'Reduced / Absent baby movements', 'ancSigns', NULL, 5, 'reducedOrAbsentBabyMovements', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    
    -- pncNeonateSigns (COMMUNITY)
    (29, 'Cord stump swollen or red', 'pncNeonateSigns', NULL, 7, 'cordStumpSwollenOrRed', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (30, 'Yellow soles', 'pncNeonateSigns', NULL, 8, 'yellowSoles', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (31, 'Body feels hot or cold', 'pncNeonateSigns', NULL, 9, 'bodyFeelsHotOrCold', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (32, 'No symptoms', 'pncNeonateSigns', NULL, 10, 'noSymptoms', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (58, 'Pus in eyes', 'pncNeonateSigns', NULL, 2, 'pusInEyes', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    
    -- pncMotherSigns (COMMUNITY)
    (42, 'Too much bleeding', 'pncMotherSigns', NULL, 1, 'tooMuchBleeding', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (43, 'Fever and chills', 'pncMotherSigns', NULL, 2, 'feverAndChills', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (44, 'Headache', 'pncMotherSigns', NULL, 3, 'headache', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (45, 'Convulsions or not conscious', 'pncMotherSigns', NULL, 4, 'convulsionsOrNotConscious', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (46, 'Breast swollen or has pus', 'pncMotherSigns', NULL, 5, 'breastSwollenOrHasPus', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (47, 'Leaking of urine or stools', 'pncMotherSigns', NULL, 6, 'leakingOfUrineOrStools', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (48, 'Other', 'pncMotherSigns', NULL, 8, 'other', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    
    -- childhoodVisitSigns (COMMUNITY)
    (37, 'Convulsions', 'childhoodVisitSigns', NULL, 1, 'convulsions', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (38, 'Drowsy or difficult to awaken', 'childhoodVisitSigns', NULL, 2, 'drowsyOrDifficultToAwaken', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (39, 'Vomiting everything', 'childhoodVisitSigns', NULL, 4, 'vomitingEverything', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (40, 'No symptoms', 'childhoodVisitSigns', NULL, 5, 'noSymptoms', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (41, 'Other', 'childhoodVisitSigns', NULL, 6, 'other', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    
    -- general symptoms (COMMUNITY)
    (9, 'Body swelling', 'general symptoms', NULL, 1, 'bodySwelling', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (10, 'Chest pain', 'general symptoms', NULL, 2, 'chestPain', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (13, 'Other', 'general symptoms', NULL, 4, 'other', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (15, 'No symptoms', 'general symptoms', NULL, 3, 'noSymptoms', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    
    -- ncd (COMMUNITY)
    (11, 'Severe headache', 'ncd', NULL, 1, 'severeHeadache', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (12, 'Bleeding', 'ncd', NULL, 2, 'bleeding', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (14, 'Other', 'ncd', NULL, 4, 'other', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    (16, 'No symptoms', 'ncd', NULL, 3, 'noSymptoms', NULL, NULL, NULL, '2024-10-24 08:27:23.317509+00', '2024-10-24 08:27:23.317509+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL),
    
    -- illness (COMMUNITY)
    (170, 'None', 'illness', NULL, 11, 'none', NULL, NULL, NULL, '2026-02-23 06:12:01.667909+00', '2026-02-23 06:12:01.667909+00', ARRAY['COMMUNITY']::varchar[], NULL, NULL)
),
prepared AS (
    SELECT
        s.id,
        s.name,
        s.type,
        s.disease_type,
        s.value,
        s.categories,
        s.category,
        s.display_order::bigint AS display_order,
        s.display_values,
        true AS is_active,
        false AS is_deleted,
        COALESCE(s.created_by, 1) AS created_by,
        COALESCE(s.updated_by, 1) AS updated_by,
        COALESCE(s.created_at, CURRENT_TIMESTAMP) AS created_at,
        COALESCE(s.updated_at, CURRENT_TIMESTAMP) AS updated_at,
        COALESCE(s.app_types, ARRAY['COMMUNITY']::varchar[]) AS app_types
    FROM seed s
),
upserted AS (
    INSERT INTO symptom (
        id, name, type, disease_type, value, categories, category,
        display_order, display_values, is_active, is_deleted,
        created_by, updated_by, created_at, updated_at, app_types
    )
    SELECT
        p.id, p.name, p.type, p.disease_type, p.value, p.categories, p.category,
        p.display_order, p.display_values, p.is_active, p.is_deleted,
        p.created_by, p.updated_by, p.created_at, p.updated_at, p.app_types
    FROM prepared p
    WHERE EXISTS (SELECT 1 FROM bangladesh)
    ON CONFLICT (id) DO UPDATE SET
        name          = EXCLUDED.name,
        type          = EXCLUDED.type,
        disease_type  = EXCLUDED.disease_type,
        value         = EXCLUDED.value,
        categories    = EXCLUDED.categories,
        category      = EXCLUDED.category,
        display_order = EXCLUDED.display_order,
        display_values= EXCLUDED.display_values,
        is_active     = EXCLUDED.is_active,
        is_deleted    = EXCLUDED.is_deleted,
        created_by    = COALESCE(symptom.created_by, EXCLUDED.created_by),
        updated_by    = EXCLUDED.updated_by,
        created_at    = COALESCE(symptom.created_at, EXCLUDED.created_at),
        updated_at    = CURRENT_TIMESTAMP,
        app_types     = EXCLUDED.app_types
    RETURNING id
),
-- Deduplicate: mark older duplicates as deleted (same type+value+category+disease_type)
dedup AS (
    UPDATE symptom s
    SET
        is_active  = false,
        is_deleted = true,
        updated_by = 1,
        updated_at = CURRENT_TIMESTAMP
    FROM prepared p
    WHERE EXISTS (SELECT 1 FROM bangladesh)
      AND lower(s.type) = lower(p.type)
      AND lower(s.value) = lower(p.value)
      AND lower(COALESCE(s.category, '')) = lower(COALESCE(p.category, ''))
      AND lower(COALESCE(s.disease_type, '')) = lower(COALESCE(p.disease_type, ''))
      AND s.id <> p.id
      AND s.is_deleted = false
    RETURNING s.id
)
SELECT
    (SELECT count(*) FROM upserted) AS upserted_count,
    (SELECT count(*) FROM dedup)    AS deduped_count;

-- Reset sequence
SELECT setval(
    pg_get_serial_sequence('symptom', 'id'),
    (SELECT COALESCE(MAX(id), 1) FROM symptom),
    true
);
