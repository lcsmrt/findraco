import { buttonVariants } from "@/components/button/buttonVariants";
import { cn } from "@/lib/mergeClasses";

type ToggleOption<T extends string> = { value: T; label: string };

type ToggleGroupProps<T extends string> = {
  /** The group's accessible name. */
  label: string;
  options: ToggleOption<T>[];
  value: T;
  onChange: (value: T) => void;
};

/** A row of buttons of which exactly one is pressed: the tabs and the rep filter of Evolução. */
export function ToggleGroup<T extends string>({ label, options, value, onChange }: ToggleGroupProps<T>) {
  return (
    <div role="group" aria-label={label} className="flex gap-2">
      {options.map((option) => (
        <button
          key={option.value}
          type="button"
          aria-pressed={option.value === value}
          onClick={() => onChange(option.value)}
          className={cn(buttonVariants({ variant: "outline" }), "flex-1", option.value === value && "pixel-pressed bg-accent text-accent-foreground")}
        >
          {option.label}
        </button>
      ))}
    </div>
  );
}
