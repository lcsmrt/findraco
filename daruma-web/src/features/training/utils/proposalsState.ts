import { z } from "zod";
import type { EquivalenceProposalResponse } from "@/api/dtos";

const proposalSchema = z.object({
  exercise: z.string(),
  fromMachineId: z.number(),
  fromMachine: z.string(),
  fromGym: z.string(),
  loadA: z.number(),
  repsA: z.number(),
  toMachineId: z.number(),
  toMachine: z.string(),
  loadB: z.number(),
  repsB: z.number(),
});

/** What the register screen leaves on the router when it sends the player to Treino: the proposals to confirm. */
export type ProposalsState = { proposals: EquivalenceProposalResponse[] };

/** The proposals a form left for Treino, or none when the screen was opened any other way. */
export function proposalsOf(state: unknown): EquivalenceProposalResponse[] {
  if (typeof state !== "object" || state === null || !("proposals" in state)) return [];
  const parsed = z.array(proposalSchema).safeParse(state.proposals);
  return parsed.success ? parsed.data : [];
}
