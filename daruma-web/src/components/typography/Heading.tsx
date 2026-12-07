import type { ReactNode } from "react";
import type { VariantProps } from "class-variance-authority";
import { cn } from "@/lib/mergeClasses";
import { typographyVariants } from "./typographyVariants";

type HeadingProps = VariantProps<typeof typographyVariants> & {
  /** The tag, taken from the document outline; the variant picks the look. */
  level: 1 | 2 | 3 | 4;
  id?: string;
  className?: string;
  children: ReactNode;
};

const TAGS: Record<HeadingProps["level"], "h1" | "h2" | "h3" | "h4"> = { 1: "h1", 2: "h2", 3: "h3", 4: "h4" };

export function Heading({ level, variant = "headline", numeric, id, className, children }: HeadingProps) {
  const Tag = TAGS[level];
  return (
    <Tag id={id} className={cn(typographyVariants({ variant, numeric }), className)}>
      {children}
    </Tag>
  );
}
