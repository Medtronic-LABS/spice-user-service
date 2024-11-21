CREATE TABLE report_user_organization (
  user_id BIGINT, FOREIGN KEY (user_id) REFERENCES "user"(id),
  organization_id BIGINT, FOREIGN KEY (organization_id) REFERENCES organization(id)
);