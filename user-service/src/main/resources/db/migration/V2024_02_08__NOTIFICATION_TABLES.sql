ALTER TABLE "user" ADD COLUMN last_logged_in TIMESTAMP WITH TIME ZONE;

CREATE TABLE outbound_sms(
	id SERIAL PRIMARY KEY, 
	username VARCHAR,
	form_data_id BIGINT,
	retry_attempts INT DEFAULT 0,
	phone_number VARCHAR,
	body VARCHAR,
	is_processed BOOLEAN DEFAULT false,
	notification_id BIGINT,
	tenant_id BIGINT,
	created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outbound_email(
    id SERIAL PRIMARY KEY,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    tenant_id bigint,
    is_processed BOOLEAN,
    "to" VARCHAR,
    retry_attempts int,
    form_data_id bigint,
    form_name VARCHAR,
    type VARCHAR,
    body VARCHAR,
    subject VARCHAR,
    cc VARCHAR,
    bcc VARCHAR,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE sms_template
(
	id SERIAL PRIMARY KEY,
	body VARCHAR,
	type VARCHAR,
	created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP 
);

CREATE TABLE sms_template_values(
	id SERIAL PRIMARY KEY,
	key VARCHAR,
	sms_template_id int, FOREIGN KEY (sms_template_id) REFERENCES sms_template(id),
	created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE email_template (
  id SERIAL PRIMARY KEY,
  type VARCHAR,
  vm_content VARCHAR,
  body VARCHAR,
  title VARCHAR,
  app_url VARCHAR
);

CREATE TABLE email_template_value (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  email_template_id BIGINT,
  FOREIGN KEY (email_template_id) REFERENCES email_template(id)
);


INSERT INTO email_template (id,type,vm_content,body,title,app_url) VALUES
     (3,'User_Creation','vmContent','<div style=word-wrap: break-word; font-family: calibri; font-size: 12pt >    <p><img src="https://mdt-shruti.s3.ap-south-1.amazonaws.com/logo/logo1.png" style="height:100%;width:10%;"></p><hr>    <p style="font-size: 11pt">Dear SPICE Application User,<br><br>    <p>Welcome! An account has been created for you in the SPICE software application.    <br><br>    <strong>Your account username is your email address {{email}}. To finish setting up your SPICE application account, please click on this <a href="{{app_url_email}}" target="_blank" data-saferedirecturl="https://www.google.com/url?q=https://emp-test.medtronic.com//%23!/resetPassword?id%3D598ae4e0-b3be-4a22-af1f-0c41907ee41a&amp;source=gmail&amp;ust=1576230079041000&amp;usg=AFQjCNFOFH1Ynv-hmaRN51oPYElvjxDRCA">LINK</a> to create your password.</strong>    <br><br>    Once you have set up your password you will be able to access the application.    <br><br>    If you have any additional questions, please contact the Medtronic LABS Support Team at support@medtroniclabs.org.    <br>      <br>    Sincerely,    <br>    The Medtronic LABS SPICE Platform Support Team<p><img src="https://mdt-shruti.s3.ap-south-1.amazonaws.com/logo/logo2.png" style="height:100%;width:40%;"></p></div>','Email_notification','app_url_email'),
     (4,'Forgot_Password','vmContent','<div style="word-wrap: break-word; font-family: calibri; font-size: 12pt" >    <p><img src="https://mdt-shruti.s3.ap-south-1.amazonaws.com/logo/logo1.png" style="height:100%;width:10%;"></p><hr>    <p style="font-size: 11pt">Dear SPICE Application User,<br><br>    <p>We have received a request to reset your SPICE account password. It was initiated after you selected “Forgot Password” in the SPICE software application.    <br><br>    <strong>Please click on this <a href="{{app_url_email}}" target="_blank">LINK</a> to reset your password. The link will expire in 60 minutes.If it is expires before the reset is completed, click on Forgot Password in the application to reset it again.</strong>    <br><br>    If you did not initiate an account password reset process or have a SPICE software application account associated with this email address, it is possible that someone else might be trying to access your account. If so, please notify Medtronic LABS Support Team at support@medtroniclabs.org.    <br><br>    If you have any additional questions, please contact the Medtronic LABS Support Team at support@medtroniclabs.org.    <br>      <br>    Sincerely,    <br>    The Medtronic LABS SPICE Platform Support Team<p><img src="https://mdt-shruti.s3.ap-south-1.amazonaws.com/logo/logo2.png" style="height:100%;width:40%;"></p></div>','Email_notification','app_url_email');

INSERT INTO email_template_value (id,"name",email_template_id) VALUES
     (1,'app_url_email',3),
     (2,'app_url_email',4),
     (3,'email',3);
	 
ALTER TABLE email_template ADD app_type varchar NULL;
ALTER TABLE email_template ADD subject varchar NULL;

UPDATE email_template SET app_type = 'spice', subject = 'Spice User Creation' WHERE id = 3;
UPDATE email_template SET app_type = 'spice', subject = 'Spice Forgot Password' WHERE id = 4;

INSERT INTO email_template (id, type, vm_content, body, title, app_url, app_type, subject) VALUES
(5, 'Forgot_Password', 'vmContent', '<div style="word-wrap: break-word; font-family: calibri; font-size: 12pt" >
    <p><img src="https://mdt-shruti.s3.ap-south-1.amazonaws.com/logo/spiceInsights.png" style="height:15%;width:30%;">
    </p><hr>    <p style="font-size: 11pt">Dear Admin Application User,<br><br>    <p>We have received a request to reset
    your CFR account password. It was initiated after you selected “Forgot Password” in the CFR software application.
    <br><br>    <strong>Please click on this <a href="{{app_url_email}}" target="_blank">LINK</a> to reset your
    password. The link will expire in 60 minutes.If it is expires before the reset is completed, click on Forgot
    Password in the application to reset it again.</strong>    <br><br>    If you did not initiate an account password
    reset process or have a CFR software application account associated with this email address, it is possible that
    someone else might be trying to access your account. If so, please notify Medtronic LABS Support Team at
    support@medtroniclabs.org.    <br><bhr>    If you have any additional questions, please contact the Medtronic LABS
    Support Team at support@medtroniclabs.org.    <br>      <br>    Sincerely,    <br>    The Medtronic LABS SPICE
    Insights Platform Support Team<p><img src="https://mdt-shruti.s3.ap-south-1.amazonaws.com/logo/logo2.png"
    style="height:5%;width:10%;"></p></div>', 'Email_notification', 'app_url_email', 'admin', 'Admin Forgot Password');

INSERT INTO email_template_value (id, name, email_template_id) VALUES (4, 'app_url_email', 5);

CREATE TABLE shedlock(
   name VARCHAR not null,
   lock_until VARCHAR not null,
   locked_at  VARCHAR not null,
   locked_by  VARCHAR not null,
   PRIMARY KEY (name)
);

INSERT INTO sms_template (body,"type",created_at,updated_at) VALUES
	 ('A Red Alert Notification was received for one of your patients. Log into the SPICE application to review patient details.
','RED_RISK','2022-12-16 12:56:09.161','2022-12-16 12:56:09.161'),
	 ('Hi {{name}}, thank you for getting screened by Spice health worker from {{country}} site. Your registration code is {{patient_id}}.

','ENROLL_PATIENT','2022-12-16 12:56:09.161','2022-12-16 12:56:09.161');


INSERT INTO sms_template_values ("key",sms_template_id,created_at,updated_at) VALUES
	 ('name',2,'2022-12-16 12:57:17.811','2022-12-16 12:57:17.811'),
	 ('country',2,'2022-12-16 12:57:17.815','2022-12-16 12:57:17.815'),
	 ('patient_id',2,'2022-12-16 12:57:17.816','2022-12-16 12:57:17.816');


INSERT INTO sms_template (body, "type", created_at, updated_at)
VALUES
('Dear {{name}},\nJust a quick reminder of your appointment with the doctor tomorrow at the {{site_name}}. Please make sure to visit the {{site_name}}.', 'NEXT_MEDICAL_REVIEW_NOTIFICATION', '2023-03-17 12:04:57.549', '2023-03-17 12:04:57.549'),
('Dear {{name}},\nJust a quick reminder of your Blood Pressure Check tomorrow. Please make sure to get your Blood Pressure levels checked.', 'NEXT_BP_ASSESSMENT_NOTIFICATION', '2023-03-17 12:04:57.573', '2023-03-17 12:04:57.573'),
('Dear {{name}},\nJust a quick reminder of your Blood Glucose Check tomorrow. Please make sure to get your Blood Glucose levels checked.', 'NEXT_BG_ASSESSMENT_NOTIFICATION', '2023-03-17 12:04:57.585', '2023-03-17 12:04:57.585');
