import type { ElementType, ReactNode } from "react";
import type { VariantProps } from "class-variance-authority";
import { cn } from "@/lib/mergeClasses";
import { typographyVariants } from "./typographyVariants";

type TextProps = VariantProps<typeof typographyVariants> & {
  as?: ElementType;
  className?: string;
  children: ReactNode;
};

// The tag defaults to span: a paragraph default would break text inside buttons and labels.
export function Text({ as: Tag = "span", variant, numeric, className, children }: TextProps) {
  return <Tag className={cn(typographyVariants({ variant, numeric }), className)}>{children}</Tag>;
}
