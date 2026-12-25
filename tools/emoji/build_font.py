"""Build an EmojiCompat-ready color bitmap (CBDT/CBLC) emoji font for one style.

Each emoji gets its own glyph, reachable through a private-use codepoint (0xF0000 + n).
The font carries a `meta` table with an "Emji" entry: a FlatBuffer list that tells
AndroidX EmojiCompat which codepoint sequence maps to which private-use codepoint.

usage: build_font.py <style> <display name> <out.ttf>
"""
import io
import json
import os
import struct
import sys

import flatbuffers
import imagequant
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib import newTable
from fontTools.ttLib.tables.DefaultTable import DefaultTable
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
FE0F = 0xFE0F
PUA_START = 0xF0000

# Bitmap strike: 128x128 px images at 109 ppem, like Noto Color Emoji.
PPEM = 109
IMG = 128
ADV_PX = 136
BEARING_X = (ADV_PX - IMG) // 2
BEARING_Y = 101  # px above the baseline
UPEM = 2048
SCALE = UPEM / PPEM
ASCENT = round(BEARING_Y * SCALE)            # 1898
DESCENT = -round((IMG - BEARING_Y) * SCALE)  # -507
ADVANCE = round(ADV_PX * SCALE)              # 2555


def load_png(style, seq, src, kind):
    """Returns compact PNG bytes, IMG x IMG, transparent background."""
    if kind == "svg":
        path = os.path.join(ROOT, "png", style, "-".join("%x" % c for c in seq) + ".png")
        if not os.path.exists(path):
            return None
        try:
            img = Image.open(path).convert("RGBA")
        except Exception:
            return None  # artwork that failed to render: the phone's own emoji is used
    else:
        img = Image.open(src).convert("RGBA")
    if img.size != (IMG, IMG):
        # keep aspect ratio and centre (flags and non-square art)
        img.thumbnail((IMG, IMG), Image.LANCZOS)
        canvas = Image.new("RGBA", (IMG, IMG), (0, 0, 0, 0))
        canvas.paste(img, ((IMG - img.width) // 2, (IMG - img.height) // 2))
        img = canvas
    if kind == "png" and img.getbbox() is None:
        return None
    # libimagequant palette (as in pngquant): keeps smooth, partly transparent edge pixels,
    # unlike a plain 256-colour palette, which made round outlines look jagged
    q = imagequant.quantize_pil_image(img, dithering_level=1.0, max_colors=256)
    buf = io.BytesIO()
    q.save(buf, format="PNG", compress_level=9)
    return buf.getvalue()


def build_metadata(entries):
    """entries: list of (pua_id, codepoints). FlatBuffer layout from AndroidX:

    table MetadataItem { id:int; emojiStyle:bool; sdkAdded:short; compatAdded:short;
                         width:short; height:short; codepoints:[int]; }
    table MetadataList { version:int; list:[MetadataItem]; sourceSha:string; }
    """
    b = flatbuffers.Builder(1024 * 1024)
    item_offsets = []
    for pua, cps in entries:
        b.StartVector(4, len(cps), 4)
        for c in reversed(cps):
            b.PrependInt32(c)
        cp_vec = b.EndVector()
        b.StartObject(7)
        b.PrependInt32Slot(0, pua, 0)
        b.PrependBoolSlot(1, True, False)
        b.PrependInt16Slot(2, 19, 0)  # sdkAdded (ignored with replaceAll)
        b.PrependInt16Slot(3, 1, 0)   # compatAdded
        b.PrependInt16Slot(4, ADV_PX, 0)  # width and height in pixels, as in Google's fonts
        b.PrependInt16Slot(5, IMG, 0)
        b.PrependUOffsetTRelativeSlot(6, cp_vec, 0)
        item_offsets.append(b.EndObject())
    b.StartVector(4, len(item_offsets), 4)
    for off in reversed(item_offsets):
        b.PrependUOffsetTRelative(off)
    list_vec = b.EndVector()
    sha = b.CreateString("kiebord")
    b.StartObject(3)
    b.PrependInt32Slot(0, 8, 0)  # metadata version, same as current Noto/Blobmoji compat fonts
    b.PrependUOffsetTRelativeSlot(1, list_vec, 0)
    b.PrependUOffsetTRelativeSlot(2, sha, 0)
    root = b.EndObject()
    b.Finish(root)
    return bytes(b.Output())


def sbit_line_metrics():
    # ascender, descender, widthMax, caretSlopeNum, caretSlopeDen, caretOffset,
    # minOriginSB, minAdvanceSB, maxBeforeBL, minAfterBL, pad1, pad2
    return struct.pack(">bbBbbbbbbbbb", BEARING_Y, BEARING_Y - IMG, ADV_PX, 0, 0, 0, 0, 0, 0, 0, 0, 0)


def build_cbdt_cblc(pngs):
    """pngs: list of PNG bytes for glyph ids 1..N (format 17 glyphs, one index subtable)."""
    cbdt = bytearray(struct.pack(">HH", 3, 0))
    offsets = []
    for data in pngs:
        offsets.append(len(cbdt))
        cbdt += struct.pack(">BBbbB", IMG, IMG, BEARING_X, BEARING_Y, ADV_PX)
        cbdt += struct.pack(">I", len(data))
        cbdt += data
    end = len(cbdt)

    n = len(pngs)
    first, last = 1, n
    image_data_offset = offsets[0]
    # index subtable format 1: header (8 bytes) + (n+1) uint32 offsets
    subtable = struct.pack(">HHI", 1, 17, image_data_offset)
    for off in offsets + [end]:
        subtable += struct.pack(">I", off - image_data_offset)
    sub_array = struct.pack(">HHI", first, last, 8)  # subtable right after this 8-byte array
    index_tables = sub_array + subtable

    header_size = 8
    size_record_size = 48
    index_array_offset = header_size + size_record_size
    size_record = struct.pack(">IIII", index_array_offset, len(index_tables), 1, 0)
    size_record += sbit_line_metrics() + sbit_line_metrics()
    size_record += struct.pack(">HHBBBb", first, last, PPEM, PPEM, 32, 1)
    assert len(size_record) == size_record_size
    cblc = struct.pack(">HHI", 3, 0, 1) + size_record + index_tables
    return bytes(cbdt), bytes(cblc)


def main(style, display_name, out_path):
    plan = json.load(open(os.path.join(ROOT, "plan.json")))[style]
    glyph_order = [".notdef"]
    pngs = []
    cmap = {}
    meta_entries = []
    known = set()
    for seq, src, kind in plan:
        data = load_png(style, seq, src, kind)
        if data is None:
            continue
        gid = len(glyph_order)
        name = "e%d" % gid
        pua = PUA_START + gid
        glyph_order.append(name)
        pngs.append(data)
        cmap[pua] = name
        # EmojiCompat skips U+FE0F while matching, so (like Google's own fonts) the
        # sequences are stored without it.
        variants = [tuple(c for c in seq if c != FE0F)]
        for v in variants:
            if v not in known:
                known.add(v)
                meta_entries.append((pua, list(v)))

    fb = FontBuilder(UPEM, isTTF=True)
    fb.setupGlyphOrder(glyph_order)
    fb.setupCharacterMap(cmap)
    empty = TTGlyphPen(None).glyph()
    fb.setupGlyf({g: empty for g in glyph_order})
    fb.setupHorizontalMetrics({g: (ADVANCE, 0) for g in glyph_order})
    fb.setupHorizontalHeader(ascent=ASCENT, descent=DESCENT)
    family = "Kiebord Emoji " + display_name
    fb.setupNameTable({"familyName": family, "styleName": "Regular",
                       "uniqueFontIdentifier": family.replace(" ", ""),
                       "fullName": family, "psName": family.replace(" ", "") + "-Regular",
                       "version": "Version 1.0"})
    fb.setupOS2(sTypoAscender=ASCENT, sTypoDescender=DESCENT, sTypoLineGap=0,
                usWinAscent=ASCENT, usWinDescent=-DESCENT, fsType=0)
    fb.setupPost()
    font = fb.font

    cbdt, cblc = build_cbdt_cblc(pngs)
    t = DefaultTable("CBDT"); t.data = cbdt; font["CBDT"] = t
    t = DefaultTable("CBLC"); t.data = cblc; font["CBLC"] = t
    meta = newTable("meta")
    meta.data = {"Emji": build_metadata(meta_entries)}
    font["meta"] = meta
    font.save(out_path)
    print(f"{style}: {len(pngs)} glyphs, {len(meta_entries)} sequences, "
          f"{os.path.getsize(out_path) / 1e6:.1f} MB -> {out_path}")


if __name__ == "__main__":
    main(*sys.argv[1:4])
