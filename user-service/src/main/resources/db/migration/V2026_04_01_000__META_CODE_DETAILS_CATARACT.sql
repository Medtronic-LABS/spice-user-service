INSERT INTO meta_code_details (name, codes, text) VALUES
('historyOfOtherDisease', '[{"code": "417662000", "system": "http://snomed.info/sct", "display": "History of Other Disease"}]'::jsonb, 'History of Other Disease'),
('diabetes', '[{"code": "73211009", "system": "http://snomed.info/sct", "display": "Diabetes"}]'::jsonb, 'Diabetes'),
('hypertension', '[{"code": "38341003", "system": "http://snomed.info/sct", "display": "Hypertension"}]'::jsonb, 'Hypertension'),
('asthma', '[{"code": "195967001", "system": "http://snomed.info/sct", "display": "Asthma"}]'::jsonb, 'Asthma'),
('heartDisease', '[{"code": "56265001", "system": "http://snomed.info/sct", "display": "Heart Disease"}]'::jsonb, 'Heart Disease'),
('eyePressure', '[{"code": "112222000", "system": "http://snomed.info/sct", "display": "Eye Pressure"}]'::jsonb, 'Eye Pressure'),
('noProblem', '[{"code": "443508001", "system": "http://snomed.info/sct", "display": "No Problem"}]'::jsonb, 'No Problem'),
('reasonForNotReferredForOperation', '[{"code": "1296859006", "system": "http://snomed.info/sct", "display": "Reason for Not Referred for operation"}]'::jsonb, 'Reason for Not Referred for operation'),
('diabetes', '[{"code": "73211009", "system": "http://snomed.info/sct", "display": "Diabetes"}]'::jsonb, 'Diabetes'),
('hypertension', '[{"code": "38341003", "system": "http://snomed.info/sct", "display": "Hypertension"}]'::jsonb, 'Hypertension'),
('highIopEyePressure', '[{"code": "112222000", "system": "http://snomed.info/sct", "display": "High IOP / Eye Pressure"}]'::jsonb, 'High IOP / Eye Pressure'),
('heartDisease', '[{"code": "56265001", "system": "http://snomed.info/sct", "display": "Heart Disease"}]'::jsonb, 'Heart Disease'),
('lacrimalDuctProblem', '[{"code": "31053003", "system": "http://snomed.info/sct", "display": "Lacrimal Duct Problem"}]'::jsonb, 'Lacrimal Duct Problem'),
('operationName', '[{"code": "373353005", "system": "http://snomed.info/sct", "display": "Operation Name"}]'::jsonb, 'Operation Name'),
('cataracts', '[{"code": "54885007", "system": "http://snomed.info/sct", "display": "Cataracts"}]'::jsonb, 'Cataracts'),
('dct', '[{"code": "231622006", "system": "http://snomed.info/sct", "display": "DCT"}]'::jsonb, 'DCT'),
('dcr', '[{"code": "231630003", "system": "http://snomed.info/sct", "display": "DCR"}]'::jsonb, 'DCR'),
('pterygium', '[{"code": "700417008", "system": "http://snomed.info/sct", "display": "Pterygium"}]'::jsonb, 'Pterygium'),
('pseudophakiaPostCataractSurgery', '[{"code": "95217000", "system": "http://snomed.info/sct", "display": "Pseudophakia / Post-cataract Surgery"}]'::jsonb, 'Pseudophakia / Post-cataract Surgery'),
('referredForOperation', '[{"code": "3457005", "system": "http://snomed.info/sct", "display": "Referred for Operation"}]'::jsonb, 'Referred for Operation');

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
      "fieldName": "Are you taking medication regularly?",
      "isEnabled": true,
      "isSummary": true,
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
      "titleSummary": "Medication Adherence",
      "isNeededDefault": true,
      "cultureErrorMessage": "অনুগ্রহ করে ঔষধ নির্বাচন করুন",
      "titleSummaryCulture": "ঔষধ আনুগত্য"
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
      "titleSummary": "Average Blood Pressure",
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
      ],
      "titleSummaryCulture": "গড় রক্তচাপ"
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
      "id": "cvdRisk",
      "title": "CVD Risk",
      "family": "bpLog",
      "viewType": "InformationLabel",
      "isSummary": true,
      "visibility": "gone",
      "titleCulture": "সিভিডি ঝুঁকি"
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
  "time": 1678841138701,
  "formLayout": [
    {
      "id": "eyeCare",
      "title": "Eye Care",
      "viewType": "CardView",
      "familyOrder": 8.0,
      "titleCulture": "চোখ পরীক্ষা",
      "isDefaultVisible": true
    },
    {
      "id": "eyeTestOutcome",
      "title": "Eye Test Outcome",
      "family": "eyeCare",
      "orderId": 1.0,
      "viewType": "Spinner",
      "condition": [
        {
          "eqList": [
            "cataracts",
            "myopia",
            "otherProblem"
          ],
          "targetId": "referPlace",
          "visibility": "visible"
        },
        {
          "eq": "presbyopia",
          "targetId": "glassPower",
          "visibility": "visible"
        }
      ],
      "fieldName": "Eye Test Outcome",
      "isEnabled": true,
      "isSummary": true,
      "visibility": "visible",
      "isMandatory": true,
      "optionsList": [
        {
          "id": "cataracts",
          "name": "Cataracts",
          "cultureValue": "ছানি"
        },
        {
          "id": "myopia",
          "name": "Myopia",
          "cultureValue": "দূরদৃষ্টি সমস্যা"
        },
        {
          "id": "presbyopia",
          "name": "Presbyopia",
          "cultureValue": "প্রেসবায়োপিয়া বা নিকট দৃষ্টি সমস্যা"
        },
        {
          "id": "otherProblem",
          "name": "Other Problem",
          "cultureValue": "অন্যান্য সমস্যা"
        },
        {
          "id": "noProblem",
          "name": "No Problem",
          "cultureValue": "সমস্যা নেই"
        }
      ],
      "errorMessage": "Please select a valid option",
      "titleCulture": "চোখ পরীক্ষার ফলাফল",
      "isNeededDefault": true,
      "isDefaultVisible": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "glassPower",
      "title": "Glass Power",
      "family": "eyeCare",
      "orderId": 2.0,
      "viewType": "Spinner",
      "condition": [
        {
          "eqList": [
            "+1.00",
            "+1.50",
            "+2.00",
            "+2.50",
            "+3.00"
          ],
          "targetId": "haveTheGlassesBeenSold",
          "visibility": "visible"
        }
      ],
      "fieldName": "Glass Power",
      "isEnabled": true,
      "isSummary": true,
      "visibility": "gone",
      "isMandatory": true,
      "optionsList": [
        {
          "id": "+1.00",
          "name": "+1.00"
        },
        {
          "id": "+1.50",
          "name": "+1.50"
        },
        {
          "id": "+2.00",
          "name": "+2.00"
        },
        {
          "id": "+2.50",
          "name": "+2.50"
        },
        {
          "id": "+3.00",
          "name": "+3.00"
        }
      ],
      "errorMessage": "Please select a valid option",
      "titleCulture": "পাওয়ার",
      "isNeededDefault": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "haveTheGlassesBeenSold",
      "title": "Have the glasses been sold?",
      "family": "eyeCare",
      "orderId": 3.0,
      "viewType": "Spinner",
      "condition": [
        {
          "eq": "Yes",
          "targetId": "typeOfGlass",
          "visibility": "visible"
        }
      ],
      "fieldName": "Have the glasses been sold?",
      "isEnabled": true,
      "isSummary": true,
      "visibility": "gone",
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
      "errorMessage": "Please select a valid option",
      "titleCulture": "চশমা দেয়া হয়েছে কি",
      "isNeededDefault": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "typeOfGlass",
      "title": "Type of Glass",
      "family": "eyeCare",
      "orderId": 4.0,
      "viewType": "Spinner",
      "condition": [
        {
          "eqList": [
            "biFocal",
            "singleVision"
          ],
          "targetId": "typeOfFrame",
          "visibility": "visible"
        }
      ],
      "fieldName": "Type of Glass",
      "isEnabled": true,
      "isSummary": true,
      "visibility": "gone",
      "isMandatory": true,
      "optionsList": [
        {
          "id": "biFocal",
          "name": "Bi Focal",
          "cultureValue": "বাই-ফোকাল"
        },
        {
          "id": "singleVision",
          "name": "Single Vision",
          "cultureValue": "সিঙ্গেল ভিশন"
        }
      ],
      "errorMessage": "Please select a valid option",
      "titleCulture": "চশমার ধরণ",
      "isNeededDefault": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "typeOfFrame",
      "title": "Type of Frame",
      "family": "eyeCare",
      "orderId": 5.0,
      "viewType": "Spinner",
      "condition": [
        {
          "eqList": [
            "Metal",
            "Plastic"
          ],
          "targetId": "firstTimeUser",
          "visibility": "visible"
        }
      ],
      "fieldName": "Type of Frame",
      "isEnabled": true,
      "isSummary": true,
      "visibility": "gone",
      "isMandatory": true,
      "optionsList": [
        {
          "id": "Metal",
          "name": "Metal",
          "cultureValue": "মেটাল"
        },
        {
          "id": "Plastic",
          "name": "Plastic",
          "cultureValue": "প্লাস্টিক"
        }
      ],
      "errorMessage": "Please select a valid option",
      "titleCulture": "ফ্রেমের ধরণ",
      "isNeededDefault": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "firstTimeUser",
      "title": "First time user?",
      "family": "eyeCare",
      "orderId": 6.0,
      "viewType": "Spinner",
      "condition": [
        {
          "eq": "Other Problem",
          "targetId": "otherEyeTestOutcome",
          "visibility": "visible"
        }
      ],
      "fieldName": "First time user?",
      "isEnabled": true,
      "isSummary": true,
      "visibility": "gone",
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
      "errorMessage": "Please select a valid option",
      "titleCulture": "প্রথম চশমা ব্যবহারকারী কিনা",
      "isNeededDefault": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "referPlace",
      "title": "Refer Place",
      "family": "eyeCare",
      "orderId": 7.0,
      "viewType": "Spinner",
      "condition": [],
      "fieldName": "Refer Place",
      "isEnabled": true,
      "isSummary": true,
      "visibility": "gone",
      "isMandatory": true,
      "optionsList": [
        {
          "id": "Vision Center",
          "name": "Vision Center",
          "cultureValue": "ভিশন সেন্টার"
        },
        {
          "id": "PSP Camp",
          "name": "PSP Camp",
          "cultureValue": "পিএসপি ক্যাম্প"
        },
        {
          "id": "Medical College Hospital",
          "name": "Medical College Hospital",
          "cultureValue": "মেডিকেল কলেজ হাসপাতাল"
        },
        {
          "id": "Govt/Private Specialized Hospital",
          "name": "Govt/Private Specialized Hospital",
          "cultureValue": "সরকারি/বেসরকারি বিশেষায়িত হাসপাতাল"
        },
        {
          "id": "Others",
          "name": "Others",
          "cultureValue": "অন্যান্য"
        }
      ],
      "errorMessage": "Please select a valid option",
      "titleCulture": "রেফারের স্থান",
      "isNeededDefault": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    }
  ]
}
$$::jsonb
WHERE form_type = 'eye_care';

