"""Tests for generate_baseline.py. Run: python3 -I -m unittest scripts/form-baseline/test_generate_baseline.py
(from backend/user-service) or python3 test_generate_baseline.py from this folder."""
import json
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import generate_baseline as g  # noqa: E402
import generate_migration as gm  # noqa: E402

ASSETS = Path(g.DEFAULT_ASSETS)
RULES = json.loads((g.HERE / "lock_rules.json").read_text(encoding="utf-8"))


def layout(*fields):
    return list(fields)


class BuildTest(unittest.TestCase):
    def test_adds_only_the_two_keys_and_keeps_everything_else(self):
        src = layout(
            {"id": "card", "viewType": "CardView", "title": "Card"},
            {"id": "a", "family": "card", "viewType": "EditText", "titleCulture": "বাংলা", "x": [1]},
        )
        out = g.build(src, {})
        self.assertEqual(out[0], src[0])  # CardView untouched
        self.assertEqual(out[1], {**src[1], "fieldName": "a", "isNeededDefault": False})

    def test_keeps_an_existing_fieldName(self):
        out = g.build(layout({"id": "a", "viewType": "EditText", "fieldName": "Others description"}), {})
        self.assertEqual(out[0]["fieldName"], "Others description")

    def test_controllers_are_locked(self):
        src = layout(
            {"id": "a", "viewType": "Spinner", "condition": [{"eq": "yes", "targetId": "b"}]},
            {"id": "b", "viewType": "EditText", "dependentID": "c"},
            {"id": "c", "viewType": "EditText"},
            {"id": "d", "viewType": "EditText", "multipleParents": {"e": ["x"]}},
            {"id": "e", "viewType": "EditText"},
            {"id": "free", "viewType": "EditText"},
        )
        flags = {f["id"]: f["isNeededDefault"] for f in g.build(src, {})}
        self.assertEqual(flags, {"a": True, "b": False, "c": True, "d": False, "e": True, "free": False})

    def test_rules_lock_and_unlock_and_ignore_unknown_ids(self):
        src = layout({"id": "a", "viewType": "EditText", "condition": [{"targetId": "b"}]}, {"id": "b", "viewType": "EditText"})
        out = g.build(src, {"serverNeeded": ["b", "ghost"], "notNeeded": ["a"]})
        self.assertEqual({f["id"]: f["isNeededDefault"] for f in out}, {"a": False, "b": True})

    def test_is_idempotent(self):
        src = layout({"id": "a", "viewType": "Spinner", "condition": [{"targetId": "b"}]}, {"id": "b", "viewType": "EditText"})
        once = g.build(src, {})
        self.assertEqual(g.build(once, {}), once)


@unittest.skipUnless(ASSETS.is_dir(), "spice_mobile checkout not found next to backend/")
class BundledFormsTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.files = g.generate(ASSETS, RULES)

    def test_all_18_forms_are_generated(self):
        self.assertEqual(len(self.files), 18)

    def test_only_fieldName_and_isNeededDefault_are_added(self):
        for name, text in self.files.items():
            before = json.loads((ASSETS / name).read_text(encoding="utf-8"))["formLayout"]
            after = json.loads(text)["formLayout"]
            self.assertEqual(len(before), len(after), name)
            for b, a in zip(before, after):
                self.assertEqual(b["id"], a["id"], name)
                added = set(a) - set(b)
                allowed = set() if b.get("viewType") == "CardView" else {"fieldName", "isNeededDefault"}
                self.assertLessEqual(added, allowed, f"{name}:{b['id']}")
                for k in b:
                    self.assertEqual(b[k], a[k], f"{name}:{b['id']}.{k}")

    def test_every_non_card_field_has_both_keys(self):
        for name, text in self.files.items():
            for f in json.loads(text)["formLayout"]:
                if f.get("viewType") != "CardView":
                    self.assertTrue(f["fieldName"], name)
                    self.assertIsInstance(f["isNeededDefault"], bool, name)

    def test_rules_only_name_ids_that_exist(self):
        for kind in ("serverNeeded", "extraNeeded", "notNeeded"):
            for name, ids in RULES.get(kind, {}).items():
                present = {f["id"] for f in json.loads((ASSETS / name).read_text(encoding="utf-8"))["formLayout"]}
                self.assertFalse(set(ids) - present, f"{kind}:{name}")

    def test_committed_baseline_is_up_to_date(self):
        out = g.HERE / "baseline"
        for name, text in self.files.items():
            self.assertTrue((out / name).exists(), f"missing {name}; run generate_baseline.py")
            self.assertEqual((out / name).read_text(encoding="utf-8"), text, f"stale {name}; run generate_baseline.py")


class MigrationTest(unittest.TestCase):
    def setUp(self):
        self.sql = gm.MIGRATION.read_text(encoding="utf-8")

    # V2026_11_10_000 / _001 are applied migrations and are never rewritten, so they are no longer compared with
    # the (newer) baseline; the newest migration is (test_bundle_migration_is_up_to_date).
    def test_bundle_migration_is_up_to_date(self):
        sql = gm.MIGRATION_BUNDLE.read_text(encoding="utf-8")
        self.assertEqual(sql, gm.render_bundle(), "stale; run generate_migration.py")
        self.assertNotIn("${", sql)
        self.assertEqual(sql.count("SET form_input = v,"), len(gm.BUNDLE_ROWS))
        self.assertLessEqual(set(gm.BUNDLE_ROWS.values()) - {"enrollment"}, set(gm.UPDATE_ROWS.values()) | set(gm.INSERT_ROWS.values()))

    def test_no_flyway_placeholder(self):
        self.assertNotIn("${", self.sql)

    def test_covers_12_forms_and_never_the_enrollment_row(self):
        self.assertEqual(self.sql.count("SET form_input = v,"), 12)
        self.assertEqual(len(gm.UPDATE_ROWS), 12)
        self.assertNotIn("form_type = 'enrollment'", self.sql)
        self.assertEqual(len(set(gm.UPDATE_ROWS.values())), 12)

    def test_insert_migration_is_placeholder_free(self):
        sql = gm.MIGRATION_INSERT.read_text(encoding="utf-8")
        self.assertNotIn("${", sql)
        self.assertEqual(sql.count("INSERT INTO public.form_meta ("), 5)
        self.assertEqual(sql.count("WHERE NOT EXISTS ("), 5)

    def test_every_bundled_form_maps_to_exactly_one_row(self):
        files = {p.name for p in (g.HERE / "baseline").glob("*.json")}
        self.assertEqual(files, set(gm.UPDATE_ROWS) | set(gm.INSERT_ROWS) | set(gm.BUNDLE_ROWS))
        self.assertFalse(set(gm.UPDATE_ROWS) & set(gm.INSERT_ROWS))
        types = list(gm.UPDATE_ROWS.values()) + list(gm.INSERT_ROWS.values())
        self.assertEqual(len(types), 17)
        self.assertEqual(len(set(types)), 17)
        self.assertNotIn("enrollment", types)

    def test_every_source_form_has_a_baseline_file(self):
        for name in gm.UPDATE_ROWS:
            self.assertTrue((g.HERE / "baseline" / name).exists(), name)


if __name__ == "__main__":
    unittest.main()
