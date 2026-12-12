import { Button } from "@/components/button/Button";
import { Notice } from "@/components/feedback/Notice";
import { copy } from "@/copy/pt-BR";

type LoadFailedViewProps = {
  onRetry: () => void;
  /** What the screen says it could not load; a general line when left out. */
  message?: string;
};

/** A screen whose data did not arrive: says so and offers another try. */
export function LoadFailedView({ onRetry, message = copy.app.loadFailed }: LoadFailedViewProps) {
  return (
    <div className="flex flex-col gap-3">
      <Notice tone="error" title={message} />
      <Button variant="outline" onClick={onRetry}>
        {copy.session.retry}
      </Button>
    </div>
  );
}
