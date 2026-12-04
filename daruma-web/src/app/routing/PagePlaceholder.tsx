import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

// Holds the three routes until their screens land; each screen replaces its route's element.
export function PagePlaceholder() {
  return (
    <Text variant="secondary" as="p">
      {copy.pending.soon}
    </Text>
  );
}
