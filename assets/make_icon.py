"""Fuji Remote's icon, in Nova: Worldly's crystal icon with a camera in it.

A ball of clear crystal on deep space, as Worldly's globe, LotoLab's ball, SAB Monitor's radar and the Deco launcher's
TV: its bevel lit icy towards the top left and warm towards the bottom right, an icy glint with an anamorphic streak at
its top left and a warm one with halation at its bottom right. Inside, a rangefinder camera in Nova's materials: its
body cut in clear glass, a viewfinder window and the lens's glass catching the ice light, the lens barrel, the dial
and the shutter button in polished silver. Haze, a few out-of-focus specks and film grain, as Worldly's.

Writes, run from the repository root (needs numpy and Pillow):
  app/src/main/res/mipmap-*dpi/ic_launcher_{background,foreground}.webp   the adaptive icon's layers
  app/src/main/res/drawable/ic_launcher_monochrome.xml                    the themed-icon silhouette
  assets/icon.png                                                         the icon for the README

    python3 assets/make_icon.py                 writes the icon
    python3 assets/make_icon.py preview.png     also writes a preview under three launcher masks and small sizes
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))   # the repository
RES = os.path.join(ROOT, 'app/src/main/res')

S = 1024                       # the adaptive icon's 108 dp canvas
cx = cy = S / 2
R = 0.255 * S                  # the ball (inside the 66 dp safe zone)
yy, xx = np.mgrid[0:S, 0:S].astype(np.float32) + 0.5
dx, dy = xx - cx, yy - cy
d = np.hypot(dx, dy)
th = np.arctan2(dy, dx)
rng = np.random.default_rng(20261203)

ICE = np.array([0.80, 0.90, 1.00]); WHITE = np.ones(3); WARM = np.array([1.0, 0.63, 0.31])
HAL = np.array([1.0, 0.35, 0.18]); STREAK = np.array([0.55, 0.78, 1.0])
KEY = np.array([0x8F, 0xCB, 0xFF]) / 255.0       # Nova's light at rest
KEY_DEEP = np.array([0x2F, 0x7F, 0xE8]) / 255.0
KEY_HOT = np.array([0xE9, 0xF6, 0xFF]) / 255.0
CHROME = [(0.0, np.array([1.0, 1.0, 1.0])), (0.42, np.array([0xE6, 0xEA, 0xF0]) / 255.0),
          (1.0, np.array([0xA3, 0xAC, 0xB8]) / 255.0)]

# the mark's proportions, in radii of the ball
BODY = (1.30, 0.74)             # the camera body: width and height
BODY_Y = 0.08                   # its middle, below the ball's
BODY_R = 0.13                   # its corners
LENS_X = 0.10                   # the lens's middle, right of the body's
LENS = (0.36, 0.285, 0.205)     # the barrel's outside, the glass, the ring of light in it
FINDER = (-0.50, 0.24, 0.15)    # the viewfinder window: its middle across, width, height
DIAL = (0.36, 0.22, 0.075)      # the dial on the top plate: its middle across, width, height
BUTTON = (0.10, 0.13, 0.06)     # the shutter button: its middle across, width, height

def g(v, s):
    return np.exp(-(v / s) ** 2)


def blur(a, s):
    """About a gaussian of sigma s: three box blurs, along both axes."""
    r = max(1, int(s * 0.9))
    out = a.copy()
    for _ in range(3):
        for ax in (0, 1):
            c = np.cumsum(np.pad(out, [(r + 1, r) if i == ax else (0, 0) for i in range(out.ndim)], mode='edge'), axis=ax)
            hi = np.take(c, np.arange(2 * r + 1, 2 * r + 1 + out.shape[ax]), axis=ax)
            lo = np.take(c, np.arange(0, out.shape[ax]), axis=ax)
            out = (hi - lo) / (2 * r + 1)
    return out


def col(mask, colour):
    return mask[..., None] * colour[None, None, :]


def chrome(t):
    """Nova's polished silver at t (0 at the top of a figure, 1 at its foot)."""
    t = np.clip(t, 0, 1)[..., None]
    a0, c0 = CHROME[0]; a1, c1 = CHROME[1]; a2, c2 = CHROME[2]
    lo = c0 + (c1 - c0) * (t / a1)
    hi = c1 + (c2 - c1) * ((t - a1) / (a2 - a1))
    return np.where(t < a1, lo, hi)


