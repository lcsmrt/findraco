/** The product a grant opens: findraco's own connector or Daruma's. */
export type ConsentProduct = "findraco" | "daruma";

export type ConsentBulletKey =
  | "oauth.consent.readPlans"
  | "oauth.consent.writeTransactions"
  | "oauth.consent.readCharacter"
  | "oauth.consent.recordNights";

export type ConsentGrant = {
  product: ConsentProduct;
  bullets: ConsentBulletKey[];
};

const FINDRACO_BULLETS: ConsentBulletKey[] = ["oauth.consent.readPlans", "oauth.consent.writeTransactions"];

const BULLET_BY_SCOPE: Record<string, ConsentBulletKey[]> = {
  "findraco.mcp": FINDRACO_BULLETS,
  "daruma.read": ["oauth.consent.readCharacter"],
  "daruma.write": ["oauth.consent.recordNights"],
};

/**
 * What a grant lets the app do, chosen from the requested scopes. A request with no known scope keeps
 * findraco's own bullets, which is what the page showed before Daruma existed.
 * @param scope The space-separated `scope` of the authorization request.
 */
export function consentGrant(scope: string): ConsentGrant {
  const scopes = scope.split(/\s+/).filter(Boolean);
  const bullets = [...new Set(scopes.flatMap((name) => BULLET_BY_SCOPE[name] ?? []))];
  const product = scopes.some((name) => name.startsWith("daruma.")) ? "daruma" : "findraco";

  return { product, bullets: bullets.length > 0 ? bullets : FINDRACO_BULLETS };
}
