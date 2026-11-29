"""Builds the Google Play graphics in docs/google-play/graphics from the README screenshots.

    python tools/play.py

Takes docs/screenshots/<lang>/<n>-<name>.png (1080x2400 captures of the demo build, tools/capture.sh) and writes the
512 px icon, the 1024x500 feature graphics, the 1600x900 launch posts and six 1080x1920 captioned screenshots per
language. The phone's status bar is painted over with a clean one. Play wants screenshots no longer than twice their
width, so each screen runs off the bottom edge under its caption. Captions are in Nunito, the app's font, cream and
honey on the burrow's wall under the lantern; the banner is the burrow itself with the keepers on the rug.
Needs `pip install pillow`.
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageEnhance, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "docs/google-play/graphics"
SHOTS = ROOT / "docs/screenshots"
RES = ROOT / "app/src/main/res"
ART = RES / "drawable-nodpi"
BOLD = RES / "font/nunito_bold.ttf"
SEMI = RES / "font/nunito_semibold.ttf"

# The dark palette (ui/theme/Theme.kt): burrow brown, cream ink, honey, acorn gold; the icon's moss green.
DEEP = (0x1B, 0x16, 0x13)
INK = (0xF2, 0xE8, 0xDA)
HONEY = (0xE3, 0x8D, 0x45)
HONEY_DEEP = (0xA6, 0x54, 0x20)
GOLD = (0xEB, 0xB8, 0x4E)
MOSS = (0x3F, 0x5E, 0x3C)
MOSS_DEEP = (0x2A, 0x40, 0x28)

BAR = 100  # the status bar of the captures, painted over

NAME = "Pennyling"
LINES = {
    "en": ("A money tracker in a cozy burrow,", "where pets keep the books"),
    "ru": ("Учёт денег в уютной норке,", "где книгу ведут питомцы"),
}

# The order they appear in the store and the caption: a line in cream and one in honey.
PAGES = [
    ("1-home", ("Every day gets its ration", "of acorns till payday"), ("Каждому дню – свой паёк", "желудей до зарплаты")),
    ("3-pets", ("Pets keep the books", "and grow with honest records"), ("Питомцы ведут учёт", "и растут от честных записей")),
    ("2-journal", ("A record in a couple of taps,", "accounts and transfers"), ("Запись в пару касаний,", "счета и переводы")),
    ("5-pet", ("Every category has a keeper:", "the raccoon minds cafés"), ("У каждой категории – хранитель:", "енот следит за кафе")),
    ("4-stats", ("The chronicle: a forecast,", "habits and net worth"), ("Летопись: прогноз,", "привычки и капитал")),
    ("6-cellar", ("The cellar of subscriptions:", "do you still use it?"), ("Погреб подписок:", "а вы им ещё пользуетесь?")),
]

# Keepers on the banner's rug: drawable, x as a fraction of the width, height as a fraction of the height.
RUG = [("pet_raccoon_4", .59, .38), ("pet_hamster_4", .75, .44), ("pet_squirrel_4", .91, .40)]


def font(size, path=BOLD):
    return ImageFont.truetype(str(path), size)


def fit(text, size, width, path=BOLD):
    while size > 20 and font(size, path).getlength(text) > width:
        size -= 2
    return font(size, path)


def art(name, height=None, width=None):
    im = Image.open(ART / f"{name}.webp").convert("RGBA")
    k = height / im.height if height else width / im.width
    return im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.LANCZOS)


def burrow(W, H, dim=1.0, focus=.5):
    """The burrow's room filling W x H (cropped, not stretched), dimmed by `dim`; `focus` picks the horizontal crop."""
    bg = Image.open(ART / "burrow_bg.webp").convert("RGB")
    k = max(W / bg.width, H / bg.height)
    bg = bg.resize((round(bg.width * k), round(bg.height * k)), Image.LANCZOS)
    x = round((bg.width - W) * focus)
    y = bg.height - H
    g = bg.crop((x, y, x + W, y + H))
    if dim != 1.0:
        g = ImageEnhance.Brightness(g).enhance(dim)
    return g.convert("RGBA")


def glow(g, cx, cy, r, colour, alpha=150):
    """A soft round light, like the lantern's on the wall."""
    mask = Image.new("L", g.size, 0)
    ImageDraw.Draw(mask).ellipse((cx - r, cy - r, cx + r, cy + r), fill=alpha)
    g.paste(Image.new("RGBA", g.size, colour + (255,)), (0, 0), mask.filter(ImageFilter.GaussianBlur(r / 2.5)))


