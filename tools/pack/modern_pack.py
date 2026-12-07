"""Build the "Modern" texture-pack template for the 1.20.1 Fabric port.

What the pack ships
  * A full copy of the mod's own textures at their real paths and sizes, so an included
    pack looks exactly like the mod does today (never a broken atlas).
  * `pack.mcmeta` (pack_format 15 = 1.20.1) and a README listing every texture with its
    size, telling the artist to paint over the copy in place.

Why a copy rather than blank files: a 0-byte or fully transparent PNG makes the block or
item render as a missing-texture checker, which is a bad default and hides real mistakes.
A copy also gives the artist the 1.7 art as the starting point, which is what "modern
version of these textures" means.

Usage
  python tools/pack/modern_pack.py                  # refresh the template in-place
  python tools/pack/modern_pack.py --pristine       # reset every PNG back to the mod's art
  python tools/pack/modern_pack.py --out <dir>
"""

import argparse
import shutil
from pathlib import Path

from PIL import Image

PORT = Path(__file__).resolve().parents[2]
TEX = PORT / "src/main/resources/assets/hbm/textures"
DEFAULT_OUT = PORT / "pack-modern-template"

HEADER = """# HBM's NTM New Times - Modern texture pack template

A starting point for repainting **HBM's NTM New Times** (the 1.20.1 Fabric port of
HBM's Nuclear Tech Mod 1.7.10). The pack keeps the `hbm` asset namespace, so it also works
with the upstream Continuum builds.

Every file here is the mod's own texture, at the exact path and size the mod asks for.
Paint over it and the game picks your version up: no code, no model, no JSON changes.

## How to use it

1. Zip the **contents** of this folder (not the folder itself) as
   `HBM-NTM-New-Times-Modern.zip`.
2. Drop the zip into `.minecraft/resourcepacks/`.
3. Move it above the mod in `Options > Resource Packs`.

While you work, the folder can also be used unpacked: point the game at it with a
development client, or zip it when you want to try it.

## Rules that keep it working

- **Keep the path.** `assets/hbm/textures/blocks/machine_press.png` must stay that name.
- **Keep the size.** It is listed per file below. A different size is drawn stretched or
  is rejected outright.
- **Animated textures** (`*.png.mcmeta` beside them, listed at the end) keep their frame
  count; the vertical strip is frames stacked, each one the listed width.
- **Layer maps** (`textures/entity/`, `textures/armor/`) map pixels to body parts.
  Repaint them, never blank them, or the armour turns invisible.

## Licence

HBM's Nuclear Tech Mod is GPL-3.0. A texture pack is a derivative work: publish yours
under GPL-3.0 as well and keep this notice.
"""


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", type=Path, default=DEFAULT_OUT)
    ap.add_argument("--pristine", action="store_true",
                    help="reset every PNG to the mod's copy (discard your painting)")
    args = ap.parse_args()
    out = args.out
    assets = out / "assets/hbm/textures"

    if args.pristine:
        if not assets.exists():
            raise SystemExit(f"nothing to reset: {assets} does not exist")
        n = 0
        for src in TEX.rglob("*"):
            if src.is_file():
                dst = assets / src.relative_to(TEX)
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src, dst)
                n += 1
        print(f"reset {n} files from {TEX}")
        return

    if out.exists():
        shutil.rmtree(out)
    assets.mkdir(parents=True)

    (out / "pack.mcmeta").write_text(
        '{\n  "pack": {\n    "pack_format": 15,\n'
        '    "description": "HBM\'s NTM New Times - Modern (template)"\n  }\n}\n',
        encoding="utf-8")

    plain, layered, animated = [], [], []
    for src in sorted(TEX.rglob("*")):
        if not src.is_file():
            continue
        rel = src.relative_to(TEX)
        dst = assets / rel
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(src, dst)

        if src.suffix != ".png":
            continue
        with Image.open(src) as im:
            size = im.size
        top = rel.parts[0]
        if src.with_name(src.name + ".mcmeta").is_file():
            animated.append((rel, size))
        elif top in ("entity", "armor"):
            layered.append((rel, size))
        else:
            plain.append((rel, size))

    lines = [HEADER, "", f"## Ordinary textures ({len(plain)})", "", "| file | size |", "|---|---|"]
    for rel, size in plain:
        lines.append(f"| `assets/hbm/textures/{rel.as_posix()}` | {size[0]}x{size[1]} |")
    lines += ["", f"## Layer maps: repaint, never blank ({len(layered)})", "",
              "| file | size |", "|---|---|"]
    for rel, size in layered:
        lines.append(f"| `assets/hbm/textures/{rel.as_posix()}` | {size[0]}x{size[1]} |")
    lines += ["", f"## Animated strips ({len(animated)})", "",
              "Each file is N frames stacked vertically; keep the width, and keep the "
              "`.png.mcmeta` frame count.", "", "| file | frame size |", "|---|---|"]
    for rel, size in animated:
        lines.append(f"| `assets/hbm/textures/{rel.as_posix()}` | {size[0]}x{size[1]} |")
    lines.append("")
    (out / "README.md").write_text("\n".join(lines), encoding="utf-8")

    total = len(plain) + len(layered) + len(animated)
    print(f"wrote {out}")
    print(f"  textures: {total} ({len(plain)} plain, {len(layered)} layer maps, {len(animated)} animated)")


if __name__ == "__main__":
    main()
