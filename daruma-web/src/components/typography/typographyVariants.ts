import { cva } from "class-variance-authority";

/**
 * One scale of roles: a variant names what the text is for, never a screen. Titles and numbers use the
 * pixel font, running text the rounded one.
 */
export const typographyVariants = cva("", {
  variants: {
    variant: {
      display: "font-pixel text-5xl font-normal tracking-tight",
      headline: "font-pixel text-2xl font-bold",
      title: "font-pixel text-lg font-bold",
      label: "text-sm font-bold",
      tab: "font-pixel text-sm font-normal",
      body: "text-base font-normal",
      secondary: "text-sm font-normal text-muted-foreground",
      caption: "text-xs font-normal text-muted-foreground",
    },
    numeric: {
      true: "font-pixel tabular-nums",
      false: "",
    },
  },
  defaultVariants: { variant: "body", numeric: false },
});
