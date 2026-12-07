import { LinkButton } from "@/components/button/LinkButton";
import { Text } from "@/components/typography/Text";

type EmptyStateProps = {
  message: string;
  /** The next step, when there is one. */
  action?: { to: string; label: string };
};

/** A place with nothing in it yet: says so, and points at the way to fill it. */
export function EmptyState({ message, action }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-start gap-3">
      <Text variant="secondary" as="p">
        {message}
      </Text>
      {action && <LinkButton to={action.to}>{action.label}</LinkButton>}
    </div>
  );
}
