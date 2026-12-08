/** One rect of an icon: x, y, width, height, in cells of the 8 by 8 grid. */
export type IconRect = readonly [x: number, y: number, width: number, height: number];

export const ICON_GRID = 8;

/**
 * Every icon is drawn as rects on an 8 by 8 grid, like the sprites: each cell becomes a whole number of
 * pixels at the two sizes (16 and 24 px), so the edges stay crisp.
 */
export const ICONS = {
  "chevron-left": [[4, 0, 2, 1], [3, 1, 2, 1], [2, 2, 2, 1], [1, 3, 2, 1], [1, 4, 2, 1], [2, 5, 2, 1], [3, 6, 2, 1], [4, 7, 2, 1]],
  "chevron-right": [[2, 0, 2, 1], [3, 1, 2, 1], [4, 2, 2, 1], [5, 3, 2, 1], [5, 4, 2, 1], [4, 5, 2, 1], [3, 6, 2, 1], [2, 7, 2, 1]],
  "chevron-down": [[0, 2, 2, 1], [6, 2, 2, 1], [1, 3, 2, 1], [5, 3, 2, 1], [2, 4, 4, 1], [3, 5, 2, 1]],
  check: [[6, 2, 2, 1], [5, 3, 2, 1], [0, 4, 2, 1], [4, 4, 2, 1], [1, 5, 4, 1], [2, 6, 2, 1]],
  x: [[0, 0, 2, 1], [6, 0, 2, 1], [1, 1, 2, 1], [5, 1, 2, 1], [2, 2, 2, 1], [4, 2, 2, 1], [3, 3, 2, 2], [2, 5, 2, 1], [4, 5, 2, 1], [1, 6, 2, 1], [5, 6, 2, 1], [0, 7, 2, 1], [6, 7, 2, 1]],
  "arrow-left": [[0, 3, 8, 2], [1, 2, 1, 4], [2, 1, 1, 6]],
} as const satisfies Record<string, readonly IconRect[]>;

export type IconName = keyof typeof ICONS;
