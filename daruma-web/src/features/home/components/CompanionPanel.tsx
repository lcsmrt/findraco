import type { HomeResponse } from "@/api/dtos";
import { Companion } from "@/components/companion/Companion";
import { Meter } from "@/components/meter/Meter";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type CompanionPanelProps = {
  home: HomeResponse;
};

/** The companion in its mood with the bars that are always visible, and the ones that show only when they matter. */
export function CompanionPanel({ home }: CompanionPanelProps) {
  const { companion, energia, saude, fadiga, estresse, notice } = home;
  return (
    <Panel>
      <div className="flex justify-center">
        <Companion animal={companion.animal} mood={companion.mood} />
      </div>
      <Text variant="label" as="p" className="text-center">
        {copy.home.mood(copy.home.moods[companion.mood], companion.reason)}
      </Text>
      <Meter
        label={copy.home.energia}
        caption={energia.value == null ? copy.home.bands[energia.band] : copy.home.barValue(energia.value)}
        value={energia.value}
        tone="energy"
      />
      <Text variant="secondary" as="p">
        {energia.reason}
      </Text>
      <Meter label={copy.home.saude} caption={copy.home.barValue(saude.value)} value={saude.value} tone="health" />
      {fadiga && <Meter label={copy.home.fadiga} caption={copy.home.barValue(fadiga.value)} value={fadiga.value} tone="bad" />}
      {estresse && (
        <Meter label={copy.home.estresse} caption={copy.home.barValue(estresse.value)} value={estresse.value} tone="bad" />
      )}
      {notice && (
        <Text variant="label" as="p">
          {notice}
        </Text>
      )}
    </Panel>
  );
}
