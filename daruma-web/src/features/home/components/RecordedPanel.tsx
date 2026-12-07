import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";

type RecordedPanelProps = {
  message: string;
};

/** The confirmation of the record that sent the player back to Início. */
export function RecordedPanel({ message }: RecordedPanelProps) {
  return (
    <Panel>
      <div role="status">
        <Text variant="label" as="p">
          {message}
        </Text>
      </div>
    </Panel>
  );
}
