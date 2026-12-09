import type { ClientResponse } from "@/api/dtos";
import { AuthCard } from "@/components/authCard/AuthCard";
import { Button } from "@/components/button/base/Button";
import { PageShell } from "@/components/pageShell/PageShell";
import { Spinner } from "@/components/spinner/base/Spinner";
import { Text } from "@/components/typography/base/Text";
import { useTranslation } from "react-i18next";
import { consentGrant } from "./utils/consentGrant";

type ConsentViewProps = {
  isLoading: boolean;
  /** Absent once loading ends means the app is unknown: the screen offers no way to allow it. */
  client?: ClientResponse;
  clientId: string;
  scope: string;
  state: string;
};

/**
 * Asks the signed-in user to allow or deny a connector. The decision is a real form post (top-level
 * navigation) because the provider answers by redirecting back to the connector.
 */
export function ConsentView({ isLoading, client, clientId, scope, state }: ConsentViewProps) {
  const { t } = useTranslation();
  const { bullets } = consentGrant(scope);

  if (isLoading) {
    return (
      <PageShell>
        <AuthCard title={t("consent.loading")}>
          <Spinner className="mx-auto" />
        </AuthCard>
      </PageShell>
    );
  }

  if (!client) {
    return (
      <PageShell>
        <AuthCard title={t("consent.unknownTitle")} description={t("consent.unknownDescription")} />
      </PageShell>
    );
  }

  return (
    <PageShell>
      <AuthCard
        title={t("consent.title", { name: client.name })}
        description={t("consent.description", { name: client.name })}
      >
        <form method="post" action="/oauth2/authorize" className="flex flex-col gap-5">
          <input type="hidden" name="client_id" value={clientId} />
          <input type="hidden" name="state" value={state} />
          {/* One field per scope: the provider reads each value as a whole scope. */}
          {scope
            .split(/\s+/)
            .filter(Boolean)
            .map((name) => (
              <input key={name} type="hidden" name="scope" value={name} />
            ))}
          <div className="flex flex-col gap-2">
            <Text variant="label">{t("consent.canDo")}</Text>
            <ul className="list-disc pl-5">
              {bullets.map((bullet) => (
                <li key={bullet}>
                  <Text>{t(bullet)}</Text>
                </li>
              ))}
            </ul>
            <Text variant="secondary">{t("consent.redirectsTo", { host: client.redirectHost })}</Text>
          </div>
          <div className="flex gap-3">
            <Button type="submit" name="consent_action" value="deny" variant="outline" className="flex-1">
              {t("consent.deny")}
            </Button>
            <Button type="submit" name="consent_action" value="allow" className="flex-1">
              {t("consent.allow")}
            </Button>
          </div>
        </form>
      </AuthCard>
    </PageShell>
  );
}
