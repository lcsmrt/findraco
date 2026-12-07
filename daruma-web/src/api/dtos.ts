// Hand-written from backend/daruma-openapi.json: the document carries no required-field or problem
// schemas, so what the API always sends is stated here. Enum values are the API's uppercase ones.

export type LoginRequest = {
  body: { email: string; password: string };
};

export type AuthenticationResponse = {
  token: string;
};

export type DeleteDataRequest = {
  body: { confirmation: string };
};

/** The six moods of the companion, as the API names them. */
export type Mood = "normal" | "cansado" | "estressado" | "feliz" | "orgulhoso" | "descansado";

export type Animal = "cat" | "dog";

export type CompanionResponse = { animal: Animal; mood: Mood };

export type EnergiaBand = "sem_dados" | "alta" | "media" | "baixa";

export type EnergiaResponse = { value?: number | null; band: EnergiaBand; reason: string };

export type ValueResponse = { value: number };

export type ConditionCode = "DOR_MUSCULAR" | "PRIVADO_DE_SONO" | "SOBRECARREGADO" | "DESCANSADO";

export type MuscleGroup =
  | "PEITO"
  | "COSTAS"
  | "OMBROS"
  | "BICEPS"
  | "TRICEPS"
  | "QUADRICEPS"
  | "POSTERIORES"
  | "GLUTEOS"
  | "PANTURRILHAS"
  | "ABDOMEN";

export type ConditionResponse = {
  code: ConditionCode;
  kind: "BUFF" | "DEBUFF";
  name: string;
  effect: string;
  exit: string;
  origin: string;
  muscleGroup?: MuscleGroup | null;
  /** ISO date the condition ends on, when it has a date. */
  endsOn?: string | null;
};

export type StillQuestionResponse = { condition: ConditionCode; muscleGroup?: MuscleGroup | null; text: string };

export type TodayResponse = {
  night?: { night: string; points: number; good: boolean } | null;
  checkin: boolean;
  workouts: number;
  pages: number;
};

export type HabitCode = "sleep" | "training" | "reading";

export type HabitResponse = {
  habit: HabitCode;
  label: string;
  done: number;
  target: number;
  good: boolean;
  folgas: number;
  folgaEarned: number;
  folgaUsed: number;
};

export type AchievementResponse = {
  date: string;
  kind: "GOOD_WEEK" | "STREAK_MILESTONE" | "RECORD";
  text: string;
};

export type HomeResponse = {
  rulesVersion: number;
  companion: CompanionResponse;
  energia: EnergiaResponse;
  saude: ValueResponse;
  fadiga?: ValueResponse | null;
  estresse?: ValueResponse | null;
  notice?: string | null;
  conditions: ConditionResponse[];
  stillQuestions: StillQuestionResponse[];
  today: TodayResponse;
  habits: HabitResponse[];
  achievements: AchievementResponse[];
};

/** What every attribute of the Ficha carries; the fields are absent where the attribute has no value. */
export type TierFields = {
  tier?: string | null;
  nextTier?: string | null;
  progressPercent?: number | null;
  change30d?: number | null;
};

export type LiftResponse = TierFields & {
  exercise: string;
  name: string;
  e1rm?: number | null;
  ratio?: number | null;
  lastSetOn?: string | null;
};

export type SheetResponse = {
  rulesVersion: number;
  profile: { age?: number | null; sex?: string | null; bodyweight?: number | null; animal: Animal };
  profileMissing: boolean;
  vigor: TierFields & { value?: number | null; nights: number };
  forca: TierFields & { overall?: number | null; lifts: LiftResponse[] };
  resistencia: TierFields & {
    vo2max?: number | null;
    source?: string | null;
    measuredOn?: string | null;
    stale: boolean;
  };
  sabedoria: {
    totalPages: number;
    booksFinished: number;
    byArea: { area: string; name: string; pages: number }[];
  };
  records: RecordResponse[];
  series: {
    months: string[];
    vigor: (number | null)[];
    forca: (number | null)[];
    resistencia: (number | null)[];
  };
};

export type RecordResponse = {
  kind: "E1RM" | "GOOD_NIGHT_RUN" | "PAGES_IN_A_DAY";
  label: string;
  value: number;
  unit: string;
  date: string;
};

export type WeekDayResponse = {
  date: string;
  plannedRoutine?: string | null;
  /** "HH:mm". */
  wakeTarget?: string | null;
  night?: { points: number; good: boolean; wakeDriftMinutes?: number | null } | null;
  legacy?: { result: string } | null;
  checkin: boolean;
  workouts: number;
  pages: number;
  folgas: HabitCode[];
};

