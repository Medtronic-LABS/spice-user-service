INSERT INTO meta_code_details (name, codes, text) VALUES ('eyeTestOutcome', '[{"code": "29271-4", "system": "http://loinc.org", "display": "Eye Test Outcome"}]'::jsonb, 'Eye Test Outcome');
INSERT INTO meta_code_details (name, codes, text) VALUES ('noProblem', '[{"code": "860970003", "system": "http://snomed.info/sct", "display": "No Problem"}]'::jsonb, 'No Problem');
INSERT INTO meta_code_details (name, codes, text) VALUES ('myopia', '[{"code": "57190000", "system": "http://snomed.info/sct", "display": "Myopia"}]'::jsonb, 'Myopia');
INSERT INTO meta_code_details (name, codes, text) VALUES ('presbyopia', '[{"code": "41256004", "system": "http://snomed.info/sct", "display": "Presbyopia"}]'::jsonb, 'Presbyopia');
INSERT INTO meta_code_details (name, codes, text) VALUES ('cataract', '[{"code": "193570009", "system": "http://snomed.info/sct", "display": "Cataract"}]'::jsonb, 'Cataract');
INSERT INTO meta_code_details (name, codes, text) VALUES ('otherProblem', '[{"code": "371405004", "system": "http://snomed.info/sct", "display": "Other Problem"}]'::jsonb, 'Other Problem');
INSERT INTO meta_code_details (name, codes, text) VALUES ('glassPower', '[{"code": "28771-4", "system": "http://loinc.org", "display": "Glass Power"}]'::jsonb, 'Glass Power');
INSERT INTO meta_code_details (name, codes, text) VALUES ('singleVision', '[{"code": "397287009", "system": "http://snomed.info/sct", "display": "Single Vision"}]'::jsonb, 'Single Vision');
INSERT INTO meta_code_details (name, codes, text) VALUES ('biFocal', '[{"code": "397285001", "system": "http://snomed.info/sct", "display": "Bi Focal"}]'::jsonb, 'Bi Focal');

UPDATE public.clinical_workflow
SET conditions = $$ 
[
  {
    "gender": "male",
    "maxAge": null,
    "minAge": 216,
    "moduleType": "assessment"
  },
  {
    "gender": "female",
    "maxAge": null,
    "minAge": 216,
    "moduleType": "assessment"
  }
]
$$::jsonb
WHERE workflow_name in ('ncd','eye_care','cataract');

