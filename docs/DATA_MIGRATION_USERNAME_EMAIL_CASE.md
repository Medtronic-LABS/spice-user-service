# Data Migration: Username and Email Case Normalization

## Summary
User lookup (login) is case-insensitive: usernames and emails are compared in lowercase. New users have their username and email persisted in lowercase. Existing users in the database are **not** automatically updated.

## Known Limitation
- **Existing users** may still have mixed-case values in `username` and `email` columns.
- Lookup works regardless (queries use `LOWER()`), but stored data remains as-is until migrated.

## Release Note
When deploying this change:
- **Behavior**: Login and user lookup by username/email are case-insensitive. New and updated users will have username/email stored in lowercase.
- **Existing data**: No automatic migration. Optional normalization can be done via the script below.

## Optional Data Migration Script
To normalize existing data to lowercase (run only after backing up the database):

```sql
-- Normalize username and email to lowercase for existing users
UPDATE "user"
SET username = LOWER(username)
WHERE username IS NOT NULL AND username != LOWER(username);

UPDATE "user"
SET email = LOWER(email)
WHERE email IS NOT NULL AND email != LOWER(email);
```

Adjust the table name if your schema uses a different one (e.g. `users`). Run during a maintenance window and verify in a non-production environment first.
