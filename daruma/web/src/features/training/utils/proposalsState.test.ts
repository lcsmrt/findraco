import { describe, expect, it } from "vitest";
import { proposalsOf } from "./proposalsState";

const proposal = {
  exercise: "Cadeira extensora",
  fromMachineId: 1,
  fromMachine: "Cadeira extensora",
  fromGym: "Bernal Espaço Fitness",
  loadA: 20,
  repsA: 10,
  toMachineId: 2,
  toMachine: "Extensora Bulk",
  loadB: 15,
  repsB: 10,
};

describe("proposalsOf", () => {
  it("reads the proposals a form left on the router", () => {
    expect(proposalsOf({ proposals: [proposal] })).toEqual([proposal]);
  });

  it("reads nothing from a screen opened any other way", () => {
    expect(proposalsOf(null)).toEqual([]);
    expect(proposalsOf({ recorded: { title: "x" } })).toEqual([]);
    expect(proposalsOf({ proposals: "none" })).toEqual([]);
    expect(proposalsOf({ proposals: [{ exercise: "x" }] })).toEqual([]);
  });
});
