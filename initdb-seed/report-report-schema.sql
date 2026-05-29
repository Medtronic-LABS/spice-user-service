-- report.age_range definition

-- Drop table

-- DROP TABLE report.age_range;

-- CREATE TABLE report.age_range ( id serial4 NOT NULL, description text NULL, age_in_month numrange NULL, start_range int4 NULL);


-- report.anc_general_disease definition

-- Drop table

-- DROP TABLE report.anc_general_disease;

-- CREATE TABLE report.anc_general_disease ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, is_high_risk varchar NULL, high_blood_pressure varchar NULL, diabetes varchar NULL, heart_disease varchar NULL, asthma varchar NULL, kidney_disease varchar NULL, tuberculosis varchar NULL, thyroid varchar NULL, other_disease varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, server_version int8 NULL, form_submission_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, dob date NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, add_to_stock varchar NULL, CONSTRAINT anc_general_disease_pkey PRIMARY KEY (id));


-- report.anc_home_visit_facility definition

-- Drop table

-- DROP TABLE report.anc_home_visit_facility;

CREATE TABLE report.anc_home_visit_facility ( id bigserial NOT NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, form_name varchar NULL, edd varchar NULL, weight float8 NULL, height_ varchar NULL, bmi varchar NULL, body_temperature varchar NULL, pulse_rate varchar NULL, pregnancy_symptoms varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, has_edema varchar NULL, number_of_iron_medication varchar NULL, number_of_calcium_medication varchar NULL, vaccination_tt_dose_completed varchar NULL, last_tt_vaccination_given varchar NULL, blood_sugar_test_condition varchar NULL, fasting_blood_sugar varchar NULL, random_blood_sugar varchar NULL, hemoglobin_test varchar NULL, bilirubin_test varchar NULL, has_other_complication varchar NULL, other_complication varchar NULL, place_of_referral varchar NULL, advice varchar NULL, child_movement_in_last_24hr varchar NULL, albumin_test varchar NULL, uterus_length varchar NULL, has_child_movement varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, form_submission_id varchar NULL, event_date date NULL, start_time timestamp NULL, server_version int8 NULL, end_time timestamp NULL, diabetes varchar NULL, heart_disease varchar NULL, asthma varchar NULL, kidney_disease varchar NULL, tuberculosis varchar NULL, other_disease varchar NULL, abortion_mr varchar NULL, still_birth varchar NULL, c_section varchar NULL, obsessive_compulsive_disorder varchar NULL, postnatal_bleeding varchar NULL, respiratory_rate varchar NULL, navel_condition varchar NULL, eye_condition varchar NULL, skin_condition varchar NULL, health_condition varchar NULL, other_condition varchar NULL, number_of_anc varchar NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, brac_anc varchar NULL, diff varchar NULL, high_blood_pressure varchar NULL, refer_reason varchar NULL, other_refer_reason varchar NULL, other_anc_no_1 varchar NULL, other_source_anc_1 varchar NULL, other_anc_no_2 varchar NULL, other_source_anc_2 varchar NULL, other_anc_no_3 varchar NULL, other_source_anc_3 varchar NULL, has_sold_safety_delivery_kit varchar NULL, relational_id varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, add_to_stock varchar NULL, child_movement_in_last_24hr_no varchar NULL, CONSTRAINT anc_home_visit_facility_pkey PRIMARY KEY (id));


-- report.anc_prev_history definition

-- Drop table

-- DROP TABLE report.anc_prev_history;

-- CREATE TABLE report.anc_prev_history ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, abortion_mr varchar NULL, still_birth varchar NULL, c_section varchar NULL, obsessive_compulsive_disorder varchar NULL, postnatal_bleeding varchar NULL, is_high_risk varchar NULL, is_low_risk varchar NULL, edd varchar NULL, ga varchar NULL, special_followup_needed varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, server_version int8 NULL, form_submission_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, dob date NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, add_to_stock varchar NULL, CONSTRAINT anc_prev_history_pkey PRIMARY KEY (id));


-- report.anc_register definition

-- Drop table

-- DROP TABLE report.anc_register;

CREATE TABLE report.anc_register ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, lmp varchar NULL, edd varchar NULL, no_prev_preg numeric NULL, no_surv_children numeric NULL, height_ varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, server_version int8 NULL, form_submission_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, dob date NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, add_to_stock varchar NULL, is_disable bool NULL, gest_age varchar NULL, CONSTRAINT anc_register_pkey PRIMARY KEY (id));
CREATE INDEX anc_register_base_entity_id_idx ON report.anc_register USING btree (base_entity_id);
CREATE INDEX anc_register_event_date_idx ON report.anc_register USING btree (event_date);
CREATE INDEX anc_register_form_submission_id_idx ON report.anc_register USING btree (form_submission_id);
CREATE INDEX anc_register_lmp_idx ON report.anc_register USING btree (lmp);


-- report.anc_register_facility definition

-- Drop table

-- DROP TABLE report.anc_register_facility;

CREATE TABLE report.anc_register_facility ( id bigserial NOT NULL, base_entity_id varchar(255) NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, edd varchar NULL, fail_count int4 NULL, height varchar(255) NULL, last_menstrual_period date NULL, no_prev_preg varchar(255) NULL, no_surv_children varchar(255) NULL, ss_name varchar NULL, CONSTRAINT anc_register_facility_pkey PRIMARY KEY (id));


-- report.anc_service_bk definition

-- Drop table

-- DROP TABLE report.anc_service_bk;

-- CREATE TABLE report.anc_service_bk ( base_entity_id varchar NULL, form_submission_id varchar NULL, event_date timestamp NULL, date_created timestamp NULL);


-- report.bcpecb_register_facility definition

-- Drop table

-- DROP TABLE report.bcpecb_register_facility;

CREATE TABLE report.bcpecb_register_facility ( id bigserial NOT NULL, base_entity_id varchar(255) NULL, branch_id int4 NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, age varchar(255) NULL, alive_boy int4 NULL, alive_girl int4 NULL, alive_other int4 NULL, alive_total int4 NULL, count_number varchar(255) NULL, "date" date NULL, diabetes varchar(255) NULL, diastolic varchar(255) NULL, fail_count int4 NULL, family_planing_method varchar(255) NULL, "filter" varchar(255) NULL, jaundice varchar(255) NULL, mobile varchar(255) NULL, "name" varchar(255) NULL, physical_exam varchar(255) NULL, systolic varchar(255) NULL, ss_name varchar NULL, CONSTRAINT bcpecb_register_facility_pkey PRIMARY KEY (id));


-- report.brac_last_sync definition

-- Drop table

-- DROP TABLE report.brac_last_sync;

-- CREATE TABLE report.brac_last_sync ( id serial4 NOT NULL, table_type text NULL, server_version text NULL, last_update timestamp NULL, location_id varchar NULL);


-- report.child_followup definition

-- Drop table

-- DROP TABLE report.child_followup;

CREATE TABLE report.child_followup ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, breast_feed_in_24hr varchar NULL, extra_food_in_24hr varchar NULL, solid_food_month varchar NULL, nutrients_in_24hr varchar NULL, eaten_pesticides varchar NULL, had_diarrhea varchar NULL, eaten_saline varchar NULL, from_saline_health_care varchar NULL, got_pneumonia varchar NULL, antibiotics_for_pneumonia varchar NULL, place_of_referral varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, breast_feeding_time varchar NULL, dob date NULL, branch_id int4 DEFAULT 0 NULL, refer_reason varchar NULL, other_refer_reason varchar NULL, advice varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, is_disable bool NULL, CONSTRAINT child_followup_pkey PRIMARY KEY (id));
CREATE INDEX child_followup_date_created_idx ON report.child_followup USING btree (date_created);
CREATE INDEX child_followup_event_date_idx ON report.child_followup USING btree (event_date);
CREATE INDEX child_followup_form_submission_id_idx ON report.child_followup USING btree (form_submission_id);


-- report.child_followup_0_3 definition

-- Drop table

-- DROP TABLE report.child_followup_0_3;

-- CREATE TABLE report.child_followup_0_3 ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, dob date NULL, child_food_in_24_hours varchar NULL, milk_feeding_time_after_delivery varchar NULL, difficulty varchar NULL, is_referred varchar NULL, refer_place varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, is_any_birth_problem varchar NULL, weight varchar NULL, is_take_vaccine varchar NULL, CONSTRAINT child_followup_0_3_pkey PRIMARY KEY (id));


-- report.child_followup_12_18 definition

-- Drop table

-- DROP TABLE report.child_followup_12_18;

-- CREATE TABLE report.child_followup_12_18 ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, dob date NULL, is_child_drinking_milk varchar NULL, feed_extra_food_in_24_hours varchar NULL, feed_any_nutrition_in_24_hour varchar NULL, can_say_full_words varchar NULL, ate_deworming_medicine varchar NULL, difficulty varchar NULL, is_referred varchar NULL, refer_place varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, weight varchar NULL, CONSTRAINT child_followup_12_18_pkey PRIMARY KEY (id));


-- report.child_followup_19_24 definition

-- Drop table

-- DROP TABLE report.child_followup_19_24;

-- CREATE TABLE report.child_followup_19_24 ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, dob date NULL, is_child_drinking_milk varchar NULL, feed_extra_food_in_24_hours varchar NULL, can_say_small_words varchar NULL, can_say_full_words varchar NULL, ate_deworming_medicine varchar NULL, difficulty varchar NULL, is_referred varchar NULL, refer_place varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, weight varchar NULL, is_child_taken_vaccine varchar NULL, is_child_taken_all_vaccine varchar NULL, CONSTRAINT child_followup_19_24_pkey PRIMARY KEY (id));


-- report.child_followup_2_3 definition

-- Drop table

-- DROP TABLE report.child_followup_2_3;

-- CREATE TABLE report.child_followup_2_3 ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, dob date NULL, can_say_two_three_words varchar NULL, can_recognize_color varchar NULL, can_walk_faster varchar NULL, difficulty varchar NULL, is_referred varchar NULL, refer_place varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, CONSTRAINT child_followup_2_3_pkey PRIMARY KEY (id));


-- report.child_followup_3_4 definition

-- Drop table

-- DROP TABLE report.child_followup_3_4;

-- CREATE TABLE report.child_followup_3_4 ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, dob date NULL, can_say varchar NULL, can_wear_dress varchar NULL, difficulty varchar NULL, is_referred varchar NULL, refer_place varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, CONSTRAINT child_followup_3_4_pkey PRIMARY KEY (id));


-- report.child_followup_3_6 definition

-- Drop table

-- DROP TABLE report.child_followup_3_6;

-- CREATE TABLE report.child_followup_3_6 ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, dob date NULL, child_food_in_24_hours varchar NULL, can_follow_light_or_colored_thing varchar NULL, can_recognize_parents varchar NULL, can_crawl varchar NULL, difficulty varchar NULL, is_referred varchar NULL, refer_place varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, weight varchar NULL, is_take_vaccine varchar NULL, CONSTRAINT child_followup_3_6_pkey PRIMARY KEY (id));


