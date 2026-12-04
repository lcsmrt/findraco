import { cva } from "class-variance-authority";

/** One scale of roles: a variant names what the text is for, never a screen. */
export const typographyVariants = cva("", {
  variants: {
    variant: {
      display: "text-5xl font-semibold tracking-tight",
      headline: "text-2xl font-semibold",
      title: "text-lg font-semibold",
      label: "text-sm font-medium",
      body: "text-base font-normal",
      secondary: "text-sm font-normal text-muted-foreground",
      caption: "text-xs font-normal text-muted-foreground",
    },
    numeric: {
      true: "tabular-nums",
      false: "",
    },
  },
  defaultVariants: { variant: "body", numeric: false },
});
