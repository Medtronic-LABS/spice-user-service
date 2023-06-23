-- Update permission for delete user API.
update api_role_permission set roles = 'EMR_REPORT_ADMIN,EMR_REGION_ADMIN,REGION_ADMIN,ACCOUNT_ADMIN,OPERATING_UNIT_ADMIN,SUPER_ADMIN'
where method = 'POST' and api = '/quicksight/delete-user';