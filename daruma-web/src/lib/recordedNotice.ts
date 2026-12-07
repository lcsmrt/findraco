/** What a form leaves on the router when it sends the player back to Início: the sentence to show. */
export type RecordedNoticeState = { recorded: string };

export function recordedNoticeState(recorded: string): RecordedNoticeState {
  return { recorded };
}

/** The sentence a form left for Início, or null when the screen was opened any other way. */
export function recordedNoticeOf(state: unknown): string | null {
  if (typeof state !== "object" || state === null || !("recorded" in state)) return null;
  return typeof state.recorded === "string" ? state.recorded : null;
}
