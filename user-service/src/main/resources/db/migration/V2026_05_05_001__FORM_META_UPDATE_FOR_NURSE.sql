-- Migration script to sync UHIS form_meta records
-- Handles: enrollment form
ALTER TABLE public.clinical_workflow
    ADD CONSTRAINT uq_clinical_workflow
        UNIQUE (id);


INSERT INTO public.clinical_workflow (id, name, module_type, workflow_name, display_order, conditions, country_id,
                                      created_by, updated_by, created_at, updated_at, is_active, is_deleted, group_name,
                                      app_types, is_read_only, view_screens, json_display_values, has_initial_value,
                                      display_values)
VALUES (103, 'REGISTRATION', 'clinical', 'registration', 11,
        '[{"moduleType": "assessment"}]',
        NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, True, False, NULL,
        '{COMMUNITY}', False, NULL, NULL, True, NULL) ON CONFLICT (id) DO
UPDATE
SET name = EXCLUDED.name, module_type = EXCLUDED.module_type, workflow_name = EXCLUDED.workflow_name, display_order = EXCLUDED.display_order, conditions = EXCLUDED.conditions, country_id = EXCLUDED.country_id, created_by = EXCLUDED.created_by, updated_by = EXCLUDED.updated_by, created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at, is_active = EXCLUDED.is_active, is_deleted = EXCLUDED.is_deleted, group_name = EXCLUDED.group_name, app_types = EXCLUDED.app_types, is_read_only = EXCLUDED.is_read_only, view_screens = EXCLUDED.view_screens, json_display_values = EXCLUDED.json_display_values, has_initial_value = EXCLUDED.has_initial_value, display_values = EXCLUDED.display_values;

-- 1) Insert or update enrollment form
ALTER TABLE public.form_meta
    ADD CONSTRAINT uq_form_meta
        UNIQUE (id);


INSERT INTO public.form_meta
    (id, form_input, form_type, clinical_workflow_id, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types)
VALUES (
    106,
    '{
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
          "localDataCache": "country",
          "fieldName": "Country",
          "visibility": "visible",
          "errorMessage": "",
          "isNeededDefault": true,
          "title": "Country",
          "titleCulture": "দেশ",
          "dependentID": "county",
          "condition": [],
          "isEnabled": true,
          "viewType": "Spinner",
          "id": "country",
          "family": "bioData",
          "isMandatory": true,
          "cultureErrorMessage": ""
        },
        {
          "fieldName": "County",
          "visibility": "visible",
          "errorMessage": "Please select a division",
          "isNeededDefault": true,
          "title": "Division",
          "titleCulture": "বিভাগ",
          "dependentID": "subCounty",
          "condition": [],
          "isEnabled": true,
          "viewType": "Spinner",
          "id": "county",
          "family": "bioData",
          "isMandatory": true,
          "cultureErrorMessage": "অনুগ্রহ করে একটি বিভাগ নির্বাচন করুন"
        },
        {
          "fieldName": "Sub County",
          "visibility": "visible",
          "errorMessage": "Please select a district",
          "isNeededDefault": true,
          "title": "District",
          "titleCulture": "জেলা",
          "dependentID": "upazila",
          "condition": [],
          "isEnabled": true,
          "viewType": "Spinner",
          "id": "subCounty",
          "family": "bioData",
          "isMandatory": true,
          "cultureErrorMessage": "অনুগ্রহ করে একটি জেলা নির্বাচন করুন"
        },
        {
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
              "id": "Newly Diagnosed"
            },
            {
              "name": "Known Patient",
              "cultureValue": "পুরাতন রোগী",
              "id": "Known Patient"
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
              "id": "Newly Diagnosed"
            },
            {
              "name": "Known Patient",
              "cultureValue": "পুরাতন রোগী",
              "id": "Known Patient"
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
              "id": "Diabetes Mellitus Type 2"
            },
            {
              "name": "Diabetes Mellitus Type 1",
              "cultureValue": "ডায়াবেটিস টাইপ ১",
              "id": "Diabetes Mellitus Type 1"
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
    }'::jsonb,
    'enrollment',
    103,
    true,
    false,
    NULL,
    NULL,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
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


