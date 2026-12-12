import { Button } from "@/components/button/Button";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type DialogBoxProps = {
  /** What the Daruma says. */
  message: string;
  onClose: () => void;
};

/** The Daruma's reply, in a box the player closes. */
export function DialogBox({ message, onClose }: DialogBoxProps) {
  return (
    <Panel>
      <div role="status" className="flex items-center justify-between gap-3">
        <Text variant="body">{message}</Text>
        <Button variant="outline" onClick={onClose}>
          {copy.week.move.close}
        </Button>
      </div>
    </Panel>
  );
}
