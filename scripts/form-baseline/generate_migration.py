#!/usr/bin/env python3
"""Write the Flyway migrations that bring the server form_meta rows in line with the baseline.

UHIS-3396 (V2026_11_10_000): refresh the 12 forms that already have a server row.
UHIS-3397 (V2026_11_10_001): add the 5 forms that have none.

UHIS-3396 details:

For every bundled form that already has a server row it:
  1. copies the row's current form_input into form_meta_backup_uhis3396 (once), so it can be restored;
  2. replaces form_input with the baseline JSON (minified).

Rows are found by form_type, the key the app and spice-service use. A database without that row is
left alone (NOTICE only), because not every deployment seeds every workflow. Running it twice changes
nothing. Forms with no server row, and the `enrollment` row the app already reads from the server, are
NOT touched by it.

UHIS-3397 details: inserts one row per missing form, only when no non-deleted row of that form_type exists
(so a database that already has one keeps it). New rows have no clinical workflow, so they are not sent
to handsets by workflow; `external_member_registration` is in spice-service DEFAULT_FORMS and will be sent,
but the app still renders its bundled copy.

Usage: generate_migration.py [--check]   (--check exits 1 if a committed migration is stale)
"""
import argparse
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
MIGRATION_DIR = HERE.parent.parent / "user-service/src/main/resources/db/migration"
MIGRATION = MIGRATION_DIR / "V2026_11_10_000__REFRESH_FORM_META_FROM_BASELINE.sql"
MIGRATION_INSERT = MIGRATION_DIR / "V2026_11_10_001__ADD_MISSING_FORM_META_FROM_BASELINE.sql"
TAG = "$form_baseline$"

# bundled file -> form_meta.form_type of the row that holds its server copy
UPDATE_ROWS = {
    "household_registration.json": "household_registration",
    "member_registration.json": "household_member_registration",
    "rmnch_childhood_visit.json": "pncChild",
    "rmnch_anc_visit.json": "anc",
    "rmnch_pnc_visit.json": "pncMother",
    "ncd.json": "ncd",
    "eye_care.json": "eye_care",
    "cataract.json": "cataract",
    "family_planning_form.json": "family_planning",
    "pregnancy_woman_profile.json": "pwProfile",
    "pregnancy_outcome_workflow_form.json": "pregnancyOutcome",
    "other_services_workflow_form.json": "other_services",
}

# bundled file -> form_type for forms that have no server row. The form_type is the file name, which is
# what the app constants already use (DefinedParams / AssessmentDefinedParams).
INSERT_ROWS = {
    "ncd_summary.json": "ncd_summary",
    "rmnch_anc_summary.json": "rmnch_anc_summary",
    "rmnch_pnc_summary.json": "rmnch_pnc_summary",
    "external_member_registration.json": "external_member_registration",
    "registration.json": "registration",
}

HEADER = """-- UHIS-3396 (Configurability Phase 3, P3-4): refresh the server copies of the clinical forms from the baseline.
--
-- The server form_meta rows had drifted from the forms bundled in the app (the app runs the bundled
-- ones). This replaces form_input of 12 rows with the baseline built from the bundled forms by
-- scripts/form-baseline/generate_baseline.py (adds fieldName and isNeededDefault, nothing else).
-- Fields that existed only on the server are dropped: ANC 10, PNC mother 7, PNC child 1, household 1, NCD 2.
--
-- Safe to re-run. Old values are kept in form_meta_backup_uhis3396 (one row per form_meta id); to restore:
--   UPDATE public.form_meta m SET form_input = b.form_input FROM public.form_meta_backup_uhis3396 b WHERE b.id = m.id;
-- Not touched: the 'enrollment' row (the app reads it from the server today) and forms with no server row.
-- Do not edit by hand: regenerate with scripts/form-baseline/generate_migration.py.

CREATE TABLE IF NOT EXISTS public.form_meta_backup_uhis3396 (
    id           integer PRIMARY KEY,
    form_type    varchar,
    form_input   varchar,
    backed_up_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP
);
"""

