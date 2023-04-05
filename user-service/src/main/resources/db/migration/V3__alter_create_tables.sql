ALTER TABLE email_template ADD app_type varchar NULL;
ALTER TABLE email_template ADD subject varchar NULL;
ALTER TABLE site
ALTER COLUMN postal_code TYPE varchar;
ALTER TABLE patient
ALTER COLUMN zip_code TYPE varchar;
ALTER TABLE glucose_log 
ADD hba1c_date_time timestamp;

UPDATE email_template SET app_type = 'spice', subject = 'Spice User Creation' WHERE id = 3;
UPDATE email_template SET app_type = 'spice', subject = 'Spice Forgot Password' WHERE id = 4;

INSERT INTO email_template (id, type, vm_content, body, title, app_url, app_type, subject) VALUES
(5, 'Forgot_Password', 'vmContent', '<div style="word-wrap: break-word; font-family: calibri; font-size: 12pt" >
    <p><img src="https://mdt-shruti.s3.ap-south-1.amazonaws.com/logo/spiceInsights.png" style="height:15%;width:30%;">
    </p><hr>    <p style="font-size: 11pt">Dear CFR Application User,<br><br>    <p>We have received a request to reset
    your CFR account password. It was initiated after you selected “Forgot Password” in the CFR software application.
    <br><br>    <strong>Please click on this <a href="{{app_url_email}}" target="_blank">LINK</a> to reset your
    password. The link will expire in 60 minutes.If it is expires before the reset is completed, click on Forgot
    Password in the application to reset it again.</strong>    <br><br>    If you did not initiate an account password
    reset process or have a CFR software application account associated with this email address, it is possible that
    someone else might be trying to access your account. If so, please notify Medtronic LABS Support Team at
    support@medtroniclabs.org.    <br><br>    If you have any additional questions, please contact the Medtronic LABS
    Support Team at support@medtroniclabs.org.    <br>      <br>    Sincerely,    <br>    The Medtronic LABS SPICE
    Insights Platform Support Team<p><img src="https://mdt-shruti.s3.ap-south-1.amazonaws.com/logo/logo2.png"
    style="height:5%;width:10%;"></p></div>', 'Email_notification', 'app_url_email', 'cfr', 'Cfr Forgot Password');

INSERT INTO email_template_value (id, name, email_template_id) VALUES (4, 'app_url_email', 5);


DROP FUNCTION If EXISTS update_virtual_id(IN in_id bigint, IN in_tenant_id bigint);

CREATE FUNCTION update_virtual_id(in_tenant_id bigint)
 RETURNS bigint
 LANGUAGE plpgsql
AS $function$
    DECLARE out_virtualId bigint;
    BEGIN
       update organization set "sequence"  = sequence+1 where id = in_tenant_id;
      select "sequence" into out_virtualId from organization where id =  in_tenant_id;
    RETURN out_virtualId;
    EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error in updating virtual id for patient';
    RETURN -1;
    END;
$function$
;

CREATE TABLE shedlock(
   name VARCHAR,
   lock_until VARCHAR,
   locked_at  VARCHAR,
   locked_by  VARCHAR
);


INSERT INTO sms_template (body, "type", created_at, updated_at)
VALUES
('Dear {{name}},\nJust a quick reminder of your appointment with the doctor tomorrow at the {{site_name}}. Please make sure to visit the {{site_name}}.', 'NEXT_MEDICAL_REVIEW_NOTIFICATION', '2023-03-17 12:04:57.549', '2023-03-17 12:04:57.549'),
('Dear {{name}},\nJust a quick reminder of your Blood Pressure Check tomorrow. Please make sure to get your Blood Pressure levels checked.', 'NEXT_BP_ASSESSMENT_NOTIFICATION', '2023-03-17 12:04:57.573', '2023-03-17 12:04:57.573'),
('Dear {{name}},\nJust a quick reminder of your Blood Glucose Check tomorrow. Please make sure to get your Blood Glucose levels checked.', 'NEXT_BG_ASSESSMENT_NOTIFICATION', '2023-03-17 12:04:57.585', '2023-03-17 12:04:57.585');

ALTER TABLE patient_tracker ADD COLUMN qr_code VARCHAR;

ALTER TABLE patient_tracker ADD COLUMN village VARCHAR;

ALTER TABLE "user" ADD COLUMN village VARCHAR;

ALTER TABLE public."user" ADD "comments" varchar NULL;

ALTER TABLE public.patient ADD is_script_updated bool NULL;
ALTER TABLE public.patient_tracker ADD is_script_updated bool NULL;
ALTER TABLE public.patient_visit ADD is_script_updated bool NULL;
ALTER TABLE public.prescription ADD is_script_updated bool NULL;
ALTER TABLE public.prescription_history ADD is_script_updated bool NULL;
ALTER TABLE public.patient_lab_test ADD is_script_updated bool NULL;
ALTER TABLE public.patient_lab_test_result ADD is_script_updated bool NULL;
ALTER TABLE public.patient_assessment ADD is_script_updated bool NULL;
ALTER TABLE public.patient_comorbidity ADD is_script_updated bool NULL;
ALTER TABLE public.patient_complication ADD is_script_updated bool NULL;
ALTER TABLE public.patient_diagnosis ADD is_script_updated bool NULL;
ALTER TABLE public.patient_lifestyle ADD is_script_updated bool NULL;
ALTER TABLE public.patient_medical_compliance ADD is_script_updated bool NULL;
ALTER TABLE public.patient_medical_review ADD is_script_updated bool NULL;
ALTER TABLE public.patient_nutrition_lifestyle ADD is_script_updated bool NULL;
ALTER TABLE public.patient_pregnancy_details ADD is_script_updated bool NULL;
ALTER TABLE public.patient_symptom ADD is_script_updated bool NULL;
ALTER TABLE public.patient_transfer ADD is_script_updated bool NULL;
ALTER TABLE public.patient_treatment_plan ADD is_script_updated bool NULL;
ALTER TABLE public.screening_log ADD is_script_updated bool NULL;
ALTER TABLE public.bp_log ADD is_script_updated bool NULL;
ALTER TABLE public.glucose_log ADD is_script_updated bool NULL;
