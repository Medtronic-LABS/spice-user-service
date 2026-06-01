-- Migration script to sync UHIS meta records
-- 1) insert meta code details
INSERT INTO public.meta_code_details
    ("name", codes, "text", created_at, updated_at, is_active, is_deleted)
VALUES ('newlyDiagnosedHypertension',
        '[{"code":"38341003","system":"http://snomed.info/sct","display":"Hypertensive disorder, systemic arterial (disorder)"}]'::jsonb,
        'Hypertensive disorder, systemic arterial (disorder)',
        NOW(),
        NOW(),
        true,
        false),
       ('knownPatientHypertension',
        '[{"code":"161501007","system":"http://snomed.info/sct","display":"History of hypertension (situation)"}]'::jsonb,
        'History of hypertension (situation)',
        NOW(),
        NOW(),
        true,
        false),
       ('newlyDiagnosedDiabetes',
        '[{"code":"405749004","system":"http://snomed.info/sct","display":"Newly diagnosed diabetes (disorder)"}]'::jsonb,
        'Newly diagnosed diabetes (disorder)',
        NOW(),
        NOW(),
        true,
        false),
       ('knownPatientDiabetes',
        '[{"code":"161445009","system":"http://snomed.info/sct","display":"History of diabetes mellitus (situation)"}]'::jsonb,
        'History of diabetes mellitus (situation)',
        NOW(),
        NOW(),
        true,
        false),
       ('dmType1',
        '[{"code":"46635009","system":"http://snomed.info/sct","display":"Diabetes mellitus type 1 (disorder)"}]'::jsonb,
        'Diabetes mellitus type 1 (disorder)',
        NOW(),
        NOW(),
        true,
        false),
       ('dmType2',
        '[{"code":"44054006","system":"http://snomed.info/sct","display":"Diabetes mellitus type 2 (disorder)"}]'::jsonb,
        'Diabetes mellitus type 2 (disorder)',
        NOW(),
        NOW(),
        true,
        false);


