-- Migration script to sync UHIS form_meta records
-- Handles: external_member_registration (id=103), household_registration (id=16), 
--          pncChild (id=21), anc (id=23)

-- Reset sequence to avoid duplicate key errors
SELECT setval(
    pg_get_serial_sequence('public.form_meta', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.form_meta), 103),
    true
);

-- 1) Insert or update external_member_registration form (id=103)
INSERT INTO public.form_meta
    (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types)
VALUES (
    103,
    '{
    "formLayout": [
      {
        "familyOrder": 0,
        "id": "locationInformation",
        "title": "Location Information",
        "titleCulture": "অবস্থান তথ্য",
        "viewType": "CardView"
      },
      {
        "condition": [],
        "defaultValue": null,
        "errorMessage": "Please select Union",
        "cultureErrorMessage": "অনুগ্রহ করে ইউনিয়ন নির্বাচন করুন",
        "family": "locationInformation",
        "fieldName": "Union",
        "titleCulture": "ইউনিয়ন",
        "id": "village_id",
        "isEditable": true,
        "isEnabled": true,
        "isMandatory": true,
        "isNeededDefault": true,
        "localDataCache": "village_id",
        "title": "Union",
        "orderId": 0,
        "viewType": "Spinner",
        "visibility": "visible"
      },
      {
        "condition": [],
        "defaultValue": null,
        "errorMessage": "Please select SS",
        "cultureErrorMessage": "অনুগ্রহ করে স্বাস্থ্য সেবিকা নির্বাচন করুন",
        "family": "locationInformation",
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
        "orderId": 1,
        "viewType": "Spinner",
        "visibility": "visible"
      },
      {
        "condition": [],
        "defaultValue": null,
        "errorMessage": "Please select Village",
        "cultureErrorMessage": "অনুগ্রহ করে গ্রাম নির্বাচন করুন",
        "family": "locationInformation",
        "fieldName": "Village",
        "id": "sub_village_id",
        "isEditable": true,
        "isEnabled": true,
        "isMandatory": true,
        "isNeededDefault": true,
        "localDataCache": "sub_village_id",
        "title": "Village",
        "titleCulture": "গ্রাম",
        "orderId": 2,
        "viewType": "Spinner",
        "visibility": "visible"
      },
      {
        "familyOrder": 1,
        "id": "bioData",
        "title": "Bio Data",
        "titleCulture": "ব্যক্তিগত তথ্য",
        "viewType": "CardView"
      },
      {
        "condition": [
          {
            "eqList": ["nid", "brn"],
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
        "startsWith": ["01"]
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
        "viewType": "AgeOrDob",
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
        "infoTitleCulture": "একক (বিচ্ছিন্ন/বিবাহবিচ্ছেদ/সঙ্গী মৃত) হলে ''একক'' নির্বাচন করুন"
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
      }
    ]
  }'::jsonb,
    'external_member_registration',
    NULL,
    true,
    false,
    NULL,
    NULL,
    '2024-02-13 17:00:07.740',
    '2024-02-13 17:00:07.740',
    '{COMMUNITY}'
)
ON CONFLICT (id) DO UPDATE SET
    form_input = EXCLUDED.form_input,
    form_type = EXCLUDED.form_type,
    clinical_workflow_id = EXCLUDED.clinical_workflow_id,
    is_active = EXCLUDED.is_active,
    is_deleted = EXCLUDED.is_deleted,
    app_types = EXCLUDED.app_types,
    updated_at = CURRENT_TIMESTAMP;

-- 2) Update household_registration form (id=16)
INSERT INTO public.form_meta
    (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types)
VALUES (
    16,
    '{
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
      "minValue": 1,
      "title": "Total Members",
      "titleCulture": "খানার মোট সদস্য সংখ্যা",
      "viewType": "EditText",
      "visibility": "visible"
    },
    {
      "condition": [
        {
          "eq": "Other",
          "targetId": "otherOccupation",
          "visibility": "visible"
        }
      ],
      "defaultValue": null,
      "errorMessage": "Please select Occupation",
      "family": "householdInformation",
      "fieldName": "Household Head''s Occupation",
      "id": "householdHeadOccupation",
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": false,
      "isNeededDefault": true,
      "optionsList": [
        {
          "id": "Agriculture",
          "name": "Agriculture",
          "cultureValue": "কৃষি"
        },
        {
          "id": "Garments worker",
          "name": "Garments worker",
          "cultureValue": "গার্মেন্টস কর্মী"
        },
        {
          "id": "Service/Job",
          "name": "Service/Job",
          "cultureValue": "চাকরি"
        },
        {
          "id": "Technical worker",
          "name": "Technical worker",
          "cultureValue": "কারিগরি কর্মী"
        },
        {
          "id": "Day laborer",
          "name": "Day laborer",
          "cultureValue": "দিনমজুর"
        },
        {
          "id": "Vendor/Shopkeeper/Vegetable",
          "name": "Vendor/Shopkeeper/Vegetable",
          "cultureValue": "বিক্রেতা/দোকানদার/সবজি বা মাছ বিক্রেতা"
        },
        {
          "id": "Businessman",
          "name": "Businessman",
          "cultureValue": "ব্যবসায়ী"
        },
        {
          "id": "Foreign worker",
          "name": "Foreign worker",
          "cultureValue": "বিদেশে কর্মরত"
        },
        {
          "id": "Self-employed",
          "name": "Self-employed",
          "cultureValue": "স্ব-কর্মসংস্থান"
        },
        {
          "id": "Unemployed",
          "name": "Unemployed",
          "cultureValue": "বেকার"
        },
        {
          "id": "Other",
          "name": "Other",
          "cultureValue": "অন্যান্য"
        }
      ],
      "title": "Household Head''s Occupation",
      "titleCulture": "খানা প্রধানের পেশা",
      "orderId": 7,
      "viewType": "Spinner",
      "visibility": "visible"
    },
    {
      "condition": [],
      "family": "householdInformation",
      "fieldName": "If Other Occupation",
      "hint": "Enter other occupation",
      "hintCulture": "অন্য পেশা লিখুন",
      "id": "otherOccupation",
      "inputType": 1,
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": false,
      "isNeededDefault": true,
      "isNotDefault": false,
      "orderId": 8,
      "title": "If Other Occupation",
      "titleCulture": "অন্য পেশা হলে উল্লেখ করুন",
      "viewType": "EditText",
      "visibility": "gone"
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
      "orderId": 9,
      "maxLength": 7,
      "minValue": 0,
      "title": "Monthly Income",
      "titleCulture": "খানার মাসিক আয় (টাকায়)",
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
      "orderId": 10,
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
}'::jsonb,
    'household_registration',
    NULL,
    true,
    false,
    NULL,
    NULL,
    '2024-02-13 17:00:07.740',
    '2024-02-13 17:00:07.740',
    '{COMMUNITY}'
)
ON CONFLICT (id) DO UPDATE SET
    form_input = EXCLUDED.form_input,
    form_type = EXCLUDED.form_type,
    clinical_workflow_id = EXCLUDED.clinical_workflow_id,
    is_active = EXCLUDED.is_active,
    is_deleted = EXCLUDED.is_deleted,
    app_types = EXCLUDED.app_types,
    updated_at = CURRENT_TIMESTAMP;