def box_sdf(x0, y0, x1, y1, r):
    """Signed distance (pixels) to a rounded rectangle: negative inside."""
    hx, hy = (x1 - x0) / 2, (y1 - y0) / 2
    qx = np.abs(xx - (x0 + x1) / 2) - hx + r
    qy = np.abs(yy - (y0 + y1) / 2) - hy + r
    return np.hypot(np.maximum(qx, 0), np.maximum(qy, 0)) + np.minimum(np.maximum(qx, qy), 0) - r


def fill(sdf):
    return np.clip(0.5 - sdf, 0, 1)


# ---------------------------------------------------------------- the background: deep space, haze, specks, grain
def space(w, h, seed):
    r = np.random.default_rng(seed)
    y, x = np.mgrid[0:h, 0:w].astype(np.float32) + 0.5
    ex, ey = x - w / 2, y - h / 2
    m = min(w, h)
    out = np.zeros((h, w, 3), np.float32) + np.array([0.016, 0.021, 0.034])
    out += np.exp(-((ex / (0.62 * max(w, h))) ** 2 + ((ey + 0.06 * h) / (0.55 * h)) ** 2))[..., None] * np.array([0.05, 0.065, 0.095])
    out += np.exp(-(((ex - 0.22 * m) / (0.3 * m)) ** 2 + ((ey - 0.24 * m) / (0.3 * m)) ** 2))[..., None] * np.array([0.045, 0.026, 0.014])
    for i in range(int(22 * w / h)):
        px, py = r.uniform(0.04, 0.96) * w, r.uniform(0.06, 0.94) * h
        rad = r.uniform(2.5, 10) * m / S
        c = ICE if r.random() < 0.6 else WARM
        out += np.exp(-(np.hypot(x - px, y - py) / rad) ** 2)[..., None] * c * r.uniform(0.04, 0.14)
    return out


bg = space(S, S, 7)

# ---------------------------------------------------------------- the crystal ball
inside = np.clip(R - d + 0.5, 0, 1)
diag = (dx + dy) / (2 * R)                               # -1 at the top left, +1 at the bottom right
glass = np.array([0.12, 0.15, 0.21])[None, None, :] * (1 - (diag[..., None] + 1) / 2) \
        + np.array([0.026, 0.03, 0.045])[None, None, :] * ((diag[..., None] + 1) / 2)
body_a = 0.9 * inside
light = np.zeros((S, S, 3), np.float32)
lit = np.clip(0.3 + 0.7 * (-(dx + dy) / (1.4 * R) + 0.35), 0.15, 1)   # how much a cut faces the light (top left)
perp = (dx - dy) / (2 * R)
light += col(g(diag + 0.48, 0.13) * np.clip(1 - np.abs(perp) * 1.4, 0, 1) * inside * 0.06, ICE)
light += col(g(np.hypot(dx - 0.42 * R, dy - 0.42 * R), 0.5 * R) * inside * 0.09, WARM)
w_ice = np.clip(np.cos(th + 0.75 * np.pi), 0, 1) ** 3
w_warm = np.clip(np.cos(th - 0.25 * np.pi), 0, 1) ** 4
bev = 0.11 * R
edge = g(d - R + 1.6, 2.8)
inner = g(d - (R - bev), 2.0) * 0.55
thick = np.clip((d - (R - bev)) / bev, 0, 1) * inside
rimcol = col(0.34 + 1.3 * w_ice, ICE) + col(1.05 * w_warm, WARM)
light += rimcol * (edge + inner)[..., None]
light += rimcol * (thick ** 2 * 0.22)[..., None]

post = []   # (mask, colour) laid over the toned picture: the light and the silver, solid

