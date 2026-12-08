import { Link } from "react-router-dom";
import { Icon } from "@/components/icon/Icon";
import { Text } from "@/components/typography/Text";
import { cn } from "@/lib/mergeClasses";

type ActionRowProps = {
  /** Where the whole row goes. */
  to: string;
  label: string;
  /** What is known about it, in the secondary role. */
  detail?: string;
  /** Done shows a check, to do a chevron. */
  status: "done" | "todo";
  /** A second, smaller way out of the same row, below it. */
  secondaryAction?: { to: string; label: string };
};

/** One thing to do today: the whole row is the link, its state on the right. */
export function ActionRow({ to, label, detail, status, secondaryAction }: ActionRowProps) {
  return (
    <div className="flex flex-col">
      <Link
        to={to}
        className="flex min-h-11 items-center justify-between gap-3 text-ink focus-visible:outline-2 focus-visible:outline-ring"
      >
        <span className="flex flex-col">
          <Text variant="label">{label}</Text>
          {detail && <Text variant="secondary">{detail}</Text>}
        </span>
        <span className={cn(status === "done" ? "text-good" : "text-ink-muted")}>
          <Icon name={status === "done" ? "check" : "chevron-right"} />
        </span>
      </Link>
      {secondaryAction && (
        <Link to={secondaryAction.to} className="flex min-h-11 items-center self-start text-ink underline focus-visible:outline-2 focus-visible:outline-ring">
          <Text variant="secondary">{secondaryAction.label}</Text>
        </Link>
      )}
    </div>
  );
}
