import { describe, expect, it } from "vitest";
import { consentGrant } from "./consentGrant";

describe("consentGrant", () => {
  it("lists findraco's own bullets for a findraco grant (DARUMA-04 AC 9)", () => {
    expect(consentGrant("findraco.mcp")).toEqual({
      product: "findraco",
      bullets: ["oauth.consent.readPlans", "oauth.consent.writeTransactions"],
    });
  });

  it("lists what the Daruma connector does for a Daruma grant (DARUMA-04 AC 1)", () => {
    expect(consentGrant("daruma.read daruma.write")).toEqual({
      product: "daruma",
      bullets: ["oauth.consent.readCharacter", "oauth.consent.recordNights"],
    });
  });

  it("lists only the bullet of the scope that was asked for (DARUMA-04 AC 1)", () => {
    expect(consentGrant("daruma.read").bullets).toEqual(["oauth.consent.readCharacter"]);
  });

  it("keeps findraco's bullets when the request names no known scope (DARUMA-04 AC 9)", () => {
    expect(consentGrant("")).toEqual({
      product: "findraco",
      bullets: ["oauth.consent.readPlans", "oauth.consent.writeTransactions"],
    });
  });
});
