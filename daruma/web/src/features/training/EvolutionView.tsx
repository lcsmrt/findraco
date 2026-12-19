import { useState } from "react";
import type { TrainingResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { RecordsTab } from "./components/RecordsTab";
import { RepFilter, type RepFilterValue } from "./components/RepFilter";
import { StrengthCard } from "./components/StrengthCard";
import { ToggleGroup } from "./components/ToggleGroup";

type EvolutionTab = "forca" | "records";

type EvolutionViewProps = {
  evolution: TrainingResponse["evolution"];
  recentRecords: TrainingResponse["recentRecords"];
};

/** Evolução: the Força tab (estimated strength per line under a rep filter) and the Recordes tab. */
export function EvolutionView({ evolution, recentRecords }: EvolutionViewProps) {
  const [tab, setTab] = useState<EvolutionTab>("forca");
  const [filter, setFilter] = useState<RepFilterValue>("upToTen");
  const text = copy.evolution;
  return (
    <div className="flex flex-col gap-4">
      <ToggleGroup
        label={text.title}
        options={[
          { value: "forca", label: text.tabs.forca },
          { value: "records", label: text.tabs.records },
        ]}
        value={tab}
        onChange={setTab}
      />
      {evolution.length === 0 ? (
        <Panel>
          <Text variant="body" as="p">
            {text.empty}
          </Text>
        </Panel>
      ) : tab === "forca" ? (
        <>
          <RepFilter value={filter} onChange={setFilter} />
          {evolution.map((line) => (
            <StrengthCard key={`${line.exercise}-${line.machine ?? ""}-${line.gym ?? ""}-${line.unilateral}`} line={line} filter={filter} />
          ))}
        </>
      ) : (
        <RecordsTab evolution={evolution} recentRecords={recentRecords} />
      )}
    </div>
  );
}
