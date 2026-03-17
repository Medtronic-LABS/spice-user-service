-- Seed missing Bangladesh household mobile metadata from baseline dump content.
-- This restores Add Household UI forms and localized consent payloads.

WITH form_payload AS (
    SELECT
        'household_registration'::varchar AS form_type,
        $HH_REG$
{
  "formLayout": [
    {
      "familyOrder": 0,
      "id": "householdInformation",
      "title": "Household Information",
      "titleCulture": "পরিবারের তথ্য",
      "viewType": "CardView"
    },
    {
      "condition": [],
      "defaultValue": null,
      "errorMessage": "Please select Union",
      "family": "householdInformation",
      "fieldName": "Union",
      "titleCulture": "ইউনিয়ন",
      "id": "village_id",
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "localDataCache": "village_id",
      "title": "Union",
      "orderId": 1,
      "viewType": "Spinner",
      "visibility": "gone"
    },
    {
      "condition": [],
      "defaultValue": null,
      "errorMessage": "Please select SS",
      "family": "householdInformation",
      "fieldName": "SS Name",
      "id": "shasthya_shebika_id",
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "localDataCache": "shasthya_shebika_id",
      "dependentID": "sub_village_id",
      "title": "SS Name",
      "titleCulture": "স্বাস্থ্য সেবিকার নামঃ",
      "orderId": 2,
      "viewType": "Spinner",
      "visibility": "visible"
    },
    {
      "condition": [],
      "defaultValue": null,
      "errorMessage": "Please select Village",
      "family": "householdInformation",
      "fieldName": "Village",
      "id": "sub_village_id",
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "localDataCache": "sub_village_id",
      "title": "Village",
      "titleCulture": "গ্রাম",
      "orderId": 3,
      "viewType": "Spinner",
      "visibility": "visible"
    },
    {
      "condition": [],
      "defaultValue": null,
      "errorMessage": "Please select Household Type",
      "family": "householdInformation",
      "fieldName": "Household Type",
      "id": "household_type",
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": false,
      "isNeededDefault": true,
      "optionsList": [
        {
          "id": "BRACVO",
          "name": "BRAC VO",
          "cultureValue": "BRAC VO"
        },
        {
          "id": "BRACNVO",
          "name": "NVO",
          "cultureValue": "NVO"
        }
      ],
      "title": "Household Type",
      "titleCulture": "খানার ধরণ",
      "orderId": 4,
      "viewType": "Spinner",
      "visibility": "visible"
    },
    {
      "family": "householdInformation",
      "fieldName": "Household Number",
      "hint": "Enter Household Number",
      "id": "household_number",
      "inputType": 96,
      "isEnabled": false,
      "isMandatory": false,
      "isNeededDefault": true,
      "isNotDefault": false,
      "orderId": 5,
      "title": "Household Number",
      "titleCulture": "খানা নাম্বার",
      "viewType": "EditText",
      "visibility": "visible"
    },
    {
      "family": "householdInformation",
      "fieldName": "Total Members",
      "hint": "Enter Total Members",
      "hintCulture": "মোট সদস্য সংখ্যা লিখুন",
      "id": "total_members",
      "inputType": 3,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "isNotDefault": false,
      "isSummary": true,
      "orderId": 6,
      "maxLength": 2,
      "minValue": 0,
      "title": "Total Members",
      "titleCulture": "খানার মোট সদস্য সংখ্যা",
      "viewType": "EditText",
      "visibility": "visible"
    },
    {
      "family": "householdInformation",
      "fieldName": "Monthly Income",
      "hint": "Enter Monthly Income",
      "hintCulture": "মাসিক আয় লিখুন",
      "id": "monthly_income",
      "inputType": 3,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "isNotDefault": false,
      "isSummary": true,
      "orderId": 7,
      "maxLength": 10,
      "minValue": 0,
      "title": "Monthly Income",
      "titleCulture": "খানার মাসিক আয় (টাকায়)",
      "viewType": "EditText",
      "visibility": "visible"
    },
    {
      "family": "householdInformation",
      "fieldName": "Persons with disability in the HH",
      "hintCulture": "সংখ্যা যোগ করুন",
      "id": "disability_persons_count",
      "inputType": 3,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "isNotDefault": false,
      "isSummary": true,
      "orderId": 9,
      "minValue": 0,
      "title": "Persons with disability in the HH",
      "titleCulture": "খানায় প্রতিবন্ধী ব্যক্তির সংখ্যা",
      "viewType": "EditText",
      "visibility": "visible",
      "isInfo": "visible",
      "infoTitle": "Who has great difficulty or cannot see, hear, walk, climb, do things independently, remember, concentrate, communicate, or understand others",
      "infoTitleCulture": "যার খুব অসুবিধা হয় অথবা সে দেখতে, শুনতে, হাঁটতে, আরোহণ করতে, স্বাধীনভাবে কিছু করতে, মনে রাখতে, মনোযোগ দিতে, যোগাযোগ করতে বা অন্যদের বোঝাতে পারে না"
    }
  ]
}

$HH_REG$::text AS form_input,
        ARRAY['COMMUNITY']::varchar[] AS app_types

    UNION ALL

    SELECT
        'household_member_registration'::varchar AS form_type,
        $HH_MEMBER$
{
  "formLayout": [
    {
      "familyOrder": 0,
      "id": "bioData",
      "title": "Bio Data",
      "titleCulture": "ব্যক্তিগত তথ্য",
      "viewType": "CardView"
    },
    {
      "condition": [
        {
          "eqList": [
            "nid",
            "brn"
          ],
          "targetId": "national_id",
          "visibility": "visible"
        }
      ],
      "defaultValue": null,
      "errorMessage": "Please select ID Type",
      "cultureErrorMessage": "অনুগ্রহ করে আইডির ধরন নির্বাচন করুন",
      "family": "bioData",
      "fieldName": "idType",
      "id": "id_type",
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "optionsList": [
        {
          "id": "nid",
          "name": "National ID",
          "cultureValue": "জাতীয় পরিচয়পত্র (NID) (≥১৮ বছর)"
        },
        {
          "id": "brn",
          "name": "BRN",
          "cultureValue": "জন্ম নিবন্ধন আইডি (Birth Reg ID) (<১৮ বছর)"
        },
        {
          "id": "na",
          "name": "Not Available",
          "cultureValue": "জন্ম নিবন্ধন নম্বর"
        }
      ],
      "title": "ID Type",
      "titleCulture": "আইডির ধরন",
      "orderId": 1,
      "viewType": "Spinner",
      "visibility": "visible"
    },
    {
      "family": "bioData",
      "fieldName": "National ID",
      "hint": "Enter National ID",
      "hintCulture": "জাতীয় পরিচয়পত্র নম্বর লিখুন",
      "id": "national_id",
      "inputType": 96,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "orderId": 2,
      "title": "National ID",
      "titleCulture": "জাতীয় পরিচয়পত্র (NID) (≥১৮ বছর)",
      "viewType": "EditText",
      "visibility": "gone"
    },
    {
      "family": "bioData",
      "fieldName": "Name",
      "hint": "Enter Name",
      "hintCulture": "নাম লিখুন",
      "id": "name",
      "inputType": 96,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "orderId": 3,
      "title": "Name",
      "titleCulture": "নাম",
      "viewType": "EditText",
      "visibility": "visible"
    },
    {
      "family": "bioData",
      "fieldName": "Mobile Number",
      "hint": "Enter Mobile Number",
      "hintCulture": "মোবাইল নম্বর লিখুন",
      "id": "phone_number",
      "inputType": 3,
      "isEnabled": true,
      "maxLength": 11,
      "minLength": 1,
      "isMandatory": true,
      "isNeededDefault": true,
      "orderId": 9,
      "title": "Mobile Number",
      "titleCulture": "মোবাইল নম্বর",
      "viewType": "EditText",
      "visibility": "visible",
      "optionType": "phoneNumberWithoutCountryCode",
      "startsWith": [
        "01"
      ]
    },
    {
      "disableFutureDate": true,
      "family": "bioData",
      "fieldName": "Age",
      "id": "date_of_birth",
      "isEnabled": true,
      "maxAge": 130,
      "isMandatory": true,
      "isNeededDefault": true,
      "isSummary": true,
      "title": "Date of Birth",
      "titleCulture": "জন্ম তারিখ",
      "hint": "DD/MM/YYYY",
      "hintCulture": "দিন/মাস/বছর",
      "viewType": "Age",
      "orderId": 4,
      "visibility": "visible"
    },
    {
      "errorMessage": "Please select a valid option",
      "cultureErrorMessage": "অনুগ্রহ করে একটি সঠিক অপশন নির্বাচন করুন",
      "family": "bioData",
      "fieldName": "Gender",
      "id": "gender",
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "isSummary": true,
      "orderId": 5,
      "optionsList": [
        {
          "name": "Male",
          "cultureValue": "পুরুষ",
          "id": "male"
        },
        {
          "name": "Female",
          "cultureValue": "মহিলা",
          "id": "female"
        },
        {
          "id": "Other",
          "name": "Other",
          "cultureValue": "অন্যান্য"
        }
      ],
      "title": "Gender",
      "titleCulture": "লিঙ্গ",
      "viewType": "SingleSelectionView",
      "visibility": "visible"
    },
    {
      "family": "bioData",
      "id": "guardian",
      "isEnabled": true,
      "isMandatory": true,
      "orderId": 6,
      "title": "Guardian Name",
      "titleCulture": "মাতা/ অভিভাবকের নাম",
      "hint": "Drop down list of all registered members from the house",
      "hintCulture": "ঘরের সকল নিবন্ধিত সদস্যদের ড্রপডাউন তালিকা",
      "viewType": "Spinner",
      "visibility": "gone",
      "localDataCache": "guardian"
    },
    {
      "errorMessage": "Please select a valid option",
      "cultureErrorMessage": "অনুগ্রহ করে একটি সঠিক অপশন নির্বাচন করুন",
      "family": "bioData",
      "fieldName": "Marital Status",
      "id": "maritalStatus",
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "isSummary": true,
      "orderId": 7,
      "optionsList": [
        {
          "name": "Married",
          "cultureValue": "বিবাহিত",
          "id": "married"
        },
        {
          "name": "Single",
          "cultureValue": "একক (বিচ্ছিন্ন/বিবাহবিচ্ছেদ/সঙ্গী মৃত)",
          "id": "single"
        },
        {
          "id": "unmarried",
          "name": "Unmarried",
          "cultureValue": "অবিবাহিত"
        }
      ],
      "title": "Marital Status",
      "titleCulture": "বৈবাহিক অবস্থা",
      "viewType": "SingleSelectionView",
      "visibility": "visible",
      "isInfo": "visible",
      "infoTitle": "Select single if (Separated/Divorced/Partner deceased)",
      "infoTitleCulture": "একক (বিচ্ছিন্ন/বিবাহবিচ্ছেদ/সঙ্গী মৃত) হলে 'একক' নির্বাচন করুন"
    },
    {
      "errorMessage": "Please select a valid option",
      "cultureErrorMessage": "অনুগ্রহ করে একটি সঠিক অপশন নির্বাচন করুন",
      "family": "bioData",
      "fieldName": "Disability",
      "id": "disability",
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "isSummary": true,
      "orderId": 8,
      "optionsList": [
        {
          "name": "Present",
          "cultureValue": "Present",
          "id": "present"
        },
        {
          "name": "Absent",
          "cultureValue": "Absent",
          "id": "absent"
        }
      ],
      "title": "Disability",
      "titleCulture": "বিকলাঙ্গতা",
      "viewType": "SingleSelectionView",
      "visibility": "visible",
      "isInfo": "visible",
      "infoTitle": "Who has great difficulty or cannot see, hear, walk, climb, do things independently",
      "infoTitleCulture": "যার খুব অসুবিধা হয় অথবা সে স্বাধীনভাবে দেখতে, শুনতে, হাঁটতে, আরোহণ করতে, কিছু করতে পারে না"
    },
    {
      "family": "bioData",
      "fieldName": "Is Household Head",
      "id": "is_house_hold_head",
      "isEnabled": true,
      "isMandatory": false,
      "isNeededDefault": true,
      "orderId": 10,
      "title": "Is Household Head",
      "titleCulture": "পরিবারের প্রধান কি না",
      "viewType": "CheckBox",
      "visibility": "gone"
    }
  ]
}
$HH_MEMBER$::text AS form_input,
        ARRAY['COMMUNITY']::varchar[] AS app_types
)
, updated_form_meta AS (
    UPDATE public.form_meta fm
    SET form_input = fp.form_input,
        is_active = true,
        updated_by = 1,
        updated_at = CURRENT_TIMESTAMP
    FROM form_payload fp
    WHERE lower(fm.form_type) = lower(fp.form_type)
      AND fm.is_deleted = false
      AND (fm.form_input IS NULL OR btrim(fm.form_input) = '')
    RETURNING fm.id
)
INSERT INTO public.form_meta (
    form_input,
    form_type,
    clinical_workflow_id,
    is_active,
    is_deleted,
    created_by,
    updated_by,
    created_at,
    updated_at,
    app_types
)
SELECT
    fp.form_input,
    fp.form_type,
    NULL,
    true,
    false,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    fp.app_types
