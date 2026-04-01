-- Added API role permission for the Nurse Role.
UPDATE API_ROLE_PERMISSION ARP
SET
    API = API || ARRAY['NURSE']
WHERE
    ARP."type" = 'API_PERMISSION'
  AND ARP.API = '/'
  AND ARP.ROLES::TEXT NOT LIKE '%NURSE%';


-- Added Menus for Nurse Role.
INSERT INTO
    PUBLIC.MENU (
    ROLE_NAME,
    MENU,
    META,
    META_FORMS,
    JSON_DISPLAY_VALUES,
    CREATED_BY,
    UPDATED_BY,
    CREATED_AT,
    UPDATED_AT,
    IS_ACTIVE,
    IS_DELETED,
    COUNTRY_ID,
    APP_TYPES
)
VALUES
    (
        'NURSE',
        '[{"name": "SCREENING", "type": "main", "order": 1, "displayValue": "স্ক্রীনিং"}, {"name": "REGISTRATION", "type": "main", "order": 2, "displayValue": "রেজিস্ট্রেশন"}, {"name": "DISPENSE", "type": "main", "order": 3, "displayValue": "বিতরণ"}, {"name": "DASHBOARD", "type": "main", "order": 4, "displayValue": "ড্যাশবোর্ড"}]',
        '{Symptoms,MedicalCompliance,Reasons,MetaData,DosageFrequency,DosageForm,unit,DosageFrequency,DosageForm,unit,Diagnosis,UnionFilter,VillageFilter}',
        NULL,
        NULL,
        1,
        1,
        NOW(),
        NOW(),
        TRUE,
        FALSE,
        1,
        '{COMMUNITY}'
    );