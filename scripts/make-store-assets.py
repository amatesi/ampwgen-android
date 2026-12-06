"""Generate Google Play Store listing assets for ampwGEN Android."""
import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
OUT_DIR = ROOT / "store-assets"
OUT_DIR.mkdir(parents=True, exist_ok=True)


def load_font(candidates: list[str], size: int) -> ImageFont.FreeTypeFont:
    for path in candidates:
        if Path(path).exists():
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


SANS_BOLD = [
    r"C:\Windows\Fonts\segoeuib.ttf",
    r"C:\Windows\Fonts\arialbd.ttf",
]
SANS_REG = [
    r"C:\Windows\Fonts\segoeui.ttf",
    r"C:\Windows\Fonts\arial.ttf",
]
MONO_BOLD = [
    r"C:\Windows\Fonts\CascadiaMono.ttf",
    r"C:\Windows\Fonts\consolab.ttf",
    r"C:\Windows\Fonts\courbd.ttf",
]


def draw_padlock_icon(size: int = 512) -> Image.Image:
    """Render ampwgen-icon.svg at supersampled resolution for crisp anti-aliasing."""
    scale = 2
    s = size * scale
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    def px(v: float) -> float:
        return v * (s / 128.0)

    # Outer dark circle (#061217, r=61)
    c = px(64)
    r_outer = px(61)
    draw.ellipse((c - r_outer, c - r_outer, c + r_outer, c + r_outer), fill=(6, 18, 23, 255))

    # Ring gradient (#3c5e66 -> #264047 -> #14262b, r=55)
    r_ring = px(55)
    ring_layer = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    ring_px = ring_layer.load()
    y0, y1 = int(c - r_ring), int(c + r_ring)
    for y in range(max(0, y0), min(s, y1 + 1)):
        t = (y - y0) / max(1, (y1 - y0))
        if t < 0.55:
            u = t / 0.55
            col = (
                int(0x3C + (0x26 - 0x3C) * u),
                int(0x5E + (0x40 - 0x5E) * u),
                int(0x66 + (0x47 - 0x66) * u),
                255,
            )
        else:
            u = (t - 0.55) / 0.45
            col = (
                int(0x26 + (0x14 - 0x26) * u),
                int(0x40 + (0x26 - 0x40) * u),
                int(0x47 + (0x2B - 0x47) * u),
                255,
            )
        for x in range(s):
            ring_px[x, y] = col

    ring_mask = Image.new("L", (s, s), 0)
    ImageDraw.Draw(ring_mask).ellipse((c - r_ring, c - r_ring, c + r_ring, c + r_ring), fill=255)
    img.paste(ring_layer, (0, 0), ring_mask)

    # Inner dark circle (#07151b, cx=64, cy=66, r=42)
    cy_inner = px(66)
    r_inner = px(42)
    draw.ellipse((c - r_inner, cy_inner - r_inner, c + r_inner, cy_inner + r_inner), fill=(7, 21, 27, 255))

    # White shackle (arch + vertical legs)
    shackle_w = int(round(px(11)))
    arc_box = (px(43), px(24), px(85), px(66))
    draw.arc(arc_box, start=180, end=360, fill=(255, 255, 255, 255), width=shackle_w)
    half_w = shackle_w / 2.0
    draw.rectangle((px(43) - half_w, px(45), px(43) + half_w, px(60)), fill=(255, 255, 255, 255))
    draw.rectangle((px(85) - half_w, px(45), px(85) + half_w, px(60)), fill=(255, 255, 255, 255))

    # Lock body with 4-band mint-to-teal gradient (x=30..98, y=59..104, rx=7)
    body_layer = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    bdraw = ImageDraw.Draw(body_layer)
    by0, by1 = px(59), px(104)
    bh = by1 - by0
    bands = [
        (0.00, 0.18, (0xE8, 0xFF, 0xF0, 255)),
        (0.18, 0.44, (0x3C, 0xE8, 0x9E, 255)),
        (0.44, 0.72, (0x19, 0xB8, 0xA8, 255)),
        (0.72, 1.00, (0x0D, 0x8F, 0x94, 255)),
    ]
    for f0, f1, col in bands:
        bdraw.rectangle((px(30), by0 + bh * f0, px(98), by0 + bh * f1 + 1), fill=col)

    body_mask = Image.new("L", (s, s), 0)
    ImageDraw.Draw(body_mask).rounded_rectangle((px(30), px(59), px(98), px(104)), radius=px(7), fill=255)
    img.paste(body_layer, (0, 0), body_mask)

    # Three vertical slots (#07151b)
    for sx in (40, 60, 80):
        draw.rounded_rectangle(
            (px(sx), px(72), px(sx + 8), px(90)),
            radius=px(2),
            fill=(7, 21, 27, 255),
        )

    return img.resize((size, size), Image.Resampling.LANCZOS)


