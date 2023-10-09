update api_role_permission 
set roles = roles || ',NUTRITIONIST'
where api in ('/medical-review/list',
'/prescription-history/list',
'/patient-labtest/list',
'/medical-review/count',
'/patient-treatment-plan/details',
'/patient-labtest/create',
'/medical-review/summary',
'/medical-review/create',
'/medical-review/get-instructions',
'/patient-treatment-plan/update',
'/prescription/update',
'/prescription/remove',
'medical-review/update-view-status',
'/patient/update')
and roles !~ 'NUTRITIONIST';


update side_menu 
set menus = '{"lifestyle": "Lifestyle", "screening": "Screening", "assessment": "Assessment", "my patients": "My Patients"}'
where role_name = 'NUTRITIONIST';