-- report.child_followup_4_5yr definition

-- Drop table

-- DROP TABLE report.child_followup_4_5yr;

-- CREATE TABLE report.child_followup_4_5yr ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, dob date NULL, can_talk_with_various_word varchar NULL, can_climb_stairs varchar NULL, difficulty varchar NULL, is_referred varchar NULL, refer_place varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, CONSTRAINT child_followup_4_5yr_pkey PRIMARY KEY (id));


-- report.child_followup_7_11 definition

-- Drop table

-- DROP TABLE report.child_followup_7_11;

-- CREATE TABLE report.child_followup_7_11 ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, dob date NULL, child_food_in_24_hours varchar NULL, when_started_extra_food varchar NULL, fed_any_nutrition_in_24_hour varchar NULL, can_sit_himself varchar NULL, can_crawl varchar NULL, can_say_some_word varchar NULL, difficulty varchar NULL, is_referred varchar NULL, refer_place varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, weight varchar NULL, CONSTRAINT child_followup_7_11_pkey PRIMARY KEY (id));


-- report.child_info_25_months definition

-- Drop table

-- DROP TABLE report.child_info_25_months;

-- CREATE TABLE report.child_info_25_months ( id bigserial NOT NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, branch_id int4 DEFAULT 0 NULL, form_name varchar NULL, baby_eat_nutrients_24_hours varchar NULL, taken_deworming_medicine varchar NULL, child_had_diarrhea varchar NULL, eaten_food_saline varchar NULL, saline_collected_from_nurse varchar NULL, child_had_pneumonia varchar NULL, antibiotics_given_for_pneumonia varchar NULL, running_ability varchar NULL, can_speak varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT child_info_25_month PRIMARY KEY (id));


-- report.child_info_7_24_months definition

-- Drop table

-- DROP TABLE report.child_info_7_24_months;

-- CREATE TABLE report.child_info_7_24_months ( id bigserial NOT NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, branch_id int4 DEFAULT 0 NULL, form_name varchar NULL, dob varchar NULL, month_diff varchar NULL, caregiver_counseled_for_cf varchar NULL, baby_been_breastfed varchar NULL, age_baby_first_given_other_foods varchar NULL, child_been_given_complementary_food varchar NULL, proper_hand_washing_system varchar NULL, taken_deworming_medicine varchar NULL, baby_eat_nutrients varchar NULL, child_had_diarrhea varchar NULL, eaten_food_saline varchar NULL, saline_collected_from_nurse varchar NULL, child_had_pneumonia varchar NULL, antibiotics_given_for_pneumonia varchar NULL, seat_ability varchar NULL, can_make_words_with_mouth varchar NULL, can_crawl varchar NULL, can_babama_sound varchar NULL, can_catch_standup varchar NULL, can_make_full_sound varchar NULL, can_catch_walking varchar NULL, can_say_two_word varchar NULL, walk_alone varchar NULL, refer_reason varchar NULL, place_of_referral varchar NULL, other_place varchar NULL, advice varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT child_info_7_24_month PRIMARY KEY (id));


-- report.child_info_ebf_1_2 definition

-- Drop table

-- DROP TABLE report.child_info_ebf_1_2;

-- CREATE TABLE report.child_info_ebf_1_2 ( id bigserial NOT NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, branch_id int4 DEFAULT 0 NULL, form_name varchar NULL, within_an_hour_birth varchar NULL, counseled_on_ebf varchar NULL, exclusively_breast_fed varchar NULL, child_had_diarrhea varchar NULL, eaten_food_saline varchar NULL, saline_collected_from_nurse varchar NULL, child_had_pneumonia varchar NULL, antibiotics_given_for_pneumonia varchar NULL, baby_control_the_head varchar NULL, refer_reason varchar NULL, place_of_referral varchar NULL, other_place varchar NULL, advice varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT child_info_ebf PRIMARY KEY (id));


-- report.child_referral definition

-- Drop table

-- DROP TABLE report.child_referral;

CREATE TABLE report.child_referral ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, cause_of_referral_child varchar NULL, other_refer_reason varchar NULL, place_of_referral varchar NULL, advice varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT child_referral_pkey PRIMARY KEY (id));
CREATE INDEX child_referral_form_submission_id_idx ON report.child_referral USING btree (form_submission_id);


-- report.child_referral_facility definition

-- Drop table

-- DROP TABLE report.child_referral_facility;

CREATE TABLE report.child_referral_facility ( id bigserial NOT NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, form_name varchar NULL, cause_of_referral_child varchar NULL, other_refer_reason varchar NULL, place_of_referral varchar NULL, advice varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT child_referral_facility_pkey PRIMARY KEY (id));


-- report.chk_household definition

-- Drop table

-- DROP TABLE report.chk_household;

-- CREATE TABLE report.chk_household ( location_name text NULL, household_count int4 NULL, brac_vo int4 NULL, n_vo int4 NULL, household_total int4 NULL, member_count int4 NULL);


-- report.corona definition

-- Drop table

-- DROP TABLE report.corona;

-- CREATE TABLE report.corona ( id bigserial NOT NULL, provider_id varchar NULL, ss_name varchar NULL, visit_number_today numeric NULL, number_of_symptoms_found numeric NULL, number_of_contact_person_from_abroad numeric NULL, number_of_person_contacted_with_symptoms numeric NULL, first_name varchar NULL, contact_phone varchar NULL, gender varchar NULL, symptoms varchar NULL, submitted_date date NULL, base_entity_id varchar NULL, form_submission_id varchar NULL, latitude varchar NULL, longitude varchar NULL, CONSTRAINT corona_pkey PRIMARY KEY (id));


-- report.corona_individual definition

-- Drop table

-- DROP TABLE report.corona_individual;

-- CREATE TABLE report.corona_individual ( id bigserial NOT NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, corona_test varchar NULL, corona_test_result varchar NULL, symptoms varchar NULL, physical_condition varchar NULL, corona_patient_exist varchar NULL, "isolation" varchar NULL, isolation_day varchar NULL, isolation_rule varchar NULL, present_pysical_condition varchar NULL, branch_id int4 DEFAULT 0 NULL, isolation_category varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT corona_individuals PRIMARY KEY (id));
-- CREATE INDEX corona_individual_form_submission_id_idx ON report.corona_individual USING btree (form_submission_id);


-- report.dfs_service_wise_report definition

-- Drop table

-- DROP TABLE report.dfs_service_wise_report;

-- CREATE TABLE report.dfs_service_wise_report ( id bigserial NOT NULL, service_id int8 NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, branch_id int4 NULL, provider_id varchar NULL, provider_type varchar NULL, service_name_code varchar NULL, program_id int4 NULL, date_created date NULL, unit_price int4 NULL, paid_amount float8 NULL, trx_id varchar(255) NULL, qty int8 NULL);


-- report.elco_registration definition

-- Drop table

-- DROP TABLE report.elco_registration;

CREATE TABLE report.elco_registration ( id bigserial NOT NULL, familyplanning_method_known varchar NULL, familyplanning_method varchar NULL, reasons_for_not_using_the_family_planning_system varchar NULL, distribution_location varchar NULL, complications_known varchar NULL, type_of_complications varchar NULL, familyplanning_referral varchar NULL, familyplanning_referral_location varchar NULL, refer_place_visit varchar NULL, last_lmp_weeks varchar NULL, pregnancy_test_taken varchar NULL, pregnancy_test_result varchar NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, dob date NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, distribution_location_other varchar NULL, child_count varchar NULL, age_small_child varchar NULL, month_small_child varchar NULL, permanent_process varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, new_use int4 DEFAULT 0 NULL, change_use int4 DEFAULT 0 NULL, reinitiated_use int4 DEFAULT 0 NULL, member_type varchar NULL, last_fp_method varchar NULL, is_disable bool NULL, CONSTRAINT elco_registration_pkey PRIMARY KEY (id));
CREATE INDEX elco_registration_base_entity_id_idx ON report.elco_registration USING btree (base_entity_id);
CREATE INDEX elco_registration_date_created_idx ON report.elco_registration USING btree (date_created);
CREATE INDEX elco_registration_event_date_idx ON report.elco_registration USING btree (event_date);
CREATE INDEX elco_registration_form_submission_id_idx ON report.elco_registration USING btree (form_submission_id);


-- report.encc definition

-- Drop table

-- DROP TABLE report.encc;

-- CREATE TABLE report.encc ( id bigserial NOT NULL, form_name varchar NULL, body_temperature varchar NULL, weight varchar NULL, pulse_rate varchar NULL, respiratory_rate varchar NULL, navel_condition varchar NULL, eye_condition varchar NULL, skin_condition varchar NULL, health_condition varchar NULL, newborn_toilet varchar NULL, other_condition varchar NULL, refer_reason varchar NULL, other_refer_reason varchar NULL, place_of_referral varchar NULL, advice varchar NULL, base_entity_id varchar NULL, form_submission_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, is_verified varchar NULL, is_identified varchar NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT encc_pkey PRIMARY KEY (id));


-- report.firsttimediabaetes definition

-- Drop table

-- DROP TABLE report.firsttimediabaetes;

-- CREATE TABLE report.firsttimediabaetes ( count int8 NULL);


-- report.forum definition

-- Drop table

-- DROP TABLE report.forum;

CREATE TABLE report.forum ( id bigserial NOT NULL, provider_id varchar NULL, ss_name varchar NULL, forum_name varchar NULL, no_of_participant numeric NULL, forum_date date NULL, cluster_name varchar NULL, no_of_service_taken numeric NULL, branch_id int4 NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village_name varchar NULL, no_of_ado_take_five_food numeric NULL, base_entity_id varchar NULL, form_submission_id varchar NULL, server_version int8 NULL, event_date date NULL, date_created date NULL, start_time timestamp NULL, end_time timestamp NULL, country varchar DEFAULT 'BANGLADESH'::character varying NULL, latitude varchar NULL, longitude varchar NULL, role_name varchar NULL, CONSTRAINT forum_pkey PRIMARY KEY (id));
CREATE INDEX forum_base_entity_id_idx ON report.forum USING btree (base_entity_id);
CREATE INDEX forum_form_submission_id_idx ON report.forum USING btree (form_submission_id);


-- report.forum_participant definition

-- Drop table

-- DROP TABLE report.forum_participant;

CREATE TABLE report.forum_participant ( id bigserial NOT NULL, forum_id int8 NOT NULL, p_base_entity_id varchar NULL, CONSTRAINT forum_participant_pkey PRIMARY KEY (id));


-- report.hh_visit definition

-- Drop table

-- DROP TABLE report.hh_visit;

