-- LabTest Table changes
ALTER TABLE public.lab_test_customization ADD COLUMN is_recommended BOOLEAN DEFAULT FALSE;

-- Medication Table changes
ALTER TABLE public.medication ADD COLUMN is_recommended BOOLEAN DEFAULT FALSE;


INSERT INTO public.api_role_permission ("method",api,roles,"type",service_name,created_by,updated_by,created_at,updated_at,is_active,is_deleted) VALUES
    ('POST','/medication/recommendation','{NURSE}','API_PERMISSION','ADMIN_SERVICE',1,1, NOW(),NOW(),true,false),
    ('POST','/lab-test-customization/recommendation','{NURSE}','API_PERMISSION','ADMIN_SERVICE',1,1, NOW(),NOW(),true,false);


-- Added Dosage frequency for the medication.
INSERT INTO public.dosage_frequency (name, description, display_order, created_by, updated_by, created_at, updated_at,
                                     is_active, is_deleted)
VALUES ('TDS', 'Three times a day', 102, 1, 1, NOW(), NOW(), true, false),
       ('OTHER', '', 112, 1, 1, NOW(), NOW(), true, false),
       ('PRN', 'when required', 109, 1, 1, NOW(), NOW(), true, false),
       ('BD', 'Twice a day', 101, 1, 1, NOW(), NOW(), true, false),
       ('OM', 'In the morning', 104, 1, 1, NOW(), NOW(), true, false),
       ('AC', 'Before food', 108, 1, 1, NOW(), NOW(), true, false),
       ('QDS', 'Four times a day', 103, 1, 1, NOW(), NOW(), true, false),
       ('CC', 'With food', 106, 1, 1, NOW(), NOW(), true, false),
       ('PC', 'After food', 107, 1, 1, NOW(), NOW(), true, false),
       ('OD', 'Daily', 100, 1, 1, NOW(), NOW(), true, false),
       ('ON', 'At night', 105, 1, 1, NOW(), NOW(), true, false),
       ('AM', 'Once a day', 110, 1, 1, NOW(), NOW(), true, false),
       ('PM', 'Once a day', 111, 1, 1, NOW(), NOW(), true, false);


-- Update the Menu for Nurse role.
UPDATE public.menu
SET meta='{Symptoms,MedicalCompliance,Reasons,MetaData,DosageFrequency,DosageForm,Unit,Diagnosis}', updated_by=1, updated_at=NOW()
WHERE id=17;


-- 1) Update enrollment form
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
      "condition": [
        {
          "eqList": [
            "nid",
            "brn"
          ],
          "targetId": "identityValue",
          "visibility": "visible"
        }
      ],
      "defaultValue": null,
      "errorMessage": "Please select ID Type",
      "cultureErrorMessage": "অনুগ্রহ করে আইডির ধরন নির্বাচন করুন",
      "family": "bioData",
      "fieldName": "idType",
      "id": "identityType",
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "optionsList": [
        {
          "id": "nid",
          "name": "National ID",
          "cultureValue": "জাতীয় পরিচয় পত্র (NID)"
        },
        {
          "id": "brn",
          "name": "BRN",
          "cultureValue": "জন্ম নিবন্ধন নম্বর (BRN)"
        },
        {
          "id": "na",
          "name": "Not Available",
          "cultureValue": "সাথে নেই"
        }
      ],
      "title": "ID Type",
      "titleCulture": "আইডির ধরন",
      "orderId": 0,
      "viewType": "Spinner",
      "visibility": "visible"
    },
    {
      "family": "bioData",
      "fieldName": "National ID",
      "hint": "Enter National ID",
      "hintCulture": "জাতীয় পরিচয়পত্র নম্বর লিখুন",
      "id": "identityValue",
      "inputType": 96,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "orderId": 1,
      "title": "National ID",
      "titleCulture": "জাতীয় পরিচয়পত্র (NID) (≥১৮ বছর)",
      "viewType": "EditText",
      "visibility": "gone"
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
      "condition": [
        {
          "eq": "0",
          "targetId": "phoneNumberCategory",
          "visibility": "gone"
        }
      ],
      "family": "bioData",
      "fieldName": "Mobile Number",
      "hint": "Enter Mobile Number",
      "hintCulture": "মোবাইল নম্বর লিখুন",
      "id": "phoneNumber",
      "inputType": 3,
      "isEnabled": true,
      "maxLength": 11,
      "minLength": 1,
      "naValue": 0,
      "isMandatory": true,
      "isNeededDefault": true,
      "orderId": 3,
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
      "errorMessage": "Please select mobile number category",
      "cultureErrorMessage": "অনুগ্রহ করে মোবাইল নম্বরের ধরন নির্বাচন করুন",
      "family": "bioData",
      "fieldName": "phoneNumberCategory",
      "id": "phoneNumberCategory",
      "isEditable": true,
      "isEnabled": true,
      "isMandatory": true,
      "isNeededDefault": true,
      "optionsList": [
        {
          "id": "Personal",
          "name": "Personal (Self)",
          "cultureValue": "ব্যাক্তিগত (নিজস্ব)"
        },
        {
          "id": "Family Member",
          "name": "Family Member",
          "cultureValue": "পরিবারের সদস্য"
        },
        {
          "id": "Friend",
          "name": "Friend",
          "cultureValue": "প্রতিবেশী/বন্ধু"
        }
      ],
      "title": "Mobile number category",
      "titleCulture": "মোবাইল নম্বরের ধরন",
      "orderId": 4,
      "viewType": "Spinner",
      "visibility": "visible"
    },
    {
      "localDataCache": "chiefdom",
      "fieldName": "Upazila",
      "visibility": "visible",
      "errorMessage": "",
      "isSummary": true,
      "title": "Upazila",
      "titleCulture": "উপজেলা",
      "condition": [],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "chiefdom",
      "family": "bioData",
      "dependentID": "village",
      "isMandatory": true,
      "cultureErrorMessage": ""
    },
    {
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
      "disableFutureDate": true,
      "family": "bioMetrics",
      "fieldName": "Age",
      "id": "dateOfBirth",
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
      "orderId": 5,
      "visibility": "visible"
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
    }
  ],
  "time": 1.678841138701E12
}', updated_by=1, updated_at=CURRENT_TIMESTAMP
WHERE id=106;