FROM form_payload fp
WHERE NOT EXISTS (
    SELECT 1
    FROM public.form_meta fm
    WHERE lower(fm.form_type) = lower(fp.form_type)
      AND fm.is_deleted = false
);

WITH bangladesh AS (
    SELECT
        c.id AS country_id,
        c.tenant_id
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_active = true
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
), consent_payload AS (
    SELECT
        'household'::varchar AS type,
        $HH_CONSENT_EN$
<section class="consent-text">
  <p>
    I, <strong>(Name of the Community Health Worker)</strong>, am a health worker of the BRAC Health Programme.
    Through this programme, primary healthcare services are provided for mothers and children, along with basic
    services for non-communicable diseases. As part of this service activity, we would like to collect some personal
    and health-related information about you and your family.
  </p>

  <p>
    The collected information may be used in the future by BRAC and other social development organizations for
    primary healthcare service delivery, social development, analysis, reporting, and research purposes. However,
    this information will never be used for any purpose that could harm you or your family, and your identity will be
    kept completely confidential.
  </p>

  <p>
    You, <strong>(Name of the member being registered)</strong>, age <strong>(age of the registered member)</strong>,
    do you give your consent for the information you provide to be used for the purposes mentioned above?
  </p>

  <p>
    If you agree, please click on <strong>&lsquo;Accept Terms and Conditions&rsquo;</strong>.
  </p>
</section>
$HH_CONSENT_EN$::text AS form_input

    UNION ALL

    SELECT
        'householdCulture'::varchar AS type,
        $HH_CONSENT_BN$
<section class="consent-text">
  <p>
    আমি <strong>(স্বাস্থ্যকর্মীর নাম)</strong>, ব্র্যাক স্বাস্থ্য কর্মসূচির একজন স্বাস্থ্যকর্মী। এই কর্মসূচির মাধ্যমে মা ও শিশুর প্রাথমিক স্বাস্থ্যসেবার পাশাপাশি অসংক্রামক রোগের প্রাথমিক সেবাও প্রদান করা হয়। এই সেবা কার্যক্রমের অংশ হিসেবে আমরা আপনার এবং আপনার পরিবারের কিছু ব্যক্তিগত ও স্বাস্থ্যসংক্রান্ত তথ্য সংগ্রহ করতে চাই।
  </p>

  <p>
    সংগ্রহকৃত তথ্য ব্র্যাক এবং অন্যান্য সামাজিক উন্নয়ন সংস্থার প্রাথমিক স্বাস্থ্যসেবা প্রদান, সামাজিক উন্নয়ন, বিশ্লেষণ, প্রতিবেদন ও গবেষণার কাজে ভবিষ্যতে ব্যবহার করা হতে পারে। তবে এই তথ্য কখনোই আপনার বা আপনার পরিবারের ক্ষতি হতে পারে এমন কোনো কাজে ব্যবহার করা হবে না এবং আপনার পরিচয় সম্পূর্ণ গোপন রাখা হবে।
  </p>

  <p>
    আপনি, <strong>(নিবন্ধনকৃত সদস্যের নাম)</strong>, বয়স <strong>(নিবন্ধনকৃত সদস্যের বয়স)</strong>, আপনার প্রদত্ত তথ্য উপরে উল্লিখিত কাজে ব্যবহারের জন্য কি সম্মতি দেন?
  </p>

  <p>
    সম্মত থাকলে অনুগ্রহ করে <strong>“শর্তাবলী গ্রহণ করুন”</strong> বাটনে ক্লিক করুন।
  </p>
</section>
$HH_CONSENT_BN$::text AS form_input
)
INSERT INTO public.country_customization (
    form_input,
    type,
    category,
    is_default,
    tenant_id,
    country_id,
    created_by,
    updated_by,
    created_at,
    updated_at,
    is_deleted,
    is_active,
    culture_id,
    clinical_workflow_id
)
SELECT
    cp.form_input,
    cp.type,
    'Consent_form',
    true,
    COALESCE(b.tenant_id, b.country_id),
    b.country_id,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    false,
    true,
    NULL,
    NULL