CREATE TABLE report.hh_visit ( id bigserial NOT NULL, latitude varchar NULL, longitude varchar NULL, hh_position varchar NULL, hh_visit_members varchar NULL, simserial varchar NULL, phonenumber varchar NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, branch_id int4 DEFAULT 0 NULL, is_affected_member varchar NULL, corona_affected_members varchar NULL, corona_affected_id varchar NULL, serial_no varchar NULL, hh_type varchar NULL, first_name varchar NULL, hh_occupation varchar NULL, occupation_other varchar NULL, member_count varchar NULL, has_latrine varchar NULL, hh_financial_status varchar NULL, list_of_assets varchar NULL, floor_material varchar NULL, wall_material varchar NULL, roof_material varchar NULL, homestead_land varchar NULL, cultivable_land varchar NULL, event_type varchar NULL, ss_name varchar NULL, phone_number varchar NULL, is_disease_patient varchar NULL, disease_patients varchar NULL, disease_patients_id varchar NULL, new_hh_created varchar NULL, CONSTRAINT hh_visit_pkey PRIMARY KEY (id));
CREATE INDEX hh_visit_base_entity_id_idx ON report.hh_visit USING btree (base_entity_id);
CREATE INDEX hh_visit_city_corporation_upazila_idx ON report.hh_visit USING btree (city_corporation_upazila);
CREATE INDEX hh_visit_date_created_idx ON report.hh_visit USING btree (date_created);
CREATE INDEX hh_visit_district_idx ON report.hh_visit USING btree (district);
CREATE INDEX hh_visit_event_date_idx ON report.hh_visit USING btree (event_date);
CREATE INDEX hh_visit_form_submission_id_idx ON report.hh_visit USING btree (form_submission_id);


-- report.hh_visit_archive definition

-- Drop table

-- DROP TABLE report.hh_visit_archive;

-- CREATE TABLE report.hh_visit_archive ( id bigserial NOT NULL, latitude varchar NULL, longitude varchar NULL, hh_position varchar NULL, hh_visit_members varchar NULL, simserial varchar NULL, phonenumber varchar NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, branch_id int4 DEFAULT 0 NULL, is_affected_member varchar NULL, corona_affected_members varchar NULL, corona_affected_id varchar NULL, serial_no varchar NULL, hh_type varchar NULL, first_name varchar NULL, hh_occupation varchar NULL, occupation_other varchar NULL, member_count varchar NULL, has_latrine varchar NULL, hh_financial_status varchar NULL, list_of_assets varchar NULL, floor_material varchar NULL, wall_material varchar NULL, roof_material varchar NULL, homestead_land varchar NULL, cultivable_land varchar NULL, event_type varchar NULL, ss_name varchar NULL, phone_number varchar NULL, is_disease_patient varchar NULL, disease_patients varchar NULL, disease_patients_id varchar NULL, new_hh_created varchar NULL, CONSTRAINT hh_visit_archive_pkey PRIMARY KEY (id));
-- CREATE INDEX hh_visit_archive_base_entity_id_idx ON report.hh_visit_archive USING btree (base_entity_id);
-- CREATE INDEX hh_visit_archive_city_corporation_upazila_idx ON report.hh_visit_archive USING btree (city_corporation_upazila);
-- CREATE INDEX hh_visit_archive_date_created_idx ON report.hh_visit_archive USING btree (date_created);
-- CREATE INDEX hh_visit_archive_district_idx ON report.hh_visit_archive USING btree (district);
-- CREATE INDEX hh_visit_archive_event_date_idx ON report.hh_visit_archive USING btree (event_date);
-- CREATE INDEX hh_visit_archive_form_submission_id_idx ON report.hh_visit_archive USING btree (form_submission_id);


-- report.household definition

-- Drop table

-- DROP TABLE report.household;

CREATE TABLE report.household ( id bigserial NOT NULL, first_name varchar NULL, last_name varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, country varchar NULL, division varchar NULL, district varchar NOT NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, hh_occupation varchar NULL, hh_type varchar NULL, hh_financial_status varchar NULL, has_latrine varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, relational_id varchar NULL, ss_name varchar NULL, unique_id varchar NULL, serial_no varchar NULL, contact_phone_number varchar NULL, member_count varchar NULL, module_id varchar NULL, occupation_other varchar NULL, list_of_assets varchar NULL, floor_material varchar NULL, wall_material varchar NULL, roof_material varchar NULL, gps varchar NULL, hh_cluster varchar NULL, form_submission_id varchar NULL, event_type varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, homestead_land varchar NULL, cultivable_land varchar NULL, latitude varchar NULL, longitude varchar NULL, sanitary_latrine_date date NULL, marital_status varchar NULL, sex varchar NULL, birthdate varchar NULL, age varchar NULL, occupation varchar NULL, CONSTRAINT household_pkey PRIMARY KEY (id, district)) PARTITION BY LIST (district);
CREATE INDEX household_base_entity_id_idx ON ONLY report.household USING btree (base_entity_id);
CREATE INDEX household_city_corporation_upazila_idx ON ONLY report.household USING btree (city_corporation_upazila);
CREATE INDEX household_date_created_idx ON ONLY report.household USING btree (date_created);
CREATE INDEX household_event_date_idx ON ONLY report.household USING btree (event_date);
CREATE INDEX household_hh_type_idx ON ONLY report.household USING btree (hh_type);
CREATE INDEX household_provider_id_idx ON ONLY report.household USING btree (provider_id);
CREATE INDEX household_sanitary_latrine_date_idx ON ONLY report.household USING btree (sanitary_latrine_date);


-- report.household_summary definition

-- Drop table

-- DROP TABLE report.household_summary;

-- CREATE TABLE report.household_summary ( country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, date_created date NULL, cnt int8 NULL, bnvo int8 NULL, vo int8 NULL, latrine int8 NULL, member_count int8 NULL, branch_id int4 NULL, provider_id text NULL);
-- CREATE INDEX household_summary_date_created_idx ON report.household_summary USING btree (date_created);


-- report.implant_followup_facility definition

-- Drop table

-- DROP TABLE report.implant_followup_facility;

CREATE TABLE report.implant_followup_facility ( id bigserial NOT NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, base_entity_id varchar(255) NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, "comment" varchar(255) NULL, complexity varchar(255) NULL, complexity_type varchar(255) NULL, fail_count int4 NULL, family_planing_after_implant_remove varchar(255) NULL, family_planing_method varchar(255) NULL, implant_date varchar NULL, implant_removal_date varchar NULL, is_removal_today varchar(255) NULL, removal_cause varchar(255) NULL, removal_date varchar NULL, treatment varchar(255) NULL, ss_name varchar NULL, CONSTRAINT implant_followup_facility_pkey PRIMARY KEY (id));


-- report.implant_install_facility definition

-- Drop table

-- DROP TABLE report.implant_install_facility;

CREATE TABLE report.implant_install_facility ( id bigserial NOT NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, base_entity_id varchar(255) NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, age varchar(255) NULL, alive_child int4 NULL, bearer_sk varchar(255) NULL, bearer_ss varchar(255) NULL, "date" date NULL, fail_count int4 NULL, implant_date varchar NULL, implant_removal_date varchar NULL, implant_type varchar(255) NULL, mobile varchar(255) NULL, ss_name varchar NULL, CONSTRAINT implant_install_facility_pkey PRIMARY KEY (id));


-- report.injection_facility definition

-- Drop table

-- DROP TABLE report.injection_facility;

CREATE TABLE report.injection_facility ( id bigserial NOT NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, base_entity_id varchar(255) NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, brand varchar(255) NULL, dose_date varchar NULL, fail_count int4 NULL, dose_given_by varchar(255) NULL, next_dose_date varchar NULL, other_brand varchar(255) NULL, "source" varchar(255) NULL, ss_name varchar NULL, CONSTRAINT injection_facility_pkey PRIMARY KEY (id));


-- report.iud_payment_register_facility definition

-- Drop table

-- DROP TABLE report.iud_payment_register_facility;

CREATE TABLE report.iud_payment_register_facility ( id bigserial NOT NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, base_entity_id varchar(255) NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, age varchar(255) NULL, alive_boy int4 NULL, alive_girl int4 NULL, alive_other int4 NULL, alive_total int4 NULL, bearer_sk varchar(255) NULL, bearer_ss varchar(255) NULL, business varchar(255) NULL, complexity varchar(255) NULL, "date" date NULL, fail_count int4 NULL, iud_date varchar NULL, iud_name varchar(255) NULL, mobile varchar(255) NULL, "name" varchar(255) NULL, test_type varchar(255) NULL, ss_name varchar NULL, CONSTRAINT iud_payment_register_facility_pkey PRIMARY KEY (id));


-- report.iud_removal_facility definition

-- Drop table

-- DROP TABLE report.iud_removal_facility;

CREATE TABLE report.iud_removal_facility ( id bigserial NOT NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, base_entity_id varchar(255) NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, establish_date varchar NULL, fail_count int4 NULL, family_planing_method_after_removal varchar(255) NULL, other_cause varchar(255) NULL, removal_cause varchar(255) NULL, removal_date varchar NULL, service_provider_comment varchar(255) NULL, ss_name varchar NULL, CONSTRAINT iud_removal_facility_pkey PRIMARY KEY (id));


-- report."member" definition

-- Drop table

-- DROP TABLE report."member";

CREATE TABLE report."member" ( id bigserial NOT NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, difficulty_seeing_hearing varchar NULL, difficulty_walking_up_down varchar NULL, trouble_remembering_concentrating varchar NULL, latitude varchar NULL, longitude varchar NULL, age_0_6_month daterange NULL, age_7_12_month daterange NULL, age_13_18_month daterange NULL, age_19_24_month daterange NULL, age_25_36_month daterange NULL, age_37_60_month daterange NULL, age_5_10_years daterange NULL, age_10_19_years daterange NULL, age_more_35_years daterange NULL, age_20_35_years daterange NULL, current_age_group text NULL, next_age_group_date date NULL, ss_name text NULL, enable_sim_print bool NULL, is_consent varchar NULL, chlorohexadin varchar NULL, head_body_covered varchar NULL, physically_challenged varchar NULL, birth_weight_taken varchar NULL, birth_weight varchar NULL, which_problem varchar NULL, mother varchar NULL, trouble_seeing_hearing varchar NULL, breastfeeding_time_in_hour varchar NULL) PARTITION BY LIST (district);
CREATE INDEX member_base_entity_id_idx ON ONLY report.member USING btree (base_entity_id);
CREATE INDEX member_date_created_idx ON ONLY report.member USING btree (date_created);
CREATE INDEX member_event_date_idx ON ONLY report.member USING btree (event_date);
CREATE INDEX member_hh_base_entity_id_idx ON ONLY report.member USING btree (hh_base_entity_id);
CREATE INDEX member_id_idx ON ONLY report.member USING btree (id);
CREATE INDEX member_next_age_group_date_idx ON ONLY report.member USING btree (next_age_group_date, date_created);
CREATE INDEX member_provider_id_idx ON ONLY report.member USING btree (provider_id);


