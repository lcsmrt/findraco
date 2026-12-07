import type { TodayResponse } from "@/api/dtos";
import { LinkButton } from "@/components/button/LinkButton";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { PATHS } from "@/app/routing/paths";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";

type TodayPanelProps = {
  today: TodayResponse;
};

export function TodayPanel({ today }: TodayPanelProps) {
  const { night, workouts, pages } = today;
  const checkin = today.checkin != null;
  return (
    <Panel title={copy.home.today.title}>
      <Text variant="body" as="p">
        {night ? copy.home.today.night(dayMonth(night.night), night.points) : copy.home.today.noNight}
      </Text>
      <LinkButton to={PATHS.night}>{copy.home.today.recordNight}</LinkButton>
      <Text variant="body" as="p">
        {checkin ? copy.home.today.checkinDone : copy.home.today.checkinPending}
      </Text>
      {!checkin && <LinkButton to={PATHS.checkin}>{copy.home.today.doCheckin}</LinkButton>}
      <Text variant="body" as="p">
        {copy.home.today.workouts(workouts)}
      </Text>
      <LinkButton to={PATHS.training}>{copy.home.today.training}</LinkButton>
      <Text variant="body" as="p">
        {copy.home.today.pages(pages)}
      </Text>
    </Panel>
  );
}