UPDATE public.country_customization
SET form_input='<!DOCTYPE html><html><head>  <meta name="viewport" content="width=device-width, initial-scale=1.0" />  <style>    html,    body {      max-width: 100%;      overflow-x: hidden;    }    .requlartext {      font-size: 16px;      font-family: "Inter";      font-weight: 400;      line-height: 1.6;    }    .boldtext {      font-size: 16px;      font-family: "Inter";      font-weight: 700;      line-height: 1.6;    }    a {      word-wrap: break-word;    }    .bold-text {      font-weight: bold;      padding-bottom: 10px;    }    ul {      margin: 0px;    }    /* Extra small devices (phones, 600px and down) */    @media only screen and (max-width: 600px) {      .requlartext {        font-size: 16px;        font-family: "Inter";        font-weight: 400;        line-height: 1.6;      }      .boldtext {        font-size: 16px;        font-family: "Inter";        font-weight: 700;        line-height: 1.6;      }    }    /* Small devices (portrait tablets and large phones, 600px and up) */    @media only screen and (min-width: 600px) {      .requlartext {        font-size: 20px;        font-family: "Inter";        font-weight: 400;        line-height: 1.6;      }      .boldtext {        font-size: 20px;        font-family: "Inter";        font-weight: 700;        line-height: 1.6;      }    }    /* Medium devices (landscape tablets, 768px and up) */    @media only screen and (min-width: 768px) {      .requlartext {        font-size: 20px;        font-family: "Inter";        font-weight: 400;        line-height: 1.6;      }      .boldtext {        font-size: 20px;        font-family: "Inter";        font-weight: 700;        line-height: 1.6;      }    }    /* Large devices (laptops/desktops, 992px and up) */    @media only screen and (min-width: 992px) {      .requlartext {        font-size: 20px;        font-family: "Inter";        font-weight: 400;        line-height: 1.6;      }      .boldtext {        font-size: 20px;        font-family: "Inter";        font-weight: 700;        line-height: 1.6;      }    }    /* Extra large devices (large laptops and desktops, 1200px and up) */    @media only screen and (min-width: 1200px) {      .requlartext {        font-size: 20px;        font-family: "Inter";        font-weight: 400;        line-height: 1.6;      }      .boldtext {        font-size: 20px;        font-family: "Inter";        font-weight: 700;        line-height: 1.6;      }    }  </style></head><body>  <div class="boldtext">    <div class="bold-text"> Medtronic Labs SPICE&trade;      <div> Patient Consent and Notification Background:</div>    </div>  </div>  <div class="requlartext">    <div>Hypertension (also known as high blood pressure) and diabetes (also known as high blood      sugar) are growing health concerns in Sub-Saharan Africa and across the world. You are being invited to      participate in the Medtronic Labs SPICE&trade; Management program because you have hypertension or      diabetes or both.</div>    <div>Managing your condition, attending clinic appointments, getting prescriptions filled,      and being compliant with your medications and management plan can be challenging. It can also be difficult      for      your health care provider, such as your doctor, to track your blood pressure (BP) or blood glucose, health      status, and medication information over time.</div>    <div>The Medtronic Labs SPICE&trade; program, uses a new      method to improve clinical care for patients with hypertension and diabetes. This program seeks to track      your BP      and blood glucose data over time and to present it in an understandable way for your health care provider,      empower you by providing more information about your hypertension and diabetes status, with the overall      goals of      providing improved care to reduce related complications and challenges.    </div>    <div>Program Procedures      <div>As a        participant in this program, you will:        <ul>          <li>Be requested to visit the clinic/ hospital for enrollment            into the program. You will be informed about the program and if you agree to participate, will            be enrolled into            the Medtronic Labs SPICE&trade; system.</li>          <li>Receive educational information about            hypertension and diabetes.</li>          <li>Be asked to comply with the follow-up plan your health care provider            provides you to the best of your ability:</li>          <li>Regularly have your BP and blood glucose checked , per            your follow-up plan.</li>          <li>Attend hospital/ clinic medical reviews to see your health care provider, per            your follow-up plan.</li>          <li>Receive and review short message service (SMS) messages with information from            your health care provider.</li>        </ul>      </div>    </div>    <div>Risk(s):      <div>Risks associated with this program include delays or inaccurate        information getting to your doctor or nurse that might potentially impact your care. To minimize this        risk, we        are using automated BP monitors and glucometers that are already approved to be purchased locally. All        software        being used has been carefully tested to make sure it is functioning as expected and is accurate. There        are also        checks in the system to ensure your information is being sent to your doctor.</div>      <div>In situations where you are        instructed to go to the hospital/ clinic your doctor or nurse will be notified via SMS and will        follow-up with        you. In this regard, you are required to provide accurate contact information (i.e. telephone number) to        your        doctor and you will be required to inform your doctor in the event of any change of such contact        information.</div>    </div>    <div>Benefit(s):      <div>Patient and population benefits:        <ul>          <li>You may learn more about your            condition and how to better your health status.</li>          <li>You will have access to regular BP and blood            glucose measurements and will receive clear actionable information, which may help you in            managing your            hypertension and/ or diabetes.</li>          <li>Information collected from the program may be used to further            benefit future similar patients or family members with hypertension, diabetes or heart disease          </li>        </ul>      </div>    </div>    <div>Confidentiality/ Use of Personal Information:      <div>While participating in this program the following information will be collected:        <ul>          <li>identifying information (age, gender, phone number) and medical data            and health information from you and from your medical records as prepared by your doctor            including treatment and            examination notes, and other health related information</li>          <li>You will be assigned a program ID that will be            used for unique identification and to protect data privacy.</li>        </ul>        <div>Your doctor, nurse, pharmacist, those checking          your BP or blood glucose, and other designated parties that are involved in the program (for example          those          processing the program data) may have direct access to your personal information.</div>        <div>As an enrolled          participant in the program, your personal information will be transferred to the United States as          part of          processing, with computing support from the software team in India. The program team will have your          personal          information processed manually or by computer, including the use of internet or of cloud computing.          By enrolling          in the program, you agree to the said transfer, storage and processing of your personal information.          Data          results from the program may be published but will not disclose your name or any other identifying          characteristics. No personal information will be used to market to you without your consent.</div>        <div> Your          de-identified medical information may also be used for additional research, educational purposes,          publications,          population health review, future health studies, development of new medical products or procedures,          or for          obtaining future approvals for health systems. In addition, the program team may also be required to          disclose          your personal information and health information if required by law or by a court order.</div>        <div>There          is no          patient portal to access your personal information collected as part of this program, but this          information can          be requested directly from your doctor or nurse.</div>        <div>The program will handle your personal information in          accordance with appropriate confidentiality standards and all applicable data protection and privacy          laws.</div>      </div>      <div>Participation:        <div>Whether you take part in this program is up to you. If you choose to join the program, you          may stop at any time, and this will not affect your current medical care.</div>        <div>Please notify your doctor or          nurse if you would like to withdraw.</div>        <div>You may also choose not to answer any question you find uncomfortable          or private during the program. There will be no consequence, loss of benefit or care to you if you          choose to          leave the program. Your collected data may be used as part of the program, unless you request          otherwise.</div>        <div>Program team members from may reach out to you via SMS or calls to ask about your experience or in          follow-up to          missed assessment or medical reviews, as part of tele-counseling services. You may notify them if          you wish to          not receive any calls or SMS.</div>      </div>      <div>Compensation:        <div>You will not receive any compensation for participating          in this program.</div>      </div>      <div>SMS:        <div>By signing up for the program, you are accepting to receive SMS messages used          for communication of messages from your doctor or nurse, or instructions to pick up filled          prescriptions. SMS          messages from the software application will not be used for marketing purposes. If you wish to stop          receiving          the SMS messages, kindly inform your doctor or nurse.</div>      </div>      <div>Secondary use of data:        <div>Your de-identified          medical information may be combined with data from other program participants and used by the          program team for          research, marketing, or publication purposes, or to inform on the performance of the Medtronic Labs          SPICE&trade; system.</div>        <div>Additionally, your de-identified medical information along with other          patients&rsquo; may also be used by program stakeholders, such as the Ministry of Health and          County/Regional          Health teams, as part of their assessment of overall patient population health and to evaluate          trends.</div>        <div>Identifying information will be removed from individual patient records before sharing with program          stakeholders          to protect patient privacy.</div>        <div>Consent for the secondary uses of program data is separate from your medical          treatment and does not affect your care.</div>      </div>      <div>Contacts:        <div>If you have any questions concerning this          program, please do not hesitate to contact your doctor or nurse or          <a href="mailto:support@medtroniclabs.org">support@medtroniclabs.org</a>        </div>      </div>      <div>Statement of the person giving consent:</div>      <div>I have read the        information on this program or have had it translated into a language I understand. I have also talked        it over        to my satisfaction.</div>      <div>I understand that my participation is voluntary.</div>      <div>I know enough about the        purpose, methods, risks, and benefits of the program to decide that I want to take part in it.</div>      <div>I        understand that I may freely stop being part of this program at any time without having to explain        myself.</div>      <div>I understand and agree that, as part of the program, the program team shall collect my personal        information        which may be disclosed to doctors, nurses, pharmacists, and BP/Glucose checkers, and other parties that        are        involved in the program as well as other third parties.</div>      <div>I understand that the program may be modified,        amended, or terminated at any time with or without notice.</div>      <div> I understand and agree that the program team        will store my personal information for a period of up to ten (10) years after the conclusion of the        program.</div>      <div>If requested, I have received a copy of this consent and notification form to keep for        myself.</div>      <div>The Healthcare worker will be accepting the above-mentioned Terms and Conditions on behalf of        Screening Participant.</div>    </div></body></html>',
    "type"='enrollment',
    category='Consent_form',
    is_default= false,
    tenant_id=2,
    country_id=1,
    updated_by=1,
    updated_at=CURRENT_TIMESTAMP,
    is_deleted= false,
    is_active= true,
    culture_id=1,
    clinical_workflow_id=103