-- report.member_eye definition

-- Drop table

-- DROP TABLE report.member_eye;

-- CREATE TABLE report.member_eye ( id bigserial NOT NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, difficulty_seeing_hearing varchar NULL, difficulty_walking_up_down varchar NULL, trouble_remembering_concentrating varchar NULL, latitude varchar NULL, longitude varchar NULL, age_0_6_month daterange NULL, age_7_12_month daterange NULL, age_13_18_month daterange NULL, age_19_24_month daterange NULL, age_25_36_month daterange NULL, age_37_60_month daterange NULL, age_5_10_years daterange NULL, age_10_19_years daterange NULL, age_more_35_years daterange NULL, age_20_35_years daterange NULL, current_age_group text NULL, next_age_group_date date NULL, ss_name text NULL, enable_sim_print bool NULL, is_consent varchar NULL, chlorohexadin varchar NULL, head_body_covered varchar NULL, physically_challenged varchar NULL, birth_weight_taken varchar NULL, birth_weight varchar NULL, which_problem varchar NULL, mother varchar NULL, trouble_seeing_hearing varchar NULL, breastfeeding_time_in_hour varchar NULL);


-- report.member_gender definition

-- Drop table

-- DROP TABLE report.member_gender;

-- CREATE TABLE report.member_gender ( base_entity_id varchar NULL, gender varchar NULL);


-- report.member_info definition

-- Drop table

-- DROP TABLE report.member_info;

-- CREATE TABLE report.member_info ( id int8 NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar NULL, is_identified varchar NULL, branch_id int4 NULL, difficulty_seeing_hearing varchar NULL, difficulty_walking_up_down varchar NULL, trouble_remembering_concentrating varchar NULL, latitude varchar NULL, longitude varchar NULL, age_0_6_month daterange NULL, age_7_12_month daterange NULL, age_13_18_month daterange NULL, age_19_24_month daterange NULL, age_25_36_month daterange NULL, age_37_60_month daterange NULL, age_5_10_years daterange NULL, age_10_19_years daterange NULL, age_more_35_years daterange NULL, age_20_35_years daterange NULL, current_age_group text NULL, next_age_group_date date NULL, ss_name text NULL);


-- report.member_referral definition

-- Drop table

-- DROP TABLE report.member_referral;

CREATE TABLE report.member_referral ( id bigserial NOT NULL, cause_of_referral varchar NULL, other_cause varchar NULL, place_of_referral varchar NULL, advice varchar NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, role_name varchar NULL, CONSTRAINT member_referral_pkey PRIMARY KEY (id));
CREATE INDEX member_referral_form_submission_id_idx ON report.member_referral USING btree (form_submission_id);


-- report.member_referral_facility definition

-- Drop table

-- DROP TABLE report.member_referral_facility;

CREATE TABLE report.member_referral_facility ( id bigserial NOT NULL, base_entity_id varchar(255) NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, advice varchar(255) NULL, cause_of_referral_all varchar(255) NULL, fail_count int4 NULL, other_place varchar(255) NULL, other_refer_reason varchar(255) NULL, place_of_referral varchar(255) NULL, ss_name varchar NULL, other_cause varchar NULL, role_name varchar NULL, CONSTRAINT member_referral_facility_pkey PRIMARY KEY (id));


-- report.member_referral_followup definition

-- Drop table

-- DROP TABLE report.member_referral_followup;

-- CREATE TABLE report.member_referral_followup ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, caused_referred varchar NULL, place_referred varchar NULL, went_to_referred_place varchar NULL, place_of_referral varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, other_place varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT member_referral_followup_pkey PRIMARY KEY (id));
-- CREATE INDEX member_referral_followup_form_submission_id_idx ON report.member_referral_followup USING btree (form_submission_id);


-- report.member_referral_followup_facility definition

-- Drop table

-- DROP TABLE report.member_referral_followup_facility;

CREATE TABLE report.member_referral_followup_facility ( id bigserial NOT NULL, base_entity_id varchar(255) NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, caused_referred varchar(255) NULL, fail_count int4 NULL, is_operation_done varchar(255) NULL, is_problem_solved varchar(255) NULL, other_place varchar(255) NULL, place_of_referral varchar(255) NULL, place_referred varchar(255) NULL, went_to_referred_place varchar(255) NULL, ss_name varchar NULL, CONSTRAINT member_referral_followup_facility_pkey PRIMARY KEY (id));


-- report.member_summary definition

-- Drop table

-- DROP TABLE report.member_summary;

-- CREATE TABLE report.member_summary ( country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, branch_id int4 NULL, date_created date NULL, cnt int8 NULL, from_0_to_6 int8 NULL, from_6_to_11 int8 NULL, from_12_to_17 int8 NULL, from_18_to_23 int8 NULL, from_24_to_35 int8 NULL, from_36_to_59 int8 NULL, from_0_to_59 int8 NULL, from_60_to_119 int8 NULL, from_120_to_227_male int8 NULL, from_120_to_227_female int8 NULL, from_120_to_227_other int8 NULL, from_120_to_227_total int8 NULL, from_240_to_419_male int8 NULL, from_240_to_419_female int8 NULL, from_240_to_419_other int8 NULL, from_240_to_419_total int8 NULL, from_420_and_plus_male int8 NULL, from_420_and_plus_female int8 NULL, from_420_and_plus_other int8 NULL, from_420_and_plus_total int8 NULL, finger_print_taken int8 NULL, reproductive_age_group int8 NULL, registered_with_bio int8 NULL, eligible_for_registration int8 NULL, provider_id text NULL);
-- CREATE INDEX member_summary_date_created_idx ON report.member_summary USING btree (date_created);


-- report.member_tmp definition

-- Drop table

-- DROP TABLE report.member_tmp;

-- CREATE TABLE report.member_tmp ( id bigserial NOT NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, difficulty_seeing_hearing varchar NULL, difficulty_walking_up_down varchar NULL, trouble_remembering_concentrating varchar NULL, latitude varchar NULL, longitude varchar NULL, age_0_6_month daterange NULL, age_7_12_month daterange NULL, age_13_18_month daterange NULL, age_19_24_month daterange NULL, age_25_36_month daterange NULL, age_37_60_month daterange NULL, age_5_10_years daterange NULL, age_10_19_years daterange NULL, age_more_35_years daterange NULL, age_20_35_years daterange NULL, current_age_group text NULL, next_age_group_date date NULL, ss_name text NULL, enable_sim_print bool NULL, is_consent varchar NULL, chlorohexadin varchar NULL, head_body_covered varchar NULL, physically_challenged varchar NULL, birth_weight_taken varchar NULL, birth_weight varchar NULL, which_problem varchar NULL, mother varchar NULL, trouble_seeing_hearing varchar NULL, breastfeeding_time_in_hour varchar NULL);


-- report.member_tmp2 definition

-- Drop table

-- DROP TABLE report.member_tmp2;

-- CREATE TABLE report.member_tmp2 ( id bigserial NOT NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, difficulty_seeing_hearing varchar NULL, difficulty_walking_up_down varchar NULL, trouble_remembering_concentrating varchar NULL, latitude varchar NULL, longitude varchar NULL, age_0_6_month daterange NULL, age_7_12_month daterange NULL, age_13_18_month daterange NULL, age_19_24_month daterange NULL, age_25_36_month daterange NULL, age_37_60_month daterange NULL, age_5_10_years daterange NULL, age_10_19_years daterange NULL, age_more_35_years daterange NULL, age_20_35_years daterange NULL, current_age_group text NULL, next_age_group_date date NULL, ss_name text NULL, enable_sim_print bool NULL, is_consent varchar NULL, chlorohexadin varchar NULL, head_body_covered varchar NULL, physically_challenged varchar NULL, birth_weight_taken varchar NULL, birth_weight varchar NULL, which_problem varchar NULL, mother varchar NULL, trouble_seeing_hearing varchar NULL, breastfeeding_time_in_hour varchar NULL);


-- (report.members removed — superseded by report.member, populated by
--  MembersTransformer. The plural-named table was a legacy mHealth shape
--  that no transformer wrote to. Drop on existing deployments via:
--      DROP TABLE IF EXISTS report.members;
--  reset_schemas.sh handles this for fresh installs.)


-- report.misssing_member_list definition

-- Drop table

-- DROP TABLE report.misssing_member_list;

-- CREATE TABLE report.misssing_member_list ( id bigserial NOT NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, difficulty_seeing_hearing varchar NULL, difficulty_walking_up_down varchar NULL, trouble_remembering_concentrating varchar NULL, latitude varchar NULL, longitude varchar NULL, age_0_6_month daterange NULL, age_7_12_month daterange NULL, age_13_18_month daterange NULL, age_19_24_month daterange NULL, age_25_36_month daterange NULL, age_37_60_month daterange NULL, age_5_10_years daterange NULL, age_10_19_years daterange NULL, age_more_35_years daterange NULL, age_20_35_years daterange NULL, current_age_group text NULL, next_age_group_date date NULL, ss_name text NULL, enable_sim_print bool NULL, is_consent varchar NULL, chlorohexadin varchar NULL, head_body_covered varchar NULL, physically_challenged varchar NULL, birth_weight_taken varchar NULL, birth_weight varchar NULL, which_problem varchar NULL, mother varchar NULL, trouble_seeing_hearing varchar NULL, breastfeeding_time_in_hour varchar NULL);


-- report.misssing_member_list_adolescent definition

-- Drop table

-- DROP TABLE report.misssing_member_list_adolescent;

-- CREATE TABLE report.misssing_member_list_adolescent ( id bigserial NOT NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, difficulty_seeing_hearing varchar NULL, difficulty_walking_up_down varchar NULL, trouble_remembering_concentrating varchar NULL, latitude varchar NULL, longitude varchar NULL, age_0_6_month daterange NULL, age_7_12_month daterange NULL, age_13_18_month daterange NULL, age_19_24_month daterange NULL, age_25_36_month daterange NULL, age_37_60_month daterange NULL, age_5_10_years daterange NULL, age_10_19_years daterange NULL, age_more_35_years daterange NULL, age_20_35_years daterange NULL, current_age_group text NULL, next_age_group_date date NULL, ss_name text NULL, enable_sim_print bool NULL, is_consent varchar NULL, chlorohexadin varchar NULL, head_body_covered varchar NULL, physically_challenged varchar NULL, birth_weight_taken varchar NULL, birth_weight varchar NULL, which_problem varchar NULL, mother varchar NULL, trouble_seeing_hearing varchar NULL, breastfeeding_time_in_hour varchar NULL);


-- report.mother_tmp definition

-- Drop table

-- DROP TABLE report.mother_tmp;

-- CREATE TABLE report.mother_tmp ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, lmp varchar NULL, edd varchar NULL, no_prev_preg numeric NULL, no_surv_children numeric NULL, height_ varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, server_version int8 NULL, form_submission_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, dob date NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, add_to_stock varchar NULL, is_disable bool NULL, gest_age varchar NULL, CONSTRAINT panc_register_pkey PRIMARY KEY (id));


