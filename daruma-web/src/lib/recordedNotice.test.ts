import { describe, expect, it } from "vitest";
import { recordedNoticeOf, recordedNoticeState } from "./recordedNotice";

describe("recordedNotice", () => {
  it("reads back the sentence a form left", () => {
    expect(recordedNoticeOf(recordedNoticeState("Check-in registrado"))).toBe("Check-in registrado");
  });

  it("reads nothing from any other router state", () => {
    expect(recordedNoticeOf(null)).toBeNull();
    expect(recordedNoticeOf({ recorded: 3 })).toBeNull();
    expect(recordedNoticeOf("registrado")).toBeNull();
  });
});
