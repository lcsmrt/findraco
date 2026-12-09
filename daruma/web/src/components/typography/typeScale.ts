export const ROLES = [
  "display",
  "headline",
  "title",
  "stat",
  "option",
  "body",
  "label",
  "secondary",
  "tab",
  "caption",
] as const;

export type Role = (typeof ROLES)[number];

export type RoleSpec = {
  family: "pixel" | "nunito";
  /** px */
  size: number;
  /** px */
  leading: number;
  weight: number;
  /** Digits share one width, so a column of numbers lines up. */
  tabular: boolean;
};

/**
 * The type scale as data: the role decides the font. Pixelify Sans is crisp only at 24 px and up and has
 * a single weight (400), so it carries the display, headline, title and stat roles; every smaller role is
 * Nunito. `src/index.css` declares the same size, line height and weight as `--text-<role>` tokens, and
 * `typeScale.test.ts` keeps the two in step.
 */
export const TYPE_SCALE: Record<Role, RoleSpec> = {
  display: { family: "pixel", size: 48, leading: 48, weight: 400, tabular: false },
  headline: { family: "pixel", size: 32, leading: 36, weight: 400, tabular: false },
  title: { family: "pixel", size: 24, leading: 28, weight: 400, tabular: false },
  stat: { family: "pixel", size: 24, leading: 24, weight: 400, tabular: true },
  option: { family: "nunito", size: 18, leading: 24, weight: 800, tabular: true },
  body: { family: "nunito", size: 16, leading: 24, weight: 400, tabular: false },
  label: { family: "nunito", size: 15, leading: 20, weight: 700, tabular: false },
  secondary: { family: "nunito", size: 14, leading: 20, weight: 400, tabular: false },
  tab: { family: "nunito", size: 13, leading: 16, weight: 700, tabular: false },
  caption: { family: "nunito", size: 12, leading: 16, weight: 400, tabular: false },
};