# ---------------------------------------------------------------- the camera body, cut in clear glass
bw, bh = BODY[0] * R, BODY[1] * R
bx0, bx1 = cx - bw / 2, cx + bw / 2
by0 = cy + BODY_Y * R - bh / 2
by1 = by0 + bh
br = BODY_R * R
body_sdf = box_sdf(bx0, by0, bx1, by1, br)
body = fill(body_sdf)
# its face: deeper glass, a faint wash of the light from the lens
glass = glass * (1 - 0.45 * body[..., None])
light += col(body * np.clip(1 - (yy - by0) / bh, 0, 1) * 0.025, ICE)
# the cut's lit edge, brightest where it faces the light (top left), and the bevel's other face inside
light += col(g(body_sdf, 1.5) * (0.25 + 0.6 * lit), ICE)
light += col(g(body_sdf + 4.5, 1.6) * 0.18 * lit, ICE)
glass = glass * (1 - 0.35 * g(body_sdf - 3.0, 2.0)[..., None])
# the top plate's line, a third of the way down, faint
plate = by0 + bh * 0.3
light += col(g(yy - plate, 1.2) * fill(body_sdf + 10) * 0.10 * (0.4 + 0.6 * lit), ICE)

# ---------------------------------------------------------------- the viewfinder window: glass catching the light
fx, fwd, fht = cx + FINDER[0] * R, FINDER[1] * R, FINDER[2] * R
fy = by0 + bh * 0.3 - fht * 0.5 - 0.075 * R
finder_sdf = box_sdf(fx - fwd / 2, fy - fht / 2, fx + fwd / 2, fy + fht / 2, 0.035 * R)
finder = fill(finder_sdf)
tf = np.clip((xx - (fx - fwd / 2)) / fwd + (yy - (fy - fht / 2)) / fht, 0, 2) / 2
finder_col = KEY[None, None, :] * (1 - 0.45 * tf[..., None]) + KEY_DEEP[None, None, :] * (0.45 * tf[..., None])
finder_col = finder_col * 0.82 + KEY_HOT[None, None, :] * 0.18 * g(tf, 0.25)[..., None]
post.append((finder, finder_col))
light += blur(col(finder, KEY), 8) * 0.3
light += col(g(finder_sdf, 1.2) * 0.5, ICE)

# ---------------------------------------------------------------- the lens: a barrel of silver, its glass, a ring of light
lx, ly = cx + LENS_X * R, cy + BODY_Y * R + 0.04 * R
lr = np.hypot(xx - lx, yy - ly)
r_out, r_glass, r_light = (v * R for v in LENS)
barrel = np.clip(r_out - lr + 0.5, 0, 1) * np.clip(lr - r_glass + 0.5, 0, 1)
# the barrel's shadow on the body, then the barrel in silver, lit from the top left
shadow = blur(np.roll(np.clip(r_out - lr + 0.5, 0, 1), 7, axis=0), 6) * 0.65
glass = glass * (1 - shadow[..., None] * (1 - np.clip(r_out - lr + 0.5, 0, 1))[..., None])
ang = np.arctan2(yy - ly, xx - lx)
shine = np.clip(np.cos(ang + 0.75 * np.pi), 0, 1) ** 2
grooves = 0.5 + 0.5 * np.cos((lr - r_glass) / (r_out - r_glass) * np.pi * 5)
silver = chrome((yy - (ly - r_out)) / (2 * r_out)) * (0.86 + 0.08 * grooves[..., None]) + shine[..., None] * 0.18
post.append((barrel, np.clip(silver, 0, 1)))
# the glass: deep, dark navy, the ring of light round its middle, hotter towards the top left, and its glint
inner = np.clip(r_glass - lr + 0.5, 0, 1)
glass = glass * (1 - 0.7 * inner[..., None]) + np.array([0.01, 0.014, 0.03])[None, None, :] * inner[..., None]
ring_w = 0.055 * R
ring = g(lr - r_light, ring_w * 0.55) * inner
hot_side = np.clip(np.cos(ang + 0.75 * np.pi), 0, 1)
ring_col = KEY[None, None, :] * (1 - hot_side[..., None] * 0.5) + KEY_HOT[None, None, :] * (hot_side[..., None] * 0.5)
ring_col = ring_col * (1 - 0.3 * (1 - hot_side[..., None])) + KEY_DEEP[None, None, :] * 0.3 * (1 - hot_side[..., None])
post.append((np.clip(ring * 1.15, 0, 1), ring_col))
light += blur(col(ring, KEY), 10) * 0.55 + blur(col(ring, KEY_DEEP), 24) * 0.4
light += col(g(lr, r_light * 0.55) * inner * 0.05, KEY)                       # the light, faintly, in the middle
light += col(g(np.hypot(xx - (lx - 0.42 * r_glass), yy - (ly - 0.42 * r_glass)), 0.07 * R) * inner * 0.55, KEY_HOT)
light += col(g(lr - r_glass, 1.2) * 0.35 * (0.3 + 0.7 * hot_side), ICE)        # the glass's own rim

