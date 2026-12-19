// Hand-written from daruma/api/daruma-openapi.json: the document carries no required-field or problem
// schemas, so what the API always sends is stated here. Enum values are the API's uppercase ones.

/** GET /api/daruma/session: the signed-in session's CSRF token and where the account lives. */
export type SessionResponse = {
  csrfToken: string;
  csrfHeader: string;
  /** The account's origin, for what it owns (the password). */
  accountUrl: string;
};

export type DeleteDataRequest = {
  body: { confirmation: string };
};

/** The six moods of the companion, as the API names them. */
export type Mood = "normal" | "cansado" | "estressado" | "feliz" | "orgulhoso" | "descansado";

export type Animal = "cat" | "dog";

/** `reason` says in a few words why the companion is in its mood; absent for the normal one. */
export type CompanionResponse = { animal: Animal; mood: Mood; reason?: string | null };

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

/** A night as Início shows it: its times are "HH:mm" in the night's own zone. */
export type TodayNightResponse = {
  night: string;
  points: number;
  good: boolean;
  sleptAt: string;
  wokeAt: string;
  /** Absent on a night recorded without how the player woke. */
  wakeFeeling?: number | null;
};

export type PlannedRoutineResponse = { code: string; name: string };

export type TodayResponse = {
  /** ISO date of the night expected this morning (the game day's eve). */
  expectedNight: string;
  /** Whether any night was ever recorded. */
  anyNight: boolean;
  night?: TodayNightResponse | null;
  /** Today's check-in, with `sleepQuality` as told (1 péssima to 7 muito bem). */
  checkin?: CheckinResponse | null;
  /** "HH:mm" of today's wake target. */
  wakeTarget?: string | null;
  /** "HH:mm" the most recent recorded night began. */
  lastSleptAt?: string | null;
  routine?: PlannedRoutineResponse | null;
  workouts: number;
  pages: number;
};

export type HabitCode = "sleep" | "training" | "reading";

export type HabitResponse = {
  habit: HabitCode;
  label: string;
  /** The label in sentence case, as a screen writes it. */
  name: string;
  done: number;
  target: number;
  good: boolean;
  /** The balance held now: only in the current week, absent in any other. */
  folgas?: number | null;
  folgaEarned: number;
  folgaUsed: number;
};

export type AchievementResponse = {
  date: string;
  kind: "GOOD_WEEK" | "STREAK_MILESTONE" | "RECORD";
  text: string;
};

/** A habit's maturity: stage and next stage are the names a screen shows; both next fields are absent at Consolidado. */
export type HabitMaturityResponse = {
  habit: HabitCode;
  name: string;
  stage: string;
  score: number;
  pointsToNext?: number | null;
  nextStage?: string | null;
  focus: boolean;
};

/** The habits in focus after a choice or a release. */
export type FociResponse = { foci: HabitCode[] };

export type DailyQuestionBookResponse = { id: number; title: string };

/** A repetition still worth a point that nothing records yet. `slept` and `woke` fill the sleep question. */
export type DailyQuestionResponse = {
  habit: HabitCode;
  /** ISO date the question is about. */
  day: string;
  when: "hoje" | "ontem";
  /** The planned routine, on a training question. */
  routine?: PlannedRoutineResponse | null;
  /** The books in progress, the most recently read first, on a reading question. */
  books: DailyQuestionBookResponse[];
  slept?: string | null;
  woke?: string | null;
};

export type HomeResponse = {
  rulesVersion: number;
  /** ISO date of the game day. */
  gameDay: string;
  companion: CompanionResponse;
  energia: EnergiaResponse;
  fadiga?: ValueResponse | null;
  estresse?: ValueResponse | null;
  notice?: string | null;
  conditions: ConditionResponse[];
  stillQuestions: StillQuestionResponse[];
  /** The open daily questions, today's first. */
  questions: DailyQuestionResponse[];
  today: TodayResponse;
  habits: HabitResponse[];
  achievements: AchievementResponse[];
  /** The foci first, then the other habits. */
  maturity: HabitMaturityResponse[];
  canAddFocus: boolean;
};

/** A position on the ladder: its tier and division, how far up it is (0-100) and the level that comes next. */
export type LevelResponse = {
  /** Tier and division together: "Praticante I". */
  name: string;
  tier: string;
  division: string;
  /** 1 to 32. */
  step: number;
  position: number;
  /** Absent at the top of the ladder. */
  next?: string | null;
};

/** The eight tiers lowest first, and where each one starts (0-100). */
export type LadderResponse = { tiers: string[]; starts: number[] };

/** Why an attribute has no level. */
export type LevelMissing = "PROFILE" | "RULER_SET" | "VO2MAX";

/** One month of an attribute's series; the API sends null for a month without data. */
export type SeriesPoint = { position: number; name: string };

