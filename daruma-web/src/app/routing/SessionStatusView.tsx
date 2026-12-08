import { Button } from "@/components/button/Button";
import { LoadingState } from "@/components/feedback/LoadingState";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type SessionStatusViewProps = {
  status: "loading" | "unreachable";
  onRetry: () => void;
};

export function SessionStatusView({ status, onRetry }: SessionStatusViewProps) {
  if (status === "loading") {
    return <LoadingState />;
  }
  return (
    <div className="flex flex-col gap-4">
      <Text variant="body" as="p">
        {copy.session.unreachable}
      </Text>
      <Button onClick={onRetry}>{copy.session.retry}</Button>
    </div>
  );
}
