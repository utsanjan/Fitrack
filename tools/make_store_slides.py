"""Play Store slides, feature graphic and README previews for Fitrack, in the app's Material 3 blue palette.

Usage:
    python3 tools/make_store_slides.py RAW_DIR

RAW_DIR holds 1440x3120 phone screenshots (status bar in demo mode: 12:00, full battery):
    workout.png       Workout tab with recent sets        rest.png          rest timer dialog after a set
    graph.png         Graphs tab for one exercise          weight.png        Weight Track cards and BMI
    wchart.png        weight details (chart + history)     chest.png         a body part's chart and history
    dark_graph.png    Graphs tab in the dark theme

Writes docs/playstore/slide-N.png (1080x1920), docs/playstore/feature-graphic.png (1024x500)
and docs/screenshots/slide-N.webp (small copies for the README).
"""
import math
import os
import sys

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FONTS = os.path.join(ROOT, 'app/src/main/res/font')
STORE = os.path.join(ROOT, 'docs/playstore')
README = os.path.join(ROOT, 'docs/screenshots')

# The app's palette (res/values/colors_m3.xml, generated from #1B69C9)
PRIMARY = (0x1B, 0x69, 0xC9)
TITLE = (0x00, 0x1B, 0x3E)              # primary, tone 10
ON_SURFACE_VARIANT = (0x42, 0x47, 0x52)
# One tonal blue per slide, all from the same family as primaryContainer #D7E3FF.
TONES = [(0xD7, 0xE3, 0xFF), (0xE2, 0xE9, 0xFB), (0xCC, 0xDC, 0xFF), (0xDA, 0xE2, 0xF8), (0xD2, 0xDF, 0xFF), (0xE5, 0xEC, 0xFF)]

W, H = 1080, 1920


def font(size, bold):
    return ImageFont.truetype(os.path.join(FONTS, 'google_sans_flex_bold.ttf' if bold else 'google_sans_flex_regular.ttf'), size)


def shade(c, k):
    """Darker (k < 1) or lighter (k > 1, towards white) version of colour c."""
    if k < 1:
        return tuple(round(v * k) for v in c)
    return tuple(round(v + (255 - v) * (k - 1)) for v in c)


def mask_from(draw_fn, size, ss=4):
    m = Image.new('L', (size[0] * ss, size[1] * ss), 0)
    draw_fn(ImageDraw.Draw(m), ss)
    return m.resize(size, Image.LANCZOS)


def blob(img, cx, cy, r, color, lobes=0, depth=0.0, rot=0.0):
    """A Material 3 Expressive style shape: a circle with soft lobes (scallop, flower, clover)."""
    def draw(d, ss):
        pts = []
        for i in range(360):
            t = math.radians(i)
            rr = r * (1 + depth * math.cos(lobes * (t + rot))) if lobes else r
            pts.append(((cx + rr * math.cos(t)) * ss, (cy + rr * math.sin(t)) * ss))
        d.polygon(pts, fill=255)
    m = mask_from(draw, img.size)
    img.paste(Image.new('RGB', img.size, color), (0, 0), m)