-- report.ncd_package_backup definition

-- Drop table

-- DROP TABLE report.ncd_package_backup;

-- CREATE TABLE report.ncd_package_backup ( id bigserial NOT NULL, cause_of_ncd varchar NULL, regular_medicine varchar NULL, weight varchar NULL, height varchar NULL, bmi varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, fasting_blood_sugar varchar NULL, random_blood_sugar varchar NULL, cause_of_referral varchar NULL, other_cause varchar NULL, place_of_referral varchar NULL, advice varchar NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, blood_sugar_test_condition varchar NULL, relational_id varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, role_name varchar NULL, above_risk_diabates int4 DEFAULT 0 NULL, above_risk_first_diabates int4 DEFAULT 0 NULL, above_risk_bp int4 DEFAULT 0 NULL, above_risk_first_bp int4 DEFAULT 0 NULL, suger_test_hospital varchar NULL, suger_confirm_hospital varchar NULL, pressure_test_hospital varchar NULL, pressure_confirm_hospital varchar NULL, add_to_stock varchar NULL, CONSTRAINT ncd_package_backup_pkey PRIMARY KEY (id));
-- CREATE INDEX ncd_package_backup_form_submission_id_idx ON report.ncd_package_backup USING btree (form_submission_id);


-- report.partion_info definition

-- Drop table

-- DROP TABLE report.partion_info;

-- CREATE TABLE report.partion_info ( id int4 NULL, partition_name text NULL);


-- report.partion_info_upazila definition

-- Drop table

-- DROP TABLE report.partion_info_upazila;

-- CREATE TABLE report.partion_info_upazila ( id int4 NULL, partition_name text NULL);


-- report.pnc_home_visit_facility definition

-- Drop table

-- DROP TABLE report.pnc_home_visit_facility;

CREATE TABLE report.pnc_home_visit_facility ( id bigserial NOT NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, number_of_pnc varchar NULL, body_temperature text NULL, pulse_rate varchar NULL, symptoms varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, has_given_vita varchar NULL, number_of_iron_medication varchar NULL, number_of_calcium_medication varchar NULL, has_smelly_discharge varchar NULL, has_abdominal_pain varchar NULL, has_edema varchar NULL, excess_bleeding varchar NULL, obsessive_compulsive_disorder varchar NULL, perineum_sewing varchar NULL, sewing_length varchar NULL, has_family_planning_method varchar NULL, cause_of_referral varchar NULL, has_other_complication varchar NULL, other_conditions varchar NULL, other_cause varchar NULL, place_of_referral varchar NULL, advice varchar NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, server_version int8 NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, anc_count varchar NULL, brac_pnc varchar NULL, diff varchar NULL, total_anc varchar NULL, family_planning varchar NULL, other_pnc_no_1 varchar NULL, other_source_pnc_1 varchar NULL, other_pnc_no_2 varchar NULL, other_source_pnc_2 varchar NULL, other_pnc_no_3 varchar NULL, other_source_pnc_3 varchar NULL, refer_reason varchar NULL, other_refer_reason varchar NULL, relational_id varchar NULL, latitude varchar NULL, longitude varchar NULL, event_type varchar NULL, pnc_day_passed varchar NULL, ss_name varchar NULL, is_delay varchar NULL, add_to_stock varchar NULL, skin_condition varchar NULL, health_condition varchar NULL, other_condition varchar NULL, number_of_anc varchar NULL, brac_anc varchar NULL, high_blood_pressure varchar NULL, CONSTRAINT pnc_home_visit_facility_pkey PRIMARY KEY (id));


-- report.pregnancy_outcome definition

-- Drop table

-- DROP TABLE report.pregnancy_outcome;

CREATE TABLE report.pregnancy_outcome ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, preg_outcome varchar NULL, temp_unique_id varchar NULL, delivery_date varchar NULL, delivery_time varchar NULL, no_born_alive numeric NULL, delivery_place varchar NULL, other_delivery_place varchar NULL, delivery_assistance varchar NULL, other_delivery_assistance varchar NULL, delivery_method varchar NULL, delivery_complication varchar NULL, complications varchar NULL, other_complications varchar NULL, no_still_born numeric NULL, no_born_alive_died numeric NULL, no_miscarriage numeric NULL, type_miscarriage varchar NULL, cause_born_alive_died varchar NULL, birth_weight_taken varchar NULL, birth_weight numeric NULL, chlorohexadin varchar NULL, breastfeeding_time varchar NULL, head_body_covered varchar NULL, physically_challenged varchar NULL, breast_feeded varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, provider_id varchar NULL, event_date date NULL, server_version int8 NULL, start_time timestamp NULL, end_time timestamp NULL, pnc_received varchar NULL, branch_id int4 DEFAULT 0 NULL, delivery_method_general varchar NULL, delivery_method_c_section varchar NULL, which_problem varchar NULL, problem_other varchar NULL, refer_reason varchar NULL, other_refer_reason varchar NULL, place_of_referral varchar NULL, advice varchar NULL, latitude varchar NULL, longitude varchar NULL, no_anc_at_pregnant varchar NULL, is_tt_completed varchar NULL, ss_name varchar NULL, dob date NULL, is_disable bool NULL, nid varchar NULL, brid varchar NULL, contact_number varchar NULL, CONSTRAINT pregnancy_outcome_pkey PRIMARY KEY (id));
CREATE INDEX pregnancy_outcome_base_entity_id_idx ON report.pregnancy_outcome USING btree (base_entity_id);
CREATE INDEX pregnancy_outcome_form_submission_id_idx ON report.pregnancy_outcome USING btree (form_submission_id);


-- report.pregnancy_outcome_facility definition

-- Drop table

-- DROP TABLE report.pregnancy_outcome_facility;

CREATE TABLE report.pregnancy_outcome_facility ( id bigserial NOT NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, base_entity_id varchar(255) NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, advice varchar(255) NULL, birth_weight varchar(255) NULL, birth_weight_taken varchar(255) NULL, birthdate varchar NULL, breastfeeding_time varchar(255) NULL, breastfeeding_time_within_one_hour varchar(255) NULL, cause_born_alive_died varchar(255) NULL, chlorohexadin varchar(255) NULL, complications varchar(255) NULL, delivery_assistance varchar(255) NULL, delivery_complication varchar(255) NULL, delivery_date varchar NULL, delivery_method varchar(255) NULL, delivery_method_c_section varchar(255) NULL, delivery_place varchar(255) NULL, delivery_time varchar(255) NULL, fail_count int4 NULL, first_name varchar(255) NULL, gender varchar(255) NULL, head_body_covered varchar(255) NULL, no_born_alive varchar(255) NULL, no_born_alive_died varchar(255) NULL, no_miscarriage varchar(255) NULL, no_still_born varchar(255) NULL, opensrp_id varchar(255) NULL, other_complications varchar(255) NULL, other_delivery_assistance varchar(255) NULL, other_delivery_place varchar(255) NULL, other_refer_reason varchar(255) NULL, physically_challenged varchar(255) NULL, place_of_referral varchar(255) NULL, pnc_received varchar(255) NULL, preg_outcome varchar(255) NULL, problem_other varchar(255) NULL, refer_reason varchar(255) NULL, relation_with_hoh varchar(255) NULL, temp_name varchar(255) NULL, temp_unique_id varchar(255) NULL, type_miscarriage varchar(255) NULL, which_problem varchar(255) NULL, ss_name varchar NULL, breast_feeded varchar NULL, delivery_method_general varchar NULL, no_anc_at_pregnant varchar NULL, is_tt_completed varchar NULL, CONSTRAINT pregnancy_outcome_facility_pkey PRIMARY KEY (id));


-- report.pregnant_women_dietary_diversity definition

-- Drop table

-- DROP TABLE report.pregnant_women_dietary_diversity;

-- CREATE TABLE report.pregnant_women_dietary_diversity ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, dob date NULL, is_valid_lmp varchar NULL, woman_weight varchar NULL, woman_advice varchar NULL, pregnant_woman_taken_6_types_food varchar NULL, is_taken_iron_folic_tablet_n_24_hr varchar NULL, is_taken_calcium_tablet_n_24_hr varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender varchar NULL, monthly_weight_increase varchar NULL, is_low_risk varchar NULL, CONSTRAINT pregnant_women_dietary_diversity_pkey PRIMARY KEY (id));


-- report.recurring_service definition

-- Drop table

-- DROP TABLE report.recurring_service;

-- CREATE TABLE report.recurring_service ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, vitamin_taken varchar NULL, vitamin_dose numeric NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT recurring_service_pkey PRIMARY KEY (id));
-- CREATE INDEX recurring_service_form_submission_id_idx ON report.recurring_service USING btree (form_submission_id);


-- report.remove_child_under5 definition

-- Drop table

-- DROP TABLE report.remove_child_under5;

CREATE TABLE report.remove_child_under5 ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, remove_reason varchar NULL, removed_other varchar NULL, removed_other_reason varchar NULL, moved_away_place varchar NULL, date_died varchar NULL, time_of_death varchar NULL, cause_of_death varchar NULL, death_history varchar NULL, place_of_death varchar NULL, zila varchar NULL, upazila varchar NULL, date_moved varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, dob varchar NULL, age_at_death varchar NULL, branch_id int4 NULL, latitude varchar NULL, longitude varchar NULL, gender varchar NULL, hh_base_entity_id varchar NULL, ss_name varchar NULL, tmp_div text NULL, CONSTRAINT remove_child_under5_pkey PRIMARY KEY (id));
CREATE INDEX remove_child_under5_form_submission_id_idx ON report.remove_child_under5 USING btree (form_submission_id);


-- report.remove_family definition

-- Drop table

-- DROP TABLE report.remove_family;

CREATE TABLE report.remove_family ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, closure_reason_fam varchar NULL, closure_reason_other_fam varchar NULL, closure_reason_other_fam_detail varchar NULL, closure_reason_relocation_fam varchar NULL, zila varchar NULL, upazila varchar NULL, date_moved varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, hh_type text NULL, hh_date_created date NULL, member_count text NULL, sanitary_latrine_date date NULL, CONSTRAINT remove_family_pkey PRIMARY KEY (id));
CREATE INDEX remove_family_base_entity_id_idx ON report.remove_family USING btree (base_entity_id);
CREATE INDEX remove_family_form_submission_id_idx ON report.remove_family USING btree (form_submission_id);


-- report.remove_family_member definition

-- Drop table

-- DROP TABLE report.remove_family_member;