-- 2) Update enrollment form
UPDATE public.form_meta
SET form_input='{
  "formLayout": [
    {
      "familyOrder": 0.0,
      "viewType": "CardView",
      "id": "bioData",
      "title": "Bio Data",
      "titleCulture": "বায়োডাটা"
    },
    {
      "fieldName": "Full Name",
      "visibility": "visible",
      "minLength": 2.0,
      "errorMessage": "Full name is required and must be length of 2 to 100",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Full Name",
      "hintCulture": "পুরো নাম লিখুন",
      "titleCulture": "পুরো নাম",
      "condition": [],
      "isEditable": true,
      "hint": "Enter Full Name",
      "isEnabled": true,
      "onlyAlphabets": true,
      "viewType": "EditText",
      "inputType": 96.0,
      "id": "fullName",
      "family": "bioData",
      "isMandatory": true,
      "maxLength": 100.0,
      "cultureErrorMessage": "পুরো নাম আবশ্যক এবং এর দৈর্ঘ্য ২ থেকে ১০০ এর মধ্যে হতে হবে।"
    },
    {
      "fieldName": "Mobile Number",
      "visibility": "visible",
      "errorMessage": "Mobile number is required and must be 11 digits long, with no more than 5 consecutive identical digits.",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Mobile Number",
      "hintCulture": "মোবাইল নম্বর লিখুন",
      "titleCulture": "মোবাইল নম্বর",
      "condition": [],
      "isEditable": true,
      "hint": "Enter Mobile Number",
      "isEnabled": true,
      "viewType": "EditText",
      "contentLength": 11.0,
      "inputType": 3.0,
      "id": "phoneNumber",
      "family": "bioData",
      "isMandatory": true,
      "cultureErrorMessage": "মোবাইল নম্বর অবশ্যই পূরণ করতে হবে এবং ১১ সংখ্যার হতে হবে, যার মধ্যে একই সংখ্যা পরপর ৫ বারের অধিক হতে পারবে না",
      "startsWith": [
        "01"
      ]
    },
    {
      "fieldName": "Mobile Number Category",
      "visibility": "visible",
      "defaultValue": "Personal",
      "errorMessage": "Please select a category",
      "isNeededDefault": true,
      "title": "Mobile Number Category",
      "titleCulture": "মোবাইল নম্বরের ধরন",
      "condition": [],
      "isEditable": true,
      "optionsList": [
        {
          "name": "Personal",
          "cultureValue": "ব্যক্তিগত",
          "id": "Personal"
        },
        {
          "name": "Family Member",
          "cultureValue": "পরিবারের সদস্য",
          "id": "Family Member"
        },
        {
          "name": "Friend",
          "cultureValue": "বন্ধু",
          "id": "Friend"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "phoneNumberCategory",
      "family": "bioData",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে শ্রেণী নির্বাচন করুন"
    },
    {
      "localDataCache": "upazila",
      "fieldName": "Upazila",
      "visibility": "visible",
      "errorMessage": "",
      "isSummary": true,
      "title": "Upazila",
      "titleCulture": "উপজেলা",
      "condition": [],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "upazila",
      "family": "bioData",
      "isMandatory": true,
      "cultureErrorMessage": ""
    },
    {
      "localDataCache": "village",
      "fieldName": "Union",
      "visibility": "visible",
      "orderId": 6.0,
      "errorMessage": "Please select the union",
      "isNeededDefault": true,
      "title": "Union",
      "titleCulture": "ইউনিয়ন/ওয়ার্ড",
      "dependentID": "subVillage",
      "condition": [],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "village",
      "family": "bioData",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি ইউনিয়ন/ওয়ার্ড নির্বাচন করুন"
    },
    {
      "fieldName": "Village/Area",
      "visibility": "visible",
      "orderId": 7.0,
      "errorMessage": "Please select the village/area",
      "isNeededDefault": true,
      "title": "Village/Area",
      "titleCulture": "গ্রাম/এলাকা",
      "condition": [
        {
          "targetId": "otherVillage",
          "visibility": "visible",
          "eq": "Other"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "subVillage",
      "family": "bioData",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি গ্রাম/এলাকা নির্বাচন করুন"
    },
    {
      "isNotDefault": false,
      "fieldName": "Village Name",
      "visibility": "gone",
      "errorMessage": "Please enter a valid village name",
      "isSummary": true,
      "title": "Village Name",
      "hintCulture": "গ্রামের নাম লিখুন",
      "titleCulture": "গ্রামের নাম",
      "condition": [],
      "hint": "Enter Village Name",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": -1.0,
      "id": "otherVillage",
      "family": "bioData",
      "isMandatory": true,
      "maxLength": 100.0,
      "cultureErrorMessage": "অনুগ্রহ করে একটি সঠিক গ্রামের নাম লিখুন"
    },
    {
      "fieldName": "House and Road Number",
      "visibility": "visible",
      "minLength": 1.0,
      "errorMessage": "",
      "isSummary": true,
      "title": "House and Road Number",
      "hintCulture": "বাড়ি এবং রাস্তার নম্বর লিখুন",
      "titleCulture": "বাড়ি এবং রাস্তা নম্বর",
      "condition": [],
      "isEditable": true,
      "hint": "Enter house and road number",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": -1.0,
      "id": "houseNumber",
      "family": "bioData",
      "isMandatory": false,
      "maxLength": 100.0,
      "cultureErrorMessage": ""
    },
    {
      "fieldName": "National ID",
      "visibility": "visible",
      "minLength": 9.0,
      "errorMessage": "National ID is required",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "National ID",
      "hintCulture": "জাতীয় আই ডি লিখুন",
      "titleCulture": "জাতীয় আই ডি",
      "condition": [],
      "hint": "Enter National ID",
      "isEnabled": true,
      "isNeedAction": true,
      "viewType": "EditText",
      "inputType": 3.0,
      "id": "nationalId",
      "family": "bioData",
      "isMandatory": true,
      "maxLength": 50.0,
      "cultureErrorMessage": "জাতীয় আই ডি প্রয়োজন"
    },
    {
      "familyOrder": 3.0,
      "viewType": "CardView",
      "id": "bioMetrics",
      "title": "Bio metrics",
      "titleCulture": "বায়োমেট্রিক্স"
    },
    {
      "orientation": 0.0,
      "fieldName": "Gender",
      "visibility": "visible",
      "errorMessage": "Please select a gender",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Gender",
      "titleCulture": "লিঙ্গ",
      "optionType": "string",
      "condition": [
        {
          "targetId": "isPregnant",
          "visibility": "visible",
          "eq": "Female"
        },
        {
          "targetId": "diabetesDiagnosis",
          "visibility": "visible",
          "targetOption": "Gestational Diabetes(GDM)",
          "eq": "Female"
        }
      ],
      "isEditable": true,
      "optionsList": [
        {
          "name": "Male",
          "cultureValue": "পুরুষ",
          "id": "Male"
        },
        {
          "name": "Female",
          "cultureValue": "মহিলা",
          "id": "Female"
        },
        {
          "name": "Others",
          "cultureValue": "অন্যান্য",
          "id": "Others"
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "gender",
      "family": "bioMetrics",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে লিঙ্গ নির্বাচন করুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Is patient pregnant?",
      "visibility": "gone",
      "errorMessage": "Please select a valid option",
      "isNeededDefault": true,
      "title": "Is patient pregnant?",
      "titleCulture": "রোগী কি গর্ভবতী?",
      "optionType": "boolean",
      "condition": [],
      "isEditable": true,
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": "true"
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": "false"
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "isPregnant",
      "family": "bioMetrics",
      "isMandatory": true,
      "cultureErrorMessage": "একটি বৈধ অপসন নির্বাচন করুন"
    },
    {
      "fieldName": "Age",
      "visibility": "visible",
      "disableFutureDate": true,
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Age",
      "titleCulture": "বয়স",
      "isEditable": true,
      "isEnabled": true,
      "viewType": "Age",
      "id": "dateOfBirth",
      "family": "bioMetrics",
      "isMandatory": true
    },
    {
      "isNotDefault": true,
      "fieldName": "Height",
      "visibility": "visible",
      "orderId": 3.0,
      "maxValue": 300.0,
      "errorMessage": "Height is required and must be in a range from 50 to 300",
      "isSummary": false,
      "title": "Height (in cm)",
      "hintCulture": "উচ্চতা লিখুন",
      "titleCulture": "উচ্চতা (সেন্টিমিটারে)",
      "condition": [],
      "minValue": 50.0,
      "isEditable": true,
      "hint": "Enter Height",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "height",
      "family": "bioMetrics",
      "isMandatory": false
    },
    {
      "isNotDefault": false,
      "fieldName": "Weight",
      "visibility": "visible",
      "orderId": 4.0,
      "maxValue": 400.0,
      "errorMessage": "Weight is required and must be in a range from 10 to 400",
      "isSummary": false,
      "title": "Weight (in kg)",
      "hintCulture": "ওজন লিখুন",
      "titleCulture": "ওজন (কিলোগ্রামে)",
      "condition": [],
      "minValue": 10.0,
      "isEditable": true,
      "hint": "Enter Weight",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "weight",
      "family": "bioMetrics",
      "isMandatory": false
    },
    {
      "isEditable": true,
      "viewType": "InformationLabel",
      "id": "bmi",
      "family": "bioMetrics",
      "title": "BMI",
      "titleCulture": "বিএমআই"
    },
    {
      "orientation": 0.0,
      "fieldName": "Are you smoking or consuming tobacco in the past 12 months?",
      "visibility": "visible",
      "orderId": 6.0,
      "errorMessage": "Please select a valid option",
      "isDefaultVisible": true,
      "isSummary": false,
      "parentFamily": "bpLog",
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
      "id": "isRegularSmoker",
      "family": "bioMetrics",
      "isMandatory": true,
      "cultureErrorMessage": "একটি বৈধ অপসন নির্বাচন করুন"
    },
    {
      "familyOrder": 4.0,
      "viewType": "CardView",
      "id": "patientDiagnosisStatus",
      "parentFamily": "bpLog",
      "title": "Patient Status",
      "titleCulture": "রোগীর অবস্থা"
    },
    {
      "orientation": 1.0,
      "fieldName": "Hypertension Diagnosis",
      "visibility": "visible",
      "errorMessage": "Please select a valid option",
      "parentFamily": "bpLog",
      "isNeededDefault": true,
      "title": "Hypertension Diagnosis",
      "disableOnPrefill": true,
      "titleCulture": "উচ্চ রক্তচাপ নির্ণয়",
      "optionType": "string",
      "condition": [
        {
          "targetId": "hypertensionStatus",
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
      "viewType": "SingleSelectionView",
      "id": "isHtnDiagnosis",
      "family": "patientDiagnosisStatus",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 1.0,
      "fieldName": "Patient Type",
      "visibility": "gone",
      "errorMessage": "Please select a valid option",
      "parentFamily": "bpLog",
      "isNeededDefault": true,
      "title": "Patient Type",
      "disableOnPrefill": true,
      "titleCulture": "রোগীর ধরণ",
      "condition": [],
      "optionsList": [
        {
          "name": "Newly Diagnosed",
          "cultureValue": "নতুনভাবে ডায়াগনোসড",
          "id": "newlyDiagnosedHypertension"
        },
        {
          "name": "Known Patient",
          "cultureValue": "পুরাতন রোগী",
          "id": "knownPatientHypertension"
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "hypertensionStatus",
      "family": "patientDiagnosisStatus",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 1.0,
      "fieldName": "Diabetes Diagnosis",
      "visibility": "visible",
      "errorMessage": "Please select a valid option",
      "parentFamily": "bpLog",
      "isNeededDefault": true,
      "title": "Diabetes Diagnosis",
      "disableOnPrefill": true,
      "titleCulture": "ডায়াবেটিস নির্ণয়",
      "optionType": "string",
      "condition": [
        {
          "targetId": "diabetesStatus",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "diabetesDiagnosis",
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
      "viewType": "SingleSelectionView",
      "id": "isDiabetesDiagnosis",
      "family": "patientDiagnosisStatus",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 1.0,
      "fieldName": "Patient Type",
      "visibility": "gone",
      "errorMessage": "Please select a valid option",
      "parentFamily": "bpLog",
      "isNeededDefault": true,
      "title": "Patient Type",
      "disableOnPrefill": true,
      "titleCulture": "রোগীর ধরণ",
      "condition": [],
      "optionsList": [
        {
          "name": "Newly Diagnosed",
          "cultureValue": "নতুনভাবে ডায়াগনোসড",
          "id": "newlyDiagnosedDiabetes"
        },
        {
          "name": "Known Patient",
          "cultureValue": "পুরাতন রোগী",
          "id": "knownPatientDiabetes"
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "diabetesStatus",
      "family": "patientDiagnosisStatus",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 1.0,
      "fieldName": "Diagnosis",
      "visibility": "gone",
      "errorMessage": "Please select a valid option",
      "isNeededDefault": true,
      "title": "Diagnosis",
      "titleCulture": "রোগ নির্ণয়",
      "condition": [],
      "optionsList": [
        {
          "name": "Diabetes Mellitus Type 2",
          "cultureValue": "ডায়াবেটিস টাইপ ২",
          "id": "dmType2"
        },
        {
          "name": "Diabetes Mellitus Type 1",
          "cultureValue": "ডায়াবেটিস টাইপ ১",
          "id": "dmType1"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "diabetesDiagnosis",
      "family": "patientDiagnosisStatus",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "familyOrder": 5.0,
      "viewType": "CardView",
      "id": "patientHealthHistory",
      "parentFamily": "bpLog",
      "title": "Health History",
      "titleCulture": "স্বাস্থ্য তথ্য"
    },
    {
      "fieldName": "Heart Attack",
      "visibility": "visible",
      "errorMessage": "",
      "isSummary": false,
      "parentFamily": "bpLog",
      "isNeededDefault": true,
      "title": "Heart Attack",
      "titleCulture": "হার্ট অ্যাটাক",
      "condition": [],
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
      "id": "heartAttack",
      "family": "patientHealthHistory",
      "isMandatory": true
    },
    {
      "fieldName": "Stroke",
      "visibility": "visible",
      "errorMessage": "",
      "isSummary": false,
      "parentFamily": "bpLog",
      "isNeededDefault": true,
      "title": "Stroke",
      "titleCulture": "স্ট্রোক",
      "condition": [],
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
      "id": "stroke",
      "family": "patientHealthHistory",
      "isMandatory": true
    },
    {
      "fieldName": "Kidney Disease",
      "visibility": "visible",
      "errorMessage": "",
      "isSummary": false,
      "parentFamily": "bpLog",
      "isNeededDefault": true,
      "title": "Kidney Disease",
      "titleCulture": "কিডনি রোগ",
      "condition": [],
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
      "id": "kidneyDisease",
      "family": "patientHealthHistory",
      "isMandatory": true
    },
    {
      "fieldName": "COPD",
      "visibility": "visible",
      "errorMessage": "",
      "isSummary": false,
      "parentFamily": "bpLog",
      "isNeededDefault": true,
      "title": "COPD",
      "titleCulture": "সিওপিডি",
      "condition": [],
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
      "id": "copd",
      "family": "patientHealthHistory",
      "isMandatory": true
    },
    {
      "familyOrder": 5.0,
      "viewType": "CardView",
      "id": "qrCard",
      "parentFamily": "bpLog",
      "title": "Scan QR Code",
      "titleCulture": "QR কোড স্ক্যান করুন"
    },
    {
      "isEditable": true,
      "viewType": "QRView",
      "id": "qrCode",
      "parentFamily": "bpLog",
      "family": "qrCard",
      "title": "Scan QR Code",
      "isMandatory": true,
      "titleCulture": "QR কোড স্ক্যান করুন"
    },
    {
      "fieldName": "Submit",
      "viewType": "Button",
      "action": "formSubmission",
      "id": "btnSubmit",
      "title": "Submit",
      "titleCulture": "সাবমিট"
    }
  ],
  "time": 1.678841138701E12
}', updated_by=1, updated_at=CURRENT_TIMESTAMP
WHERE id=106;


-- 1) Update the Menu
UPDATE public.menu
SET menu='[{"name": "CONFIRM DIAGNOSIS", "type": "main", "order": 2, "displayValue": "রোগ নিশ্চিতকরণ (নিবন্ধিত রোগী)"}, {"name": "MY PATIENTS", "type": "main", "order": 3, "displayValue": "সেবা গ্রহীতা"}, {"name": "DISPENSE", "type": "main", "order": 4, "displayValue": "বিতরণ"}, {"name": "DASHBOARD", "type": "main", "order": 5, "displayValue": "ড্যাশবোর্ড"}]'::jsonb, updated_at= CURRENT_TIMESTAMP
WHERE id=17;