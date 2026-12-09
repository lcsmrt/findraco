import { buttonVariants } from "@/components/button/base/buttonVariants";
import { cn } from "@/lib/mergeClasses";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";

type ReturnLinkProps = {
  /** The app the user came from; without its home, the way back is the account's own page. */
  app?: { name: string; homeUri?: string | null };
  className?: string;
};

/** The way back after the account is done: to the app that sent the user, or to the account page. */
export function ReturnLink({ app, className }: ReturnLinkProps) {
  const { t } = useTranslation();
  const classes = cn(buttonVariants({ variant: "default" }), "w-full", className);

  if (app?.homeUri) {
    return (
      <a href={app.homeUri} className={classes}>
        {t("client.returnTo", { app: app.name })}
      </a>
    );
  }
  return (
    <Link to="/" className={classes}>
      {t("client.goToAccount")}
    </Link>
  );
}
