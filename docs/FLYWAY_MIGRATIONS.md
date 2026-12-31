# Flyway migrations: classification

Every migration in `user-service/src/main/resources/db/migration` (229 files) put into one of four classes.
This is a first pass made by reading the statements in each file (script-assisted, then spot-checked),
not a line-by-line audit. Files are never moved or renamed: Flyway checksums and versions would break.

| Class | Meaning | Files |
|---|---|---|
| schema | DDL only (tables, columns, indexes, sequences), or a repair with no seed data | 71 |
| reference | Country-neutral seed data the product needs: roles, API permissions, menus, symptoms, workflows, forms, medical lookups. Includes files that change schema and seed data together | 112 |
| country | Seed data tied to one country or programme: Bangladesh, plus the Sierra Leone HIV consent form | 43 |
| sample | Test or bootstrap accounts, not for production | 3 |

## What to know before open-sourcing

- **Sample accounts are created by migrations.** V1 inserts `superuser@test.com` with a blank password.
  `V2026_03_05_003` creates `region_admin@bangladesh.local` and `jobuser@test.com`, and `V2026_06_11_001` creates
  `datamigration@test.com`. The derived accounts copy whatever password the super user has at that point.
  A production install should not rely on these accounts, and should set or remove them on first run.
- **Country data is mixed into the main history.** 43 migrations seed Bangladesh data
  (country, roles, designations, consent forms, terms, medication lookups). A deployment for another
  country gets all of it.
- **Many "reference" role and menu migrations use Bangladesh-programme role names** (AM, DM, PO, FO, SS/SK, CHCP, HE).
  They are marked "review" below. They live in generic tables, so they are classed as reference for now.
- **Order matters.** Several migrations update rows an earlier one seeded by explicit id, so the classes cannot
  simply be split into separate folders without a rebase of the history.

## Suggested direction (not done here)

1. Keep schema and reference in the main history.
2. Move country and sample data to opt-in seed sets under `seed/`, loaded by a profile or script
   (spice-platform already has `seed/sample`), for new installs only. Existing databases keep their history.
3. Decide whether the "review" role migrations count as reference or as the Bangladesh seed set.

## Baseline for new installs

A new, empty database starts from `user-service/src/main/resources/db/baseline/` instead of replaying the 313 migrations
(`BaselineMigrationStrategy`):

1. If the schema has no tables, it applies the two baseline files in one transaction, then records the baseline in
   Flyway's history at their version (`2026.12.22.003`). A failure rolls back and stops the service, so the database stays empty.
2. Flyway then runs as usual. Anything newer than the baseline version, such as a migration that arrives from UHIS, is applied.
3. A database that already has tables is left to Flyway exactly as before: the baseline is never applied to it.

The switch is `app.flyway.baseline-on-empty` (`FLYWAY_BASELINE_ON_EMPTY`), on by default. Set it to `false` to build an empty
database from the migrations instead, which also loads their seed data (including `superuser@test.com`). Replicas starting
together on an empty database are serialised by an advisory lock. The files load on Postgres 14 and later.

| File | Content |
|---|---|
| `V2026_12_01_000__ADD_API_PERMISSIONS_FOR_RETIRED_BYPASS_ROLES.sql` | reference | data only: add api permissions for retired bypass roles |
| `V2026_12_03_000__ADD_API_PERMISSIONS_FOR_BYPASS_ROLE_INTERNAL_CALLS.sql` | reference | data only: add api permissions for bypass role internal calls |
| `V2026_12_03_001__ADD_API_PERMISSION_FOR_FHIR_MAPPER_FOLLOWUP_LIST.sql` | reference | data only: add api permission for fhir mapper followup list |
| `V2026_12_07_000__ADD_MISSING_API_PERMISSIONS_FOR_FETCH_SYNCED_DATA_FANOUT.sql` | reference | data only: add missing api permissions for fetch synced data fanout |
| `V2026_12_08_002__CREATE_SIMPLEAPP_INTEGRATION_TABLES.sql` | schema | create simpleapp integration tables |
| `V2026_12_08_003__ADD_SIMPLEAPP_INTEGRATION_API_PERMISSIONS.sql` | reference | data only: add simpleapp integration api permissions |
| `V2026_12_08_004__ADD_SIMPLEAPP_BACKFILL_ONE_ACTIVE_RUN_INDEX.sql` | schema | add simpleapp backfill one active run index |
| `V2026_12_09_000__ADD_ROLE_SCOPE_FLAG_COLUMNS.sql` | schema | add role scope flag columns |
| `V2026_12_10_000__ADD_API_PERMISSIONS_FOR_DATA_MIGRATION_AND_SIMPLEAPP_CALLS.sql` | reference | data only: add api permissions for data migration and simpleapp calls |
| `V2026_12_10_001__ADD_API_PERMISSIONS_FOR_DATA_MIGRATION_HOUSEHOLD_CALLS.sql` | reference | data only: add api permissions for data migration household calls |
| `V2026_12_10_002__TRIM_SHASTIYA_KORMI_API_ROLE_PERMISSIONS.sql` | reference | data only: trim shastiya kormi api role permissions |
| `V2026_12_10_003__ADD_API_PERMISSIONS_FOR_NCD_FOLLOW_UP_MIGRATION.sql` | reference | data only: add api permissions for ncd follow up migration |
| `V2026_12_10_004__SOFT_DELETE_STALE_API_ROLE_PERMISSIONS.sql` | reference | data only: soft delete stale api role permissions |
| `V2026_12_11_000__INSERT_MULTI_DISTRICT_ADMIN_ROLE.sql` | reference | data only: insert multi district admin role |
| `V2026_12_11_001__SYNC_BANGLADESH_MULTI_DISTRICT_ADMIN_TEMPLATE.sql` | reference | data only: sync bangladesh multi district admin template |
| `V2026_12_11_002__ADD_MULTI_DISTRICT_ADMIN_MENU.sql` | reference | data only: add multi district admin menu |
| `V2026_12_11_003__ADD_MULTI_DISTRICT_ADMIN_BASE_API_PERMISSIONS.sql` | reference | data only: add multi district admin base api permissions |
| `V2026_12_11_004__ADD_API_PERMISSIONS_FOR_PO_SK_TAGGING_LOOKUPS.sql` | reference | data only: add api permissions for po sk tagging lookups |
| `V2026_12_14_000__ADD_SIMPLEAPP_OUTBOX_SYNC_STATUS_API_PERMISSION.sql` | reference | data only: add simpleapp outbox sync status api permission |
| `V2026_12_14_001__ADD_SIMPLEAPP_OUTBOX_PARTITION_INDEX.sql` | schema | add simpleapp outbox partition index |
| `V2026_12_15_000__CREATE_SUPPORT_REQUEST.sql` | schema | support request table |
| `V2026_12_16_000__ADD_PARENT_PATIENT_ID_TO_SIMPLEAPP_OUTBOX.sql` | schema | parent patient id column on the simpleapp outbox |
| `V2026_12_16_001__ADD_RESOURCE_CATEGORY_TO_SIMPLEAPP_OUTBOX.sql` | schema | resource category column on the simpleapp outbox |
| `V2026_12_16_002__ADD_CFR_FOLLOWUP_LIST_API_PERMISSION.sql` | reference | data only: add cfr follow up list api permission |
| `V2026_12_16_003__GRANT_SHASTIYA_KORMI_PATIENT_SEARCH_PERMISSION.sql` | reference | data only: grant shastiya kormi patient search permission |
| `V2026_12_16_004__GRANT_SUPER_ADMIN_HEALTH_FACILITY_BY_ID_PERMISSION.sql` | reference | data only: grant super admin health facility by id permission |
| `V2026_12_16_005__GRANT_SUPER_ADMIN_HEALTH_FACILITY_AND_USER_FORM_PERMISSIONS.sql` | reference | data only: grant super admin health facility and user form permissions |
| `V2026_12_16_006__GRANT_SUPER_ADMIN_USER_ACTIONS_LAB_TEST_AND_FAILED_SYNC_PERMISSIONS.sql` | reference | data only: grant super admin user actions, lab test and failed sync permissions |
| `V2026_12_17_000__GRANT_AREA_AND_DIVISIONAL_MANAGER_USER_CREATE_AND_HEALTH_FACILITY_BY_ID.sql` | reference | data only: grant area and divisional manager user create and health facility by id |
| `V<latest>__baseline_schema.sql` | The end-state schema (120 tables), no rows. Generated. |
| `V<latest>__required_data.sql` | The only rows the backend needs: 2 roles and 34 open URIs. Generated from the migrations. |

