import { describe, expect, it } from "vitest";
import { createUnhandledRequestRecorder } from "./unhandledRequests";

describe("createUnhandledRequestRecorder (STD-04 AC 3)", () => {
  it("passes when no request was recorded", () => {
    const recorder = createUnhandledRequestRecorder();

    expect(() => recorder.assertNone()).not.toThrow();
  });

  it("throws naming the method and URL of every recorded request", () => {
    const recorder = createUnhandledRequestRecorder();

    recorder.record(new Request("http://localhost/api/account/session"));
    recorder.record(new Request("http://localhost/api/account/sign-in", { method: "POST" }));

    expect(() => recorder.assertNone()).toThrow(
      /^Requests without an MSW handler \(add one with server\.use\):\nGET http:\/\/localhost\/api\/account\/session\nPOST http:\/\/localhost\/api\/account\/sign-in$/,
    );
  });

  it("forgets recorded requests on reset", () => {
    const recorder = createUnhandledRequestRecorder();
    recorder.record(new Request("http://localhost/api/account/session"));

    recorder.reset();

    expect(() => recorder.assertNone()).not.toThrow();
  });
});