def pill(img, cx, cy, w, h, angle, color):
    layer = Image.new('L', (int(w) * 4, int(h) * 4), 0)
    ImageDraw.Draw(layer).rounded_rectangle([0, 0, layer.width - 1, layer.height - 1], radius=layer.height // 2, fill=255)
    layer = layer.rotate(angle, resample=Image.BICUBIC, expand=True)
    layer = layer.resize((layer.width // 4, layer.height // 4), Image.LANCZOS)
    img.paste(Image.new('RGB', layer.size, color), (int(cx - layer.width / 2), int(cy - layer.height / 2)), layer)


def clean(shot):
    """Paints out a stray emulator status icon left of the battery."""
    shot = shot.convert('RGB')
    bg = shot.getpixel((1150, 72))
    ImageDraw.Draw(shot).rectangle([1180, 28, 1296, 118], fill=bg)
    return shot


def rounded(img, radius):
    m = mask_from(lambda d, ss: d.rounded_rectangle([0, 0, img.width * ss - 1, img.height * ss - 1], radius=radius * ss, fill=255), img.size)
    out = Image.new('RGBA', img.size, (0, 0, 0, 0))
    out.paste(img, (0, 0), m)
    return out


def phone(shot, screen_w):
    """A current Pixel-style phone: thin dark bezel, rounded corners, hole-punch camera."""
    shot = clean(shot)
    screen_h = round(screen_w * shot.height / shot.width)
    shot = shot.resize((screen_w, screen_h), Image.LANCZOS)
    bezel = round(screen_w * 0.028)
    fw, fh = screen_w + 2 * bezel, screen_h + 2 * bezel
    r_out = round(screen_w * 0.12)
    body = Image.new('RGBA', (fw + 8, fh), (0, 0, 0, 0))
    rim = rounded(Image.new('RGB', (fw, fh), (0x45, 0x47, 0x4F)), r_out)
    # buttons on the right edge
    bd = ImageDraw.Draw(body)
    bd.rounded_rectangle([fw - 4, fh * 0.20, fw + 6, fh * 0.27], radius=4, fill=(0x3A, 0x3C, 0x44))
    bd.rounded_rectangle([fw - 4, fh * 0.31, fw + 6, fh * 0.34], radius=4, fill=(0x3A, 0x3C, 0x44))
    body.paste(rim, (0, 0), rim)
    inner = rounded(Image.new('RGB', (fw - 6, fh - 6), (0x1B, 0x1C, 0x20)), r_out - 3)
    body.paste(inner, (3, 3), inner)
    scr = rounded(shot, r_out - bezel)
    body.paste(scr, (bezel, bezel), scr)
    cam_r = screen_w * 0.018
    cx, cy = bezel + screen_w / 2, bezel + screen_w * 0.045
    ImageDraw.Draw(body).ellipse([cx - cam_r, cy - cam_r, cx + cam_r, cy + cam_r], fill=(0x0B, 0x0C, 0x10))
    return body


def drop(img, sprite, x, y, blur=34, alpha=0.28, dy=26):
    """Pastes sprite with a soft Material-style shadow."""
    a = sprite.split()[3].point(lambda v: int(v * alpha))
    sh = Image.new('RGBA', sprite.size, TITLE + (0,))
    sh.putalpha(a)
    layer = Image.new('RGBA', img.size, (0, 0, 0, 0))
    layer.paste(sh, (int(x), int(y + dy)), sh)
    layer = layer.filter(ImageFilter.GaussianBlur(blur))
    img.paste(layer, (0, 0), layer)
    img.paste(sprite, (int(x), int(y)), sprite)


def text(img, title, subtitle, x=90, y=130, title_size=84, width=W - 180):
    d = ImageDraw.Draw(img)
    tf, sf = font(title_size, True), font(42, False)
    for line in wrap(d, title, tf, width):
        d.text((x, y), line, font=tf, fill=TITLE)
        y += round(title_size * 1.12)
    y += 22
    for line in wrap(d, subtitle, sf, width):
        d.text((x, y), line, font=sf, fill=ON_SURFACE_VARIANT)
        y += 56
    return y


def wrap(d, s, f, width):
    """Greedy wrap; when that gives two lines, re-break them evenly, preferring a break after punctuation."""
    out, line = [], ''
    for word in s.split(' '):
        trial = (line + ' ' + word).strip()
        if d.textlength(trial, font=f) <= width or not line:
            line = trial
        else:
            out.append(line)
            line = word
    out.append(line)
    if len(out) != 2:
        return out
    words = s.split(' ')
    splits = []
    for i in range(1, len(words)):
        a, b = ' '.join(words[:i]), ' '.join(words[i:])
        wa, wb = d.textlength(a, font=f), d.textlength(b, font=f)
        if max(wa, wb) <= width:
            splits.append((not a.endswith(('.', ',')), max(wa, wb), [a, b]))
    return min(splits)[2] if splits else out


def slide(n, title, subtitle, draw_visual):
    bg = TONES[(n - 1) % len(TONES)]
    img = Image.new('RGB', (W, H), bg)
    draw_visual(img, bg)
    text(img, title, subtitle)
    return img


def save(img, n):
    img.save(os.path.join(STORE, f'slide-{n}.png'), optimize=True)
    img.resize((540, 960), Image.LANCZOS).save(os.path.join(README, f'slide-{n}.webp'), 'WEBP', quality=88, method=6)


def phone_slide(shot, lobes, depth, rot, extra=None):
    def visual(img, bg):
        blob(img, W / 2, 1250, 470, shade(bg, 0.93), lobes, depth, rot)
        if extra:
            extra(img, bg)
        ph = phone(shot, 560)
        drop(img, ph, (W - ph.width) / 2, H - ph.height - 70)
    return visual


def two_phones(back, front, lobes, depth, rot):
    def visual(img, bg):
        blob(img, W / 2, 1250, 480, shade(bg, 0.93), lobes, depth, rot)
        a, b = phone(back, 470), phone(front, 470)
        drop(img, a, 60, H - a.height - 150)
        drop(img, b, W - b.width - 60, H - b.height - 40)
    return visual


def main(raw):
    os.makedirs(STORE, exist_ok=True)
    os.makedirs(README, exist_ok=True)
    names = ('workout', 'rest', 'graph', 'weight', 'wchart', 'chest', 'dark_graph')
    shots = {k: Image.open(os.path.join(raw, k + '.png')) for k in names}

    save(slide(1, 'Log a set in seconds', 'Pick an exercise, enter reps and weight, tap Add.',
               phone_slide(shots['workout'], 9, 0.07, 0.2,
                           extra=lambda img, bg: pill(img, 900, 700, 280, 110, -35, shade(bg, 0.88)))), 1)
    save(slide(2, 'Rest timer, built in', 'It starts after every set and tells you when to go again.',
               phone_slide(shots['rest'], 12, 0.045, 0.0)), 2)
    save(slide(3, 'Watch your lifts go up', 'A graph for every exercise, over any time range.',
               phone_slide(shots['graph'], 4, 0.14, 0.4,
                           extra=lambda img, bg: pill(img, 880, 900, 300, 120, 40, shade(bg, 0.88)))), 3)
    save(slide(4, 'More than the scale', 'Weight, body fat, muscle and water, with BMI and FFMI.',
               two_phones(shots['weight'], shots['wchart'], 8, 0.08, 0.1)), 4)
    save(slide(5, 'Measure your progress', 'Chest, waist, arms and more, each with its own chart.',
               phone_slide(shots['chest'], 6, 0.10, 0.0,
                           extra=lambda img, bg: blob(img, 170, 920, 85, shade(bg, 0.88), 0, 0))), 5)
    save(slide(6, 'Light or dark. Always offline.', 'No ads, no account, nothing to sign in to.',
               two_phones(shots['graph'], shots['dark_graph'], 9, 0.07, 0.3)), 6)

    # Feature graphic, 1024x500: icon, name and tagline on the left, a phone rising from the bottom on the right.
    fg = Image.new('RGB', (1024, 500), TONES[0])
    blob(fg, 790, 260, 250, shade(TONES[0], 0.92), 9, 0.07, 0.2)
    blob(fg, 90, 470, 70, shade(TONES[0], 0.88), 4, 0.12, 0.4)
    ph = phone(shots['graph'], 300)
    drop(fg, ph, 790 - ph.width // 2, 70, blur=18, dy=14)
    icon = Image.open(os.path.join(ROOT, 'docs/icon.png')).convert('RGBA').resize((96, 96), Image.LANCZOS)
    fg.paste(icon, (70, 120), icon)
    d = ImageDraw.Draw(fg)
    d.text((70, 236), 'Fitrack', font=font(80, True), fill=TITLE)
    d.text((72, 336), 'Log your workouts.', font=font(34, False), fill=ON_SURFACE_VARIANT)
    d.text((72, 380), 'Track your progress.', font=font(34, False), fill=ON_SURFACE_VARIANT)
    fg.save(os.path.join(STORE, 'feature-graphic.png'), optimize=True)


if __name__ == '__main__':
    main(sys.argv[1])