def vignette(g, strength=190):
    """Darker towards the edges and the bottom."""
    W, H = g.size
    mask = Image.new("L", (W, H), strength)
    ImageDraw.Draw(mask).ellipse((-W * .25, -H * .2, W * 1.25, H * .9), fill=0)
    g.paste(Image.new("RGBA", g.size, DEEP + (255,)), (0, 0), mask.filter(ImageFilter.GaussianBlur(min(W, H) / 5)))


def clean_bar(im):
    """Paints the status bar over with the row just below it, then a calm one: 9:41, signal, wifi, a full battery."""
    im = im.convert("RGB")
    row = im.crop((0, BAR + 2, im.width, BAR + 3)).resize((im.width, BAR + 2))
    im.paste(row, (0, 0))
    d = ImageDraw.Draw(im)
    d.text((70, 58), "9:41", font=font(42, SEMI), fill=INK, anchor="lm")
    x = im.width - 64
    d.rounded_rectangle((x - 62, 42, x - 6, 74), 7, outline=INK, width=3)
    d.rounded_rectangle((x - 56, 48, x - 12, 68), 3, fill=INK)
    d.rectangle((x - 4, 52, x, 64), fill=INK)
    cx, cy = x - 110, 72
    for r in (34, 23, 12):
        d.arc((cx - r, cy - r, cx + r, cy + r), 225, 315, fill=INK, width=5)
    d.ellipse((cx - 4, cy - 6, cx + 4, cy + 2), fill=INK)
    for i in range(4):
        bx = x - 196 + i * 13
        d.rectangle((bx, 72 - 8 - i * 8, bx + 8, 72), fill=INK)
    return im


def rounded(im, r):
    mask = Image.new("L", im.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, im.width - 1, im.height - 1), r, fill=255)
    out = im.convert("RGBA")
    out.putalpha(mask)
    return out


def lay(g, card, x, y, r=48):
    """A screen on the wall: rounded corners, a deep shadow and a thin honey edge."""
    sh = Image.new("RGBA", (card.width + 160, card.height + 160), (0, 0, 0, 0))
    ImageDraw.Draw(sh).rounded_rectangle((80, 100, 80 + card.width, 100 + card.height), r, fill=(0, 0, 0, 170))
    g.alpha_composite(sh.filter(ImageFilter.GaussianBlur(30)), (x - 80, y - 80))
    g.alpha_composite(rounded(card, r), (x, y))
    ImageDraw.Draw(g).rounded_rectangle((x - 2, y - 2, x + card.width + 1, y + card.height + 1), r + 2, outline=HONEY_DEEP, width=4)


