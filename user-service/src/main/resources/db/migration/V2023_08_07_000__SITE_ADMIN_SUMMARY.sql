UPDATE API_ROLE_PERMISSION
SET ROLES = CONCAT(ROLES,',SITE_ADMIN') WHERE API IN ('/site/details', '/site/update', '/inventory/status',
'/data/county-list', '/culture', '/data/subcounty-by-county-id', '/site/list-cities', '/data/get-country', '/data/subcounty',
 '/organization/update', 'user/change-admin-password');