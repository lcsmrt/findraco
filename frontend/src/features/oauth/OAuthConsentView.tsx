import type { OAuthClientInfoResponse } from "@/api/dtos";
import { AuthCard } from "@/components/authCard/AuthCard";
import { Button } from "@/components/button/base/Button";
import { Spinner } from "@/components/spinner/base/Spinner";
import { Text } from "@/components/typography/base/Text";
import { useTranslation } from "react-i18next";
import { consentGrant } from "./utils/consentGrant";

type OAuthConsentViewProps = {
  isLoading: boolean;
  /** Absent once loading ends means the app is unknown: the screen offers no way to allow it. */
  client?: OAuthClientInfoResponse;
  clientId: string;
  scope: string;
  state: string;
  csrfToken: string;
};

/**
 * Asks the signed-in user to allow or deny the app. The decision is a real form post (top-level
 * navigation) because the server answers by redirecting back to the app.
 */
export function OAuthConsentView({
  isLoading,
  client,
  clientId,
  scope,
  state,
  csrfToken,
}: OAuthConsentViewProps) {
  const { t } = useTranslation();
  const { product, bullets } = consentGrant(scope);

  if (isLoading) {
    return (
      <AuthCard title={t("oauth.consent.loading")}>
        <Spinner className="mx-auto" />
      </AuthCard>
    );
  }

  if (!client) {
    return (
      <AuthCard
        title={t("oauth.consent.unknownTitle")}
        description={t("oauth.consent.unknownDescription")}
      />
    );
  }

  return (
    <AuthCard
      title={t(product === "daruma" ? "oauth.consent.titleDaruma" : "oauth.consent.title", { name: client.name })}
      description={t(product === "daruma" ? "oauth.consent.descriptionDaruma" : "oauth.consent.description", {
        name: client.name,
      })}
    >
      <form
        method="post"
        action="/oauth2/authorize"
        className="flex flex-col gap-5"
      >
        <input type="hidden" name="client_id" value={clientId} />
        <input type="hidden" name="state" value={state} />
        {/* One field per scope: the authorization server reads each value as a whole scope, so a single
            space-separated value never matches and the consent page comes back instead of the redirect. */}
        {scope
          .split(/\s+/)
          .filter(Boolean)
          .map((name) => (
            <input key={name} type="hidden" name="scope" value={name} />
          ))}
        <input type="hidden" name="_csrf" value={csrfToken} />
        <div className="flex flex-col gap-2">
          <Text variant="label">{t("oauth.consent.canDo")}</Text>
          <ul className="list-disc pl-5">
            {bullets.map((bullet) => (
              <li key={bullet}>
                <Text>{t(bullet)}</Text>
              </li>
            ))}
          </ul>
          <Text variant="secondary">
            {t("oauth.consent.redirectsTo", { host: client.redirectHost })}
          </Text>
        </div>
        <div className="flex gap-3">
          <Button
            type="submit"
            name="consent_action"
            value="deny"
            variant="outline"
            className="flex-1"
          >
            {t("oauth.consent.deny")}
          </Button>
          <Button
            type="submit"
            name="consent_action"
            value="allow"
            className="flex-1"
          >
            {t("oauth.consent.allow")}
          </Button>
        </div>
      </form>
    </AuthCard>
  );
}
