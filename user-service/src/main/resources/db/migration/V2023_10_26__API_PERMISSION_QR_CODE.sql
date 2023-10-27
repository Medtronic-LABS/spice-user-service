INSERT INTO public.api_role_permission ("method",api,roles,ref_id) VALUES
     ('POST','/patient/validate-qr-code','HRIO,PROVIDER,PHYSICIAN_PRESCRIBER,NURSE',NULL);

INSERT INTO public.api_role_permission ("method",api,roles,ref_id) VALUES
    ('GET','/category/list','REGION_ADMIN,SUPER_ADMIN',NULL);