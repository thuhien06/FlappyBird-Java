"""Sinh assets chuong ngai vat (cay) cho Flappy Fairy.

Chay:  python tools/generate_obstacles.py

Tat ca asset ve o do phan giai pixel-art goc (1 px = 2 px tren man hinh).
File xuat ra:
  assets/images/obstacles/trunk.png          tile 32x32, lap doc
  assets/images/obstacles/trunk_alt.png      bien the van vo cay
  assets/images/obstacles/trunk_alt2.png     bien the van vo cay
  assets/images/obstacles/canopy_leafy.png   tan la 64x48
  assets/images/obstacles/canopy_bare.png    tan trui la 64x48
  assets/images/obstacles/tree_leafy.png     cay day du 64x328 (de tham khao / menu)
  assets/images/obstacles/tree_bare.png      cay day du 64x328
  assets/preview/obstacles_mockup.png        anh mockup 800x600 de xem thu
"""

import math
import os
import random

from PIL import Image, ImageChops, ImageDraw, ImageFilter

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
OUT = os.path.join(ROOT, "assets", "images", "obstacles")
PREVIEW = os.path.join(ROOT, "docs", "preview")
os.makedirs(OUT, exist_ok=True)
os.makedirs(PREVIEW, exist_ok=True)

CLEAR = (0, 0, 0, 0)

# Bang mau: cay xanh tuoi, sang hon han nen rung (nen chi quanh #151826 - #2a2f43).
C = {
    "outline": (16, 34, 24, 255),
    "trunk_dark": (52, 60, 36, 255),
    "trunk_base": (84, 96, 56, 255),
    "trunk_light": (112, 126, 74, 255),
    "trunk_hl": (146, 160, 98, 255),
    "moss": (96, 150, 64, 255),
    "moss_light": (140, 196, 96, 255),
    "leaf_dark": (30, 86, 42, 255),
    "leaf_base": (54, 134, 58, 255),
    "leaf_mid": (88, 178, 76, 255),
    "leaf_hl": (142, 218, 106, 255),
    "wood": (142, 158, 100, 255),
    "wood_hl": (192, 206, 136, 255),
    "wood_dark": (78, 92, 56, 255),
    "bud": (168, 232, 112, 255),
}


def shift(mask, dx, dy):
    """Dich mask, khong wrap (vung trong suot o vien)."""
    out = Image.new("L", mask.size, 0)
    out.paste(mask, (dx, dy))
    return out


def ellipse_mask(size, blobs):
    m = Image.new("L", size, 0)
    d = ImageDraw.Draw(m)
    for cx, cy, rx, ry in blobs:
        d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=255)
    return m


def fill_mask(img, color, mask):
    img.paste(color, (0, 0), mask)


# ---------------------------------------------------------------- than cay ---
def trunk_tile(seed):
    """Mot o vo cay 32x32, lap doc khong seam."""
    w = h = 32
    im = Image.new("RGBA", (w, h), CLEAR)
    d = ImageDraw.Draw(im)
    rnd = random.Random(seed)

    # Cac dai vo cay doc, rong 1-4 px, mau bien thien de tao van go.
    x = 1
    while x < 31:
        width = min(rnd.choice([1, 2, 2, 3, 3, 4]), 31 - x)
        kind = rnd.choices(["base", "light", "dark"], [6, 2, 3])[0]
        d.rectangle([x, 0, x + width - 1, h - 1], fill=C["trunk_" + kind])
        x += width

    # Vet nut doc, lap lai theo chu ky 32 px de tile khong bi seam.
    for _ in range(5):
        cx = rnd.randint(2, 29)
        y = rnd.randint(0, 31)
        length = rnd.randint(4, 9)
        for k in range(length):
            d.point((cx, (y + k) % h), fill=C["trunk_dark"])

    # Dom sang tren vo (thua, khong deu nhu nhieu).
    for _ in range(10):
        cx = rnd.randint(2, 29)
        y = rnd.randint(0, 31)
        d.point((cx, y), fill=C["trunk_hl"])
        if rnd.random() < 0.5:
            d.point((cx, (y + 1) % h), fill=C["trunk_hl"])

    # Reu moc o hai mep.
    for edge in (1, 27):
        for _ in range(3):
            y = rnd.randint(0, 31)
            bw = rnd.randint(2, 5)
            bh = rnd.randint(3, 7)
            for yy in range(y, y + bh):
                for xx in range(edge, min(31, edge + bw)):
                    if rnd.random() < 0.7:
                        d.point((xx, yy % h), fill=C["moss"])
            if rnd.random() < 0.6:
                d.point((edge + 1, (y + 1) % h), fill=C["moss_light"])

    d.line([(0, 0), (0, h - 1)], fill=C["outline"])
    d.line([(w - 1, 0), (w - 1, h - 1)], fill=C["outline"])
    return im