WHERE id = 6;
UPDATE public.country_customization
SET form_input='<!DOCTYPE html> <html>  <head>     <meta name="viewport" content="width=device-width, initial-scale=1.0" />     <style>         html,         body {             max-width: 100%;             overflow-x: hidden;         }          .requlartext {             font-size: 16px;             font-family: "Inter";             font-weight: 400;             line-height: 1.6;         }          .boldtext {             font-size: 16px;             font-family: "Inter";             font-weight: 700;             line-height: 1.6;         }          a {             word-wrap: break-word;         }          .bold-text {             font-weight: bold;             padding-bottom: 10px;         }          ul {             margin: 0px;         }          /* Extra small devices (phones, 600px and down) */         @media only screen and (max-width: 600px) {             .requlartext {                 font-size: 16px;                 font-family: "Inter";                 font-weight: 400;                 line-height: 1.6;             }              .boldtext {                 font-size: 16px;                 font-family: "Inter";                 font-weight: 700;                 line-height: 1.6;             }         }          /* Small devices (portrait tablets and large phones, 600px and up) */         @media only screen and (min-width: 600px) {             .requlartext {                 font-size: 20px;                 font-family: "Inter";                 font-weight: 400;                 line-height: 1.6;             }              .boldtext {                 font-size: 20px;                 font-family: "Inter";                 font-weight: 700;                 line-height: 1.6;             }         }          /* Medium devices (landscape tablets, 768px and up) */         @media only screen and (min-width: 768px) {             .requlartext {                 font-size: 20px;                 font-family: "Inter";                 font-weight: 400;                 line-height: 1.6;             }              .boldtext {                 font-size: 20px;                 font-family: "Inter";                 font-weight: 700;                 line-height: 1.6;             }         }          /* Large devices (laptops/desktops, 992px and up) */         @media only screen and (min-width: 992px) {             .requlartext {                 font-size: 20px;                 font-family: "Inter";                 font-weight: 400;                 line-height: 1.6;             }              .boldtext {                 font-size: 20px;                 font-family: "Inter";                 font-weight: 700;                 line-height: 1.6;             }         }          /* Extra large devices (large laptops and desktops, 1200px and up) */         @media only screen and (min-width: 1200px) {             .requlartext {                 font-size: 20px;                 font-family: "Inter";                 font-weight: 400;                 line-height: 1.6;             }              .boldtext {                 font-size: 20px;                 font-family: "Inter";                 font-weight: 700;                 line-height: 1.6;             }         }     </style> </head>  <body>     <div class="requlartext">         <div>             স্বাস্থ্য অধিদপ্তরের এনসিডিসি ও ব্র্যাক স্বাস্থ্য কর্মসূচির ৩৬০ ডিগ্রী এনসিডি কেয়ার প্রকল্পের সহায়তায়             আমরা এই NCD কর্নারে অসংক্রামক রোগ যেমন উচ্চ রক্তচাপ, ডায়াবেটিস, শ্বাসকষ্ট, হৃদরোগসহ অন্যান্য দীর্ঘস্থায়ী             রোগের স্ক্রিনিং, চিকিৎসা পরামর্শ ও প্রয়োজনীয় রেফারেল সেবা প্রদান করছি। এই কার্যক্রমের মূল উদ্দেশ্য হলো             অসংক্রামক রোগ দ্রুত শনাক্ত করা, নিয়ন্ত্রণে আনা এবং আপনার স্বাস্থ্য সুরক্ষা নিশ্চিত করা।             এই সেবার জন্য আপনার কিছু ব্যক্তিগত ও স্বাস্থ্যসংক্রান্ত তথ্য সংগ্রহ করা হবে। এই তথ্য শুধুমাত্র চিকিৎসা সেবা             প্রদান, স্বাস্থ্য সচেতনতা বৃদ্ধি, সামাজিক উন্নয়ন, বিশ্লেষণ ও গবেষণার কাজে ব্যবহার করা হবে।         </div>         </br>         <div>             আপনার পরিচয় গোপন রাখা হবে এবং তথ্য নিরাপদে সংরক্ষণ করা হবে।             আপনার তথ্য সংগ্রহ করে উল্লিখিত কাজে ব্যবহার করতে আপনি কি সম্মতি দিচ্ছেন?         </div>     </div> </body>  </html>',
    "type"='enrollment',
    category='Consent_form',
    is_default= false,
    tenant_id=2,
    country_id=1,
    updated_by=1,
    updated_at=CURRENT_TIMESTAMP,
    is_deleted= false,
    is_active= true,
    culture_id=2,
    clinical_workflow_id=103
WHERE id = 8;