export type LiftResponse = {
  exercise: string;
  name: string;
  /** The set the ratio was estimated from. */
  setKg?: number | null;
  setReps?: number | null;
  /** A bodyweight lift (barra fixa): `setKg` is the load added to the body. */
  bodyweight: boolean;
  ratio?: number | null;
  lastSetOn?: string | null;
  level?: LevelResponse | null;
  /** The load, for the same reps, that reaches the next division. */
  nextKg?: number | null;
  /** The lift has sets, but none of up to 10 reps. */
  needsShortSet: boolean;
};

export type SheetResponse = {
  rulesVersion: number;
  profile: { age?: number | null; sex?: string | null; bodyweight?: number | null; animal: Animal };
  ladder: LadderResponse;
  vigor: {
    value?: number | null;
    nights: number;
    /** The nights needed before Vigor has a level. */
    minNights: number;
    level?: LevelResponse | null;
    nextValue?: number | null;
  };
  forca: {
    level?: LevelResponse | null;
    missing?: LevelMissing | null;
    lifts: LiftResponse[];
    /** How many of the ruler lifts have a level: the mean of Força is over these. */
    measuredCount: number;
    rulerLiftCount: number;
    /** Ruler lifts with no set yet. */
    unmeasured: { exercise: string; name: string }[];
  };
  resistencia: {
    vo2max?: number | null;
    source?: string | null;
    measuredOn?: string | null;
    stale: boolean;
    level?: LevelResponse | null;
    missing?: LevelMissing | null;
    nextVo2max?: number | null;
  };
  sabedoria: {
    totalPages: number;
    /** The pages of the last 365 days: what the level is read from. */
    pagesYear: number;
    booksFinished: number;
    byArea: { area: string; name: string; pages: number }[];
    level: LevelResponse;
    nextPages?: number | null;
  };
  records: RecordResponse[];
  series: {
    months: string[];
    vigor: (SeriesPoint | null)[];
    forca: (SeriesPoint | null)[];
    resistencia: (SeriesPoint | null)[];
    sabedoria: (SeriesPoint | null)[];
  };
};

export type RecordResponse = {
  kind: "HEAVIEST_SET" | "GOOD_NIGHT_RUN" | "PAGES_IN_A_DAY";
  label: string;
  value: number;
  unit: string;
  /** The reps of a heaviest set. */
  reps?: number | null;
  /** A heaviest set whose load is what was added to the body. */
  bodyweight: boolean;
  date: string;
};

/**
 * One activity on a day. `eventId`, `seriesId`, `day` and `version` name it for a move; a series occurrence has no
 * `eventId` until it is changed (a sleep block may have neither). `startMinute` and `endMinute` are the part of the
 * block on this day, from 0 to 1440; an `untimed` block has no time.
 */
export type AgendaBlockResponse = {
  eventId?: number | null;
  seriesId?: number | null;
  day: string;
  version: number;
  title: string;
  /** "Trabalho", "Compromisso", "Estudo", "Lazer", "Treino", "Leitura" or "Sono". */
  type: string;
  habit?: HabitCode | null;
  routine?: string | null;
  /** "HH:mm". */
  start?: string | null;
  end?: string | null;
  startMinute?: number | null;
  endMinute?: number | null;
  durationMinutes: number;
  series: boolean;
  untimed: boolean;
  done: boolean;
  movable: boolean;
  /** ISO days the block can move to. */
  movableDays: string[];
  /** Overlapping blocks sit side by side: `lane` of `lanes`. */
  lane: number;
  lanes: number;
  /** The block overlaps another one of the day. */
  clash: boolean;
  /** The block goes on past midnight into the next day. */
  continuesNext: boolean;
  /** This part is the rest of a block that began the day before. */
  fromPrevious: boolean;
  /** ISO local date-times of the whole block, even where this part is only a piece of it; null when untimed. */
  fullStart?: string | null;
  fullEnd?: string | null;
};

/** A day of 24 hours: what the blocks take, what is free (null on a past day), how much the plan exceeds it. */
export type DayAgendaResponse = {
  plannedMinutes: number;
  freeMinutes?: number | null;
  overMinutes: number;
  /** Some blocks of the day overlap. */
  clash: boolean;
  blocks: AgendaBlockResponse[];
};

export type MoveEventRequest = {
  eventId?: number | null;
  seriesId?: number | null;
  day?: string | null;
  version?: number | null;
  toDay: string;
};

/** A block moved: what it is, the days it left and reached, and both days as they stand now. */
export type MovedResponse = {
  title: string;
  habit?: HabitCode | null;
  from: string;
  to: string;
  fromDay: DayAgendaResponse;
  toDay: DayAgendaResponse;
};

