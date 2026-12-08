package com.lcs.daruma.training.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import org.springframework.http.HttpStatus;

/** The refusals of the training configuration and of recording a workout; the details are the spec's texts. */
public class TrainingExceptions {

    /** An exercise that is not in the catalog: the catalog is code, so a new one is a change of the app. */
    public static class ExerciseNotInCatalogException extends DarumaException {
        public ExerciseNotInCatalogException(String name) {
            super(
                    DarumaProblemType.EXERCISE_NOT_IN_CATALOG,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Exercício fora do catálogo: " + name + ".");
        }
    }

    /** A workout at a gym that was never registered. */
    public static class GymNotFoundException extends DarumaException {
        public GymNotFoundException(String name) {
            super(
                    DarumaProblemType.GYM_NOT_FOUND,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Academia não cadastrada: " + name + ".");
        }
    }

    /** A machine name the gym already uses for that exercise (ignoring case). */
    public static class MachineNameTakenException extends DarumaException {
        public MachineNameTakenException(String name, String exercise) {
            super(
                    DarumaProblemType.MACHINE_NAME_TAKEN,
                    HttpStatus.CONFLICT,
                    "Já existe a máquina " + name + " para " + exercise + " nesta academia.");
        }
    }
}
