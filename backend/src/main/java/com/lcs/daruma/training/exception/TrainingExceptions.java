package com.lcs.daruma.training.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import java.util.List;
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

    /** A machine the gym does not hold for that exercise; the detail names the ones it does. */
    public static class MachineNotFoundException extends DarumaException {
        public MachineNotFoundException(String gym, String exercise, String wanted, List<String> held) {
            super(
                    DarumaProblemType.MACHINE_NOT_FOUND,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Máquina não encontrada: " + wanted + ". Em " + gym + ", " + exercise
                            + (held.isEmpty() ? " não tem máquinas." : " tem: " + String.join(", ", held) + "."));
        }
    }

    /** A base weight on a dumbbell or bodyweight machine: a dumbbell is loaded per dumbbell, so a base would corrupt totals. */
    public static class MachineBaseNotAllowedException extends DarumaException {
        public MachineBaseNotAllowedException(String exercise) {
            super(
                    DarumaProblemType.MACHINE_BASE_NOT_ALLOWED,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    exercise + " não usa peso base: a carga é por halter ou o peso do corpo.");
        }
    }

    /** A machine id that is not the player's (or does not exist): it answers like any record that is not there. */
    public static class UnknownMachineException extends DarumaException {
        public UnknownMachineException() {
            super(DarumaProblemType.NOT_FOUND, HttpStatus.NOT_FOUND, "Máquina não encontrada.");
        }
    }

    /** An equivalence that cannot be stored: the machines are not the player's or not of one exercise, or a load is 0. */
    public static class EquivalenceInvalidException extends DarumaException {
        public EquivalenceInvalidException(String detail) {
            super(DarumaProblemType.EQUIVALENCE_INVALID, HttpStatus.UNPROCESSABLE_CONTENT, detail);
        }
    }
}