-- 3) Update pncChild form (id=21)
INSERT INTO public.form_meta
    (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types)
VALUES (
    21,
    '{
  "formLayout": [
    {
      "familyOrder": 0,
      "id": "pncChild",
      "orderId": 1,
      "title": "Child Details",
      "titleCulture": "",
      "viewType": "CardView"
    },
    {
      "family": "pncChild",
      "id": "congenitalDefect",
      "fieldName": "Congenital defect",
      "condition": [],
      "orderId": 2,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "viewType": "SingleSelectionView",
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "optionsList": [
        {
          "id": "yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "no",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "optionType": "boolean",
      "readOnly": true,
      "title": "Does the child have any congenital defect?",
      "titleCulture": "শিশুর কি কোনো জন্মগত ত্রুটি আছে কিনা?",
      "visibility": "visible"
    },
    {
      "family": "pncChild",
      "id": "weight",
      "fieldName": "Weight",
      "orderId": 3,
      "hint": "",
      "hintCulture": "",
      "inputType": 8192,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "errorMessage": "Please select a valid option",
      "title": "Weight",
      "titleCulture": "ওজন (কেজি)",
      "viewType": "EditText",
      "visibility": "visible"
    },
    {
      "family": "pncChild",
      "id": "childFeedLast24Hrs",
      "fieldName": "What was fed in the last 24 hours",
      "orderId": 4,
      "viewType": "DialogCheckbox",
      "localDataCache": "childFeedLast24Hrs",
      "isEnabled": true,
      "isMandatory": true,
      "hint": "Food",
      "isNeededDefault": true,
      "errorMessage": "Please select a valid option",
      "title": "What was the child fed in the last 24 hours?",
      "titleCulture": "গত ২৪ ঘন্টায় শিশুকে কি কি খাওয়ানো হয়েছে?",
      "visibility": "visible",
      "isSummary": true,
      "condition": [
        {
          "eq": "other",
          "targetId": "otherChildFeed",
          "visibility": "visible"
        }
      ]
    },
    {
      "family": "pncChild",
      "id": "otherChildFeed",
      "fieldName": "Other Feed",
      "errorMessage": "Please enter a valid value",
      "hint": "Enter Other Feed",
      "hintCulture": "",
      "inputType": 96,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "isNotDefault": false,
      "orderId": 5,
      "isSummary": true,
      "title": "Other Feed",
      "titleCulture": "Other Feed",
      "viewType": "EditText",
      "isInfo": "gone",
      "visibility": "gone"
    },
    {
      "family": "pncChild",
      "id": "hrsBreastFed",
      "fieldName": "Breast feed after birth in hrs",
      "orderId": 6,
      "hint": "",
      "hintCulture": "",
      "inputType": 2,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "isSummary": true,
      "errorMessage": "Please select a valid option",
      "title": "Within how many hours after birth was breastfed?",
      "titleCulture": "প্রসবের কত ঘণ্টার মধ্যে মায়ের বুকের দুধ খাওয়ানো হয়েছে?",
      "viewType": "EditText",
      "visibility": "gone"
    },
    {
      "family": "pncChild",
      "id": "monthAdditionalFeedGiven",
      "fieldName": "Additional food started month",
      "orderId": 7,
      "hint": "",
      "hintCulture": "",
      "inputType": 2,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "isSummary": true,
      "optionsList": [
        {
          "id": "7",
          "name": "7 Months",
          "cultureValue": "৭ মাসে"
        },
        {
          "id": "8",
          "name": "8 Months",
          "cultureValue": "৮ মাসে"
        },
        {
          "id": "9",
          "name": "9 Months",
          "cultureValue": "৯ মাসে"
        }
      ],
      "readOnly": true,
      "errorMessage": "Please select a valid option",
      "title": "At what month was additional food started?",
      "titleCulture": "শিশুকে  বাড়তি খাবার কত মাসে শুরু করা হয়েছে?",
      "viewType": "Spinner",
      "visibility": "gone"
    },
    {
      "family": "pncChild",
      "id": "childBreastFeeding",
      "fieldName": "Breast feeding",
      "orderId": 8,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "viewType": "SingleSelectionView",
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "optionsList": [
        {
          "id": "yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "no",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "optionType": "boolean",
      "readOnly": true,
      "title": "Is the child breastfeeding?",
      "titleCulture": " শিশু মায়ের বুকের দুধ খাচ্ছে কি না?",
      "visibility": "gone"
    },
    {
      "family": "pncChild",
      "id": "additionalFood24Hrs",
      "fieldName": "Additional Food in 24 Hrs",
      "orderId": 9,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "viewType": "SingleSelectionView",
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "optionsList": [
        {
          "id": "yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "no",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "optionType": "boolean",
      "readOnly": true,
      "title": "In the past 24 hours, was the child given additional food?",
      "titleCulture": "গত ২৪ ঘন্টায় শিশুকে কোনো বাড়তি খাবার দেওয়া হয়েছে কি?",
      "visibility": "gone"
    },
    {
      "family": "pncChild",
      "id": "receivedVaccine",
      "fieldName": "Received vaccines",
      "orderId": 10,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "viewType": "SingleSelectionView",
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "optionsList": [
        {
          "id": "yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "no",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "optionType": "boolean",
      "readOnly": true,
      "title": "Has the child received vaccines?",
      "titleCulture": "শিশু টিকা নিয়েছে কি না?",
      "visibility": "gone"
    },
    {
      "family": "pncChild",
      "id": "dewormingMedicine",
      "fieldName": "Deworming medication",
      "orderId": 11,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "viewType": "SingleSelectionView",
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "optionsList": [
        {
          "id": "yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "no",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "optionType": "boolean",
      "readOnly": true,
      "title": "Has the child taken deworming medicine?",
      "titleCulture": "শিশু  কৃমিনাশক ওষুধ খেয়েছি কি?",
      "visibility": "gone"
    },
    {
      "family": "pncChild",
      "id": "anyIllness",
      "fieldName": "Illness/Complications",
      "condition": [
        {
          "eq": "yes",
          "targetId": "childIllnessType",
          "visibility": "visible"
        },
        {
          "eq": "yes",
          "targetId": "childReferral",
          "visibility": "visible"
        },
        {
          "eq": "no",
          "targetId": "childReferralFacilityType",
          "visibility": "gone"
        }
      ],
      "orderId": 12,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "viewType": "SingleSelectionView",
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "optionsList": [
        {
          "id": "yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "no",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "optionType": "boolean",
      "readOnly": true,
      "title": "Any Illness/Complications",
      "titleCulture": "কোনো রোগ বা জটিলতা আছে কি?",
      "visibility": "visible"
    },
    {
      "family": "pncChild",
      "id": "childIllnessType",
      "fieldName": "Specify Complications",
      "orderId": 13,
      "viewType": "DialogCheckbox",
      "localDataCache": "childIllnessType",
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "errorMessage": "Please select a valid option",
      "title": "If any complication, specify",
      "titleCulture": "কোনো জটিলতা থাকলে লিখুন",
      "isInfo": "gone",
      "visibility": "gone",
      "isSummary": true,
      "condition": []
    },
    {
      "family": "pncChild",
      "id": "childReferral",
      "fieldName": "Referred",
      "condition": [
        {
          "eq": "yes",
          "targetId": "childReferralFacilityType",
          "visibility": "visible"
        }
      ],
      "orderId": 14,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "viewType": "SingleSelectionView",
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "optionsList": [
        {
          "id": "yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "no",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "optionType": "boolean",
      "readOnly": true,
      "title": "Has referral been made?",
      "titleCulture": "রেফারেল করা হয়েছে কিনা?",
      "visibility": "gone"
    },
    {
      "condition": [],
      "defaultValue": null,
      "errorMessage": "Please select Referral Facility",
      "cultureErrorMessage": "অনুগ্রহ করে রেফারেল সুবিধার ধরন নির্বাচন করুন",
      "family": "pncChild",
      "fieldName": "Referral place",
      "id": "childReferralFacilityType",
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": false,
      "isNeededDefault": true,
      "isSummary": true,
      "orderId": 15,
      "optionsList": [
        {
          "id": "medicalCollegeHospital",
          "name": "Medical College Hospital",
          "cultureValue": "মেডিকেল কলেজ হাসপাতাল"
        },
        {
          "id": "governmentHospital",
          "name": "Government Hospital",
          "cultureValue": "সরকারি হাসপাতাল"
        },
        {
          "id": "upazilaHealthComplex",
          "name": "Upazila Health Complex",
          "cultureValue": "উপজেলা স্বাস্থ্য কমপ্লেক্স"
        },
        {
          "id": "privateHospital",
          "name": "Private Hospital/Clinic",
          "cultureValue": "বেসরকারি হাসপাতাল/ক্লিনিক"
        },
        {
          "id": "hwc",
          "name": "Health & Family Welfare Center",
          "cultureValue": "স্বাস্থ্য ও পরিবার কল্যাণ কেন্দ্র"
        },
        {
          "id": "communityClinic",
          "name": "Community Clinic",
          "cultureValue": "কমিউনিটি ক্লিনিক"
        }
      ],
      "title": "Referral place",
      "titleCulture": "রেফারেলের স্থান",
      "viewType": "Spinner",
      "visibility": "gone"
    }
  ],
  "time": 1772173111827
}'::jsonb,
    'pncChild',
    4,
    true,
    false,
    NULL,
    NULL,
    '2024-06-11 15:13:51.247',
    '2024-06-11 15:13:51.247',
    '{COMMUNITY}'
)
ON CONFLICT (id) DO UPDATE SET
    form_input = EXCLUDED.form_input,
    form_type = EXCLUDED.form_type,
    clinical_workflow_id = EXCLUDED.clinical_workflow_id,
    is_active = EXCLUDED.is_active,
    is_deleted = EXCLUDED.is_deleted,
    app_types = EXCLUDED.app_types,
    updated_at = CURRENT_TIMESTAMP;

-- 4) Update anc form (id=23)
INSERT INTO public.form_meta
    (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types)
VALUES (
    23,
    '{
  "formLayout": [
    {
      "familyOrder": 0,
      "id": "medicalHistoryPhysicalExamination",
      "title": "Medical History, Physical Examination & Vitals",
      "titleCulture": "চিকিৎসার ইতিহাস, শারীরিক পরীক্ষা এবং গুরুত্বপূর্ণ লক্ষণ",
      "viewType": "CardView"
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Any complication during all previous pregnancies",
      "id": "previousPregnancyComplications",
      "orderId": 0,
      "isSummary": false,
      "viewType": "DialogCheckbox",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Any complication during all previous pregnancies",
      "titleCulture": "গর্ভবতী মা কি নিচের কোনো সমস্যায় ভুগছে?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "hint": "Complications",
      "optionsList": [
        {
          "id": "abortion_mr",
          "name": "Abortion/MR",
          "cultureValue": "গর্ভপাত/এম আর"
        },
        {
          "id": "stillbirth",
          "name": "Stillbirth",
          "cultureValue": "মৃত প্রসব"
        },
        {
          "id": "caesarean_operation",
          "name": "Caesarean operation",
          "cultureValue": "সিজারিয়ান অপারেশন"
        },
        {
          "id": "convulsions",
          "name": "Convulsions",
          "cultureValue": "খিচুনি"
        },
        {
          "id": "postpartum_hemorrhage",
          "name": "Postpartum hemorrhage",
          "cultureValue": "প্রসব পরবর্তি রক্ত ক্ষরণ"
        },
        {
          "id": "assisted_delivery",
          "name": "Assisted Delivery",
          "cultureValue": "প্রসবে সহায়তা নিয়ে প্রসব করাতে হয়েছে"
        },
        {
          "id": "preterm_birth",
          "name": "Preterm birth",
          "cultureValue": "নির্ধারিত সময়ের আগেই প্রসব হয়েছে"
        },
        {
          "id": "gestational_diabetes",
          "name": "Gestational diabetes",
          "cultureValue": "গর্ভকালীন ডায়াবেটিস"
        },
        {
          "id": "severe_anemia",
          "name": "Severe anemia",
          "cultureValue": "মারাত্মক রক্তস্বল্পতা"
        },
        {
          "id": "none",
          "name": "None",
          "cultureValue": "না (উপরের কোনোটি নয়)"
        }
      ]
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Pregnant woman has any existing illness",
      "id": "pregnantWomanExistingIllness",
      "orderId": 1,
      "hint": "Illness",
      "isSummary": false,
      "viewType": "DialogCheckbox",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Pregnant woman has any existing illness",
      "titleCulture": "গর্ভবতী মায়ের আগে থেকে কোনো অসুখ আছে কি?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "localDataCache": "illness"
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Pregnant woman on treatment for any existing illness",
      "id": "pregnantWomanOnTreatment",
      "orderId": 2,
      "isSummary": false,
      "hint": "Illness",
      "viewType": "DialogCheckbox",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Pregnant woman on treatment for any existing illness",
      "titleCulture": "গর্ভবতী মা কোনো আগের অসুখের জন্য চিকিৎসা নিচ্ছেন কি?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible"
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Height",
      "id": "height",
      "orderId": 3,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 8192,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Height",
      "titleCulture": "উচ্চতা",
      "errorMessage": "Please enter a valid height",
      "visibility": "visible",
      "maxLength": 5,
      "unitMeasurement": "cm"
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Weight",
      "id": "weight",
      "orderId": 4,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 8192,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Weight",
      "titleCulture": "ওজন",
      "errorMessage": "Please enter a valid weight",
      "visibility": "visible",
      "maxLength": 5,
      "unitMeasurement": "kg"
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "id": "bmi",
      "title": "BMI",
      "titleCulture": "বি.এম.আই",
      "backgroundColor": "#FDF4F0",
      "viewType": "InformationLabel",
      "isSummary": false
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Blood Pressure",
      "id": "bloodPressure",
      "orderId": 6,
      "isSummary": false,
      "viewType": "TextLabel",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Blood Pressure",
      "titleCulture": "রক্তচাপ",
      "visibility": "visible",
      "readOnly": true
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Systolic",
      "id": "systolic",
      "orderId": 6,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 3,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Systolic",
      "titleCulture": "সিস্টোলিক",
      "errorMessage": "Please enter a valid systolic value",
      "visibility": "visible",
      "maxLength": 3,
      "unitMeasurement": "mmHg"
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Diastolic",
      "id": "diastolic",
      "orderId": 6,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 3,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Diastolic",
      "titleCulture": "ডায়াস্টোলিক",
      "errorMessage": "Please enter a valid diastolic value",
      "visibility": "visible",
      "maxLength": 3,
      "unitMeasurement": "mmHg"
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Edema",
      "id": "edema",
      "orderId": 7,
      "isSummary": false,
      "viewType": "SingleSelectionView",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Edema (To check on face / hands /feet)",
      "titleCulture": "ইডিমা",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "present",
          "name": "Present",
          "cultureValue": " হ্যাঁ"
        },
        {
          "id": "absent",
          "name": "Absent",
          "cultureValue": "না"
        }
      ],
      "condition": []
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Temperature",
      "id": "temperature",
      "orderId": 6,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 8192,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Temperature",
      "titleCulture": "তাপমাত্রা",
      "errorMessage": "Please enter a valid temperature",
      "visibility": "visible",
      "maxLength": 5,
      "unitMeasurement": "°F"
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Pulse",
      "id": "pulse",
      "orderId": 4,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 8192,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Pulse",
      "titleCulture": "নাড়ির গতি(প্রতি মিনিটে )",
      "errorMessage": "Please enter a valid pulse",
      "visibility": "visible",
      "maxLength": 5,
      "unitMeasurement": "bpm"
    },
    {
      "family": "medicalHistoryPhysicalExamination",
      "fieldName": "Fundal Height",
      "id": "fundalHeight",
      "orderId": 8,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 8192,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Fundal Height",
      "titleCulture": "জরায়ুর ঊচচতা (সেমি)",
      "errorMessage": "Please enter a valid fundal height",
      "visibility": "visible",
      "maxLength": 3,
      "unitMeasurement": "cm"
    },
    {
      "familyOrder": 1,
      "id": "pointOfCareInvestigations",
      "title": "Point-of-Care Investigations",
      "titleCulture": "পয়েন্ট-অফ-কেয়ার পরীক্ষা",
      "viewType": "CardView"
    },
    {
      "family": "pointOfCareInvestigations",
      "fieldName": "Hemoglobin",
      "id": "hemoglobin",
      "orderId": 1,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 8192,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Hemoglobin (Hb)",
      "titleCulture": "হিমোগ্লোবিন(gm/dl) - রক্ত পরীক্ষা",
      "errorMessage": "Please enter a valid hemoglobin value",
      "visibility": "visible",
      "maxLength": 5,
      "unitMeasurement": "g/dL"
    },
    {
      "family": "pointOfCareInvestigations",
      "fieldName": "Blood Sugar",
      "id": "bloodSugar",
      "orderId": 5,
      "isSummary": false,
      "viewType": "SingleSelectionView",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Blood Sugar",
      "titleCulture": "রক্ত পরীক্ষায় গ্লুকোজ আছে কিনা",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "fasting",
          "name": "Fasting",
          "cultureValue": "ফাস্টিং"
        },
        {
          "id": "random",
          "name": "Random",
          "cultureValue": "রেন্ডম"
        }
      ]
    },
    {
      "family": "pointOfCareInvestigations",
      "fieldName": "Blood Sugar Fasting",
      "id": "bloodSugarFasting",
      "orderId": 3,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 8192,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Fasting",
      "titleCulture": "ফাস্টিং",
      "errorMessage": "Please enter a valid fasting blood sugar value",
      "visibility": "gone",
      "maxLength": 5,
      "unitMeasurement": "mmol/L"
    },
    {
      "family": "pointOfCareInvestigations",
      "fieldName": "Blood Sugar Random",
      "id": "bloodSugarRandom",
      "orderId": 4,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 8192,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Random",
      "titleCulture": "রেন্ডম",
      "errorMessage": "Please enter a valid random blood sugar value",
      "visibility": "gone",
      "maxLength": 5,
      "unitMeasurement": "mmol/L"
    },
    {
      "family": "pointOfCareInvestigations",
      "fieldName": "Urinary Albumin",
      "id": "urinaryAlbumin",
      "orderId": 5,
      "isSummary": false,
      "viewType": "SingleSelectionView",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Urinary Albumin",
      "titleCulture": "প্রস্রাব পরীক্ষায় অ্যালবুমিন আছে কিনা",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "present",
          "name": "Present",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "absent",
          "name": "Absent",
          "cultureValue": "না"
        },
        {
          "id": "NA",
          "name": "N/A",
          "cultureValue": "N/A"
        }
      ]
    },
    {
      "family": "pointOfCareInvestigations",
      "fieldName": "Urinary Sugar",
      "id": "urinarySugar",
      "orderId": 6,
      "isSummary": false,
      "viewType": "SingleSelectionView",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Urinary Sugar",
      "titleCulture": "প্রস্রাব পরীক্ষায় গ্লুকোজ আছে কিনা",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "present",
          "name": "Present",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "absent",
          "name": "Absent",
          "cultureValue": "না"
        },
        {
          "id": "NA",
          "name": "N/A",
          "cultureValue": "N/A"
        }
      ]
    },
    {
      "family": "pointOfCareInvestigations",
      "fieldName": "Urinary Bilirubin",
      "id": "urinaryBilirubin",
      "orderId": 7,
      "isSummary": false,
      "viewType": "SingleSelectionView",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Urinary Bilirubin",
      "titleCulture": "প্রস্রাব পরীক্ষায় বিলিরুবিন আছে কি না",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "present",
          "name": "Present",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "absent",
          "name": "Absent",
          "cultureValue": "না"
        },
        {
          "id": "NA",
          "name": "N/A",
          "cultureValue": "N/A"
        }
      ]
    },
    {
      "familyOrder": 2,
      "id": "vaccinationAndSupplements",
      "title": "Vaccination and Supplements",
      "titleCulture": "টিকা এবং সম্পূরক",
      "viewType": "CardView"
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "TT/TD completed",
      "id": "ttTdCompleted",
      "orderId": 1,
      "isSummary": false,
      "viewType": "SingleSelectionView",
      "isMandatory": true,
      "isEnabled": true,
      "title": "TT/TD completed",
      "titleCulture": "আপনার কি টিটি টিকা ডোজ সম্পূর্ণ করা আছে?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "no",
          "name": "No",
          "cultureValue": "না"
        }
      ]
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "Folic Acid Tablets",
      "id": "folicAcidTablets",
      "orderId": 1,
      "isSummary": false,
      "viewType": "TextLabel",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Folic Acid Tablets",
      "visibility": "visible",
      "readOnly": true
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "Folic Acid Tablets Total Consumed",
      "id": "folicAcidTotalConsumed",
      "orderId": 2,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 3,
      "isMandatory": true,
      "isEnabled": true,
      "title": "How many folic acid tablets taken last month?",
      "titleCulture": "গতমাসে কয়টি ফলিক এসিড বড়ি খেয়েছেন?",
      "hint": "Total Consumed last month",
      "hintCulture": "গতমাসে মোট খাওয়া হয়েছে",
      "errorMessage": "Please enter a valid number",
      "visibility": "visible",
      "maxLength": 4
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "Folic Acid Tablets Provided",
      "id": "folicAcidProvided",
      "orderId": 3,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 3,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Provided during this visit",
      "titleCulture": "এই ভিজিটের সময় প্রদানকৃত –",
      "hint": "Enter number of tablets",
      "hintCulture": "এই ভিজিটের সময় প্রদানকৃত",
      "errorMessage": "Please enter a valid number",
      "visibility": "visible",
      "maxLength": 4
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "IFA Tablets",
      "id": "ifaTablets",
      "orderId": 1,
      "isSummary": false,
      "viewType": "TextLabel",
      "isMandatory": false,
      "isEnabled": true,
      "title": "IFA Tablets",
      "visibility": "visible",
      "readOnly": true
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "IFA Tablets Total Consumed",
      "id": "ifaTotalConsumed",
      "orderId": 4,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 3,
      "isMandatory": true,
      "isEnabled": true,
      "title": "How many iron tablets taken last month?",
      "titleCulture": "গতমাসে কয়টি আয়রন বড়ি খেয়েছেন?",
      "hint": "Total Consumed last month",
      "hintCulture": "গতমাসে মোট খাওয়া হয়েছে",
      "errorMessage": "Please enter a valid number",
      "visibility": "visible",
      "maxLength": 4
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "IFA Tablets Provided",
      "id": "ifaProvided",
      "orderId": 5,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 3,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Provided during this visit",
      "titleCulture": "এই ভিজিটের সময় প্রদানকৃত –",
      "errorMessage": "Please enter a valid number",
      "visibility": "visible",
      "maxLength": 4
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "Calcium Tablets",
      "id": "calciumTablets",
      "orderId": 1,
      "isSummary": false,
      "viewType": "TextLabel",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Calcium Tablets",
      "visibility": "visible",
      "readOnly": true
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "Calcium Tablets Total Consumed",
      "id": "calciumTotalConsumed",
      "orderId": 6,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 3,
      "isMandatory": true,
      "isEnabled": true,
      "title": "How many calcium tablets taken last month?",
      "titleCulture": "গতমাসে কয়টি ক্যালসিয়াম বড়ি খেয়েছেন?",
      "errorMessage": "Please enter a valid number",
      "visibility": "visible",
      "maxLength": 4
    },
    {
      "family": "vaccinationAndSupplements",
      "fieldName": "Calcium Tablets Provided",
      "id": "calciumProvided",
      "orderId": 7,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 3,
      "isMandatory": true,
      "isEnabled": true,
      "title": "Provided during this visit",
      "titleCulture": "এই ভিজিটের সময় প্রদান করা হয়েছে –",
      "errorMessage": "Please enter a valid number",
      "visibility": "visible",
      "maxLength": 4
    },
    {
      "familyOrder": 3,
      "id": "ancServicesBirthPreparedness",
      "title": "ANC services and Birth Preparedness",
      "titleCulture": "ANC সেবা এবং প্রসবের প্রস্তুতি",
      "viewType": "CardView"
    },
    {
      "family": "ancServicesBirthPreparedness",
      "fieldName": "No.of ANC visits conducted with other providers",
      "id": "ancVisitsOtherProviders",
      "orderId": 1,
      "isSummary": false,
      "viewType": "EditText",
      "inputType": 3,
      "isMandatory": true,
      "isEnabled": true,
      "title": "No.of ANC visits conducted with other providers",
      "titleCulture": "অন্য সেবাদাতাদের সঙ্গে কতবার ANC (গর্ভকালীন স্বাস্থ্যপরিচর্যা) ভিজিট করা হয়েছে?",
      "errorMessage": "Please enter a valid number",
      "visibility": "visible",
      "maxLength": 2,
      "minValue": 0
    },
    {
      "family": "ancServicesBirthPreparedness",
      "fieldName": "PW received atleast one ANC from a medical doctor",
      "id": "ancFromMedicalDoctor",
      "orderId": 2,
      "isSummary": false,
      "viewType": "SingleSelectionView",
      "isMandatory": true,
      "isEnabled": true,
      "title": "PW received atleast one ANC from a medical doctor",
      "titleCulture": "গর্ভবতী মা কমপক্ষে একবার কোনো চিকিৎসক থেকে ANC পেয়েছেন কি না?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "no",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "condition": []
    },
    {
      "family": "ancServicesBirthPreparedness",
      "fieldName": "Ultrasound",
      "id": "ultrasound",
      "orderId": 3,
      "isSummary": false,
      "viewType": "SingleSelectionView",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Ultrasound",
      "titleCulture": "আল্ট্রাসাউন্ড করা হয়েছে কি?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "done",
          "name": "Done",
          "cultureValue": "সম্পন্ন হয়েছে"
        },
        {
          "id": "notDone",
          "name": "Not done yet",
          "cultureValue": "এখনও সম্পন্ন হয়নি"
        }
      ]
    },
    {
      "family": "ancServicesBirthPreparedness",
      "fieldName": "Has the PW identified a health facility for institutional delivery",
      "id": "facilityIdentifiedForDelivery",
      "orderId": 4,
      "isSummary": false,
      "viewType": "Spinner",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Has the PW identified a health facility for institutional delivery?",
      "titleCulture": "গর্ভবতী মা কি প্রসবের জন্য কোনো স্বাস্থ্যকেন্দ্র ঠিক করেছেন?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "uhfwc",
          "name": "UHFWC (Union health and family welfare center)",
          "cultureValue": "ইউনিয়ন স্বাস্থ্য ও পরিবারকল্যাণ কেন্দ্র (UHFWC)"
        },
        {
          "id": "mcwc",
          "name": "MCWC (Mother and Child Welfare Center)",
          "cultureValue": "মা ও শিশু কল্যাণ কেন্দ্র (MCWC)"
        },
        {
          "id": "uhc",
          "name": "UHC (Upazila Health complex)",
          "cultureValue": "উপজেলা স্বাস্থ্য কমপ্লেক্স (UHC)"
        },
        {
          "id": "districtHospital",
          "name": "District Hospital",
          "cultureValue": "জেলা সদর হাসপাতাল"
        },
        {
          "id": "medicalCollegeHospital",
          "name": "Medical College Hospital",
          "cultureValue": "মেডিকেল কলেজ হাসপাতাল"
        },
        {
          "id": "ngoFacility",
          "name": "NGO facility",
          "cultureValue": "এনজিও স্বাস্থ্যসেবা কেন্দ্র"
        },
        {
          "id": "privateFacility",
          "name": "Private Facility",
          "cultureValue": "প্রাইভেট হাসপাতাল"
        },
        {
          "id": "notIdentified",
          "name": "Not identified yet",
          "cultureValue": "এখনও ঠিক হয়নি"
        },
        {
          "id": "homeDelivery",
          "name": "Planned for home delivery",
          "cultureValue": "ঘরে প্রসবের পরিকল্পনা করা হয়েছে"
        }
      ]
    },
    {
      "familyOrder": 4,
      "id": "dangerSignsRiskIdentification",
      "title": "Danger Signs/Risk identification",
      "titleCulture": "বিপদচিহ্ন/ঝুঁকি শনাক্তকরণ",
      "viewType": "CardView"
    },
    {
      "family": "dangerSignsRiskIdentification",
      "fieldName": "Has the PW experienced any of the following (Gestation age ≤ 12 weeks)",
      "id": "dangerSignsExperienced12",
      "orderId": 1,
      "isSummary": false,
      "hint": "Danger Signs",
      "viewType": "DialogCheckbox",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Has the PW experienced any of the following",
      "titleCulture": "গর্ভবতী মা কি নিচের কোনো সমস্যায় ভুগছে?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "vaginalBleeding",
          "name": "Vaginal bleeding",
          "cultureValue": "মাসিকের রাস্তা দিয়ে রক্তপাত"
        },
        {
          "id": "severeAbdominalPain",
          "name": "Severe abdominal pain",
          "cultureValue": "তীব্র পেট ব্যথা"
        },
        {
          "id": "severeHeadaches",
          "name": "Severe headaches/blurred vision/sudden swelling of face/ hands",
          "cultureValue": "তীব্র মাথাব্যথা / চোখে ঝাপসা দেখা / মুখ বা হাতে হঠাৎ ফুলে যাওয়া ( সম্ভাব্য প্রি-ইক্লাম্পসিয়া)"
        },
        {
          "id": "severeVomiting",
          "name": "Severe vomiting",
          "cultureValue": "তীব্র বমি"
        },
        {
          "id": "highFever",
          "name": "High Fever/ Pain or burining while urinating",
          "cultureValue": "তীব্র জ্বর/ প্রস্রাবের সময় ব্যথা বা প্রস্রাবে জ্বালা-পোড়া অনুভূতি"
        },
        {
          "id": "shortnessOfBreath",
          "name": "Shortness of breath/dizziness",
          "cultureValue": "শ্বাস নিতে কষ্ট"
        },
        {
          "id": "none",
          "name": "None",
          "cultureValue": "(উপরের কোনোটি নয়)"
        },
        {
          "id": "other",
          "name": "Other",
          "cultureValue": "অন্যান্য"
        }
      ],
      "condition": []
    },
    {
      "family": "dangerSignsRiskIdentification",
      "fieldName": "Has the PW experienced any of the following (Gestation age 13-27 weeks)",
      "id": "dangerSignsExperienced13To27",
      "orderId": 2,
      "isSummary": false,
      "hint": "Danger Signs",
      "viewType": "DialogCheckbox",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Has the PW experienced any of the following",
      "titleCulture": "গর্ভবতী মা কি নিচের কোনো সমস্যায় ভুগছে?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "vaginalBleeding",
          "name": "Vaginal bleeding",
          "cultureValue": "মাসিকের রাস্তা দিয়ে রক্তপাত"
        },
        {
          "id": "leakingFluid",
          "name": "Leaking of fluid from vagina",
          "cultureValue": "মাসিকের রাস্তা দিয়ে পানি বা তরল কিছু বের হওয়া"
        },
        {
          "id": "regularContractions",
          "name": "Regular/painful contractions",
          "cultureValue": "তলপেটে অতিরিক্ত ব্যাথা/ পেট শক্ত হওয়া"
        },
        {
          "id": "persistentHeadache",
          "name": "Persistent headache or visual disturbances/  swelling of face/ hands",
          "cultureValue": "দীর্ঘসময় মাথাব্যথা, চোখে ঝাপসা দেখা, বা মুখ/হাত ফুলে যাওয়া"
        },
        {
          "id": "epigastricPain",
          "name": "Epigastric pain (severe pain below ribs)",
          "cultureValue": "বুকের পাঁজরের নিচে তীব্র ব্যথা"
        },
        {
          "id": "highFever",
          "name": "High fever/ Pain or burining while urinating",
          "cultureValue": "তীব্র জ্বর/ প্রস্রাবের সময় ব্যথা বা প্রস্রাবে জ্বালা-পোড়া অনুভূতি"
        },
        {
          "id": "reducedFetalMovements",
          "name": "Reduced fetal movements",
          "cultureValue": "বাচ্চার নড়াচড়া কমে যাওয়া"
        },
        {
          "id": "none",
          "name": "None",
          "cultureValue": "না (উপরের কোনোটি নয়)"
        },
        {
          "id": "other",
          "name": "Other",
          "cultureValue": "অন্যান্য"
        }
      ],
      "condition": []
    },
    {
      "family": "dangerSignsRiskIdentification",
      "fieldName": "Has the PW experienced any of the following (Gestation age 28-40 weeks)",
      "id": "dangerSignsExperienced28To40",
      "orderId": 3,
      "isSummary": false,
      "hint": "Danger Signs",
      "viewType": "DialogCheckbox",
      "isMandatory": true,
      "isEnabled": true,
      "title": "Has the PW experienced any of the following",
      "titleCulture": "গর্ভবতী মা কি নিচের কোনো সমস্যায় ভুগছে?",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "decreasedFetalMovements",
          "name": "Decreased or absent fetal movements",
          "cultureValue": "বাচ্চার নড়াচড়া কমে যাওয়া বা বন্ধ হয়ে যাওয়া"
        },
        {
          "id": "severeAbdominalPain",
          "name": "Severe abdominal pain or regular, painful contractions",
          "cultureValue": "তলপেটে অতিরিক্ত ব্যাথা/ পেট শক্ত হওয়া"
        },
        {
          "id": "vaginalBleeding",
          "name": "Vaginal bleeding",
          "cultureValue": "মাসিকের রাস্তা দিয়ে রক্তপাত"
        },
        {
          "id": "leakingFluid",
          "name": "Leaking of fluid from vagina",
          "cultureValue": "মাসিকের রাস্তা দিয়ে পানি বা তরল কিছু বের হওয়া"
        },
        {
          "id": "severeHeadaches",
          "name": "Severe headaches/ visual disturbances/ epigastric pain/ sudden swelling of face or hands",
          "cultureValue": " তীব্র মাথাব্যথা/চোখে ঝাপসা/পাঁজরের নিচে ব্যথা/হঠাৎ মুখ বা হাত ফুলে যাওয়া"
        },
        {
          "id": "fever",
          "name": "Fever/ Foul semlling vaginal discharge",
          "cultureValue": "জ্বর/দুর্গন্ধযুক্ত মাসিকের রাস্তা দিয়ে স্রাব বের হওয়া"
        },
        {
          "id": "fits",
          "name": "Fits/Convulsions",
          "cultureValue": " খিঁচুনি"
        },
        {
          "id": "none",
          "name": "None",
          "cultureValue": "(উপরের কোনোটি নয়)"
        },
        {
          "id": "other",
          "name": "Other",
          "cultureValue": "অন্যান্য"
        }
      ],
      "condition": []
    },
    {
      "family": "summary",
      "fieldName": "High risk pregnant woman",
      "id": "highRiskPregnantWoman",
      "orderId": 1,
      "isSummary": true,
      "viewType": "TextLabel",
      "isMandatory": false,
      "isEnabled": true,
      "title": "High risk pregnant woman",
      "titleCulture": "উচ্চ ঝুঁকিপূর্ণ গর্ভবতী মা",
      "visibility": "visible",
      "readOnly": true
    },
    {
      "family": "summary",
      "fieldName": "Gaps in ANC",
      "id": "gapsInAnc",
      "orderId": 2,
      "isSummary": true,
      "viewType": "TextLabel",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Gaps in ANC",
      "titleCulture": "গর্ভকালীন পরিচর্যায় (ANC) অসম্পূর্ণতা",
      "visibility": "visible",
      "readOnly": true
    },
    {
      "familyOrder": 3,
      "id": "counselling",
      "title": "Counselling",
      "titleCulture": "পরামর্শ",
      "viewType": "CardView",
      "isSummary": true
    },
    {
      "family": "counselling",
      "fieldName": "Nutrition Counselling",
      "id": "nutritionCounselling",
      "orderId": 1,
      "isSummary": true,
      "viewType": "Instruction",
      "isMandatory": false,
      "isEnabled": true,
      "optionsList": [
        {
          "id": "underWeight",
          "name": "Your current weight is well below normal. According to your BMI, you should gain 12.5–18 kg throughout pregnancy. Weight usually starts increasing regularly from the 4th month. Therefore, maintaining a balanced diet, adequate rest, and regular weight monitoring from this stage is essential. Gaining too much or too little weight can be risky for both mother and baby.",
          "cultureValue": "আপনার বর্তমান ওজন স্বাভাবিকের তুলনায় অনেক কম। BMI অনুযায়ী পুরো গর্ভকালীন সময়ে ১২.৫–১৮ কেজি ওজন বৃদ্ধি প্রয়োজন। সাধারণত ৪র্থ মাস থেকে নিয়মিত ওজন বাড়া শুরু হয়। তাই এই সময় থেকে সুষম খাবার, পর্যাপ্ত বিশ্রাম এবং নিয়মিত ওজন পর্যবেক্ষণ জরুরি। খুব বেশি বা খুব কম ওজন বৃদ্ধি উভয়ই মা ও শিশুর জন্য ঝুঁকিপূর্ণ।"
        },
        {
          "id": "normalWeight",
          "name": "Your weight is within the normal range. According to your BMI, you should gain 11.5–16 kg throughout pregnancy. Weight usually starts increasing regularly from the 4th month. Maintaining a balanced diet and monitoring your weight regularly is essential. Gaining too much or too little weight can be risky for both mother and baby.",
          "cultureValue": "আপনার ওজন স্বাভাবিক সীমার মধ্যে আছে। BMI অনুযায়ী পুরো গর্ভকালীন সময়ে ১১.৫–১৬ কেজি ওজন বৃদ্ধি প্রয়োজন। সাধারণত ৪র্থ মাস থেকে নিয়মিত ওজন বাড়তে শুরু করে। তাই সুষম খাবার গ্রহণ ও নিয়মিত ওজন পর্যালোচনা জরুরি। খুব বেশি বা খুব কম ওজন বৃদ্ধি উভয়ই মা ও শিশুর জন্য ঝুঁকিপূর্ণ।"
        },
        {
          "id": "overWeight",
          "name": "Your current weight is above the normal range. According to your BMI, you should aim to gain a total of 7–11.5 kg throughout your pregnancy. Gaining more than the recommended range can pose risks for both the mother and the baby, so it is important to monitor your weight regularly.",
          "cultureValue": "আপনার বর্তমান ওজন স্বাভাবিকের তুলনায় বেশি। BMI অনুযায়ী পুরো গর্ভকালীন সময়ে আপনার মোট ৭–১১.৫ কেজি ওজন বৃদ্ধি হওয়া উচিত। নির্ধারিত সীমার চেয়ে বেশি ওজন বৃদ্ধি মা ও শিশুর জন্য ঝুঁকির কারণ হতে পারে, তাই নিয়মিত ওজন পর্যবেক্ষণ করা গুরুত্বপূর্ণ।"
        },
        {
          "id": "obsess",
          "name": "Your current weight is significantly above the normal range. According to your BMI, you should aim to gain a total of 5–9 kg throughout your pregnancy. Gaining more than the recommended range can be risky for both you and your baby. Therefore, it is very important to monitor your weight regularly during pregnancy.",
          "cultureValue": "আপনার বর্তমান ওজন স্বাভাবিকের তুলনায় অনেক বেশি। BMI অনুযায়ী পুরো গর্ভকালীন সময়ে আপনার মোট ৫–৯ কেজি ওজন বৃদ্ধি হওয়া উচিত। নির্ধারিত সীমার চেয়ে বেশি ওজন বৃদ্ধি মা ও শিশুর জন্য ঝুঁকিপূর্ণ হতে পারে। তাই গর্ভকালীন সময়ে নিয়মিতভাবে ওজন পর্যবেক্ষণ করা খুবই গুরুত্বপূর্ণ।"
        },
        {
          "id": "mildAnemia",
          "name": "You have mild anemia, which is common during pregnancy. Continue eating nutritious, iron-rich foods. Keep taking your iron tablets daily as advised.",
          "cultureValue": "আপনার হালকা রক্তস্বল্পতা আছে, যা গর্ভাবস্থায় খুবই সাধারণ। পুষ্টিকর ও আয়রনসমৃদ্ধ খাবার খেতে থাকুন। লেবু বা আমলকির মতো ভিটামিন C যুক্ত খাবার খান, এতে আয়রন ভালো কাজ করে। প্রতিদিন নিয়মিত আয়রন ট্যাবলেট গ্রহণ করুন।"
        },
        {
          "id": "moderateAnemia",
          "name": "In moderate anemia, eat more iron-rich foods such as meat, liver, eggs, green leafy vegetables, lentils, green plantain, and jaggery. Do not discard the water used for cooking rice or vegetables. Take vitamin C–rich foods (like lemon or amla) to improve iron absorption. Consult a doctor to adjust your iron tablet dose.",
          "cultureValue": "আপনার মাঝারি রক্তস্বল্পতা রয়েছে মাংস, কলিজা, ডিম, সবুজ শাকসবজি, ডাল, কাঁচাকলা ও গুড় বেশি করে খাবেন। ভাত বা সবজি রান্নার পানি ফেলে দেবেন না। আয়রন ট্যাবলেটের মাত্রা ঠিক করতে ডাক্তারের পরামর্শ নিন।"
        },
        {
          "id": "severeAnemia",
          "name": "You have severe anemia. Kindly visit a hospital or doctor as soon as possible for further management. Only Iron-rich diet and iron tablets won''t be sufficient for you.",
          "cultureValue": "আপনার মারাত্মক রক্তস্বল্পতা রয়েছে। দ্রুত হাসপাতালে বা চিকিৎসকের কাছে যান। এবং ডাক্তারের পরামর্শ অনুযায়ী চিকিৎসা গ্রহণ করুন। শুধুমাত্র আয়রনসমৃদ্ধ খাবার ও ট্যাবলেট আপনার জন্য যথেষ্ট নয়।"
        },
        {
          "id": "lowSugar",
          "name": "Your blood sugar level is low. Take a sweet drink or something sugary, such as sugar, immediately and consult a doctor.",
          "cultureValue": "আপনার রক্তে চিনির পরিমান কমে গেছে। সঙ্গে সঙ্গে মিষ্টি পানীয় বা কোনো মিষ্টি খাবার যেমন চিনি বা চিনি দিয়ে সরবত খান এবং ডাক্তারের পরামর্শ নিন।"
        }
      ],
      "title": "Nutrition Counselling",
      "titleCulture": "পুষ্টি পরামর্শ",
      "visibility": "visible"
    },
    {
      "family": "counselling",
      "fieldName": "Care during Antenatal period",
      "id": "careDuringAntenatalPeriod",
      "orderId": 2,
      "isSummary": true,
      "viewType": "Instruction",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Care during Antenatal period",
      "titleCulture": "গর্ভকালীন সময়ে যত্ন",
      "instructions": [
        "Provide counseling and guidance to pregnant women during antenatal visits using the SK job aid."
      ],
      "instructionsCulture": [
        "স্বাস্থ্যকর্মী কর্মসহায়িকা ব্যবহার করে গর্ভবতী মহিলাদের ANC ভিজিটের সময় পরামর্শ ও নির্দেশনা দিন।"
      ],
      "visibility": "visible"
    },
    {
      "family": "counselling",
      "fieldName": "Care during Antenatal period",
      "id": "dangerSignsDuringPregnancy",
      "orderId": 2,
      "isSummary": true,
      "viewType": "Instruction",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Danger Signs During Pregnancy",
      "titleCulture": "গর্ভকালীন সময়ে যত্ন",
      "instructions": [
        "Provide counseling and guidance to pregnant women during antenatal visits using the SK job aid."
      ],
      "instructionsCulture": [
        "স্বাস্থ্যকর্মী কর্মসহায়িকা ব্যবহার করে গর্ভবতী মহিলাদের ANC ভিজিটের সময় পরামর্শ ও নির্দেশনা দিন।"
      ],
      "visibility": "visible"
    },
    {
      "family": "counselling",
      "fieldName": "Birth Preparedness",
      "id": "birthPreparedness",
      "orderId": 3,
      "isSummary": true,
      "viewType": "Instruction",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Birth preparedness and Institutional Delivery",
      "titleCulture": "প্রসব পরিকল্পনা ও প্রাতিষ্ঠানিক প্রসব",
      "instructions": [
        "Provide counseling on the importance of birth preparedness from the beginning of pregnancy and  delivering in a health facility for the safety of both mother and baby using SK job aid."
      ],
      "instructionsCulture": [
        "স্বাস্থ্যকর্মী কর্মসহায়িকা ব্যবহার করে মা ও শিশুর সুরক্ষার জন্য গর্ভবস্থার শুরু থেকে প্রসব পরিকল্পনা ও স্বাস্থ্যকেন্দ্রে প্রসবের গুরুত্ব সম্পর্কে পরামর্শ দিন।।"
      ],
      "visibility": "visible"
    },
    {
      "family": "counselling",
      "fieldName": "Newborn Care Education",
      "id": "newbornCareEducation",
      "orderId": 4,
      "isSummary": true,
      "viewType": "Instruction",
      "isMandatory": false,
      "isEnabled": true,
      "title": "New born Care",
      "titleCulture": "নবজাতকের যত্ন",
      "instructions": [
        "Counsel on essential newborn care, exclusive breastfeeding, and recognizing danger signs in newborns."
      ],
      "instructionsCulture": [
        "স্বাস্থ্যকর্মী কর্মসহায়িকা ব্যবহার করে নবজাতকের প্রাথমিক যত্ন, ৬ মাস পর্যন্ত শুধুমাত্র মায়ের বুকের দুধ খাওয়ানো এবং নবজাতকের বিপদসংকেত চিনতে পরামর্শ দিন।"
      ],
      "visibility": "visible"
    },
    {
      "family": "summary",
      "fieldName": "Referral Facility",
      "id": "referralFacility",
      "orderId": 7,
      "isSummary": true,
      "viewType": "Spinner",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Referral Facility",
      "titleCulture": "রেফারেল স্বাস্থ্যসেবা কেন্দ্র",
      "errorMessage": "Please select a valid option",
      "visibility": "visible",
      "optionsList": [
        {
          "id": "uhfwc",
          "name": "UHFWC (Union health and family welfare center)",
          "cultureValue": "ইউনিয়ন স্বাস্থ্য ও পরিবার কল্যাণ কেন্দ্র"
        },
        {
          "id": "mcwc",
          "name": "MCWC (Mother and Child Welfare Center)",
          "cultureValue": "মাতৃ ও শিশু কল্যাণ কেন্দ্র"
        },
        {
          "id": "uhc",
          "name": "UHC (Upazila Health complex)",
          "cultureValue": "উপজেলা স্বাস্থ্য কমপ্লেক্স"
        },
        {
          "id": "districtHospital",
          "name": "District Hospital",
          "cultureValue": "জেলা সদর হাসপাতাল"
        },
        {
          "id": "medicalCollegeHospital",
          "name": "Medical College Hospital",
          "cultureValue": "মেডিকেল কলেজ হাসপাতাল"
        }
      ]
    },
    {
      "family": "counsellingFollowUp",
      "fieldName": "Follow up Visit",
      "id": "followUpVisit",
      "orderId": 8,
      "isSummary": true,
      "viewType": "DatePicker",
      "isMandatory": false,
      "isEnabled": true,
      "title": "Follow up Visit",
      "titleCulture": "পরবর্তী পরিদর্শন",
      "visibility": "visible",
      "readOnly": true
    }
  ]
}'::jsonb,
    'anc',
    4,
    true,
    false,
    NULL,
    NULL,
    '2024-03-07 16:14:17.226',
    '2024-03-07 16:14:17.226',
    '{COMMUNITY}'
)
ON CONFLICT (id) DO UPDATE SET
    form_input = EXCLUDED.form_input,
    form_type = EXCLUDED.form_type,
    clinical_workflow_id = EXCLUDED.clinical_workflow_id,
    is_active = EXCLUDED.is_active,
    is_deleted = EXCLUDED.is_deleted,
    app_types = EXCLUDED.app_types,
    updated_at = CURRENT_TIMESTAMP;

-- Reset sequence after all inserts
SELECT setval(
    pg_get_serial_sequence('public.form_meta', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.form_meta), 1),
    true
);