`<latest>` is the version of the latest migration (now `V2026_12_28_000`). Both files carry it, and the baseline is recorded at it.

The required rows were found by starting auth-service and user-service on the empty schema and adding only what failed:

- **Start-up needs no rows.** Both services come up and Flyway skips the old migrations when the baseline version is set.
- **Login needs a role, a user and a user_role.** The accounts are created at first run (user-service#13). The two
  roles are needed because the code finds them by name (`SUPER_USER`, `JOB_USER`).
- **Open URIs are required.** They are the `OPEN_URI` rows of `api_role_permission`: the health checks, `/authenticate`
  and `/refresh`, and the password reset calls. Without them auth-service treats its own `/authenticate` as
  protected and calls itself in a loop, and the health checks return 401.
- **Other permission rows are not.** `SUPER_USER` and `JOB_USER` skip the per-API check, so the other 468
  `api_role_permission` rows only matter for other roles. They belong to the reference seed.
- **Timezone, culture, menus, country and forms are not needed to run.** They are seed data.

Check or regenerate with Docker:

```bash
scripts/baseline.sh verify     # baseline is at the latest migration, same schema, required data == what the migrations hold, nothing else seeded
scripts/baseline.sh generate   # rebuild both files, renamed to the latest migration, after adding a migration
```

CI runs `verify` and an integration test of the baseline path, so a new migration fails the build until the baseline is regenerated.
When a UHIS migration adds a seed or reference row, decide whether the backend needs it to run (it then appears in the
required data by itself if it is a role or an open URI) or whether it belongs to the opt-in seed.

## All migrations

| File | Class | Notes |
|---|---|---|
| `V1__create_tables.sql` | sample | default test super user (superuser@test.com, blank password) and Indian-time timezone |
| `V2024_07_16__REGION.sql` | reference | schema change and data |
| `V2024_07_17__ALTER_DISTRICT.sql` | schema |  |
| `V2024_07_18__NCD_META_DATA.sql` | schema |  |
| `V2024_07_24__ALTER_OPERATING_UNIT.sql` | reference |  |
| `V2024_07_30__HEALTH_FACILITY.sql` | schema |  |
| `V2024_08_20__MENU.sql` | schema |  |
| `V2024_08_22__CULTURE_VALUES_CREATE_TABLE.sql` | schema |  |
| `V2024_09_24_000__SUPERSET_ROLES_ADDITION.sql` | schema |  |
| `V2024_09_27__CLINICAL_WORKFLOW.sql` | schema |  |
| `V2024_10_01__ALTER_ADD_APP_TYPE.sql` | schema |  |
| `V2024_10_08_001__WGS_DATA_TABLE_CREATION.sql` | schema |  |
| `V2024_10_08__ALTER_TABLE_ADD_VALUE.sql` | schema |  |
| `V2024_10_11_000__ALTER_META_TABLES.sql` | schema |  |
| `V2024_10_14_000__HOUSEHOLD_SEQUENCE.sql` | reference | schema change and data |
| `V2024_10_15__CREATE_CATEGORY_TABLE.sql` | reference | schema change and data |
| `V2024_10_17_000__MAP_MEMBER_TO_HOUSEHOLD.sql` | schema |  |
| `V2024_10_18_000__ADDITION_OF_DESIGNATION_TABLE.sql` | schema |  |
| `V2024_10_22_000__ADDITION_OF_USER_TERMS_AND_CONDITIONS_TABLE.sql` | schema |  |
| `V2024_10_23_000__ALTER_META_OFFLINE_SYNC.sql` | schema |  |
| `V2024_10_25_000__CUSTOMIZED_MODULE_TABLE.sql` | schema |  |
| `V2024_10_7_000__MEMBER_SEQUENCE.sql` | reference | schema change and data |
| `V2024_11_18__ADD_REPORT_USER_ORGANIZATION_TABLE.sql` | schema |  |
| `V2024_11_20_000__ALTER_OUTBOUND.sql` | schema |  |
| `V2024_11_20_001__ALTER_TABLE_PATIENT_TRANSFER.sql` | schema |  |
| `V2024_11_21__RENAME_SUPERSET_TO_INSIGHT.sql` | schema |  |
| `V2024_11_26__001__DEVICE_DETAILS.sql` | schema |  |
| `V2024_12_05__001__UPDATE_CALL_REGISTER.sql` | schema |  |
| `V2025_01_07__001__ADD_ROLE_REPORTS_TABLE.sql` | schema |  |
| `V2025_01_13__001__UPDATE_COUNTRY_TABLE.sql` | schema |  |
| `V2025_01_20__001__UPDATE_CALL_REGISTER_DETAIL_TABLE.sql` | schema |  |
| `V2025_01_28__ADD_SWAGGER_OPEN_URI.sql` | reference |  |
| `V2025_01_30__001__ALTER_REPORT_USER_ORGANIZATION_TABLE.sql` | schema |  |
| `V2025_02_05__001__CREATE_RX_BUDDY_TABLE.sql` | schema |  |
| `V2025_02_13__REBASE_AFRICA.sql` | reference | schema change and data |
| `V2025_02_14_000__CREATE_IMMUNISATION_TABLE.sql` | reference | schema change and data |
| `V2025_02_14_001__ADD_PHU_IN_CHARGE_ROLE.sql` | schema | entirely commented out; no effect |
| `V2025_02_19_000__CREATE_COMMUNITY_PROFILE_TABLE.sql` | schema |  |
| `V2025_02_21__UPDATE_REPORT_SUPER_ADMIN_LEVEL.sql` | reference |  |
| `V2025_02_25_000__INSERT_IMMUNISATION_META_DATA.sql` | reference |  |
| `V2025_02_27__001_ADD_INSIGHTS_ROLE.sql` | reference |  |
| `V2025_03_11_000__INSERT_IMMUNISATION_META_DATA.sql` | reference | schema change and data |
| `V2025_03_11_001__CREATE_COMMUNITY_BASED_SURVEILLANCE_TABLE.sql` | schema |  |
| `V2025_03_14_000__MEDICATION_GROUP_TABLE.sql` | schema |  |
| `V2025_03_17_000__MEDICATION_INSTRUCTION_META.sql` | reference |  |
| `V2025_03_19_000__CREATE_PATIENT_DETAILS_TABLE.sql` | schema |  |
| `V2025_04_02_000__HIV_META_DATA.sql` | reference |  |
| `V2025_04_03_000__CREATE_RX_BUDDY_FOLLOW_UP.sql` | schema |  |
| `V2025_04_08__ALTER_GROUP_ID_MEDICATION.sql` | schema |  |
| `V2025_04_09_000__DEACTIVATED_HEALTHFACILITY_USERS_TABLE.sql` | schema |  |
| `V2025_05_06_000__HIV_CONSENT_FORM.sql` | country | mentions sierra |
| `V2025_05_14_000__HIV_CLINICAL_WORK_FLOW.sql` | reference |  |
| `V2025_05_26_000__MODIFY_COLUMN_CLINICAL_WORK_FLOW.sql` | reference | schema change and data |
| `V2026_02_04_000_1__CREATE_BANGLADESH_TEMPLATE_MASTER_DATA.sql` | country | mentions bangladesh |
| `V2026_02_04_001__ADD_COUNTRY_ID_TO_HEALTH_FACILITY_TYPE.sql` | schema |  |
| `V2026_02_04_002__MENU_COUNTRY_ID_SET_NULL.sql` | reference |  |
| `V2026_02_05_173434__CREATE_SUB_VILLAGE_TABLE.sql` | schema |  |
| `V2026_02_06_001__ADD_EMAIL_IN_USER_ADD_NX_VISIT_IN_RX_BUDDY.sql` | schema |  |
| `V2026_02_10_001__CREATE_SHASTHYA_SHEBIKA_TABLE.sql` | schema |  |
| `V2026_02_10_002__CREATE_SS_SUB_VILLAGE_TABLE.sql` | schema |  |
| `V2026_02_10_003__INSERT_SS_PREFIX_METADATA.sql` | reference | Bangladesh-program role names, review |
| `V2026_02_10_004__INSERT_SHASTIYA_KORMI_ROLE.sql` | country | mentions bangladesh |
| `V2026_02_10_005__INSERT_SS_API_ROLE_PERMISSIONS.sql` | reference | Bangladesh-program role names, review |
| `V2026_02_10_006__SET_CLINICAL_WORKFLOW_COUNTRY_ID_NULL.sql` | reference |  |
| `V2026_02_11_002__ADD_SHASTHYA_SHEBIKA_FK_TO_USER.sql` | schema |  |
| `V2026_02_17_001__ADD_SK_CHW__ROLES_TO_API_ROLE_PERMISSIONS.sql` | country | country tables/name |
| `V2026_02_17_002__FIX_APP_VERSION_METHOD_AND_ADD_ROLES_TO_SLASH_API.sql` | reference |  |
| `V2026_02_18_000__INSERT_COUNTRY_ROLE_BANGLADESH_CHW.sql` | country | mentions bangladesh |
| `V2026_03_02_000__NCD_META_WITH_CULTURE_VALUES.sql` | reference | schema change and data |
| `V2026_03_03_001__CREATE_BRANCH_TABLE.sql` | schema |  |
| `V2026_03_03_002__CREATE_USER_BRANCH_TABLE.sql` | schema |  |
| `V2026_03_03_003__CREATE_USER_DISTRICT_TABLE.sql` | schema |  |
| `V2026_03_03_004__INSERT_AM_DM_PO_FO_ROLES.sql` | reference | Bangladesh-program role names, review |
| `V2026_03_03_005__INSERT_BRANCH_AM_DM_API_PERMISSIONS.sql` | reference | Bangladesh-program role names, review |
| `V2026_03_03_006__CREATE_USER_CHIEFDOM_TABLE.sql` | schema |  |
| `V2026_03_03_007__INSERT_USER_UPDATE_UPAZILAS_PERMISSION.sql` | reference |  |
| `V2026_03_05_001__ADD_MENU_FOR_SK.sql` | country | mentions bangladesh |
| `V2026_03_05_002__INSERT_BANGLADESH_COUNTRY_ROLE_AM_DM_PO_FO.sql` | country | mentions bangladesh |
| `V2026_03_05_003__CREATE_REGION_ADMIN_AND_ADMIN_MENUS.sql` | sample | creates region_admin@bangladesh.local and a job admin user, copying the super user password |
| `V2026_03_05_004__ENSURE_SLASH_API_PERMISSIONS_TEMPLATE.sql` | reference |  |
| `V2026_03_07_001__SET_BANGLADESH_NON_COMMUNITY_DISPLAY_VALUES.sql` | country | mentions bangladesh |
| `V2026_03_07_002__SYNC_BANGLADESH_CULTURE_AND_HF_TYPES_TEMPLATE.sql` | country | country tables/name |
| `V2026_03_08_001__SYNC_BANGLADESH_CLINICAL_WORKFLOWS_TEMPLATE.sql` | country | country tables/name |
| `V2026_03_08_002__SYNC_BANGLADESH_FORM_META_TEMPLATE.sql` | country | country tables/name |
| `V2026_03_08_003__SEED_BANGLADESH_DESIGNATIONS_TEMPLATE.sql` | country | mentions bangladesh |
| `V2026_03_08_004__INSERT_BANGLADESH_TIMEZONE.sql` | country | mentions bangladesh |
| `V2026_03_08_005__SEED_BD_COUNTRY_CUSTOMIZATION_INPUT_FORM_DEFAULTS.sql` | country | mentions bangladesh |
| `V2026_03_08_006__SEED_BD_USER_TERMS_AND_CONDITIONS.sql` | country | mentions bangladesh |
| `V2026_03_08_007__SEED_BD_HOUSEHOLD_FORM_AND_CONSENT.sql` | country | mentions bangladesh |
| `V2026_03_08_009__SEED_BD_ALL_ACTIVE_SYMPTOMS.sql` | country | mentions bangladesh |
| `V2026_03_10_001__ADD_BRANCH_MENU_FOR_ADMIN_ROLES.sql` | reference |  |
| `V2026_03_11_999__REPAIR_FLYWAY_HISTORY_RENAMED_MIGRATIONS.sql` | schema | repairs flyway_schema_history rows after migrations were renamed; no-op on a clean install |
| `V2026_03_12_000__NCD_CVD_RISK_ALGORITHM.sql` | reference |  |
| `V2026_03_12_001__ADD_BY_BRANCH_SIDE_MENU_CONFIG.sql` | reference |  |
| `V2026_03_12_003__ADD_UNIQUE_INDEX_USER_EMAIL.sql` | schema |  |
| `V2026_03_14_001__CREATE_DIVISION_TABLE.sql` | schema |  |
| `V2026_03_14_002__ADD_DISTRICT_DIVISION_FK.sql` | schema |  |
| `V2026_03_16_001__SYNC_UHIS_CLINICAL_WORKFLOW.sql` | reference | schema change and data |
| `V2026_03_16_002__SYNC_UHIS_FORM_META.sql` | reference | schema change and data |
| `V2026_03_16_003__SYNC_UHIS_MENU.sql` | country | mentions bangladesh |
| `V2026_03_16_004__SYNC_UHIS_SYMPTOMS.sql` | country | mentions bangladesh |
| `V2026_03_17_000__SYNC_UHIS_CLINICAL_WORKFLOW_FOR_FORM_META_FK.sql` | country | mentions uhis, bangladesh |
| `V2026_03_17_001__SYNC_UHIS_FORM_META_UPDATES.sql` | country | |
| `V2026_03_17_003__SYNC_UHIS_FORM_META_20260317.sql` | country | mentions uhis |
| `V2026_03_17_004__SYNC_UHIS_CLINICAL_WORKFLOW_MENU_SYMPTOM_20260317.sql` | country | mentions uhis, bangladesh |
| `V2026_03_17_005__DEDUPE_HOUSEHOLD_REGISTRATION_FORM_META.sql` | reference |  |
| `V2026_03_17_006__DEDUPE_HOUSEHOLD_MEMBER_REGISTRATION_FORM_META.sql` | reference |  |
| `V2026_03_17_007__DEDUPE_SHASTIYA_KORMI_MENU.sql` | country | mentions bangladesh |
| `V2026_03_18_001__FORM_UPDATE.sql` | country | |
| `V2026_03_24_000__META_CODE_DETAILS_EYE_CARE.sql` | reference |  |
| `V2026_03_24_001__UPDATE_SHASTIYA_KORMI_MENU.sql` | country | country tables/name |
| `V2026_03_25_001__SHASTHYA_SHEBIKA_SS_ID_UNIQUE_ACTIVE_ONLY.sql` | schema |  |
| `V2026_03_26_001__ADD_FORGOT_PASSWORD_OPEN_URI.sql` | reference |  |
| `V2026_03_26_002__NURSE_API_PERMISSION.sql` | reference |  |
| `V2026_03_30_001__UPDATE_SHASTIYA_KORMI_MENU_DISPLAY_VALUES.sql` | country | country tables/name |
| `V2026_03_31_001__UPDATE_SHASTIYA_KORMI_MENU_DISPLAY_VALUES.sql` | country | country tables/name |
| `V2026_04_01_000__META_CODE_DETAILS_CATARACT.sql` | reference |  |
| `V2026_04_02_001__ADD_GET_HH_DATA_BY_REFERENCEIDS_API_PERMISSION.sql` | reference |  |
| `V2026_04_02_002__ADD_OFFLINE_SYNC_LOOKUP_INDEXES.sql` | schema |  |
| `V2026_04_05_001__ADD_HEALTH_CHECK_OPEN_URI.sql` | reference |  |
| `V2026_04_07_001__UPDATE_API_ROLE_PERMISSIONS.sql` | reference |  |
| `V2026_04_08_006__CONSOLIDATED_API_ROLE_PERMISSION_SYNC.sql` | reference |  |
| `V2026_04_08_009__CONSOLIDATED_API_ROLE_PERMISSION_FOLLOWUP.sql` | reference |  |
| `V2026_04_10_001__REVERT_NURSE_API_PERMISSION_TO_ROOT.sql` | reference |  |
| `V2026_04_14_001__ADD_FO_PO_MENU_COMMUNITY.sql` | country | mentions bangladesh |
| `V2026_04_15_001__SYNC_CHILD_ILLNESS_TYPE_SYMPTOM.sql` | reference | schema change and data; Bangladesh-program role names, review |
| `V2026_04_15_002__SEED_HOUSEHOLD_CONSENT_FORMS.sql` | country | mentions bangladesh |
| `V2026_04_16_001__SYNC_CHILD_ILLNESS_TYPE_OTHER_SYMPTOM.sql` | reference | schema change and data; Bangladesh-program role names, review |
| `V2026_04_17_001__UPDATE_HOUSEHOLD_CONSENT_FORMS.sql` | country | mentions bangladesh |
| `V2026_04_17_002__UPDATE_REPORT_ADMIN_GROUP_NAME.sql` | reference |  |
| `V2026_04_21_001__ADD_GET_ROOT_API_PERMISSION_FOR_OFFLINE_SERVICE.sql` | reference |  |
| `V2026_04_22_001__ASSIGN_REPORT_ADMIN_TO_SUPER_USER.sql` | reference |  |
| `V2026_05_04_001__UPDATE_SHASTIYA_KORMI_MENU_VALUES_ADD_MY_PATIENTS.sql` | country | country tables/name |
| `V2026_05_04_002__ADD_NURSE__ROLES_TO_API_ROLE_PERMISSIONS.sql` | reference | schema change and data |
| `V2026_05_05_001__FORM_META_UPDATE_FOR_NURSE.sql` | reference | schema change and data |
| `V2026_05_22_001__INSERT_CHCP_AND_HE_ROLES.sql` | country | mentions bangladesh |
| `V2026_05_25_001__ADD_NURSE_USER_SERVICE_API_PERMISSIONS.sql` | reference |  |
| `V2026_05_25_002__SEED_BANGLADESH_MEDICATION_LOOKUPS.sql` | country | mentions bangladesh |
| `V2026_05_25_003__RENAME_META_DATA_FOR_NURSE.sql` | reference |  |
| `V2026_05_27_001__ADD_META_CODE_DETAILS_FOR_CONFIRM_DIAGNOSIS.sql` | reference |  |
| `V2026_05_29_001__SEED_CFR_SERVICE_API_ROLE_PERMISSIONS.sql` | reference |  |
| `V2026_06_01_003__ADD_MENU_FOR_CHCP_HE.sql` | reference | Bangladesh-program role names, review |
| `V2026_06_02_002__ADD_AM_DM_ADMIN_MENU.sql` | country | mentions bangladesh |
| `V2026_06_02_003__ADD_REGION_TO_AM_DM_ADMIN_MENU.sql` | reference | Bangladesh-program role names, review |
| `V2026_06_02_004__UPDATE_NURSE_CONFIRM_DIAGNOSIS_FORM.sql` | reference |  |
| `V2026_06_06_001__ADD_ACTUATOR_OPEN_URIS.sql` | reference |  |
| `V2026_06_08_001__UPDATE_MENU_FOR_FO_PO_NURSE.sql` | reference | Bangladesh-program role names, review |
| `V2026_06_08_002__UPDATE_NURSE_CONFIRM_DIAGNOSIS_FORM_FOR_DOB.sql` | reference |  |
| `V2026_06_08_003__ADD_CALL_REGISTER_DETAIL_FIELDS_FROM_OFFLINE_PAYLOAD.sql` | schema |  |
| `V2026_06_09_001__UPDATE_EYE_CARE_CATARACT_AND_PO_FO_MENU_META.sql` | reference | Bangladesh-program role names, review |
| `V2026_06_10_001__REMOVE_UNUSED_SPICE_ROLES.sql` | reference |  |
| `V2026_06_10_002__UPDATE_BANGLADESH_COUNTRY_ROLE_MAPPINGS.sql` | country | mentions bangladesh |
| `V2026_06_10_010__UPDATE_ENROLLMENT_FORM_INPUT.sql` | reference |  |
| `V2026_06_11_001__CREATE_DATA_MIGRATION_USER.sql` | sample | creates datamigration@test.com for the migration tooling |
| `V2026_06_11_002__UPDATE_AM_DM_SUITE_ACCESS_TO_ADMIN.sql` | reference | Bangladesh-program role names, review |
| `V2026_06_11_003__UPDATE_AM_DM_USER_SUITE_ACCESS_TO_ADMIN.sql` | reference | Bangladesh-program role names, review |
| `V2026_06_12_001__UPDATE_MY_PATIENTS_MENU_LABEL.sql` | reference |  |
| `V2026_06_14_001__INSERT_HO_ROLE.sql` | country | mentions bangladesh |
| `V2026_06_14_002__ADD_HO_ADMIN_MENU.sql` | country | mentions bangladesh |
| `V2026_06_16_001__UPDATE_REPORT_ADMIN_LEVEL.sql` | reference |  |
| `V2026_06_17_000__RECOMMENED_MEDICATION_LABTEST_NURSE_ROLE_PERMISSION_CHANGES.sql` | reference | schema change and data |
| `V2026_06_18_001__UPDATE_NCD_EYE_CARE_CATARACT_CONDITIONS.sql` | reference |  |
| `V2026_06_20_001__ADD_TELE_SUPPORT_MENU_FOR_NURSE.sql` | reference |  |
| `V2026_06_27_000__Fix_Blood_Glucose_Lab_Test_Form_Input.sql` | reference |  |
| `V2026_06_30_000__UPDATE_RECOMMENDED_MEDICATION_AND_LABTEST.sql` | reference |  |
| `V2026_06_30_001__ADD_REPORT_ROLES_USER_SERVICE_API_PERMISSIONS.sql` | reference |  |
| `V2026_07_03_000__UPDATE_DIAGNOSIS_MASTER_DATA.sql` | reference |  |
| `V2026_07_06_001__CREATE_SK_PO_TABLE.sql` | country | country tables/name |
| `V2026_07_07_001__DISABLE_TELE_SUPPORT_AND_SK_MY_PATIENTS.sql` | country | country tables/name |
| `V2026_07_09_000__SEED_ENROLLMENT_CULTURE_CONSENT_FORM.sql` | country | mentions bangladesh |
| `V2026_07_10_000__Fix_Enrollment_Gender_Other_Option_Label.sql` | reference |  |
| `V2026_07_10_001__UPDATE_MENU_FOR_NURSE_ADD_REGISTRATION.sql` | reference |  |
| `V2026_07_17_001__ENABLE_TELE_SUPPORT_AND_SK_MY_PATIENTS.sql` | country | country tables/name |
| `V2026_07_20_001__ADD_TELE_SUPPORT_PATIENT_RECORD_API_PERMISSION.sql` | reference |  |
| `V2026_07_21_001__INSERT_TECHNICAL_AND_NON_TECHNICAL_TELECOUNSELOR_ROLES.sql` | country | mentions bangladesh |
| `V2026_07_21_002__CREATE_USER_DIVISION_TABLE.sql` | schema |  |
| `V2026_07_26_001__ADD_CALL_TYPE_TO_CALL_REGISTER.sql` | schema |  |
| `V2026_07_27_000__ADD_UPDATE_PRESCRIBED_FACILITY_API_PERMISSION.sql` | reference |  |
| `V2026_07_29_001__REMOVE_TELE_SUPPORT_MENU_FOR_NURSE.sql` | reference |  |
| `V2026_07_30_001__MARK_ALL_FOLLOW_UPS_COMPLETED.sql` | reference |  |
| `V2026_07_31_001__ENABLE_TELE_SUPPORT_MENU_FOR_NURSE.sql` | reference |  |
| `V2026_08_01_001__CREATE_AUDIT_LOG_TABLE.sql` | schema |  |
| `V2026_08_03_000__ADD_TELE_SUPPORT_MENU_FOR_TELECOUNSELOR_ROLES.sql` | reference |  |
| `V2026_08_06_001__SET_SK_PO_REPLICA_IDENTITY.sql` | schema |  |
| `V2026_08_07_001__ADD_DISTRICT_CODE_CONSTRAINTS.sql` | schema |  |
| `V2026_08_10_001__ADD_INDEXES_TO_V1_BASELINE_TABLES.sql` | schema |  |
| `V2026_08_17_001__REMOVE_UNUSED_COMMUNITY_PROFILE_AND_PEER_SUPERVISOR_APIS.sql` | reference | Bangladesh-program role names, review |
| `V2026_08_18_001__ADD_LOCATION_CODE_PARENT_UNIQUE.sql` | schema |  |
| `V2026_08_20_000__ADD_OFFLINE_SYNC_TXN_ID.sql` | schema |  |
| `V2026_08_24_999__SYNC_SEEDED_ID_SEQUENCES.sql` | schema | aligns id sequences after explicit-id seeds |
| `V2026_08_25_000__ADD_OTHER_SERVICES_CLINICAL_WORKFLOW.sql` | reference |  |
| `V2026_08_27_000__ADD_OTHER_SERVICES_SCREENING_FORM_META.sql` | reference |  |
| `V2026_08_28_000__LINK_OTHER_SERVICES_TO_ALL_HEALTH_FACILITIES.sql` | reference |  |
| `V2026_09_03_000__REMOVE_UNUSED_API_ROLE_PERMISSIONS.sql` | reference |  |
| `V2026_09_03_001__REMOVE_UNUSED_SPICE_SERVICE_API_ROLE_PERMISSIONS.sql` | reference |  |
| `V2026_09_09_000__CREATE_PRE_SYNC_FILE_TABLE.sql` | schema |  |
| `V2026_09_11_000__ADD_OFFLINE_SYNC_GET_UPDATE_INDEXES.sql` | schema |  |
| `V2026_09_11_001__ADD_PRE_SYNC_FILE_COLLECTION.sql` | reference | schema change and data |
| `V2026_09_17_000__RENAME_OTHER_SERVICES_TO_COMMUNICABLE_DISEASES.sql` | reference |  |
| `V2026_09_22_000__ADD_EFFECTIVE_DATED_USER_VILLAGE_HISTORY.sql` | reference | schema change and data |
| `V2026_09_22_001__ADD_EFFECTIVE_DATES_TO_SS_SUB_VILLAGE.sql` | reference | schema change and data; Bangladesh-program role names, review |
| `V2026_09_22_002__ADD_MIGRATION_IMPERSONATOR_ROLE.sql` | reference |  |
| `V2026_09_22_003__ADD_PO_DASHBOARD_COUNT_API_PERMISSION.sql` | reference | Bangladesh-program role names, review |
| `V2026_09_22_004__ADD_PO_FO_VILLAGE_LOOKUP_API_PERMISSIONS.sql` | reference | Bangladesh-program role names, review |
| `V2026_09_23_000__ADD_FO_DASHBOARD_COUNT_API_PERMISSION.sql` | reference | Bangladesh-program role names, review |
| `V2026_10_01_000__ADD_NCD_360_CLINICAL_WORKFLOW.sql` | reference |  |
| `V2026_10_01_001__LINK_NCD_360_TO_ALL_HEALTH_FACILITIES.sql` | reference |  |
| `V2026_10_12_000__ADD_SS_REMOVE_BY_KORMI_API_PERMISSION.sql` | reference | Bangladesh-program role names, review |
| `V2026_10_12_001__ADD_PASSWORD_HASH.sql` | schema |  |
| `V2026_10_13_000__MOVE_VILLAGE_SEQUENCES_TO_VILLAGE_SEQUENCE_TABLE.sql` | reference | schema change and data |
| `V2026_10_19_000__ADD_FAILED_SYNC_SIDE_MENU_FOR_SUPER_USER_SUPER_ADMIN.sql` | reference |  |
| `V2026_10_22_000__ADD_MISSING_INDEXES_UHIS_2709.sql` | schema |  |
| `V2026_10_23_000__ADD_OFFLINE_SYNC_MANUAL_RETRY_COUNT.sql` | schema |  |
| `V2026_10_24_000__CREATE_PERSISTENT_SESSION.sql` | reference | schema change and data |
| `V2026_10_27_000__ADD_COUNTRY_WIDE_REGION_LOOKUP_API_PERMISSIONS.sql` | reference |  |
| `V2026_10_27_001__ADD_MEMBER_TRANSFER_SEARCH_API_PERMISSIONS.sql` | reference |  |
| `V2026_10_30_000__ADD_OFFLINE_SYNC_OUTBOX.sql` | schema |  |
| `V2026_10_30_001__CREATE_DEVICE_BINDING_TABLES.sql` | schema |  |
| `V2026_10_30_002__ADD_DEVICE_UNBIND_API_PERMISSION.sql` | reference |  |
| `V2026_11_01_001__DEVICE_DETAILS_VERSIONS_AND_DEACTIVATE.sql` | reference | schema change and data |
| `V2026_11_01_002__ADD_DEVICE_WHITELIST_API_PERMISSIONS.sql` | reference |  |
| `V2026_11_02_001__DEVICE_LOOKUP_AND_UNBIND_MANAGER_ROLES.sql` | reference |  |
| `V2026_11_02_002__DEVICE_BINDING_UNIQUE_INDEXES.sql` | reference | schema change and data |
| `V2026_11_02_003__ADD_DEVICE_WHITELIST_SIDE_MENU_FOR_SUPER_USER_SUPER_ADMIN.sql` | reference |  |
| `V2026_11_03_000__ADD_OFFLINE_SYNC_OUTBOX_FAILED_INDEX.sql` | schema |  |
| `V2026_11_03_001__CREATE_USER_RESYNC_REQUEST_TABLE.sql` | schema |  |
| `V2026_11_03_002__ADD_REMOTE_RESYNC_API_PERMISSIONS.sql` | reference |  |
| `V2026_11_03_003__ADD_RESYNC_LIST_API_PERMISSION.sql` | reference |  |
| `V2026_11_05_000__FIX_OFFLINE_SYNC_OUTBOX_MESSAGE_BODY_NULLABLE.sql` | schema |  |
| `V2026_11_12_000__CREATE_OFFLINE_SYNC_ARCHIVE_TABLES.sql` | schema |  |
| `V2026_11_18_000__ALTER_SK_PO_FOR_PO_CENTRIC_MAPPING.sql` | schema | `sk_po` gets a surrogate key and effective-dating columns |
| `V2026_11_18_001__BACKFILL_SK_PO_MARKER_ROWS.sql` | reference | data only: one marker row per existing Program Organizer |
| `V2026_11_20_000__RETIRE_SEED_USER_LEGACY_PASSWORD.sql` | reference | data only: the seed super user's legacy password |
| `V2026_11_28_000__ADD_SYNC_HEALTH_USER_INDEXES.sql` | schema | indexes for the per-user sync health lookups |
| `V2026_12_02_000__ADD_ROLE_GEO_SCOPE_LEVEL.sql` | schema | `role.geo_scope_level` (NONE, DIVISION, DISTRICT, CHIEFDOM); backfilled for the area, divisional and HO roles |
| `V2026_12_04_000__ADD_ROLE_GEO_SCOPE_LEVEL_FOR_TELECOUNSELOR_AND_HE.sql` | reference | data only: geo scope level for the telecounsellor and HE roles |
| `V2026_12_08_000__ADD_FORGET_PASSWORD_TOKEN_EXPIRES_AT.sql` | schema | expiry column for the opaque password-reset token; clears outstanding reset links |
| `V2026_12_08_001__ADD_ROLE_GEO_SCOPE_LEVEL_CHECK_CONSTRAINT.sql` | schema | check constraint limiting `role.geo_scope_level` to the four allowed values |
| `V2026_10_27_002__CREATE_CLINICAL_WORKFLOW_MANIFEST.sql` | reference | schema change and data: create clinical workflow manifest |
| `V2026_10_27_003__MENU_UNIQUE_ROLE_COUNTRY_APP_TYPES.sql` | schema | menu unique role country app types |
| `V2026_10_27_004__ADD_MENU_ADMIN_API_PERMISSION.sql` | reference | data only: add menu admin api permission |
| `V2026_10_28_000__CREATE_FORM_DEFINITION.sql` | reference | schema change and data: create form definition |
| `V2026_10_29_000__ADD_META_VALUES_API_PERMISSION.sql` | reference | data only: add meta values api permission |
| `V2026_10_29_001__ADD_SYMPTOM_VALUES_API_PERMISSION.sql` | reference | data only: add symptom values api permission |
| `V2026_11_10_000__REFRESH_FORM_META_FROM_BASELINE.sql` | reference | schema change and data: refresh form meta from baseline |
| `V2026_11_10_001__ADD_MISSING_FORM_META_FROM_BASELINE.sql` | reference | data only: add missing form meta from baseline |
| `V2026_11_10_002__ADD_CLINICAL_FORMS_API_PERMISSION.sql` | reference | data only: add clinical forms api permission |
| `V2026_11_10_003__ATTACH_SUMMARY_FORMS_TO_WORKFLOWS.sql` | reference | data only: attach summary forms to workflows |
| `V2026_11_10_004__ADD_WORKFLOW_RULES_API_PERMISSION.sql` | reference | data only: add workflow rules api permission |
| `V2026_11_10_005__ADD_ANC_GESTATIONAL_CONTEXT_RULES.sql` | reference | data only: add anc gestational context rules |
| `V2026_11_10_006__ADD_CHILD_AGE_CONTEXT_RULES.sql` | reference | data only: add child age context rules |
| `V2026_11_10_007__CREATE_RISK_BAND_SET.sql` | reference | schema change and data: create risk band set |
| `V2026_11_10_008__ADD_RISK_BANDS_API_PERMISSION.sql` | reference | data only: add risk bands api permission |
| `V2026_11_10_009__ADD_CVD_CHART_API_PERMISSION.sql` | reference | data only: add cvd chart api permission |
| `V2026_11_11_000__ADD_WORKFLOWS_SIDE_MENU_FOR_SUPER_USER_SUPER_ADMIN.sql` | reference | data only: add workflows side menu for super user super admin |
| `V2026_12_13_000__ADD_MULTI_DISTRICT_ADMIN_MODULE_API_PERMISSIONS.sql` | reference | data only: add multi district admin module api permissions |
| `V2026_12_14_002__CREATE_ROLE_UI_PERMISSION.sql` | reference | schema change and data: create role ui permission |
| `V2026_12_15_001__SET_TELECOUNSELOR_GEO_SCOPE_DISTRICT.sql` | reference | data only: set telecounselor geo scope district |
| `V2026_12_15_004__MARK_VISIT_QUESTIONS_FOR_WORKFLOW_BUILDER.sql` | reference | data only: mark visit questions for workflow builder |
| `V2026_12_15_005__ADD_TELE_SUPPORT_WORKFLOW_ITEM.sql` | reference | data only: add tele support workflow item |
| `V2026_12_15_007__ADD_PROGRAM_ADMIN_ROLE.sql` | reference | data only: add program admin role |
| `V2026_12_15_008__SEED_WORKFLOW_TILE_LABELS.sql` | reference | data only: seed workflow tile labels |
| `V2026_12_16_007__ADD_DSO_HO_API_PERMISSIONS_FOR_HF_USER_ADD_AND_DEACTIVATE.sql` | reference | data only: add dso ho api permissions for hf user add and deactivate |
| `V2026_12_16_100__TELE_SUPPORT_NEEDS_NCD_SERVICE.sql` | reference | data only: tele support needs ncd service |
| `V2026_12_16_101__CHILD_LIST_FOLLOWS_PREGNANCY_OUTCOME.sql` | reference | data only: child list follows pregnancy outcome |
| `V2026_12_16_102__WORKFLOW_BUILDER_API_PERMISSIONS.sql` | reference | data only: workflow builder api permissions |
| `V2026_12_16_103__CREATE_WORKFLOW_CATALOG.sql` | reference | schema change and data: create workflow catalog |
| `V2026_12_17_001__GRANT_CHCP_PATIENT_DETAILS_AND_PO_FO_INTERNAL_CALL_PERMISSIONS.sql` | reference | data only: grant chcp patient details and po fo internal call permissions |
| `V2026_12_18_000__REVOKE_DSO_PUT_ORGANIZATION_UPDATE.sql` | reference | data only: revoke dso put organization update |
| `V2026_12_18_001__ADD_TELE_SUPPORT_DASHBOARD_COUNT_API_PERMISSION.sql` | reference | data only: add tele support dashboard count api permission |
| `V2026_12_18_002__GRANT_TELE_SUPPORT_ROLES_SCREENING_DASHBOARD_COUNT.sql` | reference | data only: grant tele support roles screening dashboard count |
| `V2026_12_21_000__ADD_FORM_DEFINITION_LOCK_VERSION.sql` | schema | add form definition lock version |
| `V2026_12_21_001__CHILD_LIST_MOVE_ONLY_WHEN_BUILDER_ON.sql` | reference | data only: child list move only when builder on |
| `V2026_12_21_002__ADD_DASHBOARD_MENU_FOR_HE_AND_TELECOUNSELOR.sql` | reference | data only: add dashboard menu for he and telecounselor |
| `V2026_12_21_003__ADD_ROLE_TELE_SUPPORT_FLAG.sql` | schema + reference | role flag for the Tele Support dashboard KPIs, set on six roles |
| `V2026_12_22_000__HEALTH_FACILITY_WORKFLOW_ITEMS_API_PERMISSION.sql` | reference | data only: health facility workflow items api permission |
| `V2026_12_22_001__GRANT_SHASTIYA_KORMI_IMMUNISATION_PERMISSIONS.sql` | reference | data only: grant shastiya kormi immunisation permissions |
| `V2026_12_22_002__NCD_TELE_SUPPORT_KPI_ITEMS.sql` | reference | data only: ncd tele support kpi items |
| `V2026_12_22_003__REVOKE_SK_CHCP_DASHBOARD_COUNT_API_PERMISSIONS.sql` | reference | data only: revoke sk chcp dashboard count api permissions |
| `V2026_12_23_000__REFRESH_FORM_META_FROM_BUNDLE.sql` | reference | data only: refresh form metadata from the app bundle |
| `V2026_12_24_000__GRANT_TELE_SUPPORT_PATIENT_RECORD_INTERNAL_CALL_PERMISSIONS.sql` | reference | data only: grant tele support patient record internal call permissions |
| `V2026_12_24_001__ADD_SPICE_LINK_MEMBERS_BY_ID_API_PERMISSION.sql` | reference | data only: add spice link members by id api permission |
| `V2026_12_24_002__GRANT_TELE_SUPPORT_PRESCRIPTION_AND_CALLER_INTERNAL_CALL_PERMISSIONS.sql` | reference | data only: grant tele support prescription and caller internal call permissions |
| `V2026_12_28_000__REMOVE_UNUSED_MEDICATION_META_CODES.sql` | reference | data only: remove unused medication meta codes |
