import { Link } from "react-router-dom";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { cn } from "@/lib/mergeClasses";

type NavBarProps = {
  tabs: { to: string; label: string }[];
  /** The tab to light up: `activeTab(pathname)`. */
  activeTo: string;
};

/** The tabs, fixed at the bottom of the screen on an opaque night band, clear of the home indicator. */
export function NavBar({ tabs, activeTo }: NavBarProps) {
  return (
    <nav
      aria-label={copy.app.nav.label}
      className="fixed inset-x-0 bottom-0 w-full border-t-2 border-border-on-night bg-background pb-[env(safe-area-inset-bottom)]"
    >
      <ul className="mx-auto flex max-w-md">
        {tabs.map(({ to, label }) => {
          const active = to === activeTo;
          return (
            <li key={to} className="flex flex-1">
              <Link
                to={to}
                aria-current={active ? "page" : undefined}
                className={cn(
                  "flex min-h-12 flex-1 items-center justify-center px-2 text-center focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-ring",
                  active ? "bg-accent text-accent-foreground" : "text-foreground",
                )}
              >
                <Text variant="tab">{label}</Text>
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
