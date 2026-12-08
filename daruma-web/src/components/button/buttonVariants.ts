import { cva } from "class-variance-authority";

// Every control is a 44 px touch target: the app is only ever used with a thumb. It stands on a raised foot
// and sinks two --px when pressed; disabled swaps the fill for the sunken one instead of fading it.
export const buttonVariants = cva(
  "pixel-raised not-disabled:active:pixel-pressed inline-flex min-h-11 items-center justify-center px-4 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-ring disabled:bg-surface-sunken disabled:text-ink-muted",
  {
    variants: {
      variant: {
        primary: "bg-action text-action-foreground",
        outline: "bg-surface text-ink",
        danger: "bg-danger text-danger-foreground",
      },
      block: {
        true: "w-full",
        false: "",
      },
    },
    defaultVariants: { variant: "primary", block: false },
  },
);