# ---------------------------------------------------------------- the dial and the shutter button, silver, on the top plate
dx0, dwd, dht = cx + DIAL[0] * R, DIAL[1] * R, DIAL[2] * R
ux0, uwd, uht = cx + BUTTON[0] * R, BUTTON[1] * R, BUTTON[2] * R
dial = fill(box_sdf(dx0 - dwd / 2, by0 - dht, dx0 + dwd / 2, by0 + 2, 0.02 * R))
button = fill(box_sdf(ux0 - uwd / 2, by0 - uht, ux0 + uwd / 2, by0 + 2, uht * 0.5))
knurl = 0.9 + 0.1 * (np.cos((xx - dx0) / (0.012 * R) * np.pi) > 0)
tops = np.maximum(dial, button) * (1 - body)
post.append((tops, np.clip(chrome((yy - (by0 - dht)) / dht) * np.where(dial > 0, knurl, 1)[..., None], 0, 1)))
shadow = blur(np.roll(tops, 4, axis=0), 3) * 0.5
glass = glass * (1 - shadow[..., None] * body[..., None])


# ---------------------------------------------------------------- the glints, as Worldly's
def star(x0, y0, core, halo, spikes_h, spikes_v, tint, halo_col, strength):
    out = np.zeros((S, S, 3), np.float32)
    rr = np.hypot(xx - x0, yy - y0)
    out += col(g(rr, core) * 2.2 * strength, WHITE)
    out += col(g(rr, halo) * 0.55 * strength, halo_col)
    out += col(g(rr, halo * 3.4) * 0.12 * strength, halo_col)
    ax, ay = np.abs(xx - x0), np.abs(yy - y0)
    out += col(g(yy - y0, 1.6) * np.exp(-ax / spikes_h) * 0.9 * strength, tint)
    out += col(g(xx - x0, 1.4) * np.exp(-ay / spikes_v) * 0.6 * strength, halo_col)
    return out


k = 0.7071
ix, iy = cx - R * k, cy - R * k
wx, wy = cx + R * k, cy + R * k
light += star(ix, iy, 6, 28, 270, 55, STREAK, ICE, 1.0)
light += col(g(yy - iy, 2.2) * np.exp(-np.abs(xx - ix) / 640) * 0.22, STREAK)   # the anamorphic streak
light += star(wx, wy, 6, 26, 180, 42, WARM, WARM, 0.85)
light += col(g(np.hypot(xx - wx, yy - wy) - 58, 13) * 0.07, HAL)                 # halation round the warm one
light += col(g(np.hypot(xx - wx, yy - wy), 95) * 0.08, WARM)

# bloom: the brightest light spreads a little into the haze
lum = light.max(axis=2)
light += blur(light * np.clip(lum - 0.6, 0, None)[..., None], 18) * 0.6


# ---------------------------------------------------------------- the two layers
def tone(x):
    return 1 - np.exp(-1.3 * x)


