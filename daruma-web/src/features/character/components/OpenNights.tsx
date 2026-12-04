import type { OpenNightResponse } from "@/api/dtos";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { openNightGroups } from "../utils/nightLabels";

type OpenNightsProps = {
  openNights: OpenNightResponse[];
};

export function OpenNights({ openNights }: OpenNightsProps) {
  if (openNights.length === 0) return null;

  return (
    <section className="flex flex-col gap-1 rounded-lg border border-border bg-card p-3">
      <Text variant="label">{copy.character.openNights.title}</Text>
      {openNightGroups(openNights).map(({ nights, deadline }) => (
        <Text key={deadline} variant="secondary" as="p">
          {copy.character.openNights.list(nights, deadline)}
        </Text>
      ))}
    </section>
  );
}