def draw_feature_graphic(icon: Image.Image) -> Image.Image:
    """Render 1024x500 Google Play feature graphic matching ampwgen-web's aesthetic."""
    w, h = 1024, 500
    img = Image.new("RGBA", (w, h), (0, 153, 51, 255))
    pixels = img.load()

    # Radial gradient from bottom-right (#d7f0b2) to deep green (#009933)
    cx, cy = float(w), float(h)
    max_r = math.hypot(w, h) * 1.15
    for y in range(h):
        dy = y - cy
        for x in range(w):
            dx = x - cx
            t = min(1.0, math.hypot(dx, dy) / max_r)
            if t <= 0.35:
                u = 0.0
            else:
                u = (t - 0.35) / 0.65
            r = int(0xD7 + (0x00 - 0xD7) * u)
            g = int(0xF0 + (0x99 - 0xF0) * u)
            b = int(0xB2 + (0x33 - 0xB2) * u)
            pixels[x, y] = (r, g, b, 255)

    overlay = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    odraw = ImageDraw.Draw(overlay)

    # Frosted main card
    card_rect = (56, 56, w - 56, h - 56)
    odraw.rounded_rectangle(card_rect, radius=24, fill=(8, 36, 18, 130), outline=(255, 255, 255, 75), width=2)

    # Sample passphrase pill inside card (bottom half)
    pw_rect = (104, 280, w - 104, 376)
    odraw.rounded_rectangle(pw_rect, radius=14, fill=(6, 26, 13, 175), outline=(255, 255, 255, 110), width=2)

    img = Image.alpha_composite(img, overlay)
    draw = ImageDraw.Draw(img)

    # Paste crisp padlock icon on top-left of card
    icon_small = icon.resize((124, 124), Image.Resampling.LANCZOS)
    img.paste(icon_small, (104, 108), icon_small)

    # Brand title + subtitle
    title_font = load_font(SANS_BOLD, 68)
    sub_font = load_font(SANS_REG, 26)
    mono_font = load_font(MONO_BOLD, 34)
    meta_font = load_font(SANS_BOLD, 20)

    draw.text((254, 108), "ampwGEN", font=title_font, fill=(255, 255, 255, 255))
    draw.text(
        (256, 190),
        "Memorable passphrases, generated 100% locally",
        font=sub_font,
        fill=(255, 255, 255, 230),
    )

    # Golden star accent next to ampwGEN
    star_cx, star_cy = 602, 126
    pts = []
    for i in range(10):
        ang = math.radians(-90 + i * 36 + 12)
        rad = 18 if i % 2 == 0 else 8
        pts.append((star_cx + rad * math.cos(ang), star_cy + rad * math.sin(ang)))
    draw.polygon(pts, fill=(255, 213, 0, 255), outline=(255, 255, 255, 255))

    # Sample passphrase centered in output box
    sample_pw = "Correct-Horse-Battery4829!@+"
    bbox = draw.textbbox((0, 0), sample_pw, font=mono_font)
    tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
    draw.text(
        ((w - tw) / 2, 280 + (96 - th) / 2 - 4),
        sample_pw,
        font=mono_font,
        fill=(255, 255, 255, 255),
    )

    # Bottom privacy pill text
    footer_text = "Zero Permissions  ·  7,776-Word List  ·  SecureRandom  ·  Open Source"
    fbbox = draw.textbbox((0, 0), footer_text, font=meta_font)
    fw = fbbox[2] - fbbox[0]
    draw.text(((w - fw) / 2, 396), footer_text, font=meta_font, fill=(255, 247, 153, 255))

    return img.convert("RGB")


if __name__ == "__main__":
    icon_512 = draw_padlock_icon(512)
    icon_path = OUT_DIR / "ampwgen-play-icon-512.png"
    icon_512.save(icon_path, "PNG")

    feature_img = draw_feature_graphic(icon_512)
    feature_path = OUT_DIR / "ampwgen-play-feature-1024x500.png"
    feature_img.save(feature_path, "PNG")

    print(f"Generated {icon_path} ({icon_path.stat().st_size} bytes)")
    print(f"Generated {feature_path} ({feature_path.stat().st_size} bytes)")