UPDATE public.form_meta
SET form_input = $$ 
{
  "formLayout": [
    {
      "familyOrder": 1.0,
      "viewType": "CardView",
      "id": "cataract",
      "title": "Eye Problems",
      "titleCulture": "চোখের সমস্যা সমূহ"
    },
    {
      "fieldName": "Types of Eye Diseases",
      "visibility": "visible",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Types of Eye Diseases",
      "titleCulture": "চোখের রোগের ধরন",
      "condition": [
        {
          "targetId": "historyOfOtherDiseases",
          "visibility": "visible",
          "eqList": [
            "cataracts",
            "lecrimalTearDuctProblem",
            "pterygium",
            "glaucoma"
          ]
        },
        {
          "targetId": "referPlace",
          "visibility": "visible",
          "eqList": [
            "myopia",
            "otherProblem"
          ]
        },
        {
          "targetId": "glassPower",
          "visibility": "visible",
          "eq": "presbyopia"
        },
        {
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eq": "otherProblem"
        }
      ],
      "optionsList": [
        {
          "name": "Cataracts",
          "cultureValue": "ছানি",
          "id": "cataracts"
        },
        {
          "name": "Lecrimal (Tear Duct) Problem",
          "cultureValue": "নেত্রনালীর সমস্যা",
          "id": "lecrimalTearDuctProblem"
        },
        {
          "name": "Pterygium",
          "cultureValue": "টেরিজিয়াম/মাংসবৃদ্ধি",
          "id": "pterygium"
        },
        {
          "name": "Glaucoma",
          "cultureValue": "গ্লুকোমা",
          "id": "glaucoma"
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
        }
      ],
      "isEnabled": true,
      "viewType": "MultiSelectSpinner",
      "id": "eyeDisease",
      "family": "cataract",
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
      "family": "cataract",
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
        },
        {
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eq": "No"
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
      "family": "cataract",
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
            "biFocal",
            "singleVision"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Bi Focal",
          "cultureValue": "বাই-ফোকাল",
          "id": "biFocal"
        },
        {
          "name": "Single Vision",
          "cultureValue": "সিঙ্গেল ভিশন",
          "id": "singleVision"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "typeOfGlass",
      "family": "cataract",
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
      "family": "cataract",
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
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "No"
          ]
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
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Refer place",
      "visibility": "gone",
      "orderId": 2.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Refer place",
      "titleCulture": "রেফারের স্থান",
      "condition": [
        {
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eqList": [
            "upazilaHealthComplex",
            "districtHospital",
            "medicalCollegeHospital",
            "govtPrivateSpecializedHospital",
            "others"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Upazila Health Complex",
          "cultureValue": "উপজেলা স্বাস্থ্য কমপ্লেক্স",
          "id": "upazilaHealthComplex"
        },
        {
          "name": "District Hospital",
          "cultureValue": "জেলা সদর হাসপাতাল",
          "id": "districtHospital"
        },
        {
          "name": "Medical College Hospital",
          "cultureValue": "মেডিকেল কলেজ হাসপাতাল",
          "id": "medicalCollegeHospital"
        },
        {
          "name": "Govt/Private Specialized Hospital",
          "cultureValue": "সরকারি/বেসরকারি বিশেষায়িত হাসপাতাল",
          "id": "govtPrivateSpecializedHospital"
        },
        {
          "name": "Others",
          "cultureValue": "অন্যান্য",
          "id": "others"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "referPlace",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "History of other Diseases",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "History of other Diseases",
      "titleCulture": "অন্যান্য রোগের ইতিহাস ",
      "condition": [
        {
          "targetId": "patientReferredForOperation",
          "visibility": "visible",
          "eqList": [
            "diabetes",
            "hypertension",
            "asthma",
            "heartDisease",
            "Eye Pressure",
            "noProblem"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Diabetes",
          "cultureValue": "ডায়াবেটিস",
          "id": "diabetes"
        },
        {
          "name": "Hypertension",
          "cultureValue": "উচ্চ রক্তচাপ",
          "id": "hypertension"
        },
        {
          "name": "Asthma",
          "cultureValue": "হাপানি",
          "id": "asthma"
        },
        {
          "name": "Heart Disease",
          "cultureValue": "হৃদরোগ",
          "id": "heartDisease"
        },
        {
          "name": "Eye Pressure",
          "cultureValue": "চোঁখের প্রেসার",
          "id": "Eye Pressure"
        },
        {
          "name": "No Problem",
          "reset": true,
          "cultureValue": "সমস্যা নেই",
          "id": "noProblem"
        }
      ],
      "isEnabled": true,
      "viewType": "MultiSelectSpinner",
      "id": "historyOfOtherDiseases",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Has the patient is referred for operation?",
      "visibility": "gone",
      "orderId": 2.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Has the patient is referred for operation?",
      "titleCulture": "রোগী অপারেশনের জন্য রেফার করা হয়েছে কিনা?",
      "optionType": "string",
      "condition": [
        {
          "targetId": "operationName",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "reason",
          "visibility": "visible",
          "eq": "No"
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
      "id": "patientReferredForOperation",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Operation Name",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Operation Name",
      "titleCulture": "অপারেশনের নাম",
      "condition": [
        {
          "targetId": "pseudophakiaPostCataractSurgery",
          "visibility": "visible",
          "eqList": [
            "cataracts",
            "DCT",
            "DCR",
            "pterygium",
            "other"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Cataracts",
          "cultureValue": "ছানি",
          "id": "cataracts"
        },
        {
          "name": "DCT",
          "cultureValue": "ডিসিটি/নেত্রনালী",
          "id": "DCT"
        },
        {
          "name": "DCR",
          "cultureValue": "ডিসিআর/নেত্রনালী",
          "id": "DCR"
        },
        {
          "name": "Pterygium",
          "cultureValue": "টেরিজিয়াম/মাংসবৃদ্ধি",
          "id": "pterygium"
        },
        {
          "name": "Other",
          "cultureValue": "অন্যান্য",
          "id": "other"
        }
      ],
      "isEnabled": true,
      "viewType": "MultiSelectSpinner",
      "id": "operationName",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Reason",
      "visibility": "gone",
      "orderId": 4.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Reason",
      "titleCulture": "কারণ",
      "condition": [
        {
          "targetId": "pseudophakiaPostCataractSurgery",
          "visibility": "visible",
          "eqList": [
            "diabetes",
            "hypertension",
            "highIOP",
            "heartDisease",
            "lecrimalDuctProblem",
            "financialIssue",
            "noProblem"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "Diabetes",
          "cultureValue": "ডায়াবেটিস",
          "id": "diabetes"
        },
        {
          "name": "Hypertension",
          "cultureValue": "উচ্চ রক্তচাপ",
          "id": "hypertension"
        },
        {
          "name": "High IOP",
          "cultureValue": "হাই আইওপি",
          "id": "highIOP"
        },
        {
          "name": "Heart Disease",
          "cultureValue": "হৃদরোগ",
          "id": "heartDisease"
        },
        {
          "name": "Lecrimal Duct Problem",
          "cultureValue": "নেত্রনালীর সমস্যা",
          "id": "lecrimalDuctProblem"
        },
        {
          "name": "Financial issue",
          "cultureValue": "আর্থিক সমস্যা",
          "id": "financialIssue"
        },
        {
          "name": "No Problem",
          "cultureValue": "সমস্যা নেই",
          "id": "noProblem"
        }
      ],
      "isEnabled": true,
      "viewType": "MultiSelectSpinner",
      "id": "reason",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Pseudophakia/ Post-cataract surgery ",
      "visibility": "gone",
      "orderId": 5.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Pseudophakia/ Post-cataract surgery ",
      "titleCulture": "সিওডোফাকিয়া বা পূর্বে একচোখ অপারেশন হয়েছে",
      "optionType": "string",
      "condition": [
        {
          "targetId": "ncdServiceProvided",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "No"
          ]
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
      "id": "pseudophakiaPostCataractSurgery",
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Has NCD service been provided?",
      "visibility": "gone",
      "orderId": 6.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Has NCD service been provided?",
      "titleCulture": "এনসিডি সার্ভিস দেওয়া হয়েছে কি?",
      "optionType": "string",
      "condition": [
        {
          "targetId": "bpLog",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "isBeforeHtnDiagnosis",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "bpLogDetails",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "isRegularSmoker",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "glucoseLog",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "isBeforeDiabetesDiagnosis",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "glucoseType",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "glucose",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "bioMetrics",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "height",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "weight",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "bmi",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "referralInformation",
          "visibility": "visible",
          "eq": "No"
        },
        {
          "targetId": "whoReferredThisPerson",
          "visibility": "visible",
          "eq": "No"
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
      "id": "ncdServiceProvided",
      "multipleParents": {
        "referPlace": [
          "upazilaHealthComplex",
          "districtHospital",
          "medicalCollegeHospital",
          "govtPrivateSpecializedHospital",
          "others"
        ],
        "pseudophakiaPostCataractSurgery": [
          "Yes",
          "No"
        ],
        "eyeDisease": [
          "otherProblem"
        ],
        "firstTimeUser": [
          "Yes",
          "No"
        ],
        "haveTheGlassesBeenSold": [
          "No"
        ]
      },
      "family": "cataract",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "familyOrder": 3.0,
      "visibility": "gone",
      "viewType": "CardView",
      "id": "bpLog",
      "title": "Blood Pressure & Vitals",
      "titleCulture": "রক্তচাপের গুরুত্বপূর্ণ উপাদান"
    },
    {
      "isNotDefault": true,
      "fieldName": "Height",
      "visibility": "gone",
      "orderId": 3.0,
      "maxValue": 300.0,
      "errorMessage": "Height is required and must be in a range from 50 to 300",
      "isSummary": true,
      "title": "Height (in cm)",
      "hintCulture": "উচ্চতা লিখুন",
      "titleCulture": "উচ্চতা (সেন্টিমিটারে)",
      "condition": [],
      "minValue": 50.0,
      "hint": "Enter Height",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "height",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "উচ্চতা প্রয়োজন এবং ৫০ থেকে ৩০০ রেঞ্জের মধ্যে হতে হবে"
    },
    {
      "isNotDefault": false,
      "fieldName": "Weight",
      "visibility": "gone",
      "orderId": 4.0,
      "maxValue": 400.0,
      "errorMessage": "Weight is required and must be in a range from 10 to 400",
      "isSummary": true,
      "title": "Weight (in kg)",
      "hintCulture": "ওজন লিখুন",
      "titleCulture": "ওজন (কিলোগ্রামে)",
      "condition": [],
      "minValue": 10.0,
      "hint": "Enter Weight",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "weight",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "ওজন প্রয়োজন এবং ১০ থেকে ৪০০ রেঞ্জের মধ্যে হতে হবে"
    },
    {
      "visibility": "gone",
      "viewType": "InformationLabel",
      "id": "bmi",
      "family": "bpLog",
      "isSummary": true,
      "title": "BMI",
      "titleCulture": "বিএমআই"
    },
    {
      "orientation": 0.0,
      "fieldName": "Have you been diagnosed with High Blood Pressure or Hypertension before?",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": false,
      "isNeededDefault": true,
      "title": "Have you been diagnosed with High Blood Pressure or Hypertension before?",
      "titleCulture": "আগে আপনার কি কখনও উচ্চ রক্তচাপ বা হাইপারটেনশন রোগ নির্ণয় হয়েছিল?",
      "optionType": "boolean",
      "condition": [
        {
          "targetId": "medicationFrequencyBp",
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
      "id": "isBeforeHtnDiagnosis",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "localDataCache": "conditions",
      "fieldName": "Are you taking medication regularly?",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select the medication",
      "isNeededDefault": true,
      "title": "Are you taking medication regularly?",
      "titleCulture": "আপনি কি নিয়মিত ঔষধ খাচ্ছেন?",
      "condition": [
        {
          "targetId": "medicationTakenDaysBp",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "Need basis (When feel unwell)"
          ]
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
      "id": "medicationFrequencyBp",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে ঔষধ নির্বাচন করুন"
    },
    {
      "instructions": [
        "Ensure participant has rested for at least 5 minutes before capturing readings.",
        "Ensure participant is sitting calmly on a chair/stool with their feet flat on the floor, their back upright and supported.",
        "Rest the participant's arm on a flat surface at heart level.",
        "Place the bottom of the cuff above the bend of the elbow.",
        "Take at least 2 readings (on separate arms of the participant) with a gap/break of 1 minute between the two readings and record both results."
      ],
      "fieldName": "Blood Pressure",
      "pulseMaxValue": 300.0,
      "visibility": "gone",
      "orderId": 2.0,
      "maxValue": 300.0,
      "errorMessage": "Please enter a blood pressure value",
      "mandatoryCount": 1.0,
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Blood Pressure",
      "totalCount": 2.0,
      "titleCulture": "রক্তচাপ",
      "minValue": 30.0,
      "instructionsCulture": [
        "নিশ্চিত করুন যে অংশগ্রহণকারী রিডিং ক্যাপচার করার আগে কমপক্ষে 5 মিনিটের জন্য বিশ্রাম নিয়েছে।",
        "নিশ্চিত করুন যে অংশগ্রহণকারী একটি চেয়ার/স্টুলে তাদের পা মেঝেতে সমতল রেখে শান্তভাবে বসে আছে এবং তাদের পিঠ সোজা এবং সমর্থিত।",
        "হার্ট লেভেলে সমতল পৃষ্ঠে অংশগ্রহণকারীর বাহু বিশ্রাম করুন।",
        "কাফের নীচের অংশটি কনুইয়ের বাঁকের উপরে রাখুন।",
        "দুটি রিডিংয়ের মধ্যে 1 মিনিটের ব্যবধান/ব্রেক সহ কমপক্ষে 2টি রিডিং নিন (অংশগ্রহণকারীর পৃথক বাহুতে) এবং উভয় ফলাফল রেকর্ড করুন।"
      ],
      "isEnabled": true,
      "viewType": "BP",
      "id": "bpLogDetails",
      "pulseMinValue": 35.0,
      "family": "bpLog",
      "isMandatory": true,
      "maxLength": 3.0,
      "cultureErrorMessage": "অনুগ্রহ করে রক্তচাপের ভ্যালু লিখুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Are you smoking or consuming tobacco in the past 12 months?",
      "visibility": "gone",
      "orderId": 5.0,
      "errorMessage": "Please select a valid option",
      "isSummary": false,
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
      "optionsList": [
        {
          "name": "Yes",
          "cultureValue": "হ্যাঁ",
          "id": true
        },
        {
          "name": "No",
          "cultureValue": "না",
          "id": false
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "isRegularSmoker",
      "family": "bpLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "id": "cvdRisk",
      "title": "CVD Risk",
      "family": "bpLog",
      "viewType": "InformationLabel",
      "isSummary": true,
      "visibility": "gone",
      "titleCulture": "সিভিডি ঝুঁকি"
    },
    {
      "familyOrder": 4.0,
      "visibility": "gone",
      "viewType": "CardView",
      "id": "glucoseLog",
      "title": "Blood Glucose",
      "titleCulture": "ব্লাড গ্লুকোজ"
    },
    {
      "orientation": 0.0,
      "fieldName": "Have you been diagnosed with High Blood Sugar or Diabetes before?",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": false,
      "isNeededDefault": true,
      "title": "Have you been diagnosed with High Blood Sugar or Diabetes before?",
      "titleCulture": "আগে আপনার কি কখনও উচ্চ ব্লাড সুগার বা ডায়াবেটিস রোগ নির্ণয় হয়েছিল?",
      "optionType": "boolean",
      "condition": [
        {
          "targetId": "medicationFrequencyBg",
          "visibility": "visible",
          "eq": "Yes"
        },
        {
          "targetId": "referralInformation",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "No"
          ]
        },
        {
          "targetId": "whoReferredThisPerson",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "No"
          ]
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
      "id": "isBeforeDiabetesDiagnosis",
      "family": "glucoseLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "fieldName": "Are you taking medication regularly?",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select the medication",
      "isNeededDefault": true,
      "title": "Are you taking medication regularly?",
      "titleCulture": "আপনি কি নিয়মিত ঔষধ খাচ্ছেন?",
      "condition": [
        {
          "targetId": "medicationTakenDaysBg",
          "visibility": "visible",
          "eqList": [
            "Yes",
            "Need basis (When feel unwell)"
          ]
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
      "id": "medicationFrequencyBg",
      "family": "glucoseLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে ঔষধ নির্বাচন করুন"
    },
    {
      "orientation": 0.0,
      "fieldName": "Name of Investigation",
      "visibility": "gone",
      "orderId": 1.0,
      "errorMessage": "Please select a valid option",
      "isSummary": false,
      "isNeededDefault": false,
      "title": "Name of Investigation",
      "titleCulture": "পরীক্ষার নাম",
      "optionType": "boolean",
      "condition": [
        {
          "targetId": "glucose",
          "visibility": "visible",
          "eqList": [
            "fbs",
            "rbs"
          ]
        }
      ],
      "optionsList": [
        {
          "name": "FBS (Before Meal)",
          "cultureValue": "এফবিএস (খালি পেটে)",
          "id": "fbs"
        },
        {
          "name": "RBS (After Meal)",
          "cultureValue": "আরবিএস (ভরা পেটে)",
          "id": "rbs"
        }
      ],
      "isEnabled": true,
      "viewType": "Spinner",
      "id": "glucoseType",
      "family": "glucoseLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "isNotDefault": false,
      "fieldName": "Blood Glucose",
      "visibility": "gone",
      "orderId": 2.0,
      "maxValue": 33.0,
      "errorMessage": "",
      "isSummary": true,
      "title": "Blood Glucose",
      "hintCulture": "গ্লুকোজ রিডিং লিখুন",
      "titleCulture": "ব্লাড গ্লুকোজ",
      "condition": [],
      "minValue": 0.6,
      "unitMeasurement": "mmol/L",
      "hint": "Enter Glucose Reading",
      "isEnabled": true,
      "viewType": "EditText",
      "inputType": 8192.0,
      "id": "glucose",
      "family": "glucoseLog",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    },
    {
      "familyOrder": 5.0,
      "visibility": "gone",
      "viewType": "CardView",
      "id": "referralInformation",
      "multipleParents": {
        "ncdServiceProvided": [
          "No"
        ],
        "isBeforeDiabetesDiagnosis": [
          "Yes",
          "No"
        ]
      },
      "title": "Referral Information",
      "titleCulture": "রেফারেল তথ্য"
    },
    {
      "orientation": 0.0,
      "fieldName": "Who referred this person",
      "visibility": "gone",
      "orderId": 3.0,
      "errorMessage": "Please select a valid option",
      "isSummary": true,
      "isNeededDefault": true,
      "title": "Who referred this person",
      "titleCulture": "এই ব্যক্তিকে কে রেফার করেছে",
      "optionType": "string",
      "condition": [],
      "isEditable": true,
      "optionsList": [
        {
          "name": "SK",
          "cultureValue": "স্বাস্থ্যকর্মী",
          "id": "SK"
        },
        {
          "name": "SS",
          "cultureValue": "স্বাস্থ্য সেবিকা",
          "id": "SS"
        },
        {
          "name": "Patient to Patient",
          "cultureValue": "পেশেন্ট টু পেশেন্ট",
          "id": "Patient to Patient"
        },
        {
          "name": "Volunteer",
          "cultureValue": "ভলান্টিয়ার",
          "id": "Volunteer"
        },
        {
          "name": "Other",
          "cultureValue": "অন্যান্য",
          "id": "Other"
        }
      ],
      "isEnabled": true,
      "viewType": "SingleSelectionView",
      "id": "whoReferredThisPerson",
      "multipleParents": {
        "ncdServiceProvided": [
          "No"
        ],
        "isBeforeDiabetesDiagnosis": [
          "Yes",
          "No"
        ]
      },
      "family": "referralInformation",
      "isMandatory": true,
      "cultureErrorMessage": "অনুগ্রহ করে একটি বৈধ অপশন নির্বাচন করুন"
    }
  ],
  "time": 1.678841138701E12
}
$$::jsonb
WHERE form_type = 'cataract';
