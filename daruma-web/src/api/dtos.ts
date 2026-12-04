// Hand-written from backend/daruma-openapi.json: the document carries no required-field or problem
// schemas, so what the API always sends is stated here. Enum values are the API's uppercase ones.

export type NightResult = "FIZ" | "FALHEI" | "FOLGA" | "REMOVIDA";

/** What the screen can record: a folga is removed through Claude only. */
export type RecordableResult = Exclude<NightResult, "REMOVIDA">;

export type NightState = "FIZ" | "FALHEI" | "FOLGA" | "PAUSA" | "SEM_REGISTRO";

export type LoginRequest = {
  body: { email: string; password: string };
};

export type AuthenticationResponse = {
  token: string;
};

export type FocusResponse = {
  habit: string;
  area: string;
};

export type AreaResponse = {
  area: string;
  label: string;
  /** False for an area that shows no points yet (Finanças in v0). */
  scored: boolean;
};

export type WeekNightResponse = {
  /** ISO date of the night, `yyyy-MM-dd`. */
  night: string;
  state: NightState;
};

export type WeekResponse = {
  start: string;
  nights: WeekNightResponse[];
  done: number;
  goal: number;
};

export type OpenNightResponse = {
  night: string;
  /** ISO date-time with offset: the instant the night's week closes. */
  deadline: string;
};

export type CharacterResponse = {
  rulesVersion: number;
  level: number;
  xp: number;
  xpIntoLevel: number;
  xpForNextLevel: number;
  hp: number;
  focus: FocusResponse;
  areas: AreaResponse[];
  week: WeekResponse;
  openNights: OpenNightResponse[];
  /** The night a bare record would hit. */
  defaultNight: string;
  /** What the default night already says; absent when it has no fact. */
  defaultNightResult?: NightResult | null;
};

export type RecordNightRequest = {
  body: {
    night?: string;
    result: RecordableResult;
    idempotencyKey?: string;
  };
};

export type RecordNightResponse = {
  night: string;
  result: NightResult;
  xpGained: number;
  character: CharacterResponse;
};

export type DeleteDataRequest = {
  body: { confirmation: string };
};

export type NightSource = "MCP" | "PWA";

export type ExportFactResponse = {
  night: string;
  result: NightResult;
  recordedAt: string;
  timeZone: string;
  rulesVersion: number;
  schemaVersion: number;
  source: NightSource;
};

export type ExportPauseResponse = {
  firstNight: string;
  lastNight: string;
};

export type ExportResponse = {
  facts: ExportFactResponse[];
  pauses: ExportPauseResponse[];
};

/** The `application/problem+json` body of a refusal. */
export type Problem = {
  type: string;
  status: number;
  detail?: string;
};
