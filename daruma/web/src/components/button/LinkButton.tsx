import { Link, type LinkProps } from "react-router-dom";
import type { VariantProps } from "class-variance-authority";
import { cn } from "@/lib/mergeClasses";
import { Text } from "../typography/Text";
import { buttonVariants } from "./buttonVariants";

type LinkButtonProps = Omit<LinkProps, "children"> &
  VariantProps<typeof buttonVariants> & {
    children: string;
  };

/** A link that looks like a Button: a way to another screen with a thumb-sized target. */
export function LinkButton({ variant = "outline", block, className, children, ...props }: LinkButtonProps) {
  return (
    <Link className={cn(buttonVariants({ variant, block }), className)} {...props}>
      <Text variant="label">{children}</Text>
    </Link>
  );
}
