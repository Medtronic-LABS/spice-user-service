CREATE TABLE report_privileges (
  role_id BIGINT, FOREIGN KEY (role_id) REFERENCES role(id),
  report_privileges VARCHAR
);