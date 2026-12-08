"""Draws the Daruma doll on a 32x32 grid and writes daruma-web/public/daruma-icon.svg.

Same style as daruma-habitos/assets/sprites/generate.py: shapes are painted on a grid, outlined in 3b2a2a
and written as rect runs, no paths. The page colour is --pal-night of daruma-web/src/index.css (the value of
--background), also used by the manifest, pwa-assets and the theme-color meta.

Run from the repository root: python3 .specs/features/daruma-ui-review/assets/icon/generate_icon.py
"""
from pathlib import Path

N = 32
OUT = "3b2a2a"
BACKGROUND = "1c1626"
RED, RED_DARK = "d6372b", "a82a22"
CREAM = "f6ead8"
GOLD = "f2c14e"
WHITE = "ffffff"
INK = "2a2030"


def ellipse(cx, cy, rx, ry):
    return {(x, y) for y in range(N) for x in range(N) if ((x + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2 <= 1}


def rect(x0, y0, w, h):
    return {(x, y) for x in range(x0, x0 + w) for y in range(y0, y0 + h)}


def paint(grid, mask, color, outline=False, shade=None, centre=None):
    for x, y in mask:
        grid[y][x] = color
    if shade:
        cx, cy, rx, ry = centre
        for x, y in mask:
            if (x + .5 - cx) / rx * .6 + (y + .5 - cy) / ry * .8 > .7:
                grid[y][x] = shade
    if outline:
        for x, y in mask:
            if any((x + dx, y + dy) not in mask for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                grid[y][x] = OUT


def build():
    grid = [[None] * N for _ in range(N)]
    body = ellipse(16, 18, 12.5, 13)
    paint(grid, body, RED, True, RED_DARK, (16, 18, 12.5, 13))
    # the belly band, where the doll keeps its gold
    paint(grid, rect(11, 23, 10, 4) & body, GOLD)
    for x in (13, 15, 17, 19):
        grid[24][x] = OUT
    # the face
    paint(grid, ellipse(16, 12.5, 8.5, 6.5), CREAM, True)
    # eyebrows, thick and slanted toward the middle
    for x, y in ((9, 8), (10, 8), (11, 8), (12, 9), (13, 9), (19, 9), (20, 9), (21, 8), (22, 8), (23, 8)):
        grid[y][x] = OUT
    # eyes: white with one dark pupil each
    for x0 in (10, 18):
        paint(grid, rect(x0, 11, 4, 3), WHITE, True)
        grid[12][x0 + 1 if x0 == 10 else x0 + 2] = INK
    # moustache and beard
    for x, y in ((11, 16), (12, 16), (13, 17), (14, 17), (15, 17), (16, 17), (17, 17), (18, 17), (19, 16), (20, 16)):
        grid[y][x] = OUT
    return grid


def svg(grid):
    rects = []
    for y, row in enumerate(grid):
        x = 0
        while x < N:
            color = row[x]
            if color is None:
                x += 1
                continue
            end = x
            while end + 1 < N and row[end + 1] == color:
                end += 1
            rects.append(f"<rect x='{x}' y='{y}' width='{end - x + 1}' height='1' fill='#{color}'/>")
            x = end + 1
    return (
        f"<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 {N} {N}' width='512' height='512' shape-rendering='crispEdges'>"
        f"<rect width='{N}' height='{N}' fill='#{BACKGROUND}'/>{''.join(rects)}</svg>\n"
    )


if __name__ == "__main__":
    target = Path(__file__).resolve().parents[5] / "daruma-web" / "public" / "daruma-icon.svg"
    target.write_text(svg(build()), encoding="utf-8")
    print(f"wrote {target}")
