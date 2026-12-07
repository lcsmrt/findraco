import type { DefaultValues } from "react-hook-form";
import { z } from "zod";
import type {
  ProfileDetailResponse,
  RecordVo2maxRequest,
  UpdateProfileRequest,
  UpdateTargetsRequest,
  Vo2maxResponse,
  Weekday,
} from "@/api/dtos";
import { copy } from "@/copy/pt-BR";
import { parseDecimal } from "@/lib/numbers";

const MIN_KG = 30;
const MAX_KG = 300;

export const dataFormSchema = z
  .object({ birthDate: z.string(), sex: z.enum(["", "M", "F"]) })
  .refine((values) => values.birthDate !== "" || values.sex !== "", {
    message: copy.profile.data.empty,
    path: ["birthDate"],
  });

export type DataFormValues = z.input<typeof dataFormSchema>;

export function dataDefaults(profile: ProfileDetailResponse): DefaultValues<DataFormValues> {
  return { birthDate: profile.birthDate ?? "", sex: profile.sex ?? "" };
}

/** Only the filled fields travel: what is not sent does not change. */
export function dataBody(values: DataFormValues): UpdateProfileRequest["body"] {
  return {
    ...(values.birthDate !== "" && { birthDate: values.birthDate }),
    ...(values.sex !== "" && { sex: values.sex }),
  };
}

function inRange(text: string, min: number, max: number): boolean {
  const value = parseDecimal(text);
  return value >= min && value <= max;
}

export const weightFormSchema = z.object({
  kg: z.string().refine((text) => inRange(text, MIN_KG, MAX_KG), copy.profile.weight.invalid),
});

export type WeightFormValues = z.input<typeof weightFormSchema>;

export const EMPTY_WEIGHT_FORM: DefaultValues<WeightFormValues> = { kg: "" };

export function weightBody(values: WeightFormValues) {
  return { kg: parseDecimal(values.kg) };
}

/** Monday first: the order the targets screen lists the wake times in. */
export const WEEKDAYS: Weekday[] = [
  "MONDAY",
  "TUESDAY",
  "WEDNESDAY",
  "THURSDAY",
  "FRIDAY",
  "SATURDAY",
  "SUNDAY",
];

const target = z.string().refine((text) => {
  const value = parseDecimal(text);
  return Number.isInteger(value) && value >= 1 && value <= 7;
}, copy.profile.targets.invalid);

const wakeTime = z.string().regex(/^(\d{2}:\d{2})?$/, copy.profile.targets.timeInvalid);

export const targetsFormSchema = z.object({
  trainingPerWeek: target,
  readingDaysPerWeek: target,
  wake: z.object({
    MONDAY: wakeTime,
    TUESDAY: wakeTime,
    WEDNESDAY: wakeTime,
    THURSDAY: wakeTime,
    FRIDAY: wakeTime,
    SATURDAY: wakeTime,
    SUNDAY: wakeTime,
  }),
});

export type TargetsFormValues = z.input<typeof targetsFormSchema>;

export function targetsDefaults(profile: ProfileDetailResponse): TargetsFormValues {
  const { targets } = profile;
  return {
    trainingPerWeek: String(targets.trainingPerWeek),
    readingDaysPerWeek: String(targets.readingDaysPerWeek),
    wake: {
      MONDAY: targets.wake.MONDAY ?? "",
      TUESDAY: targets.wake.TUESDAY ?? "",
      WEDNESDAY: targets.wake.WEDNESDAY ?? "",
      THURSDAY: targets.wake.THURSDAY ?? "",
      FRIDAY: targets.wake.FRIDAY ?? "",
      SATURDAY: targets.wake.SATURDAY ?? "",
      SUNDAY: targets.wake.SUNDAY ?? "",
    },
  };
}

/** All seven wake times travel: an empty one is null, which clears that weekday. */
export function targetsBody(values: TargetsFormValues): UpdateTargetsRequest["body"] {
  const { wake } = values;
  return {
    trainingPerWeek: parseDecimal(values.trainingPerWeek),
    readingDaysPerWeek: parseDecimal(values.readingDaysPerWeek),
    wake: {
      MONDAY: wake.MONDAY || null,
      TUESDAY: wake.TUESDAY || null,
      WEDNESDAY: wake.WEDNESDAY || null,
      THURSDAY: wake.THURSDAY || null,
      FRIDAY: wake.FRIDAY || null,
      SATURDAY: wake.SATURDAY || null,
      SUNDAY: wake.SUNDAY || null,
    },
  };
}

export const vo2maxFormSchema = z
  .object({ source: z.enum(["lab", "watch", "cooper"]), value: z.string(), distance: z.string() })
  .superRefine((values, ctx) => {
    if (values.source === "cooper") {
      const distance = parseDecimal(values.distance);
      if (!Number.isInteger(distance) || distance < 500 || distance > 5000) {
        ctx.addIssue({ code: "custom", path: ["distance"], message: copy.profile.vo2max.invalidDistance });
      }
    } else if (!inRange(values.value, 10, 90)) {
      ctx.addIssue({ code: "custom", path: ["value"], message: copy.profile.vo2max.invalidValue });
    }
  });

export type Vo2maxFormValues = z.input<typeof vo2maxFormSchema>;

/** The source of the last measurement (a watch before any), with both fields empty. */
export function vo2maxDefaults(profile: ProfileDetailResponse): Vo2maxFormValues {
  return { source: profile.vo2max?.source ?? "watch", value: "", distance: "" };
}

/** A Cooper run sends its distance, any other source its value. */
export function vo2maxBody(values: Vo2maxFormValues): RecordVo2maxRequest["body"] {
  return values.source === "cooper"
    ? { source: "cooper", cooperDistanceMeters: parseDecimal(values.distance) }
    : { source: values.source, value: parseDecimal(values.value) };
}

/** Where a measurement came from, as the player reads it: "laboratório" or "teste de Cooper, 2800 m". */
export function vo2maxMeasured(vo2max: Vo2maxResponse): string {
  const source = copy.sheet.resistencia.sources[vo2max.source];
  return vo2max.cooperDistanceMeters ? `${source}, ${vo2max.cooperDistanceMeters} m` : source;
}
