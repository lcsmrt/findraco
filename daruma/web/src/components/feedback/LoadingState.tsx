import { Companion } from "@/components/companion/Companion";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

/** Shown while a screen's data is on its way: the companion, blinking. The player is not known yet, so it is the cat. */
export function LoadingState() {
  return (
    <div role="status" className="flex flex-col items-center gap-3 py-6">
      <div className="animate-blink motion-reduce:animate-none">
        <Companion animal="cat" mood="normal" />
      </div>
      <Text variant="label" as="p" className="text-foreground">
        {copy.app.loading}
      </Text>
    </div>
  );
}