CREATE TABLE report.remove_family_member ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, remove_reason varchar NULL, removed_other varchar NULL, removed_other_reason varchar NULL, moved_away_place varchar NULL, date_died varchar NULL, time_of_death varchar NULL, cause_of_death varchar NULL, death_history varchar NULL, place_of_death varchar NULL, zila varchar NULL, upazila varchar NULL, date_moved varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, dob varchar NULL, age_at_death varchar NULL, branch_id int4 NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, gender text NULL, hh_base_entity_id text NULL, CONSTRAINT remove_family_member_pkey PRIMARY KEY (id));
CREATE INDEX remove_family_member_base_entity_id_idx ON report.remove_family_member USING btree (base_entity_id);
CREATE INDEX remove_family_member_form_submission_id_idx ON report.remove_family_member USING btree (form_submission_id);


-- report.removed_household definition

-- Drop table

-- DROP TABLE report.removed_household;

-- CREATE TABLE report.removed_household ( id int8 NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, branch_id int4 NULL, ss_name varchar NULL, hh_type text NULL, member_count text NULL, sanitary_latrine_date date NULL, removed_date date NULL, event_date date NULL);
-- CREATE INDEX removed_household_base_entity_id_idx ON report.removed_household USING btree (base_entity_id);
-- CREATE INDEX removed_household_date_created_idx ON report.removed_household USING btree (date_created);
-- CREATE INDEX removed_household_removed_date_idx ON report.removed_household USING btree (removed_date);
-- CREATE INDEX removed_household_sanitary_latrine_date_idx ON report.removed_household USING btree (sanitary_latrine_date);


-- report.removed_member definition

-- Drop table

-- DROP TABLE report.removed_member;

CREATE TABLE report.removed_member ( id bigserial NOT NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar DEFAULT ''::character varying NULL, is_identified varchar DEFAULT ''::character varying NULL, branch_name varchar DEFAULT ''::character varying NULL, branch_code varchar DEFAULT ''::character varying NULL, branch_id int4 DEFAULT 0 NULL, difficulty_seeing_hearing varchar NULL, difficulty_walking_up_down varchar NULL, trouble_remembering_concentrating varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, age_0_6_month daterange NULL, age_7_12_month daterange NULL, age_13_18_month daterange NULL, age_19_24_month daterange NULL, age_25_36_month daterange NULL, age_37_60_month daterange NULL, age_5_10_years daterange NULL, age_10_19_years daterange NULL, age_more_35_years daterange NULL, age_20_35_years daterange NULL, current_age_group text NULL, next_age_group_date date NULL, removed_date date NULL, enable_sim_print bool NULL);
CREATE INDEX removed_member_base_entity_id_idx ON report.removed_member USING btree (base_entity_id);
CREATE INDEX removed_member_hh_base_entity_id_idx ON report.removed_member USING btree (hh_base_entity_id);


-- report.servicelist definition

-- Drop table

-- DROP TABLE report.servicelist;

CREATE TABLE report.servicelist ( id bigserial NOT NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, branch_id int4 NULL, provider_id varchar NULL, ss_name varchar NULL, base_entity_id varchar NULL, form_submission_id varchar NULL, relational_id varchar NULL, date_created date NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, latitude varchar NULL, longitude varchar NULL, first_name varchar NULL, last_name varchar NULL, member_id varchar NULL, nid varchar NULL, brid varchar NULL, dob date NULL, gender varchar NULL, contact_number varchar NULL, service_name varchar NULL, is_disable bool NULL, CONSTRAINT report_servicelist_pkey PRIMARY KEY (id));
CREATE INDEX servicelist_branch_id_idx ON report.servicelist USING btree (branch_id);
CREATE INDEX servicelist_contact_number_idx ON report.servicelist USING btree (contact_number);
CREATE INDEX servicelist_date_created_idx ON report.servicelist USING btree (date_created);
CREATE INDEX servicelist_first_name_idx ON report.servicelist USING btree (first_name);
CREATE INDEX servicelist_member_id_idx ON report.servicelist USING btree (member_id);
CREATE INDEX servicelist_service_name_idx ON report.servicelist USING btree (service_name);


-- report.ss_forms definition

-- Drop table

-- DROP TABLE report.ss_forms;

CREATE TABLE report.ss_forms ( id bigserial NOT NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, ss_name varchar NULL, "year" varchar NULL, "month" varchar NULL, one_hour_after_birth varchar NULL, six_month_after_birth varchar NULL, seven_month_after_birth varchar NULL, diarrhea_patient varchar NULL, pneumonia_patient varchar NULL, male_patient varchar NULL, female_patient varchar NULL, eye_camp varchar NULL, eye_exam_count varchar NULL, presbiophea_count varchar NULL, error_presbiophea_count varchar NULL, diabetics_exap_count varchar NULL, new_patient_count varchar NULL, error_new_patient_count varchar NULL, refer_diabetis varchar NULL, error_refer_diabetis varchar NULL, hospital_service varchar NULL, confirm_patient_diabetise varchar NULL, total_blood_presser varchar NULL, new_appro_patient varchar NULL, error_new_appro_patient varchar NULL, refer_blood_pressure varchar NULL, error_refer_blood_pressure varchar NULL, hospital_treatment varchar NULL, confirm_patient_blood_pressure varchar NULL, branch_id int4 DEFAULT 0 NULL, latitude varchar NULL, longitude varchar NULL, income_from_medicine varchar NULL, orsaline_count varchar NULL, brac_salt varchar NULL, sanitary_napkin varchar NULL, beneficiary_delivery_kit varchar NULL, soap_count varchar NULL, tablet_count varchar NULL, condom_count varchar NULL, strip_test_pregnancy_count varchar NULL, nutrition_count varchar NULL, glass_metal_count varchar NULL, glass_plastic_count varchar NULL, glass_sunglass_count varchar NULL, toothpaste_count varchar NULL, toothbrush_count varchar NULL, presbiophea_correction_count varchar NULL, no_of_epi_present varchar NULL, no_of_hh_visit varchar NULL, event_type varchar NULL, orsaline_amount int8 NULL, brac_salt_amount int8 NULL, sanitary_napkin_amount int8 NULL, delivery_kit_amount int8 NULL, soap_amount int8 NULL, tablet_amount int8 NULL, condom_amount int8 NULL, strip_test_pregnancy_amount int8 NULL, nutrition_amount int8 NULL, glass_metal_amount int8 NULL, glass_plastic_amount int8 NULL, glass_sunglass_amount int8 NULL, toothpaste_amount int8 NULL, toothbrush_amount int8 NULL, tuberculosis_dots numeric NULL, tuberculosis_treatment numeric NULL, tuberculosis_refer numeric NULL, malaria_rdt numeric NULL, malaria_detect numeric NULL, moshari_delivery numeric NULL, CONSTRAINT ss_form PRIMARY KEY (id));
CREATE INDEX ss_forms_form_submission_id_idx ON report.ss_forms USING btree (form_submission_id);


-- report.test_member definition

-- Drop table

-- DROP TABLE report.test_member;

-- CREATE TABLE report.test_member ( id int8 NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar NULL, is_identified varchar NULL, branch_id int4 NULL);


-- report.tmp_household definition

-- Drop table

-- DROP TABLE report.tmp_household;

-- CREATE TABLE report.tmp_household ( id int8 NULL, first_name varchar NULL, last_name varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, hh_occupation varchar NULL, hh_type varchar NULL, hh_financial_status varchar NULL, has_latrine varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, relational_id varchar NULL, ss_name varchar NULL, unique_id varchar NULL, serial_no varchar NULL, contact_phone_number varchar NULL, member_count varchar NULL, module_id varchar NULL, occupation_other varchar NULL, list_of_assets varchar NULL, floor_material varchar NULL, wall_material varchar NULL, roof_material varchar NULL, gps varchar NULL, hh_cluster varchar NULL, form_submission_id varchar NULL, event_type varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 NULL, homestead_land varchar NULL, cultivable_land varchar NULL, latitude varchar NULL, longitude varchar NULL, sanitary_latrine_date date NULL);


-- report.tmp_member definition

-- Drop table

-- DROP TABLE report.tmp_member;

-- CREATE TABLE report.tmp_member ( id int8 NULL, first_name varchar NULL, last_name varchar NULL, gender varchar NULL, base_entity_id varchar NULL, server_version int8 NULL, hh_base_entity_id varchar NULL, is_hh_head bit(1) NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, birthdate date NULL, marital_status varchar NULL, date_created date NULL, date_edited date NULL, provider_id varchar NULL, country varchar NULL, breast_feeding_time varchar NULL, relational_id varchar NULL, unique_id varchar NULL, relation_with_household_head varchar NULL, mother_name varchar NULL, mother_name_english varchar NULL, phone_number varchar NULL, id_avail varchar NULL, dob_known varchar NULL, brid varchar NULL, nid varchar NULL, blood_group varchar NULL, finger_print varchar NULL, form_submission_id varchar NULL, entity_type varchar NULL, event_type varchar NULL, event_date date NULL, team varchar NULL, start_time timestamp NULL, end_time timestamp NULL, is_verified varchar NULL, is_identified varchar NULL, branch_id int4 NULL, difficulty_seeing_hearing varchar NULL, difficulty_walking_up_down varchar NULL, trouble_remembering_concentrating varchar NULL, latitude varchar NULL, longitude varchar NULL, age_0_6_month daterange NULL, age_7_12_month daterange NULL, age_13_18_month daterange NULL, age_19_24_month daterange NULL, age_25_36_month daterange NULL, age_37_60_month daterange NULL, age_5_10_years daterange NULL, age_10_19_years daterange NULL, age_more_35_years daterange NULL, age_20_35_years daterange NULL, current_age_group text NULL, next_age_group_date date NULL, ss_name text NULL);


-- report.vaccination definition

-- Drop table

-- DROP TABLE report.vaccination;

CREATE TABLE report.vaccination ( id bigserial NOT NULL, form_submission_id varchar NULL, base_entity_id varchar NULL, date_created date NULL, provider_id varchar NULL, event_date date NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, dob date NULL, branch_id int4 DEFAULT 0 NULL, vaccine_name varchar NULL, vaccine_dose varchar NULL, vaccine_date date NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT vaccination_pkey PRIMARY KEY (id));
CREATE INDEX vaccination_base_entity_id_idx ON report.vaccination USING btree (base_entity_id);
CREATE INDEX vaccination_form_submission_id_idx ON report.vaccination USING btree (form_submission_id);


-- report.sk_ss_report definition

-- Drop table

-- DROP TABLE report.sk_ss_report;

CREATE TABLE report.sk_ss_report ( id bigserial NOT NULL, country varchar NULL, division varchar NULL, district varchar NULL, city_corporation_upazila varchar NULL, union_ward varchar NULL, village varchar NULL, provider_name varchar NULL, provider_id varchar NULL, role_name varchar NULL, ss_id varchar NULL, ss_name varchar NULL, base_entity_id varchar NULL, form_submission_id varchar NULL, event_date date NULL, event_type varchar NULL, branch_id int4 DEFAULT 0 NULL, lmp varchar NULL, delivery_time varchar NULL, pregnancy_episode varchar NULL, eye_glass_provided varchar NULL, CONSTRAINT sk_ss_report_pkey PRIMARY KEY (id));
CREATE INDEX sk_ss_report_branch_id_idx ON report.sk_ss_report USING btree (branch_id);
CREATE INDEX sk_ss_report_base_entity_id_idx ON report.sk_ss_report USING btree (base_entity_id);
CREATE INDEX sk_ss_report_event_date_idx ON report.sk_ss_report USING btree (event_date);
CREATE INDEX sk_ss_report_form_submission_id_idx ON report.sk_ss_report USING btree (form_submission_id);


