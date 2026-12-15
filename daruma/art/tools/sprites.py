#!/usr/bin/env python3
"""Converte os sprites do daruma entre SVG (o que o app serve) e PNG (o que o LibreSprite abre).

Os SVGs em web/public/sprites/ sao pixel art: cada pixel e um <rect> de altura 1 numa
area de 40x40, com pixels vizinhos da mesma cor juntados numa linha so. A conversao e
exata nos dois sentidos: svg -> png -> svg devolve o mesmo arquivo.

  python3 art/tools/sprites.py init [nome...]      SVG -> art/src/*.ase (nao sobrescreve .ase que ja existe)
  python3 art/tools/sprites.py build [nome...]     art/src/*.ase -> web/public/sprites/*.svg
  python3 art/tools/sprites.py svg2png [nome...]   web/public/sprites/*.svg -> art/export/*.png
  python3 art/tools/sprites.py png2svg [nome...]   art/export/*.png -> web/public/sprites/*.svg
  python3 art/tools/sprites.py check               confere que todo SVG sobrevive a ida e volta

Sem nomes, converte todos. Nome e o arquivo sem extensao, ex.: cat-normal.
"""
import re
import shutil
import subprocess
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]  # daruma/
SVG_DIR = ROOT / "web" / "public" / "sprites"
PNG_DIR = ROOT / "art" / "export"
ASE_DIR = ROOT / "art" / "src"
SIZE = 40
GROUP_OPEN = "<g id='sprite' stroke='none'>"
DEFAULT_HEAD = (
    "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 40 40' fill='none' stroke='currentColor' "
    "stroke-width='2.5' stroke-linecap='round' stroke-linejoin='round'><desc>{desc}</desc>"
)
RECT = re.compile(r"<rect x='(\d+)' y='(\d+)' width='(\d+)' height='(\d+)' fill='#([0-9a-fA-F]{6})'/>")


def svg_to_image(svg: str) -> Image.Image:
    if f"viewBox='0 0 {SIZE} {SIZE}'" not in svg:
        raise ValueError(f"viewBox esperado: 0 0 {SIZE} {SIZE}")
    body = svg.split(GROUP_OPEN, 1)[1].rsplit("</g>", 1)[0]
    leftover = RECT.sub("", body).strip()
    if leftover:
        raise ValueError(f"conteudo que nao e <rect> simples: {leftover[:80]}")
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    for x, y, w, h, color in RECT.findall(body):
        rgba = tuple(int(color[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
        for py in range(int(y), int(y) + int(h)):
            for px in range(int(x), int(x) + int(w)):
                img.putpixel((px, py), rgba)
    return img


def image_to_rects(img: Image.Image) -> str:
    if img.size != (SIZE, SIZE):
        raise ValueError(f"o PNG tem {img.size[0]}x{img.size[1]}, precisa ter {SIZE}x{SIZE}")
    img = img.convert("RGBA")
    rects = []
    for y in range(SIZE):
        x = 0
        while x < SIZE:
            r, g, b, a = img.getpixel((x, y))
            if a == 0:
                x += 1
                continue
            if a != 255:
                raise ValueError(f"pixel semitransparente em ({x},{y}): alpha {a}. Use so opaco ou vazio.")
            start = x
            while x < SIZE and img.getpixel((x, y)) == (r, g, b, a):
                x += 1
            rects.append(f"<rect x='{start}' y='{y}' width='{x - start}' height='1' fill='#{r:02x}{g:02x}{b:02x}'/>")
    return "".join(rects)


def head_for(svg_path: Path) -> str:
    """Mantem o cabecalho (e a <desc>, que e o texto alternativo) do SVG que ja existe."""
    if svg_path.exists():
        current = svg_path.read_text()
        if GROUP_OPEN in current:
            return current.split(GROUP_OPEN, 1)[0]
    return DEFAULT_HEAD.format(desc=f"Sprite pixel art de {svg_path.stem}")


def build_svg(head: str, img: Image.Image) -> str:
    return f"{head}{GROUP_OPEN}{image_to_rects(img)}</g></svg>"


def names(args, folder: Path, ext: str):
    return args or sorted(p.stem for p in folder.glob(f"*.{ext}"))


def svg2png(args):
    PNG_DIR.mkdir(parents=True, exist_ok=True)
    for name in names(args, SVG_DIR, "svg"):
        out = PNG_DIR / f"{name}.png"
        svg_to_image((SVG_DIR / f"{name}.svg").read_text()).save(out)
        print(f"  {name}.svg -> {out.relative_to(ROOT)}")


def png2svg(args):
    for name in names(args, PNG_DIR, "png"):
        out = SVG_DIR / f"{name}.svg"
        new = build_svg(head_for(out), Image.open(PNG_DIR / f"{name}.png"))
        status = "sem mudanca" if out.exists() and out.read_text() == new else ("atualizado" if out.exists() else "novo")
        out.write_text(new)
        print(f"  {name}.png -> {out.relative_to(ROOT)} ({status})")


def libresprite(src: Path, dst: Path):
    exe = shutil.which("libresprite")
    if not exe:
        sys.exit("libresprite nao esta no PATH")
    subprocess.run([exe, "-b", str(src), "--save-as", str(dst)], check=True, capture_output=True)
    if not dst.exists():
        sys.exit(f"o LibreSprite nao gerou {dst}")


def init(args):
    """Cria o .ase de cada sprite a partir do SVG atual."""
    ASE_DIR.mkdir(parents=True, exist_ok=True)
    svg2png(args)
    for name in names(args, SVG_DIR, "svg"):
        out = ASE_DIR / f"{name}.ase"
        if out.exists():
            print(f"  {out.relative_to(ROOT)} ja existe, mantido")
            continue
        libresprite(PNG_DIR / f"{name}.png", out)
        print(f"  -> {out.relative_to(ROOT)}")


def build(args):
    """Gera o SVG de cada .ase: .ase -> PNG (LibreSprite) -> SVG."""
    PNG_DIR.mkdir(parents=True, exist_ok=True)
    for name in names(args, ASE_DIR, "ase"):
        png = PNG_DIR / f"{name}.png"
        png.unlink(missing_ok=True)
        libresprite(ASE_DIR / f"{name}.ase", png)
    png2svg(names(args, ASE_DIR, "ase"))


def check(_args):
    failed = 0
    for name in names([], SVG_DIR, "svg"):
        path = SVG_DIR / f"{name}.svg"
        original = path.read_text()
        same = build_svg(head_for(path), svg_to_image(original)) == original
        failed += not same
        print(f"  {'ok  ' if same else 'DIFF'} {name}")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    commands = {"init": init, "build": build, "svg2png": svg2png, "png2svg": png2svg, "check": check}
    if len(sys.argv) < 2 or sys.argv[1] not in commands:
        sys.exit(__doc__)
    commands[sys.argv[1]](sys.argv[2:])
