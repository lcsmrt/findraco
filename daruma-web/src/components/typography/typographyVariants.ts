import { cva } from "class-variance-authority";

/**
 * One scale of roles: a variant names what the text is for, never a screen, and the role decides the font
 * (`typeScale.ts`). The size, line height and weight of each `text-<role>` come from the `--text-<role>`
 * tokens in `src/index.css`. Classes are written out so Tailwind finds them.
 */
export const typographyVariants = cva("", {
  variants: {
    variant: {
      display: "font-pixel text-display",
      headline: "font-pixel text-headline",
      title: "font-pixel text-title",
      stat: "font-pixel text-stat tabular-nums",
      option: "text-option tabular-nums",
      body: "text-body",
      label: "text-label",
      secondary: "text-secondary text-muted",
      tab: "text-tab",
      caption: "text-caption text-muted",
    },
    // Digits of one width in whatever font the role has: it never changes the family.
    numeric: {
      true: "tabular-nums",
      false: "",
    },
  },
  defaultVariants: { variant: "body", numeric: false },
});
