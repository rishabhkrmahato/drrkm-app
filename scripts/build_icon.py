import sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageOps

ADAPTIVE_CANVAS_PX = 432
ADAPTIVE_CORE_PX = 336
ADAPTIVE_SAFE_ZONE_PX = 264
LEGACY_CANVAS_PX = 192
LEGACY_SAFE_ZONE_PX = 136
BLEED_FEATHER_PX = 12
BLEED_BLUR_RADIUS = 8


def has_opaque_edges(icon: Image.Image) -> bool:
    """Return True when edge midpoints and corners are opaque (full-bleed photo/artwork)."""
    w, h = icon.size
    if w == 0 or h == 0:
        return False
    sample_points = (
        (w // 2, 0), (w // 2, h - 1), (0, h // 2), (w - 1, h // 2),
        (0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1),
    )
    return all(icon.getpixel(pt)[3] >= 250 for pt in sample_points)


def build_full_bleed_adaptive(icon: Image.Image) -> Image.Image:
    """Fill the 432x432 adaptive layer without black sidebars or over-cropping."""
    core = ImageOps.fit(
        icon,
        (ADAPTIVE_CORE_PX, ADAPTIVE_CORE_PX),
        method=Image.Resampling.LANCZOS,
        centering=(0.5, 0.5),
    )
    pad = (ADAPTIVE_CANVAS_PX - ADAPTIVE_CORE_PX) // 2
    canvas = Image.new("RGBA", (ADAPTIVE_CANVAS_PX, ADAPTIVE_CANVAS_PX))
    canvas.paste(core, (pad, pad))

    if pad > 0:
        left = core.crop((0, 0, pad, ADAPTIVE_CORE_PX)).transpose(Image.Transpose.FLIP_LEFT_RIGHT)
        right = core.crop(
            (ADAPTIVE_CORE_PX - pad, 0, ADAPTIVE_CORE_PX, ADAPTIVE_CORE_PX)
        ).transpose(Image.Transpose.FLIP_LEFT_RIGHT)
        canvas.paste(left, (0, pad))
        canvas.paste(right, (pad + ADAPTIVE_CORE_PX, pad))

        mid_band = canvas.crop((0, pad, ADAPTIVE_CANVAS_PX, pad + ADAPTIVE_CORE_PX))
        top = mid_band.crop((0, 0, ADAPTIVE_CANVAS_PX, pad)).transpose(Image.Transpose.FLIP_TOP_BOTTOM)
        bottom = mid_band.crop(
            (0, ADAPTIVE_CORE_PX - pad, ADAPTIVE_CANVAS_PX, ADAPTIVE_CORE_PX)
        ).transpose(Image.Transpose.FLIP_TOP_BOTTOM)
        canvas.paste(top, (0, 0))
        canvas.paste(bottom, (0, pad + ADAPTIVE_CORE_PX))

        canvas = canvas.filter(ImageFilter.GaussianBlur(radius=BLEED_BLUR_RADIUS))

        feather_mask = Image.new("L", (ADAPTIVE_CORE_PX, ADAPTIVE_CORE_PX), 255)
        px = feather_mask.load()
        for y in range(ADAPTIVE_CORE_PX):
            dy = min(y, ADAPTIVE_CORE_PX - 1 - y)
            for x in range(ADAPTIVE_CORE_PX):
                d = min(x, ADAPTIVE_CORE_PX - 1 - x, dy)
                if d < BLEED_FEATHER_PX:
                    px[x, y] = int(255 * (d / BLEED_FEATHER_PX))
        canvas.paste(core, (pad, pad), feather_mask)

    return canvas


def build_safe_zone_adaptive(icon: Image.Image) -> Image.Image:
    """Center transparent-background logos within the 66dp (264px) safe zone."""
    contained = ImageOps.contain(icon, (ADAPTIVE_SAFE_ZONE_PX, ADAPTIVE_SAFE_ZONE_PX), Image.Resampling.LANCZOS)
    canvas = Image.new("RGBA", (ADAPTIVE_CANVAS_PX, ADAPTIVE_CANVAS_PX), (0, 0, 0, 0))
    offset = ((ADAPTIVE_CANVAS_PX - contained.width) // 2, (ADAPTIVE_CANVAS_PX - contained.height) // 2)
    canvas.paste(contained, offset, contained)
    return canvas


def build_circle_mask(size: int, scale: int = 4) -> Image.Image:
    """Create a smooth anti-aliased full-bleed circular alpha mask."""
    hi_size = size * scale
    mask = Image.new("L", (hi_size, hi_size), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, hi_size - 1, hi_size - 1), fill=255)
    return mask.resize((size, size), Image.Resampling.LANCZOS)


def main():
    if len(sys.argv) < 2:
        raise SystemExit("Usage: python3 scripts/build_icon.py <favicon.png>")

    src = Path(sys.argv[1])
    icon = Image.open(src).convert("RGBA")
    full_bleed = has_opaque_edges(icon)

    # 1. Adaptive foreground (432x432 = 108dp @ xxxhdpi)
    fg_dir = Path("app/src/main/res/drawable-nodpi")
    fg_dir.mkdir(parents=True, exist_ok=True)
    fg_canvas = build_full_bleed_adaptive(icon) if full_bleed else build_safe_zone_adaptive(icon)
    fg_canvas.save(fg_dir / "ic_launcher_foreground.png")

    # 2. Legacy / Obtainium preview icons (192x192 = 48dp @ xxxhdpi)
    legacy_dir = Path("app/src/main/res/mipmap-xxxhdpi")
    legacy_dir.mkdir(parents=True, exist_ok=True)
    if full_bleed:
        legacy_square = ImageOps.fit(
            icon,
            (LEGACY_CANVAS_PX, LEGACY_CANVAS_PX),
            method=Image.Resampling.LANCZOS,
            centering=(0.5, 0.5),
        )
        legacy_round = legacy_square.copy()
        legacy_round.putalpha(build_circle_mask(LEGACY_CANVAS_PX))
    else:
        contained = ImageOps.contain(icon, (LEGACY_SAFE_ZONE_PX, LEGACY_SAFE_ZONE_PX), Image.Resampling.LANCZOS)
        legacy_square = Image.new("RGBA", (LEGACY_CANVAS_PX, LEGACY_CANVAS_PX), (0, 0, 0, 255))
        offset = ((LEGACY_CANVAS_PX - contained.width) // 2, (LEGACY_CANVAS_PX - contained.height) // 2)
        legacy_square.paste(contained, offset, contained)
        legacy_round = legacy_square.copy()
        legacy_round.putalpha(build_circle_mask(LEGACY_CANVAS_PX))

    legacy_square.save(legacy_dir / "ic_launcher.png")
    legacy_round.save(legacy_dir / "ic_launcher_round.png")

    mode = "full-bleed" if full_bleed else "safe-zone"
    print(f"Adaptive and legacy icons generated successfully ({mode} from {icon.size[0]}x{icon.size[1]}).")


if __name__ == "__main__":
    main()