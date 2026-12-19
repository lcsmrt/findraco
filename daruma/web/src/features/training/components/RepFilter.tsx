import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { ToggleGroup } from "./ToggleGroup";

export type RepFilterValue = "upToTen" | "all";

type RepFilterProps = {
  value: RepFilterValue;
  onChange: (value: RepFilterValue) => void;
};

/** Up to 10 reps or every set; every set comes with the warning that the estimate loses precision. */
export function RepFilter({ value, onChange }: RepFilterProps) {
  const text = copy.evolution.filter;
  return (
    <div className="flex flex-col gap-2">
      <ToggleGroup
        label={text.label}
        options={[
          { value: "upToTen", label: text.upToTen },
          { value: "all", label: text.all },
        ]}
        value={value}
        onChange={onChange}
      />
      {value === "all" && (
        <Text variant="secondary" as="p">
          {copy.evolution.warning}
        </Text>
      )}
    </div>
  );
}
