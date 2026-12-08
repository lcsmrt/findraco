import { useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useCreateGym, useCreateMachine, useGetRegister, useRecordWorkout, useUpdateMachine } from "@/api/services/useTrainingService";
import { PATHS } from "@/app/routing/paths";
import { LoadFailedView } from "@/components/feedback/LoadFailedView";
import { LoadingState } from "@/components/feedback/LoadingState";
import { recordErrorMessage } from "@/lib/recordError";
import { RegisterWorkoutView } from "./RegisterWorkoutView";
import { FRESH_SEED, initialValues, type Seed } from "./utils/initialValues";
import { clearDraft, loadDraft, saveDraft } from "./utils/workoutDraft";
import { toRequest, type WorkoutFormValues } from "./utils/workoutForm";

function keepDraft(values: WorkoutFormValues) {
  saveDraft(values);
}

/** The stored draft, unless the link asks for another routine or day: the link wins and that draft is discarded (TRR-04 AC2). */
function draftSeed(params: URLSearchParams): Seed {
  const draft = loadDraft();
  if (!draft) return FRESH_SEED;
  const { routine, day } = draft.values;
  const otherRoutine = params.has("rotina") && params.get("rotina") !== routine;
  const otherDay = params.has("dia") && params.get("dia") !== day;
  if (otherRoutine || otherDay) {
    clearDraft();
    return FRESH_SEED;
  }
  return { values: draft.values, keepList: true, gym: draft.values.gym };
}

export function RegisterWorkoutPage() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [seed, setSeed] = useState(() => draftSeed(params));
  const [generation, setGeneration] = useState(0);
  const { data: register, isPending, refetch } = useGetRegister(seed.gym || undefined);
  const record = useRecordWorkout();
  const gym = useCreateGym();
  const createMachine = useCreateMachine();
  const updateMachine = useUpdateMachine();

  if (isPending) return <LoadingState />;
  if (!register) return <LoadFailedView onRetry={() => void refetch()} />;

  function chooseGym(values: WorkoutFormValues, name: string) {
    setSeed({ values: { ...values, gym: name }, keepList: false, gym: name });
  }

  return (
    <RegisterWorkoutView
      key={generation}
      register={register}
      initial={initialValues(register, seed, params)}
      onValues={keepDraft}
      onGymChange={chooseGym}
      onCreateGym={(values, name) => gym.mutate({ name }, { onSuccess: (created) => chooseGym(values, created.name) })}
      onCreateMachine={(body, onDone) => {
        updateMachine.reset();
        createMachine.mutate(body, { onSuccess: onDone });
      }}
      onUpdateMachine={(request, onDone) => {
        createMachine.reset();
        updateMachine.mutate(request, { onSuccess: onDone });
      }}
      onSubmit={(values) =>
        record.mutate(
          { ...toRequest(values), idempotencyKey: saveDraft(values) },
          {
            onSuccess: ({ proposals }) => {
              clearDraft();
              navigate(PATHS.training, { state: { proposals } });
            },
          },
        )
      }
      onDiscard={() => {
        clearDraft();
        record.reset();
        setSeed(FRESH_SEED);
        setGeneration((current) => current + 1);
      }}
      isSubmitting={record.isPending}
      isCreatingGym={gym.isPending}
      errorMessage={recordErrorMessage(record.error)}
      gymError={recordErrorMessage(gym.error)}
      machineError={recordErrorMessage(createMachine.error ?? updateMachine.error)}
    />
  );
}
