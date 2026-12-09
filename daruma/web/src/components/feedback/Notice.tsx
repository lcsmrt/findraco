import { Icon } from "@/components/icon/Icon";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { cn } from "@/lib/mergeClasses";

type NoticeProps = {
  /** A success is announced politely; an error interrupts. */
  tone: "success" | "error";
  title: string;
  detail?: string;
};

const TONES = {
  success: { panel: "success", icon: "check", role: "status", color: "text-good" },
  error: { panel: "danger", icon: "x", role: "alert", color: "text-danger" },
} as const;

/** What just happened, in a panel: a check on success, an x on a failure. */
export function Notice({ tone, title, detail }: NoticeProps) {
  const { panel, icon, role, color } = TONES[tone];
  return (
    <Panel tone={panel}>
      <div role={role} className="flex items-start gap-3">
        <span className={cn("flex h-5 items-center", color)}>
          <Icon name={icon} />
        </span>
        <div className="flex flex-col gap-1">
          <Text variant="label" as="p">
            {title}
          </Text>
          {detail && (
            <Text variant="secondary" as="p">
              {detail}
            </Text>
          )}
        </div>
      </div>
    </Panel>
  );
}
