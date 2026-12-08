import type { ReactNode } from "react";
import type { TierFields } from "@/api/dtos";
import { Meter } from "@/components/meter/Meter";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { formatChange } from "@/lib/numbers";

type AttributeCardProps = {
  title: string;
  /** What the card says about the attribute: its value is the hero number, written large, between the words. */
  summary: { before?: string; hero?: string; after?: string };
  attribute?: TierFields;
  children?: ReactNode;
};

/** One attribute of the Ficha: its value, tier, progress to the next tier and the 30-day change. */
export function AttributeCard({ title, summary, attribute, children }: AttributeCardProps) {
  const tier = attribute?.tier;
  return (
    <Panel title={title}>
      <Text as="p" variant="body">
        {summary.before}
        {summary.hero && <Text variant="stat">{summary.hero}</Text>}
        {summary.after}
      </Text>
      {attribute && (
        <>
          <Meter
            label={tier ? copy.sheet.tier(tier, attribute.nextTier ?? null) : copy.sheet.noTier}
            caption={attribute.progressPercent == null ? "" : `${Math.round(attribute.progressPercent)}%`}
            value={attribute.progressPercent}
            tone="habit"
          />
          {attribute.change30d != null && (
            <Text variant="secondary">{copy.sheet.change30d(formatChange(attribute.change30d))}</Text>
          )}
        </>
      )}
      {children}
    </Panel>
  );
}
