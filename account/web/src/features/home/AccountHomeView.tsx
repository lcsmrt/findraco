import type { User } from "@/api/dtos";
import { AuthCard } from "@/components/authCard/AuthCard";
import { Button } from "@/components/button/base/Button";
import { buttonVariants } from "@/components/button/base/buttonVariants";
import { PageShell } from "@/components/pageShell/PageShell";
import { Spinner } from "@/components/spinner/base/Spinner";
import { Text } from "@/components/typography/base/Text";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";

type AccountHomeViewProps = {
  /** Undefined while the session loads. */
  user?: User;
  changePasswordHref: string;
  isSigningOut: boolean;
  onSignOut: () => void;
};

/** The account page: who is signed in, the password, and signing out of everything on this device. */
export function AccountHomeView({ user, changePasswordHref, isSigningOut, onSignOut }: AccountHomeViewProps) {
  const { t } = useTranslation();

  return (
    <PageShell>
      <AuthCard title={t("account.home.title")}>
        {user ? (
          <div className="flex flex-col gap-5">
            <div className="flex flex-col items-center gap-1 text-center">
              <Text variant="title">{user.name}</Text>
              <Text variant="secondary">{t("account.home.signedInAs", { email: user.email })}</Text>
            </div>
            <div className="flex flex-col gap-3">
              <Link to={changePasswordHref} className={buttonVariants({ variant: "outline", className: "w-full" })}>
                {t("account.home.changePassword")}
              </Link>
              <Button type="button" className="w-full" isLoading={isSigningOut} onClick={onSignOut}>
                {t("account.home.signOut")}
              </Button>
            </div>
          </div>
        ) : (
          <Spinner className="mx-auto" />
        )}
      </AuthCard>
    </PageShell>
  );
}
