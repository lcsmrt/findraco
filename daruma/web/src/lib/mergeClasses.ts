import { clsx, type ClassValue } from "clsx";
import { extendTailwindMerge } from "tailwind-merge";
import { ROLES } from "@/components/typography/typeScale";

// The type roles are font sizes (`text-title`): without this, `text-secondary text-muted` would read as two
// colours and the merge would drop the size.
const twMerge = extendTailwindMerge({
  extend: { classGroups: { "font-size": [{ text: [...ROLES] }] } },
});

/**
 * Conditionally combines CSS classes and resolves Tailwind conflicts.
 * @param classes Class values.
 * @returns Combined class string.
 */
export function cn(...classes: ClassValue[]): string {
  return twMerge(clsx(...classes));
}
