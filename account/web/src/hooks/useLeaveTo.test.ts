import { act, renderHook } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { useLeaveTo } from "./useLeaveTo";

describe("useLeaveTo", () => {
  it("stays until told where to go, then names the destination", () => {
    const { result } = renderHook(() => useLeaveTo());
    expect(result.current[0]).toBeUndefined();

    act(() => result.current[1]("/oauth2/authorize?client_id=daruma"));

    expect(result.current[0]).toBe("/oauth2/authorize?client_id=daruma");
  });
});
