update side_menu
set meta = '{Symptoms,Reasons,MedicalCompliance}', display_order='{"screening": 1, "assessment": 2,"prescription": 3}'
where role_name ='PHARMACIST';

update side_menu
set meta = '{Symptoms,NutritionLifestyle,MedicalCompliance,unit,DosageForm,Diagnosis,Reasons,DosageFrequency}' , display_order='{"screening": 1, "assessment": 2, "enrollment": 3, "my patients": 4,  "medical review": 5}'
where role_name ='PROVIDER';

update side_menu
set meta = '{Symptoms,Reasons,MedicalCompliance}', display_order='{"screening": 1, "assessment": 2, "enrollment": 3, "my patients": 4}'
where role_name ='HRIO';

update side_menu
set meta = '{Symptoms,MedicalCompliance}', display_order='{"screening": 1, "assessment": 2}'
where role_name ='HEALTH_SCREENER';

update side_menu
set meta = '{Symptoms,MedicalCompliance}', display_order='{"screening": 1, "assessment": 2,"investigation": 3}'
where role_name ='LAB_TECHNICIAN';

update side_menu
set meta = '{Symptoms,MedicalCompliance}', display_order='{"screening": 1, "assessment": 2, "enrollment": 3, "my patients": 4}'
where role_name ='NURSE';

update side_menu
set meta = '{Symptoms,MedicalCompliance}', display_order='{"screening": 1, "assessment": 2}'
where role_name ='HEALTH_COACH';

update side_menu
set meta = '{Symptoms,NutritionLifestyle,MedicalCompliance,unit,DosageForm,Diagnosis,Reasons,DosageFrequency}', display_order='{"screening": 1, "assessment": 2, "enrollment": 3, "my patients": 4, "prescription": 5, "medical review": 6}'
where role_name ='PHYSICIAN_PRESCRIBER';

update side_menu
set meta = '{Symptoms,MedicalCompliance}',display_order= '{"screening": 1, "assessment": 2,"psychological": 3}'
where role_name ='COUNSELOR';

update side_menu
set meta = '{Symptoms,NutritionLifestyle,MedicalCompliance}', display_order='{"screening": 1, "assessment": 2, "lifestyle": 4, "my patients": 3}'
where role_name ='NUTRITIONIST';

update model_questions
set workflow  ='phq4'
where id in (select id from model_questions mq where "type" in ('GAD7','PHQ4', 'PHQ9'));