-- report.vw_sk_ss_eye_glass_counts — eye-glass metrics for EYE_CARE/assessment only

CREATE OR REPLACE VIEW report.vw_sk_ss_eye_glass_counts AS
SELECT
    branch_id,
    country,
    division,
    district,
    city_corporation_upazila,
    union_ward,
    village,
    event_date,
    COUNT(*)::bigint AS eye_care_visits,
    COUNT(*) FILTER (WHERE eye_glass_provided = 'True')::bigint AS glasses_provided,
    COUNT(*) FILTER (WHERE eye_glass_provided = 'False')::bigint AS glasses_not_provided,
    COUNT(*) FILTER (WHERE eye_glass_provided IS NOT NULL)::bigint AS glasses_status_known
FROM report.sk_ss_report
WHERE event_type = 'EYE_CARE/assessment'
GROUP BY
    branch_id,
    country,
    division,
    district,
    city_corporation_upazila,
    union_ward,
    village,
    event_date;


-- report.vserverversion definition

-- Drop table

-- DROP TABLE report.vserverversion;

-- CREATE TABLE report.vserverversion ( server_version int8 NULL);


-- report.women_referral definition

-- Drop table

-- DROP TABLE report.women_referral;

CREATE TABLE report.women_referral ( id bigserial NOT NULL, country varchar NULL, district varchar NULL, division varchar NULL, city_corporation_upazila varchar NULL, pourasabha varchar NULL, union_ward varchar NULL, village varchar NULL, form_name varchar NULL, cause_of_referral_woman varchar NULL, place_of_referral varchar NULL, base_entity_id varchar NULL, date_created date NULL, form_submission_id varchar NULL, server_version int8 NULL, provider_id varchar NULL, event_date date NULL, start_time timestamp NULL, end_time timestamp NULL, branch_id int4 DEFAULT 0 NULL, advice varchar NULL, latitude varchar NULL, longitude varchar NULL, ss_name varchar NULL, CONSTRAINT women_referral_pkey PRIMARY KEY (id));
CREATE INDEX women_referral_event_date_idx ON report.women_referral USING btree (event_date);
CREATE INDEX women_referral_form_submission_id_idx ON report.women_referral USING btree (form_submission_id);


-- report.women_referral_facility definition

-- Drop table

-- DROP TABLE report.women_referral_facility;

CREATE TABLE report.women_referral_facility ( id bigserial NOT NULL, base_entity_id varchar(255) NULL, country varchar(255) NULL, district varchar(255) NULL, division varchar(255) NULL, city_corporation_upazila varchar(255) NULL, pourasabha varchar(255) NULL, union_ward varchar(255) NULL, village_id varchar(255) NULL, village_name varchar(255) NULL, member_name varchar(255) NULL, member_id varchar(255) NULL, dob varchar NULL, branch_id int4 NULL, client_json text NULL, created_date date NULL, deviceid varchar(255) NULL, end_time varchar(255) NULL, event_date timestamp NULL, event_json text NULL, event_type varchar(255) NULL, form_name varchar(255) NULL, form_submission_id varchar(255) NULL, is_identified varchar(255) NULL, is_verified varchar(255) NULL, latitude varchar(255) NULL, longitude varchar(255) NULL, phonenumber varchar(255) NULL, provider_id varchar(255) NULL, relational_id varchar(255) NULL, revision varchar(255) NULL, server_version int8 NULL, simserial varchar(255) NULL, start_time varchar(255) NULL, subscriberid varchar(255) NULL, sync_status varchar(255) NULL, "type" varchar(255) NULL, modified_date timestamp NULL, advice varchar(255) NULL, cause_of_referral_woman varchar(255) NULL, fail_count int4 NULL, other_place varchar(255) NULL, other_refer_reason varchar(255) NULL, place_of_referral varchar(255) NULL, ss_name varchar NULL, CONSTRAINT women_referral_facility_pkey PRIMARY KEY (id));


-- report.adolescent_package definition

-- Drop table

-- DROP TABLE report.adolescent_package;

CREATE TABLE report.adolescent_package ( marital_status varchar NULL, weight varchar NULL, height varchar NULL, bmi varchar NULL, hemoglobin varchar NULL, iron_folic_acid varchar NULL, vermicompost varchar NULL, family_planning varchar NULL, other_problem varchar NULL, cause_of_referral varchar NULL, other_cause varchar NULL, place_of_referral varchar NULL, advice varchar NULL, is_verified varchar NULL, is_identified varchar NULL, add_to_stock varchar NULL, payment_event_id varchar NULL) INHERITS (report.servicelist);
CREATE INDEX adolescent_package_event_date_idx ON report.adolescent_package USING btree (event_date);
CREATE INDEX adolescent_package_form_submission_id_idx ON report.adolescent_package USING btree (form_submission_id);
CREATE UNIQUE INDEX adolescent_package_pkey ON report.adolescent_package USING btree (id);


-- report.anc_home_visit definition

-- Drop table

-- DROP TABLE report.anc_home_visit;

CREATE TABLE report.anc_home_visit ( form_name varchar NULL, edd varchar NULL, weight float8 NULL, height_ varchar NULL, bmi varchar NULL, body_temperature varchar NULL, pulse_rate varchar NULL, pregnancy_symptoms varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, has_edema varchar NULL, number_of_iron_medication varchar NULL, number_of_calcium_medication varchar NULL, vaccination_tt_dose_completed varchar NULL, last_tt_vaccination_given varchar NULL, blood_sugar_test_condition varchar NULL, fasting_blood_sugar varchar NULL, random_blood_sugar varchar NULL, hemoglobin_test varchar NULL, bilirubin_test varchar NULL, has_other_complication varchar NULL, other_complication varchar NULL, place_of_referral varchar NULL, advice varchar NULL, child_movement_in_last_24hr varchar NULL, albumin_test varchar NULL, uterus_length varchar NULL, has_child_movement varchar NULL, server_version int8 NULL, diabetes varchar NULL, heart_disease varchar NULL, asthma varchar NULL, kidney_disease varchar NULL, tuberculosis varchar NULL, other_disease varchar NULL, abortion_mr varchar NULL, still_birth varchar NULL, c_section varchar NULL, obsessive_compulsive_disorder varchar NULL, postnatal_bleeding varchar NULL, respiratory_rate varchar NULL, navel_condition varchar NULL, eye_condition varchar NULL, skin_condition varchar NULL, health_condition varchar NULL, other_condition varchar NULL, number_of_anc varchar NULL, is_verified varchar NULL, is_identified varchar NULL, brac_anc varchar NULL, diff varchar NULL, high_blood_pressure varchar NULL, refer_reason varchar NULL, other_refer_reason varchar NULL, other_anc_no_1 varchar NULL, other_source_anc_1 varchar NULL, other_anc_no_2 varchar NULL, other_source_anc_2 varchar NULL, other_anc_no_3 varchar NULL, other_source_anc_3 varchar NULL, has_sold_safety_delivery_kit varchar NULL, add_to_stock varchar NULL, payment_event_id varchar NULL, child_movement_in_last_24hr_no varchar NULL, blood_group varchar NULL) INHERITS (report.servicelist);
CREATE INDEX anc_home_visit_event_date_idx ON report.anc_home_visit USING btree (event_date);
CREATE INDEX anc_home_visit_form_submission_id_idx ON report.anc_home_visit USING btree (form_submission_id);
CREATE UNIQUE INDEX anc_home_visit_pkey ON report.anc_home_visit USING btree (id);


-- report.blood_test definition

-- Drop table

-- DROP TABLE report.blood_test;

CREATE TABLE report.blood_test ( form_name varchar NULL, blood_group_name varchar NULL, blood_group_with_anc varchar NULL, is_verified varchar NULL, is_identified varchar NULL) INHERITS (report.servicelist);
CREATE UNIQUE INDEX blood_test_pkey ON report.blood_test USING btree (id);


-- report.eye_test definition

-- Drop table

-- DROP TABLE report.eye_test;

CREATE TABLE report.eye_test ( form_name varchar NULL, exam_result varchar NULL, is_need_glasses varchar NULL, glasses_type varchar NULL, power varchar NULL, glasses_sell varchar NULL, is_verified varchar NULL, is_identified varchar NULL, first_glass_user varchar NULL, add_to_stock varchar NULL, glasses_type_presbiopia varchar NULL, glasses_type_all varchar NULL, address varchar NULL, eye_disesas_type varchar NULL, frame_type varchar NULL, other_disease varchar NULL, is_refer_operation varchar NULL, operation_name varchar NULL, cause_operation_not varchar NULL, place_of_referral_vb varchar NULL, place_of_referral_eye varchar NULL, advice varchar NULL, role_name varchar NULL, camp_type varchar NULL, sk_name varchar NULL, village_id varchar NULL, patient_name varchar NULL, assessment_type varchar NULL) INHERITS (report.servicelist);
CREATE UNIQUE INDEX eye_test_pkey ON report.eye_test USING btree (id);


-- report.iycf_package definition

-- Drop table

-- DROP TABLE report.iycf_package;

CREATE TABLE report.iycf_package ( weight varchar NULL, head_balance varchar NULL, can_sit varchar NULL, can_sound varchar NULL, can_crap varchar NULL, can_sound_baba_maa varchar NULL, can_catch varchar NULL, can_make_word varchar NULL, can_walk varchar NULL, can_two_sound varchar NULL, can_one_walk varchar NULL, can_run varchar NULL, can_make_sentance varchar NULL, cause_of_referral varchar NULL, other_cause varchar NULL, place_of_referral varchar NULL, advice varchar NULL, child_eaten_pustikona varchar NULL, add_to_stock varchar NULL) INHERITS (report.servicelist);
CREATE INDEX iycf_package_form_submission_id_idx ON report.iycf_package USING btree (form_submission_id);
CREATE UNIQUE INDEX iycf_package_pkey ON report.iycf_package USING btree (id);


-- report.ncd_package definition

-- Drop table

-- DROP TABLE report.ncd_package;