export type WeekDayResponse = {
  date: string;
  plannedRoutine?: string | null;
  /** "HH:mm". */
  wakeTarget?: string | null;
  night?: {
    points: number;
    good: boolean;
    wakeDriftMinutes?: number | null;
    /** "HH:mm" the player woke. */
    wokeAt: string;
    /** "HH:mm" target of the day the player woke. */
    wakeTarget?: string | null;
  } | null;
  legacy?: { result: string } | null;
  checkin: boolean;
  workouts: number;
  pages: number;
  folgas: HabitCode[];
  agenda: DayAgendaResponse;
};

export type MilestoneResponse = { habit: HabitCode; label: string; goodWeeks: number };

export type WeekSummaryResponse = {
  weekStart: string;
  closed: boolean;
  habits: HabitResponse[];
  milestones: MilestoneResponse[];
  records: RecordResponse[];
};

export type WeekResponse = {
  rulesVersion: number;
  /** ISO date of the game day. */
  gameDay: string;
  start: string;
  /** Whether `start` is the week of the game day. */
  current: boolean;
  isSunday: boolean;
  sundayNote?: string | null;
  days: WeekDayResponse[];
  habits: HabitResponse[];
  suggestions: string[];
  summary?: WeekSummaryResponse | null;
};

export type TrainingSetResponse = {
  exercise: string;
  /** The machine the set was done on. */
  machine: string;
  baseKg: number;
  addedKg: number;
  totalKg: number;
  sets: number;
  reps: number;
  /** Done one side at a time: the load is per side. */
  unilateral: boolean;
  /** The load is what was added to the body (barra fixa). */
  bodyweight: boolean;
  /** A warm-up set: shown, never counted toward strength, records or suggestions. */
  warmup: boolean;
};

export type MachineResponse = {
  id: number;
  gym: string;
  exercise: string;
  equipment: "BARRA_LIVRE" | "HALTER" | "MAQUINA" | "CABO" | "PESO_CORPORAL";
  name: string;
  baseKg: number;
};

export type GymResponse = { name: string; machines: MachineResponse[] };

export type RoutineResponse = {
  code: string;
  name: string;
  items: { exercise: string; targetSets: number; targetReps: number }[];
};

export type EquivalenceResponse = {
  exercise: string;
  machineAId: number;
  machineA: string;
  gymA: string;
  loadA: number;
  repsA: number;
  machineBId: number;
  machineB: string;
  gymB: string;
  loadB: number;
  repsB: number;
};

export type TrainingResponse = {
  rulesVersion: number;
  gyms: GymResponse[];
  routines: RoutineResponse[];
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
  evolution: EvolutionLineResponse[];
  /** The five newest records across lines, newest first. */
  recentRecords: RecentRecordResponse[];
  equivalences: EquivalenceResponse[];
};

/** A session day of a line: its estimated strength, the error band, the 60-day best line there and the set as told. */
export type StrengthPointResponse = {
  day: string;
  estimateKg: number;
  lowKg: number;
  highKg: number;
  lineKg: number;
  /** The load as told: the added load for a bodyweight exercise. */
  kg: number;
  reps: number;
};

export type StrengthHeadlineResponse = {
  day: string;
  estimateKg: number;
  marginPercent: number;
  kg: number;
  reps: number;
  /** For a bodyweight exercise, the bodyweight in force that day. */
  bodyweightKg?: number | null;
};

/** One line's strength under one rep filter. */
export type EvolutionViewResponse = {
  points: StrengthPointResponse[];
  headline?: StrengthHeadlineResponse | null;
  /** No session of the last 60 days backs the headline: it is the last estimate. */
  stale: boolean;
  changeKg?: number | null;
  /** Sets the filter left out. */
  hiddenSets: number;
};

export type RepRecordResponse = { reps: number; kg: number; day: string };

export type EvolutionLineResponse = {
  exercise: string;
  name: string;
  machine?: string | null;
  gym?: string | null;
  unilateral: boolean;
  /** The load is what was added to the body. */
  bodyweight: boolean;
  /** It counts toward Força. */
  rulerLift: boolean;
  /** A bodyweight exercise with no weight recorded: no estimate. */
  bodyweightMissing: boolean;
  upToTen: EvolutionViewResponse;
  all: EvolutionViewResponse;
  /** Fewest reps first. */
  records: RepRecordResponse[];
};

export type RecentRecordResponse = {
  name: string;
  machine?: string | null;
  gym?: string | null;
  unilateral: boolean;
  rulerLift: boolean;
  bodyweight: boolean;
  reps: number;
  kg: number;
  day: string;
};

export type PrefillKind = "OWN" | "CHAIN" | "CARRY" | "HINT" | "NONE";

export type PrefillSetResponse = { addedKg?: number | null; reps: number; unilateral: boolean };

