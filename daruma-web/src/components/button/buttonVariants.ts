import { cva } from "class-variance-authority";

// Every control is a 44 px touch target: the app is only ever used with a thumb.
export const buttonVariants = cva(
  "inline-flex min-h-11 items-center justify-center rounded-lg px-4 transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring disabled:opacity-50",
  {
    variants: {
      variant: {
        primary: "bg-primary text-primary-foreground",
        outline: "border border-border bg-card text-card-foreground",
        destructive: "bg-destructive text-destructive-foreground",
      },
      block: {
        true: "w-full",
        false: "",
      },
    },
    defaultVariants: { variant: "primary", block: false },
  },
);
