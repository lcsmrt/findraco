import { describe, expect, it } from "vitest";
import { consentGrant } from "./consentGrant";

describe("consentGrant", () => {
  it("lists findraco's own bullets for a findraco grant", () => {
    expect(consentGrant("findraco.mcp")).toEqual({
      product: "findraco",
      bullets: ["consent.readPlans", "consent.writeTransactions"],
    });
  });

  it("lists what the Daruma connector does for a Daruma grant", () => {
    expect(consentGrant("daruma.read daruma.write")).toEqual({
      product: "daruma",
      bullets: ["consent.readCharacter", "consent.recordNights"],
    });
  });

  it("lists only the bullet of the scope that was asked for", () => {
    expect(consentGrant("daruma.read").bullets).toEqual(["consent.readCharacter"]);
  });

  it("keeps findraco's bullets when the request names no known scope", () => {
    expect(consentGrant("")).toEqual({
      product: "findraco",
      bullets: ["consent.readPlans", "consent.writeTransactions"],
    });
  });
});
