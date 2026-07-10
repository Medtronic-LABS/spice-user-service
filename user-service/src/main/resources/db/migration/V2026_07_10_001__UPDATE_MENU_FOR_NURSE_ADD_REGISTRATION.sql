-- Replace CONFIRM DIAGNOSIS with REGISTRATION in the NURSE menu.
UPDATE public.menu
SET menu = '[
  {"name": "REGISTRATION", "type": "main", "order": 2, "displayValue": "রেজিস্ট্রেশন"},
  {"name": "MY PATIENTS", "type": "main", "order": 3, "displayValue": "রোগীর তালিকা"},
  {"name": "DISPENSE", "type": "main", "order": 4, "displayValue": "বিতরণ"},
  {"name": "DASHBOARD", "type": "main", "order": 6, "displayValue": "ড্যাশবোর্ড"}
]'::jsonb,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'NURSE'
  AND is_deleted = false;

-- Shorten enrollment form's "Full Name" field label/placeholder to just "Name",
-- matching product's requested copy. Column is VARCHAR (not json/jsonb), so
-- exact quoted-string replace() is used instead of jsonb_set, and each
-- replacement is anchored on both quotes so it can't also touch the
-- similarly-worded validation message ("পুরো নাম আবশ্যক...").
UPDATE public.form_meta
SET form_input = replace(replace(form_input,
                          '"পুরো নাম লিখুন"', '"নাম লিখুন"'),
                          '"পুরো নাম"', '"নাম"'),
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE id = 106
  AND lower(form_type) = lower('enrollment')
  AND is_deleted = false
  AND form_input LIKE '%পুরো নাম%';