CREATE TABLE report.ncd_package ( cause_of_ncd varchar NULL, regular_medicine varchar NULL, weight varchar NULL, height varchar NULL, bmi varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, fasting_blood_sugar varchar NULL, random_blood_sugar varchar NULL, cause_of_referral varchar NULL, other_cause varchar NULL, place_of_referral varchar NULL, advice varchar NULL, is_verified varchar NULL, is_identified varchar NULL, blood_sugar_test_condition varchar NULL, role_name varchar NULL, above_risk_diabates int4 NULL, above_risk_first_diabates int4 NULL, above_risk_bp int4 NULL, above_risk_first_bp int4 NULL, suger_test_hospital varchar NULL, suger_confirm_hospital varchar NULL, pressure_test_hospital varchar NULL, pressure_confirm_hospital varchar NULL, add_to_stock varchar NULL, first_time_diabaetes int4 NULL, first_time_bp int4 NULL, sk_name varchar NULL, camp_type varchar NULL, place_of_referral_vb_2 varchar NULL, address varchar NULL, assessment_type varchar NULL, form_name varchar NULL) INHERITS (report.servicelist);
CREATE INDEX ncd_package_form_submission_id_idx ON report.ncd_package USING btree (form_submission_id);
CREATE UNIQUE INDEX ncd_package_pkey ON report.ncd_package USING btree (id);


-- report.ncd_package1 definition

-- Drop table

-- DROP TABLE report.ncd_package1;

-- CREATE TABLE report.ncd_package1 ( cause_of_ncd varchar NULL, regular_medicine varchar NULL, weight varchar NULL, height varchar NULL, bmi varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, fasting_blood_sugar varchar NULL, random_blood_sugar varchar NULL, cause_of_referral varchar NULL, other_cause varchar NULL, place_of_referral varchar NULL, advice varchar NULL, is_verified varchar NULL, is_identified varchar NULL, blood_sugar_test_condition varchar NULL, role_name varchar NULL, above_risk_diabates int4 NULL, above_risk_first_diabates int4 NULL, above_risk_bp int4 NULL, above_risk_first_bp int4 NULL, suger_test_hospital varchar NULL, suger_confirm_hospital varchar NULL, pressure_test_hospital varchar NULL, pressure_confirm_hospital varchar NULL, add_to_stock varchar NULL, first_time_diabaetes int4 NULL, first_time_bp int4 NULL, sk_name varchar NULL, camp_type varchar NULL, place_of_referral_vb_2 varchar NULL, address varchar NULL, assessment_type varchar NULL, form_name varchar NULL) INHERITS (report.servicelist);
-- CREATE INDEX ncd_package1_form_submission_id_idx ON report.ncd_package1 USING btree (form_submission_id);
-- CREATE UNIQUE INDEX ncd_package1_pkey ON report.ncd_package1 USING btree (id);


-- report.ncd_package_sk definition

-- Drop table

-- DROP TABLE report.ncd_package_sk;

-- CREATE TABLE report.ncd_package_sk ( cause_of_ncd varchar NULL, regular_medicine varchar NULL, weight varchar NULL, height varchar NULL, bmi varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, fasting_blood_sugar varchar NULL, random_blood_sugar varchar NULL, cause_of_referral varchar NULL, other_cause varchar NULL, place_of_referral varchar NULL, advice varchar NULL, is_verified varchar NULL, is_identified varchar NULL, blood_sugar_test_condition varchar NULL, role_name varchar NULL, above_risk_diabates int4 NULL, above_risk_first_diabates int4 NULL, above_risk_bp int4 NULL, above_risk_first_bp int4 NULL, suger_test_hospital varchar NULL, suger_confirm_hospital varchar NULL, pressure_test_hospital varchar NULL, pressure_confirm_hospital varchar NULL, add_to_stock varchar NULL, first_time_diabaetes int4 NULL, first_time_bp int4 NULL, sk_name varchar NULL, camp_type varchar NULL, place_of_referral_vb_2 varchar NULL, address varchar NULL, assessment_type varchar NULL, form_name varchar NULL, exam_result varchar NULL, power varchar NULL, is_need_glasses varchar NULL, glasses_type_presbiopia varchar NULL, glasses_type_all varchar NULL, glasses_sell varchar NULL, first_glass_user varchar NULL, place_of_referral_eye varchar NULL, glasses_type varchar NULL) INHERITS (report.servicelist);
-- CREATE INDEX ncd_packagesk_form_submission_id_idx ON report.ncd_package_sk USING btree (form_submission_id);
-- CREATE UNIQUE INDEX ncd_packagesk_pkey ON report.ncd_package_sk USING btree (id);


-- report.pa_ncd definition

-- Drop table

-- DROP TABLE report.pa_ncd;

-- CREATE TABLE report.pa_ncd ( form_name varchar NULL, add_to_stock varchar NULL, village_id varchar NULL, camp_type varchar NULL, sk_name varchar NULL, village_name varchar NULL, patient_name varchar NULL, estimated_age varchar NULL, age_calculated varchar NULL, address varchar NULL, phone_number varchar NULL, national_id varchar NULL, sex varchar NULL, cause_of_ncd varchar NULL, weight varchar NULL, height varchar NULL, bmi varchar NULL, ncd_toaster varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, pressure_test_hospital varchar NULL, pressure_confirm_hospital varchar NULL, fasting_blood_sugar varchar NULL, random_blood_sugar varchar NULL, glucose_toaster_2 varchar NULL, suger_test_hospital varchar NULL, suger_confirm_hospital varchar NULL, regular_medicine varchar NULL, place_of_referral varchar NULL, exam_result varchar NULL, power varchar NULL, is_need_glasses varchar NULL, glasses_type_presbiopia varchar NULL, glasses_sell varchar NULL, first_glass_user varchar NULL, place_of_referral_eye varchar NULL, advice varchar NULL, assessment_type varchar NULL, role_name varchar NULL) INHERITS (report.servicelist);


-- report.pa_ncd1 definition

-- Drop table

-- DROP TABLE report.pa_ncd1;

-- CREATE TABLE report.pa_ncd1 ( form_name varchar NULL, add_to_stock varchar NULL, village_id varchar NULL, camp_type varchar NULL, sk_name varchar NULL, village_name varchar NULL, patient_name varchar NULL, estimated_age varchar NULL, age_calculated varchar NULL, address varchar NULL, phone_number varchar NULL, national_id varchar NULL, sex varchar NULL, cause_of_ncd varchar NULL, weight varchar NULL, height varchar NULL, bmi varchar NULL, ncd_toaster varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, pressure_test_hospital varchar NULL, pressure_confirm_hospital varchar NULL, fasting_blood_sugar varchar NULL, random_blood_sugar varchar NULL, glucose_toaster_2 varchar NULL, suger_test_hospital varchar NULL, suger_confirm_hospital varchar NULL, regular_medicine varchar NULL, place_of_referral varchar NULL, exam_result varchar NULL, power varchar NULL, is_need_glasses varchar NULL, glasses_type_presbiopia varchar NULL, glasses_sell varchar NULL, first_glass_user varchar NULL, place_of_referral_eye varchar NULL, advice varchar NULL, assessment_type varchar NULL, role_name varchar NULL) INHERITS (report.servicelist);


-- report.pa_vb definition

-- Drop table

-- DROP TABLE report.pa_vb;

-- CREATE TABLE report.pa_vb ( form_name varchar NULL, add_to_stock varchar NULL, is_women varchar NULL, sk_name varchar NULL, village_name varchar NULL, patient_name varchar NULL, address varchar NULL, phone_number varchar NULL, eye_disesas_type varchar NULL, place_of_referral_vb varchar NULL, power varchar NULL, is_sell_glasses varchar NULL, glasses_type_presbiopia varchar NULL, frame_type varchar NULL, first_glass_user varchar NULL, other_disease varchar NULL, is_refer_operation varchar NULL, operation_name varchar NULL, cause_operation_not varchar NULL, siderpakia varchar NULL, ncd varchar NULL, cause_of_ncd varchar NULL, weight varchar NULL, height varchar NULL, bmi varchar NULL, ncd_toaster varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, pressure_test_hospital varchar NULL, pressure_confirm_hospital varchar NULL, random_blood_sugar varchar NULL, suger_test_hospital varchar NULL, suger_confirm_hospital varchar NULL, regular_medicine varchar NULL, refer_reason varchar NULL, place_of_referral_vb_2 varchar NULL, referral_info varchar NULL, _section varchar NULL, assessment_type varchar NULL, blood_grouping varchar NULL, role_name varchar NULL) INHERITS (report.servicelist);


-- report.pnc_home_visit definition

-- Drop table

-- DROP TABLE report.pnc_home_visit;

CREATE TABLE report.pnc_home_visit ( number_of_pnc int4 NULL, body_temperature text NULL, pulse_rate varchar NULL, symptoms varchar NULL, blood_pressure_systolic varchar NULL, blood_pressure_diastolic varchar NULL, has_given_vita varchar NULL, number_of_iron_medication varchar NULL, number_of_calcium_medication varchar NULL, has_smelly_discharge varchar NULL, has_abdominal_pain varchar NULL, has_edema varchar NULL, excess_bleeding varchar NULL, obsessive_compulsive_disorder varchar NULL, perineum_sewing varchar NULL, sewing_length varchar NULL, has_family_planning_method varchar NULL, cause_of_referral varchar NULL, has_other_complication varchar NULL, other_conditions varchar NULL, other_cause varchar NULL, place_of_referral varchar NULL, advice varchar NULL, server_version int8 NULL, is_verified varchar NULL, is_identified varchar NULL, anc_count varchar NULL, brac_pnc varchar NULL, diff varchar NULL, total_anc varchar NULL, family_planning varchar NULL, other_pnc_no_1 varchar NULL, other_source_pnc_1 varchar NULL, other_pnc_no_2 varchar NULL, other_source_pnc_2 varchar NULL, other_pnc_no_3 varchar NULL, other_source_pnc_3 varchar NULL, refer_reason varchar NULL, other_refer_reason varchar NULL, event_type varchar NULL, pnc_day_passed varchar NULL, is_delay varchar NULL, add_to_stock varchar NULL, payment_event_id varchar NULL, hemoglobin varchar NULL, albumin varchar NULL, bilirubin varchar NULL) INHERITS (report.servicelist);
CREATE INDEX pnc_home_visit_event_date_idx ON report.pnc_home_visit USING btree (event_date);
CREATE INDEX pnc_home_visit_form_submission_id_idx ON report.pnc_home_visit USING btree (form_submission_id);
CREATE UNIQUE INDEX pnc_home_visit_pkey ON report.pnc_home_visit USING btree (id);


-- report.women_package definition

-- Drop table

-- DROP TABLE report.women_package;

CREATE TABLE report.women_package ( women_problems varchar NULL, previously_referred varchar NULL, is_went_to_referred_place varchar NULL, is_verified varchar NULL, is_identified varchar NULL, get_proper_treatment varchar NULL, present_condition varchar NULL, add_to_stock varchar NULL, payment_event_id varchar NULL) INHERITS (report.servicelist);
CREATE INDEX women_package_form_submission_id_idx ON report.women_package USING btree (form_submission_id);
CREATE UNIQUE INDEX women_package_pkey ON report.women_package USING btree (id);