FROM bangladesh b
CROSS JOIN consent_payload cp
WHERE NOT EXISTS (
    SELECT 1
    FROM public.country_customization cc
    WHERE cc.country_id = b.country_id
      AND lower(cc.type) = lower(cp.type)
      AND lower(cc.category) = 'consent_form'
      AND cc.is_deleted = false
      AND cc.form_input IS NOT NULL
      AND btrim(cc.form_input) <> ''
);

WITH bangladesh AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_active = true
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), source_terms AS (
    SELECT cc.form_input
    FROM public.country_customization cc
    JOIN bangladesh b ON b.country_id = cc.country_id
    WHERE cc.is_active = true
      AND cc.is_deleted = false
      AND lower(cc.category) = 'consent_form'
      AND lower(cc.type) IN ('household', 'householdculture')
      AND cc.form_input IS NOT NULL
      AND btrim(cc.form_input) <> ''
    ORDER BY CASE WHEN lower(cc.type) = 'household' THEN 0 ELSE 1 END
    LIMIT 1
), payload AS (
    SELECT b.country_id, st.form_input
    FROM bangladesh b
    JOIN source_terms st ON true
), updated_terms AS (
    UPDATE public.user_terms_and_conditions utc
    SET form_input = p.form_input,
        is_active = true,
        is_deleted = false,
        updated_by = 1,
        updated_at = CURRENT_TIMESTAMP
    FROM payload p
    WHERE utc.country_id = p.country_id
      AND utc.is_deleted = false
    RETURNING utc.id
)
INSERT INTO public.user_terms_and_conditions (
    form_input,
    country_id,
    created_by,
    updated_by,
    created_at,
    updated_at,
    is_deleted,
    is_active
)
SELECT
    p.form_input,
    p.country_id,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    false,
    true
FROM payload p
WHERE NOT EXISTS (
    SELECT 1
    FROM public.user_terms_and_conditions utc
    WHERE utc.country_id = p.country_id
      AND utc.is_deleted = false
);
