INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('General population', 1, null, 'population_type', true, false, 'generalPopulation', null, null, null, null, null, '{COMMUNITY}', null),
    ('Female Sex Worker (FSW)', 2, null, 'population_type', true, false, 'femaleSexWorker', null, null, null, null, null, '{COMMUNITY}', null),
    ('Men Having Sex with Men (MSM)', 3, null, 'population_type', true, false, 'menHavingSexwithMen', null, null, null, null, null, '{COMMUNITY}', null),
    ('People who inject Drugs (PWID)', 4, null, 'population_type', true, false, 'peopleWhoInjectDrugs', null, null, null, null, null, '{COMMUNITY}', null),
    ('Transgender (TG)', 5, null, 'population_type', true, false, 'transgender', null, null, null, null, null, '{COMMUNITY}', null),
    ('In prison/other closed setting', 6, null, 'population_type', true, false, 'inPrison_otherclosedsetting', null, null, null, null, null, '{COMMUNITY}', null),
    ('Pregnant', 7, null, 'population_type', true, false, 'pregnant', null, null, null, null, null, '{COMMUNITY}', null),
    ('Other', 8, null, 'population_type', true, false, 'other', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('Persistent coughing', 1, null, 'hiv_history', true, false, 'persistentCoughing', null, null, null, null, null, '{COMMUNITY}', null),
    ('Weight loss', 2, null, 'hiv_history', true, false, 'weightLoss', null, null, null, null, null, '{COMMUNITY}', null),
    ('Skin conditions', 3, null, 'hiv_history', true, false, 'skinConditions', null, null, null, null, null, '{COMMUNITY}', null),
    ('Inflamed lymph nodes', 4, null, 'hiv_history', true, false, 'inflamedLymphNodes', null, null, null, null, null, '{COMMUNITY}', null),
    ('None', 5, null, 'hiv_history', true, false, 'none', null, null, null, null, null, '{COMMUNITY}', null);

INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('Within a week', 1, null, 'hiv_test_durations', true, false, 'withinAweek',null, null, null, null, null, '{COMMUNITY}', null),
    ('1 week ago', 2, null, 'hiv_test_durations', true, false, 'oneWeekAgo', null, null, null, null, null, '{COMMUNITY}', null),
    ('2 weeks ago', 3, null, 'hiv_test_durations', true, false, 'twoWeeksAgo', null, null, null, null, null, '{COMMUNITY}', null),
    ('3 weeks ago', 4, null, 'hiv_test_durations', true, false, 'threeWeeksAgo', null, null, null, null, null, '{COMMUNITY}', null),
    ('This month', 5, null, 'hiv_test_durations', true, false, 'thisMonth', null, null, null, null, null, '{COMMUNITY}', null),
    ('3 months ago', 6, null, 'hiv_test_durations', true, false, 'threeMonthsAgo',null, null, null, null, null, '{COMMUNITY}', null),
    ('6 months ago', 7, null, 'hiv_test_durations', true, false, 'sixMonthsAgo', null, null, null, null, null, '{COMMUNITY}', null),
    ('9 months ago', 8, null, 'hiv_test_durations', true, false, 'nineMonthsAgo', null, null, null, null, null, '{COMMUNITY}', null),
    ('Within a year', 9, null, 'hiv_test_durations', true, false, 'withinAYear', null, null, null, null, null, '{COMMUNITY}', null),
    ('More than a year', 10, null, 'hiv_test_durations', true, false, 'moreThanAYear', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('Voluntary Counselling & Testing', 1, null, 'entry_point', true, false, 'voluntaryCounsellingAndTesting',null, null, null, null, null, '{COMMUNITY}', null),
    ('HIV Self Testing', 2, null, 'entry_point', true, false, 'hivSelfTesting', null, null, null, null, null, '{COMMUNITY}', null),
    ('Tuberculosis', 3, null, 'entry_point', true, false, 'tuberculosis', null, null, null, null, null, '{COMMUNITY}', null),
    ('Out Patient Department', 4, null, 'entry_point', true, false, 'outPatientDepartment', null, null, null, null, null, '{COMMUNITY}', null),
    ('Accident & Emergency Department', 5, null, 'entry_point', true, false, 'accidentAndEmergencyDepartment', null, null, null, null, null, '{COMMUNITY}', null),
    ('Paediatrics, EPI / Under 5', 6, null, 'entry_point', true, false, 'PaediatricsAndEPIOrUnderFive',null, null, null, null, null, '{COMMUNITY}', null),
    ('Malnutrition', 7, null, 'entry_point', true, false, 'malnutrition', null, null, null, null, null, '{COMMUNITY}', null),
    ('Index Case Testing', 8, null, 'entry_point', true, false, 'indexCaseTesting', null, null, null, null, null, '{COMMUNITY}', null),
    ('STI Clinic', 9, null, 'entry_point', true, false, 'stiClinic', null, null, null, null, null, '{COMMUNITY}', null),
    ('Community Outreach', 10, null, 'entry_point', true, false, 'communityOutreach', null, null, null, null, null, '{COMMUNITY}', null),
    ('Family Testing', 11, null, 'entry_point', true, false, 'familyTesting', null, null, null, null, null, '{COMMUNITY}', null),
    ('Maternal & Child Health', 12, null, 'entry_point', true, false, 'maternalAndChildHealth', null, null, null, null, null, '{COMMUNITY}', null),
    ('Provider Initiated Testing & Counselling', 13, null, 'entry_point', true, false, 'providerInitiatedTestingAndCounselling', null, null, null, null, null, '{COMMUNITY}', null),
    ('Other', 14, null, 'entry_point', true, false, 'other', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('WHO Clinical stage I', 1, null, 'who_clinical_stage', true, false, 'whoClinicalStageOne',null, null, null, null, null, '{COMMUNITY}', null),
    ('WHO Clinical stage II', 2, null, 'who_clinical_stage', true, false, 'whoClinicalStageTwo', null, null, null, null, null, '{COMMUNITY}', null),
    ('WHO Clinical stage III', 3, null, 'who_clinical_stage', true, false, 'whoClinicalStageThree', null, null, null, null, null, '{COMMUNITY}', null),
    ('WHO Clinical stage IV', 4, null, 'who_clinical_stage', true, false, 'whoClinicalStageFour', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('Advanced HIV Disease (AHD) -WHO stage 3&4, CD4 <200 cells', 1, null, 'non_established_models', true, false, 'advancedHIVDisease(AHD)-WHOStage3&4,CD4<200Cells', null, null, null, null, null, '{COMMUNITY}', null),
    ('Clients with low level viremia (50 - 100 Copies)', 2, null, 'non_established_models', true, false, 'clientsWithLowLevelViremia(50 - 100 Copies)', null, null, null, null, null, '{COMMUNITY}', null),
    ('Newly diagnosed/ re-engaging in care', 3, null, 'non_established_models', true, false, 'newlyDiagnosedRe-engagingInCare', null, null, null, null, null, '{COMMUNITY}', null),
    ('Uncontrolled co-morbidity', 4, null, 'non_established_models', true, false, 'uncontrolledCo-Morbidity', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('Facility-Based Individual DSD Model', 1, null, 'established_models', true, false, 'facilityBasedIndividualDSDModel', null, null, null, null, null, '{COMMUNITY}', null),
    ('Facility-Based Group DSD Model', 2, null, 'established_models', true, false, 'facilityBasedGroupDSDModel', null, null, null, null, null, '{COMMUNITY}', null),
    ('Community-Based Individual DSD Model', 3, null, 'established_models', true, false, 'communityBasedIndividualDSDModel', null, null, null, null, null, '{COMMUNITY}', null),
    ('Community-Based Group DSD Model', 4, null, 'established_models', true, false, 'communityBasedGroupDSDModel', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('ANC', 1, null, 'emtct_entry_point', true, false, 'anc', null, null, null, null, null, '{COMMUNITY}', null),
    ('Labour & Deliver', 2, null, 'emtct_entry_point', true, false, 'labourAndDeliver', null, null, null, null, null, '{COMMUNITY}', null),
    ('Post-Partum', 3, null, 'emtct_entry_point', true, false, 'postPartum', null, null, null, null, null, '{COMMUNITY}', null),
    ('Other', 4, null, 'emtct_entry_point', true, false, 'other', null, null, null, null, null, '{COMMUNITY}', null);

INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('No sign or symptoms of TB, not on TPT', 1,'HIV_REVIEW', 'tb_status', true, false, 'noSignOrSymptomsOfTBNotOnTPT', null, null, null, null, null, '{COMMUNITY}', null),
    ('Presumptive TB patient', 2, 'HIV_REVIEW', 'tb_status', true, false, 'presumptiveTBPatient', null, null, null, null, null, '{COMMUNITY}', null),
    ('Not currently on IPH prophylaxis', 3, 'HIV_REVIEW', 'tb_status', true, false, 'notCurrentlyOnIPHProphylaxis', null, null, null, null, null, '{COMMUNITY}', null),
    ('Confirmed TB patient', 4, 'HIV_REVIEW', 'tb_status', true, false, 'confirmedTBPatient', null, null, null, null, null, '{COMMUNITY}', null),
    ('On TB treatment', 5, 'HIV_REVIEW', 'tb_status', true, false, 'onTBTreatment', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('A-Active in eMTCT cohort', 1,'HIV_REVIEW', 'emtct_visit_status', true, false, 'activeIneMTCTCohort', null, null, null, null, null, '{COMMUNITY}', null),
    ('SB-StillBreastfeeding', 2, 'HIV_REVIEW', 'emtct_visit_status', true, false, 'stillBreastFeeding', null, null, null, null, null, '{COMMUNITY}', null),
    ('TI-Transferred In', 3, 'HIV_REVIEW', 'emtct_visit_status', true, false, 'tiTransferredIn', null, null, null, null, null, '{COMMUNITY}', null),
    ('TO-Transferred out', 4, 'HIV_REVIEW', 'emtct_visit_status', true, false, 'toTransferredOut', null, null, null, null, null, '{COMMUNITY}', null),
    ('TP-Transferred to another eMTCT cohort (New Pregnancy)', 5, 'HIV_REVIEW', 'emtct_visit_status', true, false, 'tpTransferredToAnotherEMTCTCohort', null, null, null, null, null, '{COMMUNITY}', null),
    ('TA-Transitioned to ART clinic', 6, 'HIV_REVIEW', 'emtct_visit_status', true, false, 'taTransitionedToARTClinic', null, null, null, null, null, '{COMMUNITY}', null),
    ('X-Missed Appointment/Defaulted', 7, 'HIV_REVIEW', 'emtct_visit_status', true, false, 'xmissedAppointmentOrDefaulted', null, null, null, null, null, '{COMMUNITY}', null),
    ('LTFU-LostToFollow Up', 8, 'HIV_REVIEW', 'emtct_visit_status', true, false, 'tpTransferredToAnotherEMTCTCohort', null, null, null, null, null, '{COMMUNITY}', null),
    ('D-Dead', 9, 'HIV_REVIEW', 'emtct_visit_status',true, false, 'd-dead', null, null, null, null, null, '{COMMUNITY}', null);

INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('A-Active in eMTCT cohort', 1,'HIV_REVIEW', 'maternal_outcome', true, false, 'activeIneMTCTCohort', null, null, null, null, null, '{COMMUNITY}', null),
    ('TO-Transferred out', 2, 'HIV_REVIEW', 'maternal_outcome', true, false, 'toTransferredOut', null, null, null, null, null, '{COMMUNITY}', null),
    ('TP-Transferred to another eMTCT cohort (New Pregnancy)', 3, 'HIV_REVIEW', 'maternal_outcome', true, false, 'tpTransferredToAnotherEMTCTCohort', null, null, null, null, null, '{COMMUNITY}', null),
    ('TA-Transitioned to ART clinic', 4, 'HIV_REVIEW', 'maternal_outcome', true, false, 'taTransitionedToARTClinic', null, null, null, null, null, '{COMMUNITY}', null),
    ('D-Dead', 5, 'HIV_REVIEW', 'maternal_outcome',true, false, 'd-dead', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.disease_category(
	name, display_order, value, created_by, updated_by, created_at, updated_at, is_active, is_deleted, type, display_values)
	VALUES
	       ('HIV 1',1,'hivOne',1,1,'2024-11-25 19:30:50.238441+05:30','2024-11-25 19:30:50.238441+05:30',true,false,'HIV_REVIEW',null),
               ('HIV 2',2,'hivTwo',1,1,'2024-11-25 19:30:50.238441+05:30','2024-11-25 19:30:50.238441+05:30',true,false,'HIV_REVIEW',null),
               ('HIV 1 & 2',3,'hivOneAndTwo',1,1,'2024-11-25 19:30:50.238441+05:30','2024-11-25 19:30:50.238441+05:30',true,false,'HIV_REVIEW',null);



INSERT INTO public.presenting_complaints(name, display_order, value, created_by, updated_by, created_at, updated_at, is_active, is_deleted, type, age_condition, display_values)
	VALUES
         ('Fever',1,'fever',1,1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'HIV_REVIEW',null,null),
         ('Muscle aches and pains',2,'MuscleAchesAndPains',1,1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'HIV_REVIEW',null,null),
         ('Fatigue',3,'fatigue',1,1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'HIV_REVIEW',null,null),
         ('Enlargement of lymph nodes',4,'enlargementOfLymphNodes',1,1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'HIV_REVIEW',null,null),
         ('Sore throat',5,'soreThroat',1,1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'HIV_REVIEW',null,null),
         ('Skin rash',6,'skinRash',1,1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'HIV_REVIEW',null,null),
         ('Persistent Coughing',7,'persistentCoughing',1,1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'HIV_REVIEW',null,null),
         ('Other',8,'other',1,1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'HIV_REVIEW',null,null);


INSERT INTO public.comorbidity(
name, status, display_order, type, created_at, updated_at, is_active, is_deleted, value)
	VALUES
         ('Tuberculosis',false,1,'HIV_REVIEW','2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'tuberculosis'),
         ('Cryptococcal meningitis',false,2,'HIV_REVIEW','2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'cryptococcalMeningitis'),
         ('Hypertension',false,3,'HIV_REVIEW','2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'hypertension'),
         ('Diabetes',false,4,'HIV_REVIEW','2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'diabetes'),
         ('Chronic obstructive pulmonary disease',false,5,'HIV_REVIEW','2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'chronicObstructivePulmonaryDisease'),
         ('Kidney disease',false,6,'HIV_REVIEW','2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'kidneyDisease'),
         ('Cervical Cancer',false,7,'HIV_REVIEW','2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'cervicalCancer'),
         ('Toxoplasmosis',false,8,'HIV_REVIEW','2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'toxoplasmosis'),
         ('Other',false,9,'HIV_REVIEW','2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30',true,false,'other');


INSERT INTO public.systemic_examinations(
name, display_order, value, created_by, updated_by, created_at, updated_at, is_active, is_deleted, type, display_values, age_condition)
	VALUES
	('Parlor', 1, 'parlor', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Oedema', 2, 'oedema ', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Jaundice', 3, 'jaundice', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Cardiovascular system', 4, 'cardiovascularSystem', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Respiratory system', 5, 'respiratorySystem', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Gastrointestinal system', 6, 'gastrointestinalSystem', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Genitourinary system', 7, 'genitourinarySystem', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Musculoskeletal system', 8, 'musculoskeletalSystem', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Neurological Exam', 9, 'neurologicalExam', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Mental Health', 10, 'mentalHealth', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null),
	('Other', 11, 'other', 1, 2,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false, 'HIV_REVIEW', null, null);

INSERT INTO public.obstetric_examination(
	name, display_order, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted, value, display_values)
	VALUES
	('Abdominal exam', 1, 'HIV_REVIEW', 1, 1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false,'abdominalExam', null),
	('Lie', 2, 'HIV_REVIEW', 1, 1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false,'lie', null),
	('Presentation', 3, 'HIV_REVIEW', 1, 1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false,'presentation', null),
	('Foetal movements', 4, 'HIV_REVIEW', 1, 1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false,'foetalMovements', null),
    ('Other', 5, 'HIV_REVIEW', 1, 1,'2024-03-21 12:08:21.958+05:30','2024-03-21 12:08:21.958+05:30', true, false,'other', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('Reactive', 1,'HIV_REVIEW', 'hiv_test_results', true, false, 'reactive', null, null, null, null, null, '{COMMUNITY}', null),
    ('Non Reactive', 2, 'HIV_REVIEW', 'hiv_test_results', true, false, 'nonreactive', null, null, null, null, null, '{COMMUNITY}', null),
    ('inconclusive', 3, 'HIV_REVIEW', 'hiv_test_results', true, false, 'inconclusive', null, null, null, null, null, '{COMMUNITY}', null);

INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('Yes', 1,'HIV_REVIEW', 'hiv_preganancy_breastfeeding_status', true, false, 'yes', null, null, null, null, null, '{COMMUNITY}', null),
    ('No', 2, 'HIV_REVIEW', 'hiv_preganancy_breastfeeding_status', true, false, 'no', null, null, null, null, null, '{COMMUNITY}', null),
    ('Not Applicable', 3, 'HIV_REVIEW', 'hiv_preganancy_breastfeeding_status', true, false, 'not-applicable', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('WHO Clinical Stage III', 1,'HIV_REVIEW', 'ahd_status', true, false, 'whoClinicalStageThree', null, null, null, null, null, '{COMMUNITY}', null),
    ('WHO Clinical Stage IV', 2, 'HIV_REVIEW', 'ahd_status', true, false, 'whoClinicalStageFour', null, null, null, null, null, '{COMMUNITY}', null),
    ('CD4 <200', 3, 'HIV_REVIEW', 'ahd_status', true, false, 'cd4Lessthan200', null, null, null, null, null, '{COMMUNITY}', null),
	('Paediatrics ≤ 5', 4, 'HIV_REVIEW', 'ahd_status', true, false, 'paediatricsLessThanEqualtoFive', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('Established', 1,'HIV_REVIEW', 'dsd_status', true, false, 'established', null, null, null, null, null, '{COMMUNITY}', null),
    ('Not Established', 2, 'HIV_REVIEW', 'dsd_status', true, false, 'notEstablished', null, null, null, null, null, '{COMMUNITY}', null);


INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('HIV -ve; Syphilis -ve', 1,'HIV_REVIEW', 'hiv_sypillis_duo_test', true, false, 'hivNegativeAndSyphilisNegative', null, null, null, null, null, '{COMMUNITY}', null),
    ('HIV -ve; Syphilis +ve', 2, 'HIV_REVIEW', 'hiv_sypillis_duo_test', true, false, 'hivNegativeAndSyphilisPositive', null, null, null, null, null, '{COMMUNITY}', null),
	('HIV +ve; Syphilis -ve', 3,'HIV_REVIEW', 'hiv_sypillis_duo_test', true, false, 'hivPositiveAndSyphilisNegative', null, null, null, null, null, '{COMMUNITY}', null),
    ('HIV +ve; Syphilis +ve', 4, 'HIV_REVIEW', 'hiv_sypillis_duo_test', true, false, 'hivPositiveAndSyphilisPositive', null, null, null, null, null, '{COMMUNITY}', null);

INSERT INTO public.meta
(name, display_order, type, category, is_active, is_deleted, value, description, created_by, updated_by, created_at, updated_at, app_types, display_values)
VALUES
    ('WHO Stage 3', 1,'HIV_REVIEW', 'emtct_ahd_status', true, false, 'whoStageThree', null, null, null, null, null, '{COMMUNITY}', null),
    ('WHO Stage 4', 2, 'HIV_REVIEW', 'emtct_ahd_status', true, false, 'whoStageFive', null, null, null, null, null, '{COMMUNITY}', null),
	('CD4 <200', 3,'HIV_REVIEW', 'emtct_ahd_status', true, false, 'cd4LessThan200', null, null, null, null, null, '{COMMUNITY}', null);

