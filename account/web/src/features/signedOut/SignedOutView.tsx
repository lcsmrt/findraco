import { AuthCard } from "@/components/authCard/AuthCard";
import { buttonVariants } from "@/components/button/base/buttonVariants";
import { PageShell } from "@/components/pageShell/PageShell";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";

type SignedOutViewProps = {
  /** The app the user signed out from; going back to it starts a new sign-in there. */
  app?: { name: string; homeUri?: string | null };
  signInHref: string;
};

export function SignedOutView({ app, signInHref }: SignedOutViewProps) {
  const { t } = useTranslation();

  return (
    <PageShell>
      <AuthCard title={t("signedOut.title")} description={t("signedOut.description")}>
        <div className="flex flex-col gap-3">
          {app?.homeUri && (
            <a href={app.homeUri} className={buttonVariants({ className: "w-full" })}>
              {t("client.returnTo", { app: app.name })}
            </a>
          )}
          <Link
            to={signInHref}
            className={buttonVariants({ variant: app?.homeUri ? "outline" : "default", className: "w-full" })}
          >
            {t("signedOut.signInAgain")}
          </Link>
        </div>
      </AuthCard>
    </PageShell>
  );
}
