import { Button } from "@/components/button/Button";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

export function LoadingView() {
  return (
    <Text variant="secondary" as="p" className="text-foreground">
      {copy.app.loading}
    </Text>
  );
}

type LoadFailedViewProps = {
  onRetry: () => void;
};

export function LoadFailedView({ onRetry }: LoadFailedViewProps) {
  return (
    <Panel>
      <div role="alert">
        <Text variant="label" as="p" className="text-destructive">
          {copy.app.loadFailed}
        </Text>
      </div>
      <Button variant="outline" onClick={onRetry}>
        {copy.session.retry}
      </Button>
    </Panel>
  );
}
