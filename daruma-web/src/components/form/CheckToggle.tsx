import { Icon } from "../icon/Icon";

type CheckToggleProps = {
  /** Its accessible name: the square carries no text. */
  label: string;
  checked: boolean;
  onChange: (checked: boolean) => void;
  disabled?: boolean;
};

/** A 44 px square that is raised when off and pressed with a check when on, for a set that is done. */
export function CheckToggle({ label, checked, onChange, disabled }: CheckToggleProps) {
  const look = checked ? "pixel-pressed bg-accent text-accent-foreground" : "pixel-raised bg-surface text-ink";
  return (
    <button
      type="button"
      aria-label={label}
      aria-pressed={checked}
      disabled={disabled}
      onClick={() => onChange(!checked)}
      className={`pixel-border flex size-11 shrink-0 items-center justify-center focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-ring disabled:bg-surface-sunken disabled:text-ink-muted ${look}`}
    >
      {checked && <Icon name="check" size={24} />}
    </button>
  );
}