grain = rng.normal(0, 1, (S, S)).astype(np.float32)
bg_t = tone(bg) + grain[..., None] * 0.011
fg_p = glass * body_a[..., None] + light                     # premultiplied light over the glass
fg_p = tone(fg_p) + grain[..., None] * 0.008 * inside[..., None]
fg_a = np.clip(body_a + (1 - body_a) * np.clip(tone(light).max(axis=2), 0, 1), 0, 1)
for m, c in post:                                            # the solid light and silver, over the ball
    fg_p = fg_p * (1 - m[..., None]) + c * m[..., None]
    fg_a = fg_a * (1 - m) + m


def chroma(img, amt=0.0022):
    """A touch of colour fringe: red a hair outward, blue a hair inward, from the centre."""
    out = img.copy()
    for ch, s in ((0, 1 + amt), (2, 1 - amt)):
        sx = np.clip(cx + (xx - cx) / s - 0.5, 0, S - 1.001)
        sy = np.clip(cy + (yy - cy) / s - 0.5, 0, S - 1.001)
        x0, y0 = sx.astype(int), sy.astype(int)
        fx, fy = sx - x0, sy - y0
        a = img[..., ch]
        out[..., ch] = (a[y0, x0] * (1 - fx) * (1 - fy) + a[y0, x0 + 1] * fx * (1 - fy)
                        + a[y0 + 1, x0] * (1 - fx) * fy + a[y0 + 1, x0 + 1] * fx * fy)
    return out


fg_p = chroma(fg_p)
comp = bg_t * (1 - fg_a[..., None]) + fg_p


def img(a):
    return Image.fromarray((np.clip(a, 0, 1) * 255 + 0.5).astype(np.uint8))


fg_c = np.where(fg_a[..., None] > 1e-4, fg_p / np.maximum(fg_a[..., None], 1e-4), 0)
fg_img = Image.fromarray((np.clip(np.dstack([np.clip(fg_c, 0, 1), fg_a]), 0, 1) * 255 + 0.5).astype(np.uint8), 'RGBA')
bg_img, comp_img = img(bg_t), img(comp)

# ---------------------------------------------------------------- Android: the adaptive icon's layers
for name, f in {'mdpi': 1, 'hdpi': 1.5, 'xhdpi': 2, 'xxhdpi': 3, 'xxxhdpi': 4}.items():
    n = int(round(108 * f))
    folder = os.path.join(RES, 'mipmap-' + name)
    os.makedirs(folder, exist_ok=True)
    for old in os.listdir(folder):
        if old.startswith('ic_launcher'):
            os.remove(os.path.join(folder, old))
    bg_img.resize((n, n), Image.LANCZOS).save(os.path.join(folder, 'ic_launcher_background.webp'), lossless=True, method=6)  # keeps the grain
    fg_img.resize((n, n), Image.LANCZOS).save(os.path.join(folder, 'ic_launcher_foreground.webp'), quality=94, method=6)

for name in ('ic_launcher', 'ic_launcher_round'):
    with open(os.path.join(RES, 'mipmap-anydpi-v26', name + '.xml'), 'w') as f:
        f.write('''<?xml version="1.0" encoding="utf-8"?>
<!-- Fuji Remote's icon (Nova; drawn by assets/make_icon.py): the crystal ball on deep space with a camera in it, and
     its silhouette for themed icons. -->
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@mipmap/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
''')


