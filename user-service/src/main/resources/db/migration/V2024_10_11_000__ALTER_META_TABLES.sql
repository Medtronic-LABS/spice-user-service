alter table public.api_role_permission add column created_by BIGINT;
alter table public.api_role_permission add column updated_by BIGINT;
alter table public.api_role_permission add column created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
alter table public.api_role_permission add column updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
alter table public.api_role_permission add column is_active BOOLEAN DEFAULT true;
alter table public.api_role_permission add column is_deleted BOOLEAN DEFAULT false;

alter table public.email_template add column created_by BIGINT;
alter table public.email_template add column updated_by BIGINT;
alter table public.email_template add column created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
alter table public.email_template add column updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
alter table public.email_template add column is_active BOOLEAN DEFAULT true;
alter table public.email_template add column is_deleted BOOLEAN DEFAULT false;

alter table public.meta add column created_by BIGINT;
alter table public.meta add column updated_by BIGINT;
alter table public.meta add column created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
alter table public.meta add column updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;

alter table public.meta_code_details add column created_by BIGINT;
alter table public.meta_code_details add column updated_by BIGINT;
alter table public.meta_code_details add column created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
alter table public.meta_code_details add column updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
alter table public.meta_code_details add column is_active BOOLEAN DEFAULT true;
alter table public.meta_code_details add column is_deleted BOOLEAN DEFAULT false;

alter table public.outbound_email add column created_by BIGINT;
alter table public.outbound_email add column updated_by BIGINT;

alter table public.outbound_sms add column created_by BIGINT;
alter table public.outbound_sms add column updated_by BIGINT;
alter table public.outbound_sms add column is_active BOOLEAN DEFAULT true;
alter table public.outbound_sms add column is_deleted BOOLEAN DEFAULT false;

alter table public.sms_template add column created_by BIGINT;
alter table public.sms_template add column updated_by BIGINT;
alter table public.sms_template add column is_active BOOLEAN DEFAULT true;
alter table public.sms_template add column is_deleted BOOLEAN DEFAULT false;

alter table public.symptom add column created_by BIGINT;
alter table public.symptom add column updated_by BIGINT;
alter table public.symptom add column created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
alter table public.symptom add column updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
alter table public.symptom add column is_active BOOLEAN DEFAULT true;
alter table public.symptom add column is_deleted BOOLEAN DEFAULT false;
