import type { ComponentProps } from "react";
import type { VariantProps } from "class-variance-authority";
import { cn } from "@/lib/mergeClasses";
import { Text } from "../typography/Text";
import { buttonVariants } from "./buttonVariants";

type ButtonProps = Omit<ComponentProps<"button">, "children"> &
  VariantProps<typeof buttonVariants> & {
    children: string;
  };

export function Button({ variant, block, className, children, type = "button", ...props }: ButtonProps) {
  return (
    <button type={type} className={cn(buttonVariants({ variant, block }), className)} {...props}>
      <Text variant="label">{children}</Text>
    </button>
  );
}
