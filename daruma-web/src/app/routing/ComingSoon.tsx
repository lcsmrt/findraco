import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

/** Holds the place of a screen that has not been built yet. */
export function ComingSoon() {
  return (
    <Panel>
      <Text variant="secondary" as="p">
        {copy.app.comingSoon}
      </Text>
    </Panel>
  );
}
