import { Button } from "@/components/button/Button";
import { Notice } from "@/components/feedback/Notice";
import { copy } from "@/copy/pt-BR";

type LoadFailedViewProps = {
  onRetry: () => void;
};

/** A screen whose data did not arrive: says so and offers another try. */
export function LoadFailedView({ onRetry }: LoadFailedViewProps) {
  return (
    <div className="flex flex-col gap-3">
      <Notice tone="error" title={copy.app.loadFailed} />
      <Button variant="outline" onClick={onRetry}>
        {copy.session.retry}
      </Button>
    </div>
  );
}
