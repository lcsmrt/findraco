import { LinkButton } from "@/components/button/LinkButton";
import { Heading } from "@/components/typography/Heading";
import { PATHS } from "@/app/routing/paths";
import { copy } from "@/copy/pt-BR";
import { dayMonth, shiftDays } from "@/lib/dates";

type WeekNavProps = {
  /** The Monday of the week on screen. */
  start: string;
};

export function WeekNav({ start }: WeekNavProps) {
  return (
    <div className="flex items-center justify-between gap-2">
      <LinkButton to={{ pathname: PATHS.week, search: `?start=${shiftDays(start, -7)}` }} aria-label={copy.week.previous}>
        {"<"}
      </LinkButton>
      <Heading level={2} variant="headline">
        {copy.week.range(dayMonth(start), dayMonth(shiftDays(start, 6)))}
      </Heading>
      <LinkButton to={{ pathname: PATHS.week, search: `?start=${shiftDays(start, 7)}` }} aria-label={copy.week.next}>
        {">"}
      </LinkButton>
    </div>
  );
}
