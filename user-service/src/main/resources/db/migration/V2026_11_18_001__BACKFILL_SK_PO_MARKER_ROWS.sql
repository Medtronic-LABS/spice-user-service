-- Give every pre-existing PO a marker row (sk_id IS NULL).
--
-- Without this, ncd.sk_po_mapping is inconsistent between POs created before this change and POs
-- created after it: the new PO create path inserts a marker row, so an SK-less PO appears in the
-- report, while an SK-less PO that already existed would not.
--
-- PO only. Field Organizers are explicitly out of scope for PO-SK mapping and get no marker row,
-- which is consistent with the picker query and validateProgramOrganizerAssignment, both of which
-- have always filtered on the PO role. A user holding both PO and FO is treated as a PO here,
-- matching the create hook.
--
-- effective_from / created_at fall to the CURRENT_TIMESTAMP column defaults from
-- V2026_11_18_000 rather than a real assignment date: the pre-migration table recorded none, so
-- there is nothing more accurate to backfill from.

INSERT INTO public.sk_po (po_id, sk_id, created_by, updated_by,
                          is_active, is_deleted, effective_from, effective_to)
SELECT u.id,
       NULL,
       NULL,
       NULL,
       COALESCE(u.is_active, TRUE),
       FALSE,
       CURRENT_TIMESTAMP,
       -- An inactive PO's marker row is created already closed, so it matches the state a
       -- deactivation would have left it in (see the row lifecycle: deactivate closes the row and
       -- leaves is_deleted false).
       CASE WHEN COALESCE(u.is_active, TRUE) THEN NULL ELSE CURRENT_TIMESTAMP END
FROM public."user" u
-- EXISTS rather than a JOIN on user_role/role: a join emits one row per matching role row, so a
-- user carrying the PO role twice would be inserted twice. Both copies would pass the NOT EXISTS
-- below (it sees the pre-statement snapshot) and the second would violate
-- uk_sk_po_unique_open_marker. EXISTS yields exactly one row per user regardless.
WHERE EXISTS (
        SELECT 1
          FROM public.user_role ur
          JOIN public.role r ON r.id = ur.role_id
         WHERE ur.user_id = u.id
           AND r.name = 'PO')
  AND COALESCE(u.is_deleted, FALSE) = FALSE
  AND NOT EXISTS (
        SELECT 1
          FROM public.sk_po sp
         WHERE sp.po_id = u.id
           AND sp.sk_id IS NULL
           AND sp.effective_to IS NULL);
