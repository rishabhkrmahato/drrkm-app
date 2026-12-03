import sys
from pathlib import Path
from PIL import Image

def main():
    if len(sys.argv) < 2:
        raise SystemExit("Usage: python3 scripts/build_icon.py <favicon.png>")

    src = Path(sys.argv[1])
    icon = Image.open(src).convert("RGBA")

    # 1. Adaptive foreground (432x432 canvas, 268x268 safe-zone icon centered)
    fg_dir = Path("app/src/main/res/drawable-nodpi")
    fg_dir.mkdir(parents=True, exist_ok=True)
    fg_canvas = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
    resized_fg = icon.resize((268, 268), Image.Resampling.LANCZOS)
    fg_canvas.paste(resized_fg, ((432 - 268) // 2, (432 - 268) // 2), resized_fg)
    fg_canvas.save(fg_dir / "ic_launcher_foreground.png")

    # 2. Legacy / Obtainium preview icons (192x192 on AMOLED black)
    legacy_dir = Path("app/src/main/res/mipmap-xxxhdpi")
    legacy_dir.mkdir(parents=True, exist_ok=True)
    legacy_canvas = Image.new("RGBA", (192, 192), (0, 0, 0, 255))
    resized_legacy = icon.resize((136, 136), Image.Resampling.LANCZOS)
    legacy_canvas.paste(resized_legacy, ((192 - 136) // 2, (192 - 136) // 2), resized_legacy)
    legacy_canvas.save(legacy_dir / "ic_launcher.png")
    legacy_canvas.save(legacy_dir / "ic_launcher_round.png")

    print("Adaptive and legacy icons generated successfully.")

if __name__ == "__main__":
    main()