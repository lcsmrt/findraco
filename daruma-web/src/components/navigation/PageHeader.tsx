import { Link } from "react-router-dom";
import { Icon } from "@/components/icon/Icon";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type PageHeaderProps = {
  title: string;
  /** The screen this one was reached from, when it is not a tab. */
  back?: { to: string; label: string };
};

/** The top of a screen: its title as the page's h1, and the way back when it is a child of another. */
export function PageHeader({ title, back }: PageHeaderProps) {
  return (
    <header className="flex flex-col gap-2">
      {back && (
        <Link to={back.to} className="flex min-h-11 items-center gap-2 self-start text-foreground focus-visible:outline-2 focus-visible:outline-ring">
          <Icon name="arrow-left" />
          <Text variant="label">{copy.app.nav.backTo(back.label)}</Text>
        </Link>
      )}
      <Heading level={1} variant="headline" className="text-accent">
        {title}
      </Heading>
    </header>
  );
}
