import type { WeekResponse } from "@/api/dtos";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { cn } from "@/lib/mergeClasses";
import { NightMark } from "./NightMark";
import { weekdayDay } from "../utils/nightLabels";

type WeekNightsProps = {
  week: WeekResponse;
  /** The night a tap on a button records, outlined so the player sees which one it is. */
  defaultNight: string;
};

export function WeekNights({ week, defaultNight }: WeekNightsProps) {
  return (
    <section className="flex flex-col gap-3">
      <div className="flex items-baseline justify-between">
        <Heading level={2} variant="title">
          {copy.character.week.title}
        </Heading>
        <Text variant="title" numeric className="text-accent">
          {copy.character.week.progress(week.done, week.goal)}
        </Text>
      </div>
      <ul className="grid grid-cols-7 gap-1">
        {week.nights.map(({ night, state }) => {
          const label = weekdayDay(night);
          return (
            <li
              key={night}
              aria-label={copy.character.week.night(label, copy.character.states[state])}
              className={cn(
                "flex flex-col items-center gap-1 rounded-lg border border-transparent py-2",
                night === defaultNight && "border-accent bg-card",
              )}
            >
              <NightMark state={state} />
              <Text variant="caption" className="text-center">
                {label}
              </Text>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
