"""Collect emoji sequences and the source artwork for each emoji style.

Writes plan.json: {style: [[ [codepoints...], "path/to/source", "svg"|"png" ], ...]}
"""
import glob
import json
import os

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, "src")
FE0F = 0xFE0F


def hexseq(seq, sep, upper=False):
    s = sep.join(f"{c:x}" for c in seq)
    return s.upper() if upper else s


def strip_fe0f(seq):
    return tuple(c for c in seq if c != FE0F)


# Canonical list: every standard Unicode emoji (fully qualified) from OpenMoji's data,
# skipping OpenMoji's own made-up extras.
om = json.load(open(os.path.join(SRC, "openmoji/package/data/openmoji.json")))
canonical = []
seen = set()
for e in om:
    if e["group"] in ("extras-openmoji", "extras-unicode"):
        continue
    seq = tuple(int(h, 16) for h in e["hexcode"].split("-"))
    if seq not in seen:
        seen.add(seq)
        canonical.append(seq)

# Add anything the keyboard's own emoji panel lists that is missing
for csv in glob.glob("/home/claude/jayedahsan/kiebord/feature/ime/src/main/res/raw/emoji_category_*.csv"):
    for line in open(csv, encoding="utf-8"):
        for item in line.strip().split(","):
            if not item:
                continue
            seq = tuple(ord(ch) for ch in item)
            if seq not in seen:
                seen.add(seq)
                canonical.append(seq)

print("canonical emoji:", len(canonical))

# ---- per-style lookups --------------------------------------------------------------
tw_dir = os.path.join(SRC, "twemoji/package")
tw = {os.path.splitext(f)[0]: os.path.join(tw_dir, f) for f in os.listdir(tw_dir) if f.endswith(".svg")}

om_dir = os.path.join(SRC, "openmoji/package/color/svg")
omap = {os.path.splitext(f)[0]: os.path.join(om_dir, f) for f in os.listdir(om_dir) if f.endswith(".svg")}

noto_dir = os.path.join(SRC, "noto/2D/png/128")
noto = {os.path.splitext(f)[0]: os.path.join(noto_dir, f) for f in os.listdir(noto_dir) if f.endswith(".png")}
flag_dir = os.path.join(SRC, "noto/third_party/region-flags/png")
flags = {os.path.splitext(f)[0]: os.path.join(flag_dir, f) for f in os.listdir(flag_dir) if f.endswith(".png")}

noto3d_dir = os.path.join(SRC, "noto/3D/png/128")
noto3d = {os.path.splitext(f)[0]: os.path.join(noto3d_dir, f) for f in os.listdir(noto3d_dir) if f.endswith(".png")}


def load_fluent(kind_dir, ext):
    out = {}
    for meta_path in glob.glob(os.path.join(SRC, "fluent/assets/*/metadata.json")):
        folder = os.path.dirname(meta_path)
        meta = json.load(open(meta_path, encoding="utf-8"))
        tones = meta.get("unicodeSkintones")
        if tones:
            names = ["Default", "Light", "Medium-Light", "Medium", "Medium-Dark", "Dark"]
            for code, tone_dir in zip(tones, names):
                files = glob.glob(os.path.join(folder, tone_dir, kind_dir, "*." + ext))
                if files:
                    out[tuple(int(h, 16) for h in code.split())] = files[0]
        else:
            files = glob.glob(os.path.join(folder, kind_dir, "*." + ext))
            if files and meta.get("unicode"):
                out[tuple(int(h, 16) for h in meta["unicode"].split())] = files[0]
    return out


fl3d = load_fluent("3D", "png")
fl3d_stripped = {strip_fe0f(k): v for k, v in fl3d.items()}


def find_fluent3d(seq):
    p = fl3d.get(seq) or fl3d_stripped.get(strip_fe0f(seq))
    return (p, "png") if p else None


def find_noto3d(seq):
    s = strip_fe0f(seq)
    p = noto3d.get("emoji_u" + "_".join(f"{c:04x}" for c in s))
    return (p, "png") if p else None


fl = {}
for meta_path in glob.glob(os.path.join(SRC, "fluent/assets/*/metadata.json")):
    folder = os.path.dirname(meta_path)
    meta = json.load(open(meta_path, encoding="utf-8"))
    tones = meta.get("unicodeSkintones")
    if tones:
        names = ["Default", "Light", "Medium-Light", "Medium", "Medium-Dark", "Dark"]
        for code, tone_dir in zip(tones, names):
            svgs = glob.glob(os.path.join(folder, tone_dir, "Color", "*.svg"))
            if svgs:
                fl[tuple(int(h, 16) for h in code.split())] = svgs[0]
    else:
        svgs = glob.glob(os.path.join(folder, "Color", "*.svg"))
        if svgs and meta.get("unicode"):
            fl[tuple(int(h, 16) for h in meta["unicode"].split())] = svgs[0]
fl_stripped = {strip_fe0f(k): v for k, v in fl.items()}


def find_twemoji(seq):
    for s in (seq, strip_fe0f(seq)):
        p = tw.get(hexseq(s, "-"))
        if p:
            return p, "svg"
    return None


def find_openmoji(seq):
    for s in (seq, strip_fe0f(seq)):
        p = omap.get(hexseq(s, "-", upper=True))
        if p:
            return p, "svg"
    return None


def find_fluent(seq):
    p = fl.get(seq) or fl_stripped.get(strip_fe0f(seq))
    return (p, "svg") if p else None


def find_noto(seq):
    s = strip_fe0f(seq)
    p = noto.get("emoji_u" + "_".join(f"{c:04x}" for c in s))
    if p:
        return p, "png"
    # Country flags: two regional indicator letters -> AC.png etc.
    if len(s) == 2 and all(0x1F1E6 <= c <= 0x1F1FF for c in s):
        code = "".join(chr(c - 0x1F1E6 + ord("A")) for c in s)
        if code in flags:
            return flags[code], "flagpng"
    # Subdivision flags (England, Scotland, Wales): black flag + tag letters
    if s and s[0] == 0x1F3F4 and len(s) > 2 and s[-1] == 0xE007F:
        tag = "".join(chr(c - 0xE0000) for c in s[1:-1]).upper()
        code = tag[:2] + "-" + tag[2:]
        if code in flags:
            return flags[code], "flagpng"
    return None


finders = {"noto": find_noto, "twemoji": find_twemoji, "fluent": find_fluent, "openmoji": find_openmoji,
           "noto3d": find_noto3d, "fluent3d": find_fluent3d}
plan = {}
for style, find in finders.items():
    items = []
    for seq in canonical:
        hit = find(seq)
        if hit:
            items.append([list(seq), hit[0], hit[1]])
    plan[style] = items
    print(f"{style}: {len(items)} of {len(canonical)}")

json.dump(plan, open(os.path.join(ROOT, "plan.json"), "w"))
