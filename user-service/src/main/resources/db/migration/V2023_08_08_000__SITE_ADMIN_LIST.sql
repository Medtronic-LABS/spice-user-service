UPDATE API_ROLE_PERMISSION
SET ROLES = CONCAT(ROLES,',SITE_ADMIN') WHERE API IN ('/user/admin-users', '/timezone', '/data/countries', '/culture/list',
 '/user/validate-user', '/site/user-add', '/site/user-update', '/site/user-remove', '/organization/delete-admin-user', '/organization/add-admin-user');