export type MilestoneResponse = { habit: HabitCode; label: string; goodWeeks: number };

export type WeekSummaryResponse = {
  weekStart: string;
  closed: boolean;
  habits: HabitResponse[];
  milestones: MilestoneResponse[];
  records: RecordResponse[];
  saudeChange?: number | null;
};

export type WeekResponse = {
  rulesVersion: number;
  start: string;
  isSunday: boolean;
  sundayNote?: string | null;
  days: WeekDayResponse[];
  habits: HabitResponse[];
  suggestions: string[];
  summary?: WeekSummaryResponse | null;
};

export type TrainingSetResponse = {
  exercise: string;
  baseKg: number;
  addedKg: number;
  totalKg: number;
  sets: number;
  reps: number;
};

export type TrainingResponse = {
  rulesVersion: number;
  gyms: { name: string; equipment: { exercise: string; baseKg: number }[] }[];
  routines: { code: string; name: string; items: { exercise: string; targetSets: number; targetReps: number }[] }[];
  sessions: {
    sessionKey: string;
    day: string;
    gym: string;
    routine?: string | null;
    minutes: number;
    effort: number;
    load: number;
    rendimentoPercent: number;
    sets: TrainingSetResponse[];
  }[];
  progression: {
    exercise: string;
    name: string;
    gym?: string | null;
    points: { day: string; e1rm: number }[];
  }[];
};

export type RecordSleepRequest = {
  body: {
    /** The night's date; left out, the server picks the last night. */
    night?: string;
    /** "HH:mm" */
    slept: string;
    /** "HH:mm" */
    woke: string;
    wakeFeeling?: number;
    idempotencyKey?: string;
  };
};

export type SleepRecordedResponse = {
  night: string;
  durationMinutes: number;
  points: { duration: boolean; timing: boolean; regularity: boolean; total: number };
  sri?: number | null;
  regularityNote?: string | null;
  good: boolean;
  wakeDriftMinutes?: number | null;
};

export type RecordCheckinRequest = {
  body: {
    sleepQuality: number;
    stress: number;
    fatigue: number;
    soreness: number;
    answers?: { condition: ConditionCode; muscleGroup?: MuscleGroup; still: boolean }[];
    idempotencyKey?: string;
  };
};

export type CheckinResponse = {
  day: string;
  sleepQuality: number;
  stress: number;
  fatigue: number;
  soreness: number;
};

export type ProfileResponse = { birthDate?: string | null; sex?: "M" | "F" | null; companion: Animal };

export type UpdateCompanionRequest = { body: { companion: Animal } };

export type ExportResponse = {
  facts: unknown[];
  records?: Record<string, Record<string, unknown>[]>;
};

/** The `application/problem+json` body of a refusal. */
export type Problem = {
  type: string;
  status: number;
  detail?: string;
};

export type Sex = "M" | "F";

export type Weekday = "MONDAY" | "TUESDAY" | "WEDNESDAY" | "THURSDAY" | "FRIDAY" | "SATURDAY" | "SUNDAY";

export type Vo2Source = "lab" | "watch" | "cooper";

export type WeightResponse = { day: string; kg: number };

export type Vo2maxResponse = { day: string; value: number; source: Vo2Source; cooperDistanceMeters?: number | null };

/** The targets in force; `effectiveFrom` is null while the defaults apply, a weekday without a time is absent. */
export type ProfileTargetsResponse = {
  effectiveFrom?: string | null;
  trainingPerWeek: number;
  readingDaysPerWeek: number;
  wake: Partial<Record<Weekday, string>>;
};

export type ProfileDetailResponse = {
  birthDate?: string | null;
  sex?: Sex | null;
  companion: Animal;
  targets: ProfileTargetsResponse;
  weight?: WeightResponse | null;
  vo2max?: Vo2maxResponse | null;
};

export type UpdateProfileRequest = { body: { birthDate?: string; sex?: Sex } };

/** A weekday sent as null clears its wake time. */
export type UpdateTargetsRequest = {
  body: { trainingPerWeek: number; readingDaysPerWeek: number; wake: Record<Weekday, string | null> };
};

/** The row the targets write stored: `effectiveFrom` is the Monday the targets start applying. */
export type TargetsResponse = { effectiveFrom: string; trainingPerWeek: number; readingDaysPerWeek: number };

export type RecordWeightRequest = { body: { kg: number } };

export type RecordVo2maxRequest = { body: { source: Vo2Source; value?: number; cooperDistanceMeters?: number } };