/** The next load one routine proposes for an exercise on a machine, with its reason. */
export type SuggestionResponse = { routine: string; sets: PrefillSetResponse[]; line: string };

export type PrefillResponse = { kind: PrefillKind; sets: PrefillSetResponse[]; hint?: string | null; suggestions: SuggestionResponse[] };

export type MachinePlanResponse = { id: number; name: string; baseKg: number; prefill: PrefillResponse };

export type ExercisePlanResponse = {
  /** The catalog code, such as SUPINO_RETO_BARRA. */
  code: string;
  name: string;
  equipment: "BARRA_LIVRE" | "HALTER" | "MAQUINA" | "CABO" | "PESO_CORPORAL";
  /** Whether the load can be carried from another machine through an equivalence. */
  convertible: boolean;
  /** Whether a new set of it starts "por lado" (every dumbbell exercise does). */
  perSide: boolean;
  defaultMachineId?: number | null;
  machines: MachinePlanResponse[];
  newMachine: PrefillResponse;
};

export type RegisterResponse = {
  gameDay: string;
  gym?: string | null;
  gyms: GymResponse[];
  routines: RoutineResponse[];
  exercises: ExercisePlanResponse[];
};

export type RecordSetRequest = {
  /** A catalog code or an exercise name. */
  exercise: string;
  machineId?: number | null;
  addedKg: number;
  sets: number;
  reps: number;
  unilateral: boolean;
  /** A warm-up set. */
  warmup: boolean;
};

export type RecordWorkoutRequest = {
  body: {
    day?: string;
    gym: string;
    routine?: string | null;
    minutes: number;
    effort: number;
    sets: RecordSetRequest[];
    idempotencyKey?: string;
  };
};

export type WorkoutRecordedResponse = {
  sessionKey: string;
  day: string;
  gym: string;
  routine?: string | null;
  minutes: number;
  effort: number;
  load: number;
  sets: TrainingSetResponse[];
};

export type EquivalenceProposalResponse = {
  exercise: string;
  fromMachineId: number;
  fromMachine: string;
  fromGym: string;
  loadA: number;
  repsA: number;
  toMachineId: number;
  toMachine: string;
  loadB: number;
  repsB: number;
};

export type WorkoutSavedResponse = { session: WorkoutRecordedResponse; proposals: EquivalenceProposalResponse[] };

export type CreateGymRequest = { body: { name: string } };

export type CreateMachineRequest = { body: { gym: string; exercise: string; name: string; baseKg: number } };

export type UpdateMachineRequest = { id: number; body: { name: string; baseKg: number } };

export type SaveEquivalenceRequest = {
  body: { machineA: number; loadA: number; repsA: number; machineB: number; loadB: number; repsB: number };
};

export type RecordSleepRequest = {
  body: {
    /** The night's date; left out, the server picks the last night. */
    night?: string;
    /** "HH:mm" */
    slept: string;
    /** "HH:mm" */
    woke: string;
    idempotencyKey?: string;
  };
};

export type RecordReadingRequest = {
  body: {
    bookId: number;
    pages: number;
    /** ISO date; left out, the server picks today's game day. */
    day?: string;
    key?: string;
  };
};

export type ReadingRecordedResponse = { bookId: number; title: string; pages: number; day: string; key?: string | null };

export type AnswerQuestionRequest = { body: { habit: HabitCode; day: string; idempotencyKey?: string } };

export type DailyAnswerResponse = { habit: HabitCode; day: string };

export type SleepRecordedResponse = {
  night: string;
  durationMinutes: number;
  points: { duration: boolean; timing: boolean; regularity: boolean; total: number };
  sri?: number | null;
  regularityNote?: string | null;
  good: boolean;
  wakeDriftMinutes?: number | null;
  /** Energia before and after the record; absent while "sem dados". */
  energiaBefore?: number | null;
  energiaAfter?: number | null;
  /** Minutes the night fell short of 7 h 30 (0 when none). */
  shortfallMinutes: number;
  sleepWeek?: { weekStart: string; done: number; target: number; good: boolean } | null;
};

export type RecordCheckinRequest = {
  body: {
    /** 1 péssima to 7 muito bem. */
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
  /** Fadiga and Estresse (0-100) once the record is in, whether or not Início shows them. */
  fadiga?: number | null;
  estresse?: number | null;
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

/** The row the targets write stored: `effectiveFrom` is the Sunday the targets start applying. */
export type TargetsResponse = { effectiveFrom: string; trainingPerWeek: number; readingDaysPerWeek: number };

export type RecordWeightRequest = { body: { kg: number } };

export type RecordVo2maxRequest = { body: { source: Vo2Source; value?: number; cooperDistanceMeters?: number } };
