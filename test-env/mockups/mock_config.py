"""Draws proposals for the config screen background at GUI scale 2 (854x480 window = 427x240 logical)."""
import sys
from PIL import Image, ImageDraw

HERE = __file__.rsplit('\\', 1)[0]
FONT = Image.open(HERE + '/assets/minecraft/textures/font/ascii.png').convert('RGBA')
BG = Image.open(HERE + '/assets/minecraft/textures/gui/menu_background.png').convert('RGBA')
W, H, S = 427, 240, 2


def glyph(ch):
    code = ord(ch)
    gx, gy = (code % 16) * 8, (code // 16) * 8
    g = FONT.crop((gx, gy, gx + 8, gy + 8))
    if ch == ' ':
        return g, 3
    px = g.load()
    width = 0
    for x in range(8):
        if any(px[x, y][3] > 0 for y in range(8)):
            width = x + 1
    return g, width


def text(img, x, y, s, color):
    shadow = tuple(c // 4 for c in color[:3])
    cx = x
    for ch in s:
        g, w = glyph(ch)
        for col, off in ((shadow, 1), (color[:3], 0)):
            tinted = Image.new('RGBA', g.size, col + (255,))
            img.paste(tinted, (cx + off, y + off), g)
        cx += w + 1
    return cx


def tw(s):
    return sum(glyph(c)[1] + 1 for c in s)


def box(d, x, y, w, h, fill, border):
    d.rectangle([x, y, x + w - 1, y + h - 1], fill=border)
    d.rectangle([x + 1, y + 1, x + w - 2, y + h - 2], fill=fill)


def button(img, d, x, y, w, label):
    d.rectangle([x, y, x + 79 if w == 80 else x + w - 1, y + 19], fill=(0, 0, 0))
    d.rectangle([x + 1, y + 1, x + w - 2, y + 18], fill=(0x6c, 0x6c, 0x6c))
    d.rectangle([x + 1, y + 1, x + w - 2, y + 1], fill=(0xa0, 0xa0, 0xa0))
    d.rectangle([x + 1, y + 1, x + 1, y + 18], fill=(0xa0, 0xa0, 0xa0))
    d.rectangle([x + 1, y + 18, x + w - 2, y + 18], fill=(0x3a, 0x3a, 0x3a))
    d.rectangle([x + w - 2, y + 1, x + w - 2, y + 18], fill=(0x3a, 0x3a, 0x3a))
    text(img, x + (w - tw(label) + 1) // 2, y + 6, label, (255, 255, 255))


def field(img, d, x, y, value):
    box(d, x, y, 70, 18, (0, 0, 0), (0xa0, 0xa0, 0xa0))
    text(img, x + 4, y + 5, value, (0xe0, 0xe0, 0xe0))


def content(img, d, left, top):
    white, grey = (255, 255, 255), (0x9a, 0x9d, 0xa5)
    text(img, left, top, "Ric's Rinnegan Swap configuration", (0xff, 0xdf, 0x77))
    text(img, left, top + 33, "Maximum swap distance (blocks)", white)
    field(img, d, left + 190, top + 28, "100")
    text(img, left, top + 59, "Cost at maximum distance (levels)", white)
    field(img, d, left + 190, top + 54, "30")
    text(img, left, top + 85, "Cooldown (seconds, 0 = off)", white)
    field(img, d, left + 190, top + 80, "5")
    text(img, left, top + 106, "Cost scales with the straight-line distance.", grey)
    text(img, left, top + 117, "Rounded down, from 3 levels up to the max cost.", grey)
    text(img, left, top + 131, "Examples with these values:", white)
    for i, s in enumerate(("25 blocks = 7 lvl", "50 blocks = 15 lvl", "100 blocks = 30 lvl")):
        text(img, left + 8, top + 142 + 11 * i, s, (0xdd, 0xdd, 0xdd))
    text(img, left, top + 178, "Servers read config/rics_rinnegan_swap.json.", grey)
    for i, label in enumerate(("Save", "Defaults", "Cancel")):
        button(img, d, left + 90 * i, top + 194, 80, label)


def tiled(dark):
    img = Image.new('RGBA', (W, H))
    for x in range(0, W, 16):
        for y in range(0, H, 16):
            img.paste(BG, (x, y))
    overlay = Image.new('RGBA', (W, H), (0, 0, 0, int(255 * dark)))
    return Image.alpha_composite(img, overlay)


def world():
    """Stand-in for a dimmed world behind a transparent screen: bright noise."""
    import random
    random.seed(4)
    img = Image.new('RGBA', (W, H), (0x7c, 0xb8, 0xe8, 255))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 150, W, H], fill=(0x5f, 0x9e, 0x45, 255))
    for _ in range(900):
        x, y = random.randrange(W), random.randrange(150, H)
        d.point((x, y), fill=random.choice([(0x6a, 0xad, 0x4d, 255), (0x52, 0x8c, 0x3b, 255), (0x8b, 0x6b, 0x3f, 255)]))
    for _ in range(40):
        x, y = random.randrange(W), random.randrange(0, 140)
        d.rectangle([x, y, x + random.randrange(6, 30), y + 3], fill=(255, 255, 255, 255))
    return img


def save(img, name):
    img.convert('RGB').resize((W * S, H * S), Image.NEAREST).save(HERE + '/' + name)


left, top = (W - 260) // 2, 12

# Current: transparent, dim world shows through (what the user complained about)
img = world(); d = ImageDraw.Draw(img)
img = Image.alpha_composite(img, Image.new('RGBA', (W, H), (0, 0, 0, 100))); d = ImageDraw.Draw(img)
content(img, d, left, top)
save(img, 'config-current.png')

# A: dark bevelled panel behind the content, world still dimmed around it
img = world()
img = Image.alpha_composite(img, Image.new('RGBA', (W, H), (0, 0, 0, 140))); d = ImageDraw.Draw(img)
px, py, pw, ph = left - 10, top - 8, 280, 226
d.rectangle([px, py, px + pw - 1, py + ph - 1], fill=(0, 0, 0))
d.rectangle([px + 1, py + 1, px + pw - 2, py + ph - 2], fill=(0x3c, 0x3c, 0x44))
d.rectangle([px + 2, py + 2, px + pw - 3, py + ph - 3], fill=(0x1c, 0x1c, 0x21))
d.rectangle([px + pw - 3, py + 2, px + pw - 3, py + ph - 3], fill=(0x10, 0x10, 0x13))
d.rectangle([px + 2, py + ph - 3, px + pw - 3, py + ph - 3], fill=(0x10, 0x10, 0x13))
content(img, d, left, top)
save(img, 'config-A-panel.png')

# B: full-screen dark tiled background like the vanilla options screens (no world visible)
img = tiled(0.62); d = ImageDraw.Draw(img)
d.rectangle([0, top + 11, W, top + 11], fill=(0x2a, 0x2a, 0x2e))
content(img, d, left, top)
save(img, 'config-B-fullscreen.png')
print('ok')
