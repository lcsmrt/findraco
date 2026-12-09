import { problem } from "@/api/services/account.handlers";
import { server } from "@/test/server";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { accountApi } from "../clients/accountApi";
import { problemMessage, problemType } from "./problems";

async function failure(response: () => Response) {
  server.use(http.get("*/api/account/me", response));
  return accountApi.get("/me").catch((error: unknown) => error);
}

describe("problems", () => {
  it("reads the account's problem type and its copy", async () => {
    const error = await failure(() => problem(401, "invalid-credentials"));

    expect(problemType(error)).toBe("invalid-credentials");
    expect(problemMessage(error)).toBe("problems.invalid-credentials");
  });

  it("falls back to the generic copy for anything that is not a known problem", async () => {
    const foreign = await failure(() =>
      HttpResponse.json({ type: "urn:findraco:problem:internal" }, { status: 500 }),
    );
    const unknownSlug = await failure(() => HttpResponse.json({ type: "urn:account:problem:new" }, { status: 400 }));
    const network = await failure(() => HttpResponse.error());

    for (const error of [foreign, unknownSlug, network, new Error("plain")]) {
      expect(problemType(error)).toBeUndefined();
      expect(problemMessage(error)).toBe("problems.network");
    }
  });
});
