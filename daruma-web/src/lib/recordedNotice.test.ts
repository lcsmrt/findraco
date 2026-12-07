import { describe, expect, it } from "vitest";
import type { CheckinResponse, SleepRecordedResponse } from "@/api/dtos";
import { checkinNotice, nightNotice, recordedNoticeOf, recordedNoticeState } from "./recordedNotice";

const NBSP = " ";

function answer(overrides: Partial<SleepRecordedResponse> = {}): SleepRecordedResponse {
  return {
    night: "2026-12-06",
    durationMinutes: 465,
    points: { duration: true, timing: true, regularity: false, total: 2 },
    good: true,
    shortfallMinutes: 15,
    energiaBefore: 83,
    energiaAfter: 81,
    sleepWeek: { weekStart: "2026-11-30", done: 5, target: 5, good: true },
    ...overrides,
  };
}

describe("recordedNotice", () => {
  it("reads back the notice a form left", () => {
    expect(recordedNoticeOf(recordedNoticeState({ title: "Check-in registrado", detail: "mais" }))).toEqual({
      title: "Check-in registrado",
      detail: "mais",
    });
  });

  it("reads nothing from any other router state", () => {
    expect(recordedNoticeOf(null)).toBeNull();
    expect(recordedNoticeOf({ recorded: 3 })).toBeNull();
    expect(recordedNoticeOf({ recorded: { title: 3 } })).toBeNull();
    expect(recordedNoticeOf("registrado")).toBeNull();
  });
});

describe("nightNotice", () => {
  it("writes the points and the week the night counts in", () => {
    expect(nightNotice(answer()).title).toBe("Noite de 06/12 registrada · 2/3 · boa · semana de 30/11: sono 5/5");
    expect(nightNotice(answer({ good: false, points: { duration: true, timing: false, regularity: false, total: 1 } })).title).toBe(
      "Noite de 06/12 registrada · 1/3 · abaixo da meta · semana de 30/11: sono 5/5",
    );
    expect(nightNotice(answer({ sleepWeek: null })).title).toBe("Noite de 06/12 registrada · 2/3 · boa");
  });

  it("writes the Energia line with the shortfall or sono completo", () => {
    expect(nightNotice(answer()).detail).toBe(`Energia 83 → 81 · faltaram 15${NBSP}min`);
    expect(nightNotice(answer({ shortfallMinutes: 95 })).detail).toBe(`Energia 83 → 81 · faltaram 1${NBSP}h 35`);
    expect(nightNotice(answer({ shortfallMinutes: 0, energiaAfter: 83 })).detail).toBe("Energia 83 → 83 · sono completo");
  });

  it("has no second line while Energia is sem dados", () => {
    expect(nightNotice(answer({ energiaBefore: null, energiaAfter: null })).detail).toBeUndefined();
    expect(nightNotice(answer({ energiaBefore: undefined, energiaAfter: undefined })).detail).toBeUndefined();
  });
});

describe("checkinNotice", () => {
  const checkin: CheckinResponse = { day: "2026-12-07", sleepQuality: 5, stress: 3, fatigue: 4, soreness: 2, fadiga: 35, estresse: 33 };

  it("writes Fadiga and Estresse", () => {
    expect(checkinNotice(checkin).title).toBe("Check-in registrado · Fadiga 35 · Estresse 33");
  });

  it("writes what is known when one of them is missing", () => {
    expect(checkinNotice({ ...checkin, estresse: null }).title).toBe("Check-in registrado · Fadiga 35");
    expect(checkinNotice({ ...checkin, fadiga: null, estresse: null }).title).toBe("Check-in registrado");
  });
});
