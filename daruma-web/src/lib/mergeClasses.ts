import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";

/**
 * Conditionally combines CSS classes and resolves Tailwind conflicts.
 * @param classes Class values.
 * @returns Combined class string.
 */
export function cn(...classes: ClassValue[]): string {
  return twMerge(clsx(...classes));
}
