import { afterEach, describe, expect, it } from "vitest";
import { signOut } from "./useSessionService";

afterEach(() => {
  document.body.replaceChildren();
});

describe("signOut", () => {
  it("posts the session's CSRF token to Daruma's sign-out as a navigation", () => {
    const submitted: { method: string; action: string; csrf: FormDataEntryValue | null }[] = [];
    document.addEventListener(
      "submit",
      (event) => {
        // jsdom cannot navigate; the form the browser would post is read instead.
        event.preventDefault();
        const form = event.target as HTMLFormElement;
        submitted.push({ method: form.method, action: new URL(form.action).pathname, csrf: new FormData(form).get("_csrf") });
      },
      { once: true },
    );

    signOut("csrf-1");

    expect(submitted).toEqual([{ method: "post", action: "/api/daruma/sign-out", csrf: "csrf-1" }]);
  });
});
