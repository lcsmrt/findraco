import { cva } from "class-variance-authority";

// Every control is a 44 px touch target: the app is only ever used with a thumb.
export const buttonVariants = cva(
  "pixel-border inline-flex min-h-11 items-center justify-center px-4 transition-colors focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-ring disabled:opacity-50",
  {
    variants: {
      variant: {
        primary: "bg-action text-action-foreground",
        outline: "bg-surface text-ink",
        destructive: "bg-danger text-danger-foreground",
      },
      block: {
        true: "w-full",
        false: "",
      },
    },
    defaultVariants: { variant: "primary", block: false },
  },
);
