-- UHIS-3588: moves CHIEFDOM_SCOPED_ROLES, NON_COMMUNITY_ROLES, TELECOUNSELOR_ROLES
-- (common-service Constants.java) and the private HIERARCHY_VISIBILITY_ROLES (user-service
-- UserServiceImpl) role-name lists onto the role table itself, so a new role can opt into each
-- behavior purely from seed data instead of a code change. Each column defaults FALSE for every
-- existing role; only the roles the four removed constants listed are backfilled TRUE below.

ALTER TABLE public."role"
    ADD COLUMN IF NOT EXISTS is_chiefdom_scoped BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS is_non_community BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS is_telecounselor BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS is_hierarchy_visibility_scoped BOOLEAN NOT NULL DEFAULT FALSE;

-- CHIEFDOM_SCOPED_ROLES = List.of(ROLE_HE)
UPDATE public."role"
SET is_chiefdom_scoped = TRUE
WHERE "name" = 'HE'
  AND is_deleted = false;

-- NON_COMMUNITY_ROLES = List.of(ROLE_NURSE)
UPDATE public."role"
SET is_non_community = TRUE
WHERE "name" = 'NURSE'
  AND is_deleted = false;

-- TELECOUNSELOR_ROLES = List.of(ROLE_TECHNICAL_TELECOUNSELOR, ROLE_NON_TECHNICAL_TELECOUNSELOR)
UPDATE public."role"
SET is_telecounselor = TRUE
WHERE "name" IN ('TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR')
  AND is_deleted = false;

-- HIERARCHY_VISIBILITY_ROLES (user-service UserServiceImpl local constant)
-- = List.of(ROLE_HO, ROLE_DIVISIONAL_MANAGER, ROLE_AREA_MANAGER)
UPDATE public."role"
SET is_hierarchy_visibility_scoped = TRUE
WHERE "name" IN ('HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER')
  AND is_deleted = false;