# ---------------------------------------------------------------- the themed icon: the ball, the body, the lens, the top
def monochrome():
    u = 108 / S                                   # dp per pixel
    fmt = lambda v: ('%.2f' % v).rstrip('0').rstrip('.')

    def circle(x, y, r):
        x, y, r = x * u, y * u, r * u
        return 'M%s,%sa%s,%s 0,1 1,%s,0a%s,%s 0,1 1,%s,0z' % (fmt(x - r), fmt(y), fmt(r), fmt(r), fmt(2 * r), fmt(r), fmt(r), fmt(-2 * r))

    def rrect(x0, y0, x1, y1, r):
        x0, y0, x1, y1, r = (v * u for v in (x0, y0, x1, y1, r))
        return ('M%s,%sH%sA%s,%s 0 0 1 %s,%sV%sA%s,%s 0 0 1 %s,%sH%sA%s,%s 0 0 1 %s,%sV%sA%s,%s 0 0 1 %s,%sz' % (
            fmt(x0 + r), fmt(y0), fmt(x1 - r), fmt(r), fmt(r), fmt(x1), fmt(y0 + r), fmt(y1 - r), fmt(r), fmt(r),
            fmt(x1 - r), fmt(y1), fmt(x0 + r), fmt(r), fmt(r), fmt(x0), fmt(y1 - r), fmt(y0 + r), fmt(r), fmt(r),
            fmt(x0 + r), fmt(y0)))

    tops = rrect(dx0 - dwd / 2, by0 - dht, dx0 + dwd / 2, by0 + 1, 0.02 * R) + rrect(ux0 - uwd / 2, by0 - uht, ux0 + uwd / 2, by0 + 1, uht * 0.5)
    window = rrect(fx - fwd / 2, fy - fht / 2, fx + fwd / 2, fy + fht / 2, 0.035 * R)
    return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- The themed-icon silhouette (generated by assets/make_icon.py): the ball, the camera's outline, its lens barrel
     and ring of light, its viewfinder, dial and shutter button -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF" android:strokeWidth="1.6"
        android:pathData="{circle(cx, cy, R - 1.0 / u)}" />
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF" android:strokeWidth="1.3"
        android:pathData="{rrect(bx0, by0, bx1, by1, br)}" />
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF" android:strokeWidth="2.4"
        android:pathData="{circle(lx, ly, (r_out + r_glass) / 2)}" />
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF" android:strokeWidth="1.2"
        android:pathData="{circle(lx, ly, r_light)}" />
    <path android:fillColor="#FFFFFFFF" android:pathData="{tops}{window}" />
</vector>
'''


os.makedirs(os.path.join(RES, 'drawable'), exist_ok=True)
with open(os.path.join(RES, 'drawable/ic_launcher_monochrome.xml'), 'w') as f:
    f.write(monochrome())


# ---------------------------------------------------------------- the README's icon
inset = int(round(S * 18 / 108))
m = Image.new('L', (S * 2, S * 2), 0)
ImageDraw.Draw(m).rounded_rectangle((inset * 2, inset * 2, (S - inset) * 2, (S - inset) * 2), radius=int((S - 2 * inset) * 2 * 0.22), fill=255)
docs = Image.new('RGBA', (S, S), (0, 0, 0, 0))
docs.paste(comp_img, (0, 0), m.resize((S, S), Image.LANCZOS))
docs.crop((inset, inset, S - inset, S - inset)).resize((512, 512), Image.LANCZOS).save(os.path.join(ROOT, 'assets/icon.png'), optimize=True)

# ---------------------------------------------------------------- a preview, if asked
if len(sys.argv) > 1:
    P = 512
    c = comp_img.resize((P, P), Image.LANCZOS)
    tiles = []
    for shape in ('circle', 'squircle', 'rounded'):
        m = Image.new('L', (P * 4, P * 4), 0)
        dr = ImageDraw.Draw(m)
        inset4 = int(P * 4 * 18 / 108)
        box = (inset4, inset4, P * 4 - inset4, P * 4 - inset4)
        if shape == 'circle':
            dr.ellipse(box, fill=255)
        elif shape == 'squircle':
            dr.rounded_rectangle(box, radius=int((box[2] - box[0]) * 0.36), fill=255)
        else:
            dr.rounded_rectangle(box, radius=int((box[2] - box[0]) * 0.18), fill=255)
        m = m.resize((P, P), Image.LANCZOS)
        t = Image.new('RGB', (P, P), (236, 236, 238))
        t.paste(c, (0, 0), m)
        tiles.append(t)
    small = [comp_img.crop((inset,) * 2 + (S - inset,) * 2).resize((s, s), Image.LANCZOS) for s in (48, 72, 96, 144)]
    sheet = Image.new('RGB', (P * 3 + 40, P + 200), (236, 236, 238))
    for i, t in enumerate(tiles):
        sheet.paste(t, (i * (P + 20), 0))
    x = 20
    for s in small:
        sheet.paste(s, (x, P + 20))
        x += s.width + 30
    sheet.save(sys.argv[1])
print('ok')
