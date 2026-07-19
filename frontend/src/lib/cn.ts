export type ClassValue = string | number | false | null | undefined;

/** Minimal className joiner (drops falsy values). Avoids pulling in clsx/tailwind-merge. */
export function cn(...values: ClassValue[]): string {
  return values.filter(Boolean).join(' ');
}