# ------------------------------------------------------------------ tan la ---
def canopy_leafy(hanging=False):
    w, h = 64, 48
    rnd = random.Random(9)

    # Cac mang la tach biet -> vien tan cay loi lom nhu tan la that.
    lobes = [
        (32, 16, 11),
        (21, 21, 9),
        (43, 20, 9),
        (13, 28, 7),
        (51, 28, 7),
        (26, 30, 9),
        (39, 30, 9),
        (32, 34, 8),
        (17, 34, 6),
        (47, 34, 6),
    ]
    # Ban "treo" lat nguoc hinh dang nhung van giu anh sang tu tren xuong.
    if hanging:
        lobes = [(cx, h - cy, r) for cx, cy, r in lobes]

    m = Image.new("L", (w, h), 0)
    dm = ImageDraw.Draw(m)
    for cx, cy, r in lobes:
        dm.ellipse([cx - r, cy - r * 9 // 10, cx + r, cy + r * 9 // 10], fill=255)

    im = Image.new("RGBA", (w, h), CLEAR)

    # Vien toi bao quanh tan la.
    ring = ImageChops.subtract(m.filter(ImageFilter.MaxFilter(3)), m)
    fill_mask(im, C["outline"], ring)

    # Khoi nen xanh.
    fill_mask(im, C["leaf_base"], m)
    inner = m.filter(ImageFilter.MinFilter(3))
    d = ImageDraw.Draw(im)

    def blob(cx, cy, rx, ry, color):
        s = Image.new("L", (w, h), 0)
        ImageDraw.Draw(s).ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=255)
        s = ImageChops.multiply(s, inner)
        fill_mask(im, color, s)

    # Moi mang la co mot vet sang rieng -> tan cay co khoi, khong bi det.
    for cx, cy, r in lobes:
        blob(cx - 1, cy - 2, max(2, r * 3 // 4), max(2, r * 3 // 5), C["leaf_mid"])
        blob(cx - 2, cy - 3, max(1, r // 3), max(1, r // 4), C["leaf_hl"])

    # Mang toi o nua duoi tan cay (tinh theo bbox nen dung cho ca ban treo).
    top, bottom = m.getbbox()[1], m.getbbox()[3]
    band_y = top + int((bottom - top) * 0.70)
    band = Image.new("L", (w, h), 0)
    ImageDraw.Draw(band).rectangle([0, band_y, w, h], fill=255)
    fill_mask(im, C["leaf_dark"], ImageChops.multiply(band, inner))

    # Vien toi o mep duoi.
    rim_bottom = ImageChops.subtract(m, shift(m, 0, -3))
    fill_mask(im, C["leaf_dark"], rim_bottom)

    # Vai dom la toi cho bot tron.
    for _ in range(24):
        cx, cy = rnd.randint(8, 55), rnd.randint(10, 40)
        if inner.getpixel((cx, cy)):
            d.point((cx, cy), fill=C["leaf_dark"])

    return im


# --------------------------------------------------------------- cay trui ---
def canopy_bare(hanging=False):
    w, h = 64, 48
    segs = []
    tips = []
    rnd = random.Random(31)

    def grow(x, y, ang, length, width, depth):
        ex = x + math.cos(ang) * length
        ey = y + math.sin(ang) * length
        segs.append(((x, y), (ex, ey), width))
        if depth == 0:
            tips.append((int(ex), int(ey)))
            return
        spread = rnd.uniform(0.38, 0.62)
        for side in (-1, 1):
            grow(
                ex,
                ey,
                ang + side * spread,
                length * rnd.uniform(0.64, 0.78),
                max(1, width - 1),
                depth - 1,
            )

    # Bon canh chinh toa ra tu dinh than cay (than rong 32 px o goc).
    for x0, ang, ln, wd in [
        (28, -math.pi / 2 - 0.95, 11, 4),
        (32, -math.pi / 2 - 0.32, 15, 4),
        (36, -math.pi / 2 + 0.34, 15, 4),
        (40, -math.pi / 2 + 0.95, 11, 4),
    ]:
        grow(x0, 46, ang, ln, wd, 3)

    im = Image.new("RGBA", (w, h), CLEAR)
    d = ImageDraw.Draw(im)

    def stroke(color, extra):
        for p, q, width in segs:
            wd = width + extra
            d.line([p, q], fill=color, width=wd)
            # Bo tron cho goc canh, tranh bi dut khuc.
            r = wd / 2
            d.ellipse([p[0] - r, p[1] - r, p[0] + r, p[1] + r], fill=color)
            d.ellipse([q[0] - r, q[1] - r, q[0] + r, q[1] + r], fill=color)

    stroke(C["outline"], 1)
    stroke(C["wood"], -1)

    # Canh sang ben trai cua thanh go.
    for p, q, width in segs:
        if width >= 3:
            d.line([(p[0] - 1, p[1]), (q[0] - 1, q[1])], fill=C["wood_hl"], width=1)

    # Chom non o dau canh.
    for x, y in tips:
        if rnd.random() < 0.55:
            d.rectangle([x, y, x + 1, y + 1], fill=C["bud"])

    # Ban treo: lat nguoc de canh chi xuong, van giu canh sang ben trai.
    if hanging:
        im = im.transpose(Image.FLIP_TOP_BOTTOM)

    return im


# ------------------------------------------------------------- cay day du ---
def full_tree(canopy, trunk, tiles=9):
    w = 64
    top = 40
    h = top + tiles * 32
    im = Image.new("RGBA", (w, h), CLEAR)

    # Than cay can giua, tile tu duoi len.
    y = h - 32
    while y > top - 32:
        im.alpha_composite(trunk, (16, max(top, y)))
        y -= 32

    # Be rong o goc cay.
    d = ImageDraw.Draw(im)
    d.polygon([(16, h - 1), (4, h - 1), (16, h - 14)], fill=C["outline"])
    d.polygon([(47, h - 1), (59, h - 1), (47, h - 14)], fill=C["outline"])
    d.polygon([(17, h - 1), (8, h - 1), (17, h - 10)], fill=C["trunk_base"])
    d.polygon([(46, h - 1), (55, h - 1), (46, h - 10)], fill=C["trunk_base"])

    im.alpha_composite(canopy, (0, 0))
    return im


# ------------------------------------------------------------------ mockup ---
def mockup(trunk, leafy, leafy_hang, bare, bare_hang):
    bg_path = os.path.join(ROOT, "assets", "images", "background", "forest.png")
    bg = Image.open(bg_path).convert("RGBA")
    # Cover 800x600, neo day de giu mat dat.
    scale = max(800 / bg.width, 600 / bg.height)
    new = (round(bg.width * scale), round(bg.height * scale))
    bg = bg.resize(new, Image.NEAREST)
    canvas = Image.new("RGBA", (800, 600), CLEAR)
    canvas.alpha_composite(bg, (0, 600 - bg.height))

    s = 2

    def tree_column(x, gap_y, gap, variant):
        if variant == "leafy":
            canopy, canopy_hang = leafy, leafy_hang
        else:
            canopy, canopy_hang = bare, bare_hang
        cw, ch = canopy.width * s, canopy.height * s
        tw, th = trunk.width * s, trunk.height * s

        # Than tren: tu tran xuong gap_y.
        y = 0
        while y < gap_y:
            canvas.alpha_composite(trunk.resize((tw, th), Image.NEAREST), (x, y))
            y += th
        # Tan treo, nam sat mien gap.
        canvas.alpha_composite(
            canopy_hang.resize((cw, ch), Image.NEAREST),
            (x + tw // 2 - cw // 2, gap_y - ch),
        )

        # Than duoi: tu gap_y + gap xuong day.
        y = gap_y + gap
        while y < 600:
            canvas.alpha_composite(trunk.resize((tw, th), Image.NEAREST), (x, y))
            y += th
        # Tan duoi: ngay duoi mien gap.
        canvas.alpha_composite(
            canopy.resize((cw, ch), Image.NEAREST),
            (x + tw // 2 - cw // 2, gap_y + gap),
        )

    tree_column(300, 150, 170, "leafy")
    tree_column(620, 250, 170, "bare")

    return canvas.convert("RGB")


def main():
    trunk = trunk_tile(20261203)
    trims = [trunk, trunk_tile(77), trunk_tile(1234)]
    leafy = canopy_leafy()
    leafy_hang = canopy_leafy(hanging=True)
    bare = canopy_bare()
    bare_hang = canopy_bare(hanging=True)

    for name, img in zip(["trunk.png", "trunk_alt.png", "trunk_alt2.png"], trims):
        img.save(os.path.join(OUT, name))
    leafy.save(os.path.join(OUT, "canopy_leafy.png"))
    leafy_hang.save(os.path.join(OUT, "canopy_leafy_hang.png"))
    bare.save(os.path.join(OUT, "canopy_bare.png"))
    bare_hang.save(os.path.join(OUT, "canopy_bare_hang.png"))
    full_tree(leafy, trunk).save(os.path.join(OUT, "tree_leafy.png"))
    full_tree(bare, trunk).save(os.path.join(OUT, "tree_bare.png"))

    try:
        mockup(trunk, leafy, leafy_hang, bare, bare_hang).save(
            os.path.join(PREVIEW, "obstacles_mockup.png")
        )
    except FileNotFoundError:
        print("Chua co background, bo qua mockup.")

    print("Xong:", OUT)


if __name__ == "__main__":
    main()
