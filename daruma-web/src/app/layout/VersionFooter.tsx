import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

export function VersionFooter() {
  return (
    <footer className="pt-6 text-center">
      <Text variant="caption" className="text-foreground">{copy.app.version(__APP_VERSION__)}</Text>
    </footer>
  );
}
