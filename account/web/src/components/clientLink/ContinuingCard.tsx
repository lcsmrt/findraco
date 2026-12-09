import { AuthCard } from "@/components/authCard/AuthCard";
import { buttonVariants } from "@/components/button/base/buttonVariants";
import { PageShell } from "@/components/pageShell/PageShell";
import { useTranslation } from "react-i18next";

type ContinuingCardProps = {
  appName?: string;
  /** Where the browser is going now; the link is there for a browser that does not follow by itself. */
  destination: string;
};

/** Signed in: the page the browser shows while it loads the app it is going back to. */
export function ContinuingCard({ appName, destination }: ContinuingCardProps) {
  const { t } = useTranslation();

  return (
    <PageShell>
      <AuthCard
        title={t("signIn.continuingTitle")}
        description={appName ? t("signIn.continuing", { app: appName }) : t("signIn.continuingAnywhere")}
      >
        <a href={destination} className={buttonVariants({ className: "w-full" })}>
          {appName ? t("client.returnTo", { app: appName }) : t("client.goToAccount")}
        </a>
      </AuthCard>
    </PageShell>
  );
}