BLOCK = """
-- {file} -> form_type '{form_type}'
DO {tag}
DECLARE
    n integer;
    -- newline after the tag: a dollar sign directly followed by an opening brace is a Flyway placeholder
    v varchar := btrim($json$
{json}
$json$, chr(10));
BEGIN
    INSERT INTO public.form_meta_backup_uhis3396 (id, form_type, form_input)
    SELECT id, form_type, form_input FROM public.form_meta
    WHERE form_type = '{form_type}' AND is_deleted = false
    ON CONFLICT (id) DO NOTHING;

    UPDATE public.form_meta
    SET form_input = v,
        updated_by = 1,
        updated_at = CURRENT_TIMESTAMP
    WHERE form_type = '{form_type}'
      AND is_deleted = false
      AND form_input IS DISTINCT FROM v;
    GET DIAGNOSTICS n = ROW_COUNT;
    RAISE NOTICE 'form_meta {form_type}: % row(s) refreshed', n;
END
{tag};
"""


INSERT_HEADER = """-- UHIS-3397 (Configurability Phase 3, P3-5): add the form_meta rows that did not exist yet.
--
-- Five bundled forms had no server copy: ncd_summary, rmnch_anc_summary, rmnch_pnc_summary,
-- external_member_registration and registration. Each row is added from the baseline built by
-- scripts/form-baseline/generate_baseline.py, only when no non-deleted row of that form_type exists.
-- The rows have no clinical workflow, so they are not returned by workflow; the app keeps using its
-- bundled copy until its per-form switch is turned on. external_member_registration is listed in
-- spice-service DEFAULT_FORMS, so handsets will now receive it (about 14 KB) and ignore it.
-- Safe to re-run. Remove with: DELETE FROM public.form_meta WHERE form_type IN (<the five names above>);
-- Do not edit by hand: regenerate with scripts/form-baseline/generate_migration.py.
"""

INSERT_BLOCK = """
-- {file} -> form_type '{form_type}'
DO {tag}
DECLARE
    n integer;
    -- newline after the tag: a dollar sign directly followed by an opening brace is a Flyway placeholder
    v varchar := btrim($json$
{json}
$json$, chr(10));
    actor_id bigint := COALESCE(
        (SELECT id FROM public."user" WHERE lower(username) = lower('superuser@test.com') AND is_deleted = false ORDER BY id LIMIT 1),
        1);
BEGIN
    INSERT INTO public.form_meta (form_input, form_type, clinical_workflow_id, is_active, is_deleted,
                                  created_by, updated_by, created_at, updated_at, app_types)
    SELECT v, '{form_type}', NULL, true, false, actor_id, actor_id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
           ARRAY['COMMUNITY']::VARCHAR[]
    WHERE NOT EXISTS (
        SELECT 1 FROM public.form_meta WHERE form_type = '{form_type}' AND is_deleted = false
    );
    GET DIAGNOSTICS n = ROW_COUNT;
    RAISE NOTICE 'form_meta {form_type}: % row(s) added', n;
END
{tag};
"""


def _minified(name):
    doc = json.loads((HERE / "baseline" / name).read_text(encoding="utf-8"))
    js = json.dumps(doc, ensure_ascii=False, separators=(",", ":"))
    assert "$json$" not in js and TAG not in js, name
    return js


def render_insert():
    parts = [INSERT_HEADER]
    for name, form_type in INSERT_ROWS.items():
        parts.append(INSERT_BLOCK.format(file=name, form_type=form_type, tag=TAG, json=_minified(name)))
    sql = "".join(parts)
    assert "${" not in sql, "Flyway would treat ${...} as a placeholder"
    return sql


def render():
    parts = [HEADER]
    for name, form_type in UPDATE_ROWS.items():
        doc = json.loads((HERE / "baseline" / name).read_text(encoding="utf-8"))
        js = json.dumps(doc, ensure_ascii=False, separators=(",", ":"))
        assert "$json$" not in js and TAG not in js, name
        parts.append(BLOCK.format(file=name, form_type=form_type, tag=TAG, json=js))
    sql = "".join(parts)
    assert "${" not in sql, "Flyway would treat ${...} as a placeholder"
    return sql


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--check", action="store_true")
    args = ap.parse_args(argv)
    targets = [(MIGRATION, render(), len(UPDATE_ROWS)), (MIGRATION_INSERT, render_insert(), len(INSERT_ROWS))]
    if args.check:
        ok = all(p.exists() and p.read_text(encoding="utf-8") == t for p, t, _ in targets)
        print("migrations are up to date" if ok else "migration is stale: run generate_migration.py")
        return 0 if ok else 1
    for path, text, n in targets:
        path.write_text(text, encoding="utf-8")
        print(f"wrote {path.name} ({len(text) // 1024} KB, {n} forms)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
