import { Link } from "react-router-dom";
import { buttonVariants } from "@/components/button/buttonVariants";
import { Icon } from "@/components/icon/Icon";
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
      <Link
        to={{ pathname: PATHS.week, search: `?start=${shiftDays(start, -7)}` }}
        aria-label={copy.week.previous}
        className={buttonVariants({ variant: "outline" })}
      >
        <Icon name="chevron-left" size={24} />
      </Link>
      <Heading level={2} variant="secondary">
        {copy.week.range(dayMonth(start), dayMonth(shiftDays(start, 6)))}
      </Heading>
      <Link
        to={{ pathname: PATHS.week, search: `?start=${shiftDays(start, 7)}` }}
        aria-label={copy.week.next}
        className={buttonVariants({ variant: "outline" })}
      >
        <Icon name="chevron-right" size={24} />
      </Link>
    </div>
  );
}
