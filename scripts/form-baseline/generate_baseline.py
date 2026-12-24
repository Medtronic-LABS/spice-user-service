#!/usr/bin/env python3
"""Build the form baseline the admin form builder edits (UHIS-3395, Configurability Phase 3).

Reads the bundled mobile forms (the forms the app really runs) and writes one baseline JSON per form
with the keys the builder's lock model needs and the bundled files lack:

  fieldName        = id when the field has none (the builder identifies fields by it; the id is never changed)
  isNeededDefault  true  -> admin may NOT hide the field or make it optional (system depends on it)
                   false -> admin may change visibility / mandatory / enabled

Nothing else on a field is changed, so Bangla text, conditions, ranges and every unknown key survive.
CardView headers are copied untouched. Re-running on its own output gives the same output.

A field is needed when any of these is true:
  1. the existing server form_meta row already marked it (lock_rules.json "serverNeeded");
  2. it controls other fields: it has a non-empty `condition`, is named by another field's
     `dependentID`, or is a parent key in another field's `multipleParents`;
  3. it is listed in lock_rules.json "extraNeeded" for that file.
Ids in "notNeeded" are unlocked even if a rule above locked them.

Usage: generate_baseline.py [--assets DIR] [--out DIR] [--check]
  --check   write nothing; exit 1 if the files in --out differ from what would be generated.
"""
import argparse
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
DEFAULT_ASSETS = HERE.parents[3] / "spice_mobile/Spice-SL/app/src/main/assets"
SKIP = {"mock_static_data.json"}


def controllers(fields):
    """Ids of fields that other fields depend on."""
    out = set()
    for f in fields:
        if f.get("condition"):
            out.add(f["id"])
        if f.get("dependentID"):
            out.add(f["dependentID"])
        out.update((f.get("multipleParents") or {}).keys())
    return out


def build(layout, file_rules):
    ids = {f["id"] for f in layout}
    needed = set(file_rules.get("serverNeeded", [])) | controllers(layout) | set(file_rules.get("extraNeeded", []))
    needed = (needed & ids) - set(file_rules.get("notNeeded", []))
    out = []
    for f in layout:
        f = dict(f)
        if f.get("viewType") != "CardView":
            f.setdefault("fieldName", f["id"])  # one bundled field already has a label here; keep it
            f["isNeededDefault"] = f["id"] in needed
        out.append(f)
    return out


def generate(assets, rules):
    """{filename: text} for every bundled form."""
    result = {}
    for path in sorted(Path(assets).glob("*.json")):
        if path.name in SKIP:
            continue
        doc = json.loads(path.read_text(encoding="utf-8"))
        file_rules = {k: rules.get(k, {}).get(path.name, []) for k in ("serverNeeded", "extraNeeded", "notNeeded")}
        doc = dict(doc)
        doc["formLayout"] = build(doc["formLayout"], file_rules)
        result[path.name] = json.dumps(doc, indent=2, ensure_ascii=False) + "\n"
    return result


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--assets", default=str(DEFAULT_ASSETS))
    ap.add_argument("--out", default=str(HERE / "baseline"))
    ap.add_argument("--check", action="store_true")
    args = ap.parse_args(argv)

    rules = json.loads((HERE / "lock_rules.json").read_text(encoding="utf-8"))
    files = generate(args.assets, rules)
    out = Path(args.out)
    if args.check:
        stale = [n for n, t in files.items() if not (out / n).exists() or (out / n).read_text(encoding="utf-8") != t]
        print("baseline is up to date" if not stale else "stale: " + ", ".join(stale))
        return 1 if stale else 0
    out.mkdir(parents=True, exist_ok=True)
    for name, text in files.items():
        (out / name).write_text(text, encoding="utf-8")
    print(f"wrote {len(files)} baseline forms to {out}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