UPDATE public.form_meta
SET form_input = $$ 
{
  "time": 1678841138701,
  "formLayout": [
    {
      "id": "symptomsLog",
      "title": "Symptoms",
      "viewType": "CardView",
      "familyOrder": 1.0,
      "titleCulture": "লক্ষণ"
    },
    {
      "id": "hasSymptoms",
      "title": "Has the Patient had any symptoms since the last follow up?",
      "family": "symptomsLog",
      "orderId": 0.0,
      "viewType": "SingleSelectionView",
      "condition": [
        {
          "eq": "Yes",
          "targetId": "ncdSymptoms",
          "visibility": "visible"
        },
        {
          "eq": "No",
          "targetId": "newWorseningSymptoms",
          "visibility": "gone"
        }
      ],
      "fieldName": "Has the Patient had any symptoms since the last follow up?",
      "isEnabled": true,
      "isSummary": false,
      "optionType": "boolean",
      "visibility": "visible",
      "isMandatory": true,
      "optionsList": [
        {
          "id": "Yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "No",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "orientation": 0.0,
      "errorMessage": "Please select a valid option",
      "titleCulture": "শেষ ফলোআপের পর থেকে রোগীর কি কোনও লক্ষণ দেখা দিয়েছে?",
      "isNeededDefault": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "ncdSymptoms",
      "title": "Select Symptoms",
      "family": "symptomsLog",
      "orderId": 1.0,
      "viewType": "DialogCheckbox",
      "condition": [],
      "fieldName": "Select Symptoms",
      "isEnabled": true,
      "isSummary": true,
      "visibility": "gone",
      "isMandatory": true,
      "optionsList": [],
      "errorMessage": "Please select the symptoms",
      "titleCulture": "লক্ষণ নির্বাচন করুন",
      "isNeededDefault": true
    },
    {
      "id": "newWorseningSymptoms",
      "hint": "Type your comments",
      "title": "Any new or worsening symptoms",
      "family": "symptomsLog",
      "orderId": 1.0,
      "viewType": "EditText",
      "condition": [],
      "fieldName": "Any new or worsening symptoms",
      "inputType": 96.0,
      "isEnabled": true,
      "isSummary": true,
      "visibility": "gone",
      "hintCulture": "আপনার মন্তব্য লিখুন",
      "isMandatory": true,
      "errorMessage": "Please enter valid comments",
      "isNotDefault": false,
      "titleCulture": "নতুন বা আগের তুলনায় বেড়ে যাওয়া উপসর্গ",
      "onlyAlphabets": true,
      "isNeededDefault": true,
      "নতুন বা খারাপ লক্ষণ": "নতুন বা খারাপ লক্ষণ"
    },
    {
      "id": "compliance",
      "title": "Are you taking medication regularly?",
      "family": "symptomsLog",
      "orderId": 2.0,
      "viewType": "Spinner",
      "isSummary": true,
      "titleSummary": "Medication Adherence",
      "titleSummaryCulture": "ঔষধ আনুগত্য",
      "fieldName": "Are you taking medication regularly?",
      "isEnabled": true,
      "visibility": "visible",
      "isMandatory": true,
      "optionsList": [
        {
          "id": "Yes",
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": "No",
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "errorMessage": "Please select the medication",
      "titleCulture": "আপনি কি নিয়মিত ঔষধ খাচ্ছেন?",
      "isNeededDefault": true,
      "cultureErrorMessage": "অনুগ্রহ করে ঔষধ নির্বাচন করুন"
    },
    {
      "id": "bpLog",
      "title": "Blood Pressure & Vitals",
      "viewType": "CardView",
      "familyOrder": 2.0,
      "titleCulture": "রক্তচাপের গুরুত্বপূর্ণ উপাদান",
      "isDefaultVisible": true
    },
    {
      "id": "height",
      "hint": "Enter Height",
      "title": "Height (in cm)",
      "family": "bpLog",
      "maxValue": 300.0,
      "minValue": 50.0,
      "viewType": "EditText",
      "condition": [],
      "fieldName": "Height",
      "inputType": 8192.0,
      "isEnabled": true,
      "isSummary": true,
      "visibility": "visible",
      "hintCulture": "উচ্চতা লিখুন",
      "isMandatory": true,
      "errorMessage": "Height is required and must be in a range from 50 to 300",
      "isNotDefault": true,
      "titleCulture": "উচ্চতা (সেন্টিমিটারে)",
      "isNeededDefault": true,
      "cultureErrorMessage": "উচ্চতা প্রয়োজন এবং ৫০ থেকে ১০০ রেঞ্জের মধ্যে হতে হবে"
    },
    {
      "id": "weight",
      "hint": "Enter Weight",
      "title": "Weight (in kg)",
      "family": "bpLog",
      "maxValue": 400.0,
      "minValue": 10.0,
      "viewType": "EditText",
      "condition": [],
      "fieldName": "Weight (in kg)",
      "inputType": 8192.0,
      "isEnabled": true,
      "isSummary": true,
      "visibility": "visible",
      "hintCulture": "ওজন লিখুন",
      "isMandatory": true,
      "errorMessage": "Weight is required and must be in a range from 10 to 400",
      "titleCulture": "ওজন (কিলোগ্রামে)",
      "isNeededDefault": true,
      "cultureErrorMessage": "ওজন প্রয়োজন এবং ৫০ থেকে ১০০ রেঞ্জের মধ্যে হতে হবে"
    },
    {
      "id": "bmi",
      "title": "BMI",
      "family": "bpLog",
      "viewType": "InformationLabel",
      "isSummary": true,
      "titleCulture": "বিএমআই"
    },
    {
      "id": "bpLogDetails",
      "title": "Blood Pressure",
      "family": "bpLog",
      "maxValue": 300.0,
      "minValue": 30.0,
      "viewType": "BP",
      "fieldName": "Blood Pressure",
      "isEnabled": true,
      "isSummary": true,
      "maxLength": 3.0,
      "totalCount": 3.0,
      "titleSummary": "Average Blood Pressure",
      "titleSummaryCulture": "গড় রক্তচাপ",
      "visibility": "visible",
      "isMandatory": true,
      "errorMessage": "Please enter a blood pressure value",
      "instructions": [
        "Ensure participant has rested for at least 5 minutes before capturing readings.",
        "Ensure participant is sitting calmly on a chair/stool with their feet flat on the floor, their back upright and supported.",
        "Rest the participant's arm on a flat surface at heart level.",
        "Place the bottom of the cuff above the bend of the elbow.",
        "Take at least 2 readings (on separate arms of the participant) with a gap/break of 1 minute between the two readings and record both results."
      ],
      "titleCulture": "রক্তচাপ",
      "pulseMaxValue": 300.0,
      "pulseMinValue": 35.0,
      "mandatoryCount": 1.0,
      "isNeededDefault": true,
      "isDefaultVisible": true,
      "cultureErrorMessage": "অনুগ্রহ করে রক্তচাপের ভ্যালু লিখুন",
      "instructionsCulture": [
        "নিশ্চিত করুন যে অংশগ্রহণকারী রিডিং ক্যাপচার করার আগে কমপক্ষে 5 মিনিটের জন্য বিশ্রাম নিয়েছে।",
        "নিশ্চিত করুন যে অংশগ্রহণকারী একটি চেয়ার/স্টুলে তাদের পা মেঝেতে সমতল রেখে শান্তভাবে বসে আছে এবং তাদের পিঠ সোজা এবং সমর্থিত।",
        "হার্ট লেভেলে সমতল পৃষ্ঠে অংশগ্রহণকারীর বাহু বিশ্রাম করুন।",
        "কাফের নীচের অংশটি কনুইয়ের বাঁকের উপরে রাখুন।",
        "দুটি রিডিংয়ের মধ্যে 1 মিনিটের ব্যবধান/ব্রেক সহ কমপক্ষে 2টি রিডিং নিন (অংশগ্রহণকারীর পৃথক বাহুতে) এবং উভয় ফলাফল রেকর্ড করুন।"
      ]
    },
    {
      "id": "isRegularSmoker",
      "title": "Are you a regular smoker or have you been a regular smoker in the past 12 months?",
      "family": "bpLog",
      "viewType": "SingleSelectionView",
      "condition": [],
      "fieldName": "Are you a regular smoker or have you been a regular smoker in the past 12 months?",
      "isEnabled": true,
      "isSummary": false,
      "optionType": "boolean",
      "visibility": "visible",
      "isMandatory": true,
      "optionsList": [
        {
          "id": true,
          "name": "Yes",
          "cultureValue": "হ্যাঁ"
        },
        {
          "id": false,
          "name": "No",
          "cultureValue": "না"
        }
      ],
      "orientation": 0.0,
      "errorMessage": "Please select a valid option",
      "titleCulture": "আপনি কি নিয়মিত ধূমপায়ী অথবা আপনি গত ১২ বছরে নিয়মিত ধূমপায়ী ছিলেন?",
      "isNeededDefault": true,
      "isDefaultVisible": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "glucoseLog",
      "title": "Blood Glucose",
      "viewType": "CardView",
      "familyOrder": 3.0,
      "titleCulture": "ব্লাড গ্লুকোজ",
      "isDefaultVisible": true
    },
    {
      "id": "glucoseType",
      "title": "Name of Investigation",
      "family": "glucoseLog",
      "orderId": 1.0,
      "viewType": "Spinner",
      "condition": [
        {
          "eqList": [
            "fbs",
            "rbs"
          ],
          "targetId": "glucose",
          "visibility": "visible"
        }
      ],
      "fieldName": "Name of Investigation",
      "isEnabled": true,
      "isSummary": false,
      "visibility": "visible",
      "isMandatory": true,
      "optionsList": [
        {
          "id": "fbs",
          "name": "FBS (Before Meal)",
          "cultureValue": "এফবিএস (খালি পেটে)"
        },
        {
          "id": "rbs",
          "name": "RBS (After Meal)",
          "cultureValue": "আরবিএস (ভরা পেটে)"
        }
      ],
      "orientation": 0.0,
      "errorMessage": "Please select a valid option",
      "titleCulture": "পরীক্ষার নাম",
      "isNeededDefault": false,
      "isDefaultVisible": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "glucose",
      "hint": "Enter Glucose Reading",
      "title": "Blood Glucose",
      "family": "glucoseLog",
      "maxValue": 33.0,
      "minValue": 0.6,
      "viewType": "EditText",
      "condition": [],
      "fieldName": "Blood Glucose",
      "inputType": 8192.0,
      "isEnabled": true,
      "isSummary": true,
      "visibility": "gone",
      "hintCulture": "গ্লুকোজ রিডিং লিখুন",
      "isMandatory": true,
      "errorMessage": "Please select a valid option",
      "titleCulture": "ব্লাড গ্লুকোজ",
      "unitMeasurement": "mmol/L",
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "hba1c",
      "hint": "Enter HbA1c Reading",
      "title": "HbA1c",
      "family": "glucoseLog",
      "maxValue": 50.0,
      "minValue": 1.0,
      "viewType": "EditText",
      "condition": [],
      "fieldName": "HbA1c",
      "inputType": 8192.0,
      "isEnabled": true,
      "isSummary": true,
      "visibility": "visible",
      "hintCulture": "HbA1c রিডিং লিখুন",
      "isMandatory": false,
      "errorMessage": "",
      "titleCulture": "HbA1c",
      "unitMeasurement": "%"
    }
  ]
}
$$::jsonb
WHERE form_type = 'ncd';

UPDATE public.form_meta
SET form_input = $$ 
{
  "formLayout": [
    {
      "familyOrder": 8.0,
      "viewType": "CardView",
      "isDefaultVisible": true,
      "id": "eyeCare",
      "title": "Eye Care",
      "titleCulture": "চোখ পরীক্ষা"
    },
    {
      "fieldName": "Eye Test Outcome",
      "visibility": "visible",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isDefaultVisible": true,
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Eye Test Outcome",
      "titleCulture": "চোখ পরীক্ষার ফলাফল",
      "condition": [
        {
          "targetId": "referPlace",
          "visibility": "visible",
          "eqList": [
            "cataracts",
            "myopia",
            "otherProblem"
          ]
        },
        {
          "targetId": "glassPower",
          "visibility": "visible",
          "eq": "presbyopia"
        }
      ],
      "optionsList": [
        {
          "name": "Cataracts",
          "cultureValue": "ছানি",
          "id": "cataracts"
        },
        {
          "name": "Myopia",
          "cultureValue": "দূরদৃষ্টি সমস্যা",
          "id": "myopia"
        },
        {
          "name": "Presbyopia",
          "cultureValue": "প্রেসবায়োপিয়া বা নিকট দৃষ্টি সমস্যা",
          "id": "presbyopia"
        },
        {
          "name": "Other Problem",
          "cultureValue": "অন্যান্য সমস্যা",
          "id": "otherProblem"
        },
        {
          "name": "No Problem",
          "cultureValue": "সমস্যা নেই",
          "id": "noProblem"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "eyeTestOutcome",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Glass Power",
      "visibility": "gone",
      "orderId": 2.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Glass Power",
      "titleCulture": "পাওয়ার",
      "condition": [
        {
          "targetId": "haveTheGlassesBeenSold",
          "visibility": "visible",
          "eqList": [
            "+1.00",
            "+1.50",
            "+2.00",
            "+2.50",
            "+3.00"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "+1.00",
          "id": "+1.00"
        },
        {
          "name": "+1.50",
          "id": "+1.50"
        },
        {
          "name": "+2.00",
          "id": "+2.00"
        },
        {
          "name": "+2.50",
          "id": "+2.50"
        },
        {
          "name": "+3.00",
          "id": "+3.00"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "glassPower",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Have the glasses been sold?",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Have the glasses been sold?",
      "titleCulture": "চশমা দেয়া হয়েছে কি",
      "condition": [
        {
          "targetId": "typeOfGlass",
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
      "viewType": "Spinner",
      "id": "haveTheGlassesBeenSold",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Type of Glass",
      "visibility": "gone",
      "orderId": 4.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Type of Glass",
      "titleCulture": "চশমার ধরণ",
      "condition": [
        {
          "targetId": "typeOfFrame",
          "visibility": "visible",
          "eqList": [
            "Bi Focal",
            "Single Vision"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Bi Focal",
          "cultureValue": "বাই-ফোকাল",
          "id": "Bi Focal"
        },
        {
          "name": "Single Vision",
          "cultureValue": "সিঙ্গেল ভিশন",
          "id": "Single Vision"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "typeOfGlass",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Type of Frame",
      "visibility": "gone",
      "orderId": 5.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Type of Frame",
      "titleCulture": "ফ্রেমের ধরণ",
      "condition": [
        {
          "targetId": "firstTimeUser",
          "visibility": "visible",
          "eqList": [
            "Metal",
            "Plastic"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Metal",
          "cultureValue": "মেটাল",
          "id": "Metal"
        },
        {
          "name": "Plastic",
          "cultureValue": "প্লাস্টিক",
          "id": "Plastic"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "typeOfFrame",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "First time user?",
      "visibility": "gone",
      "orderId": 6.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "First time user?",
      "titleCulture": "প্রথম চশমা ব্যবহারকারী কিনা",
      "condition": [
        {
          "targetId": "otherEyeTestOutcome",
          "visibility": "visible",
          "eq": "Other Problem"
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
      "viewType": "Spinner",
      "id": "firstTimeUser",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Refer Place",
      "visibility": "gone",
      "orderId": 7.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Refer Place",
      "titleCulture": "রেফারের স্থান",
      "condition": [],
      "optionsList": [
        {
          "name": "Vision Center",
          "cultureValue": "ভিশন সেন্টার",
          "id": "Vision Center"
        },
        {
          "name": "PSP Camp",
          "cultureValue": "পিএসপি ক্যাম্প",
          "id": "PSP Camp"
        },
        {
          "name": "Medical College Hospital",
          "cultureValue": "মেডিকেল কলেজ হাসপাতাল",
          "id": "Medical College Hospital"
        },
        {
          "name": "Govt/Private Specialized Hospital",
          "cultureValue": "সরকারি/বেসরকারি বিশেষায়িত হাসপাতাল",
          "id": "Govt/Private Specialized Hospital"
        },
        {
          "name": "Others",
          "cultureValue": "অন্যান্য",
          "id": "Others"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "referPlace",
      "family": "eyeCare",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    }
  ],
  "time": 1.678841138701E12
}
$$::jsonb
WHERE form_type = 'eye_care';