def acorn_rule(g, cx, y, half=170, size=58):
    """The honey rule under a caption, with an acorn in the middle."""
    d = ImageDraw.Draw(g)
    d.line((cx - half, y, cx - 40, y), fill=HONEY, width=4)
    d.line((cx + 40, y, cx + half, y), fill=HONEY, width=4)
    a = art("prop_acorn", size)
    g.alpha_composite(a, (cx - a.width // 2, y - a.height // 2))


def shadow_text(d, xy, text, f, fill, anchor="mm", off=4):
    d.text((xy[0], xy[1] + off), text, font=f, fill=(0, 0, 0), anchor=anchor)
    d.text(xy, text, font=f, fill=fill, anchor=anchor)


def screenshot(src, caption):
    W, H = 1080, 1920
    g = burrow(W, H, dim=.45, focus=.12)
    glow(g, W // 2, 150, 420, (0x8A, 0x55, 0x22), 140)
    vignette(g)
    d = ImageDraw.Draw(g)
    f = min((fit(c, 76, W - 110) for c in caption), key=lambda x: x.size)
    shadow_text(d, (W / 2, 100), caption[0], f, INK)
    shadow_text(d, (W / 2, 192), caption[1], f, GOLD)
    acorn_rule(g, W // 2, 276)
    im = clean_bar(Image.open(src))
    w = 880
    im = im.resize((w, round(im.height * w / im.width)), Image.LANCZOS)
    top = 340
    # only the top corners show: the screen runs on past the bottom edge
    lay(g, im.crop((0, 0, w, H - top + 60)), (W - w) // 2, top)
    return g.convert("RGB")


def icon_square(size):
    """The adaptive icon flattened: the visible middle two thirds of the 108 dp foreground on the moss background."""
    fg = Image.open(ART / "ic_launcher_fg.webp").convert("RGBA")
    s = fg.width
    bg = Image.new("RGBA", (s, s), MOSS + (255,))
    bg.alpha_composite(fg)
    k = s * 72 // 108
    o = (s - k) // 2
    return bg.crop((o, o, o + k, o + k)).resize((size, size), Image.LANCZOS)


def icon():
    """Play wants a full square and rounds the corners itself."""
    icon_square(512).convert("RGB").save(OUT / "icon-512.png", optimize=True)


def logo(size):
    """The icon as a launcher shows it: a rounded square."""
    sq = icon_square(size)
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, size - 1, size - 1), size * .22, fill=255)
    sq.putalpha(mask)
    return sq


def room(W, H):
    """The burrow under the lantern, with three keepers standing on the rug."""
    g = burrow(W, H, dim=.92, focus=.5)
    floor = int(H * .86)
    for name, fx, fh in RUG:
        p = art(name, int(H * fh))
        px, py = int(W * fx - p.width / 2), floor - p.height
        sh = Image.new("RGBA", g.size, (0, 0, 0, 0))
        ImageDraw.Draw(sh).ellipse((px + p.width * .14, floor - H * .025, px + p.width * .86, floor + H * .02), fill=(0, 0, 0, 120))
        g.alpha_composite(sh.filter(ImageFilter.GaussianBlur(5)))
        g.alpha_composite(p, (px, py))
    return g


def shade(g, until, strength=235):
    """A dark veil from the left edge, solid for the first half and fading out smoothly by `until`, for the text."""
    mask = Image.new("L", g.size, 0)
    d = ImageDraw.Draw(mask)
    for x in range(until):
        t = max(0., (x / until - .5) / .5)
        d.line([(x, 0), (x, g.height)], fill=round(strength * (1 - t * t * (3 - 2 * t))))
    g.paste(Image.new("RGBA", g.size, DEEP + (255,)), (0, 0), mask)


def feature(lang):
    W, H = 1024, 500
    g = room(W, H)
    shade(g, 640)
    g.alpha_composite(logo(108), (52, 52))
    d = ImageDraw.Draw(g)
    d.text((182, 106), NAME, font=fit(NAME, 76, 320), fill=INK, anchor="lm")
    lines = LINES[lang]
    f = min((fit(l, 34, 430) for l in lines), key=lambda x: x.size)
    d.line((56, 206, 210, 206), fill=HONEY, width=5)
    for i, l in enumerate(lines):
        d.text((54, 232 + i * 48), l, font=f, fill=INK if i == 0 else GOLD)
    x = 56
    for n in ("prop_acorn", "prop_jar2", "prop_coin", "prop_egg"):
        p = art(n, 54)
        g.alpha_composite(p, (x, 370))
        x += p.width + 22
    g.convert("RGB").save(OUT / f"feature-graphic-{lang}.png", optimize=True)


def post(lang):
    """The launch post: the banner's look at 1600x900, with a «now on Google Play» plaque."""
    W, H = 1600, 900
    g = room(W, H)
    shade(g, 1000)
    g.alpha_composite(logo(160), (92, 92))
    d = ImageDraw.Draw(g)
    d.text((284, 172), NAME, font=fit(NAME, 120, 500), fill=INK, anchor="lm")
    d.line((96, 330, 360, 330), fill=HONEY, width=7)
    lines = LINES[lang]
    f = min((fit(l, 54, 660) for l in lines), key=lambda x: x.size)
    for i, l in enumerate(lines):
        d.text((92, 370 + i * 76), l, font=f, fill=INK if i == 0 else GOLD)
    plaque = "Now on Google Play" if lang == "en" else "Теперь в Google Play"
    pf = font(46)
    tw = int(pf.getlength(plaque))
    px, py, ph = 96, 640, 96
    d.rounded_rectangle((px, py + 8, px + tw + 96, py + ph + 8), 48, fill=MOSS_DEEP)
    d.rounded_rectangle((px, py, px + tw + 96, py + ph), 48, fill=MOSS)
    d.text((px + 48, py + ph // 2), plaque, font=pf, fill=INK, anchor="lm")
    g.convert("RGB").save(OUT / f"post-{lang}.png", optimize=True)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    icon()
    for lang in ("en", "ru"):
        feature(lang)
        post(lang)
        folder = OUT / f"screenshots-{lang}"
        folder.mkdir(exist_ok=True)
        for i, (name, en, ru) in enumerate(PAGES, 1):
            screenshot(SHOTS / lang / f"{name}.png", en if lang == "en" else ru).save(folder / f"{i}.png", optimize=True)
    print("done:", OUT)


if __name__ == "__main__":
    main()
