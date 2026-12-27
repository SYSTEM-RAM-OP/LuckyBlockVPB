#!/usr/bin/env python3
"""Extract the authoritative item id list from Vic's Point Blank jars.

VPB registers items at runtime from data/pointblank/items/*.json plus
recipes/*.json for the non-gun items. The registered id is always
pointblank:<file-basename>, proven by the recipe result fields and by
GunRegistry's GUN_ITEM_NAMES array.

Usage:
    python tools/generate_vpb_reference_ids.py <vpb.jar> [<vpb.jar> ...]
    python tools/generate_vpb_reference_ids.py <mods-dir>
"""
import json
import os
import re
import sys
import zipfile

SKIP_RECIPE_STEMS = {
    "gunmetal_ingot_from_blasting_gunmetal_mesh",
    "gunmetal_ingot_from_nuggets",
    "gunmetal_ingot_from_smelting_gunmetal_mesh",
}

MISC_STEMS = {
    "gunmetal_mesh",
    "gunmetal_ingot",
    "gunmetal_nugget",
    "guninternals",
    "motor",
    "processor",
}


def collect_from_jar(jar_path):
    with zipfile.ZipFile(jar_path) as zf:
        names = zf.namelist()

        guns = []
        items_dir = "data/pointblank/items/"
        for name in names:
            if not name.startswith(items_dir) or not name.endswith(".json"):
                continue
            stem = os.path.basename(name)[: -len(".json")]
            raw = zf.read(name).decode("utf-8", errors="replace")
            try:
                data = json.loads(raw)
            except json.JSONDecodeError:
                continue
            if data.get("type") == "gun":
                guns.append(stem)
                continue
            guns.append(stem)

        gun_names = sorted(set(guns))

        recipe_stems = set()
        for name in names:
            if not name.startswith("data/pointblank/recipes/") or not name.endswith(".json"):
                continue
            recipe_stems.add(os.path.basename(name)[: -len(".json")])

        ammo = []
        attachments = []
        misc = []
        throwable = []

        lang_raw = None
        if "assets/pointblank/lang/en_us.json" in names:
            lang_raw = zf.read("assets/pointblank/lang/en_us.json").decode("utf-8", errors="replace")

        known_gun = set(gun_names)
        for stem in sorted(recipe_stems):
            if stem in SKIP_RECIPE_STEMS or stem in known_gun:
                continue
            if stem.startswith("ammo") or stem.endswith("_rocket") or stem.startswith("grenade"):
                ammo.append(stem)
            elif stem in MISC_STEMS:
                misc.append(stem)
            else:
                attachments.append(stem)

        blocks = []
        block_prefix = "assets/pointblank/blockstates/"
        for name in names:
            if name.startswith(block_prefix) and name.endswith(".json"):
                blocks.append(os.path.basename(name)[: -len(".json")])

        return {
            "guns": sorted(set(gun_names)),
            "ammo": sorted(set(ammo)),
            "attachments": sorted(set(attachments)),
            "misc": sorted(set(misc) | set(throwable)),
            "blocks": sorted(set(blocks)),
            "source_jar": os.path.basename(jar_path),
        }


def collect_from_dir(mods_dir):
    jars = [
        os.path.join(mods_dir, f)
        for f in os.listdir(mods_dir)
        if f.lower().endswith(".jar") and ("pointblank" in f.lower() or "point-blank" in f.lower())
    ]
    return [collect_from_jar(j) for j in sorted(jars)]


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        return 1

    sources = []
    for arg in sys.argv[1:]:
        if os.path.isdir(arg):
            sources.extend(collect_from_dir(arg))
        else:
            sources.append(collect_from_jar(arg))

    if not sources:
        print("no VPB jar found")
        return 1

    merged = {
        "guns": set(),
        "ammo": set(),
        "attachments": set(),
        "misc": set(),
        "blocks": set(),
    }
    for src in sources:
        for key in merged:
            merged[key].update(src[key])

    out = {
        "namespace": "pointblank",
        "guns": sorted(merged["guns"]),
        "ammo": sorted(merged["ammo"]),
        "attachments": sorted(merged["attachments"]),
        "misc": sorted(merged["misc"]),
        "blocks": sorted(merged["blocks"]),
        "null_id": "pointblank:null",
    }

    dest = os.path.join(os.path.dirname(os.path.abspath(__file__)), "vpb-reference-ids.json")
    with open(dest, "w", encoding="utf-8") as fh:
        json.dump(out, fh, indent=2, ensure_ascii=False)
        fh.write("\n")

    print("guns=%d attachments=%d ammo=%d misc=%d blocks=%d" % (
        len(out["guns"]), len(out["attachments"]), len(out["ammo"]),
        len(out["misc"]), len(out["blocks"]),
    ))
    print("written:", dest)
    return 0


if __name__ == "__main__":
    sys.exit(main())
