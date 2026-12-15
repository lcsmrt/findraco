package com.lcs.daruma.training.model;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/**
 * The exercise catalog: code, name in Portuguese, primary muscle group and equipment. The catalog is code, not data
 * (H11, H42). Six lifts are {@code rulerLift}: the four free-barbell lifts, remada curvada com barra and barra fixa
 * (bodyweight plus added load). They alone rank Força against external standards; every other exercise counts for
 * personal records only.
 */
public enum Exercise {
    AGACHAMENTO_LIVRE("Agachamento livre", MuscleGroup.QUADRICEPS, Equipment.BARRA_LIVRE, true),
    SUPINO_RETO_BARRA("Supino reto com barra", MuscleGroup.PEITO, Equipment.BARRA_LIVRE, true),
    LEVANTAMENTO_TERRA("Levantamento terra", MuscleGroup.POSTERIORES, Equipment.BARRA_LIVRE, true),
    DESENVOLVIMENTO_BARRA("Desenvolvimento com barra", MuscleGroup.OMBROS, Equipment.BARRA_LIVRE, true),
    REMADA_CURVADA_BARRA("Remada curvada com barra", MuscleGroup.COSTAS, Equipment.BARRA_LIVRE, true),
    SUPINO_INCLINADO_HALTERES("Supino inclinado com halteres", MuscleGroup.PEITO, Equipment.HALTER, false),
    SUPINO_RETO_HALTERES("Supino reto com halteres", MuscleGroup.PEITO, Equipment.HALTER, false),
    CRUCIFIXO_MAQUINA("Crucifixo máquina", MuscleGroup.PEITO, Equipment.MAQUINA, false),
    PUXADA_FRONTAL("Puxada frontal", MuscleGroup.COSTAS, Equipment.CABO, false),
    REMADA_BAIXA("Remada baixa", MuscleGroup.COSTAS, Equipment.CABO, false),
    REMADA_UNILATERAL_HALTER("Remada unilateral com halter", MuscleGroup.COSTAS, Equipment.HALTER, false),
    BARRA_FIXA("Barra fixa", MuscleGroup.COSTAS, Equipment.PESO_CORPORAL, true),
    ELEVACAO_LATERAL("Elevação lateral", MuscleGroup.OMBROS, Equipment.HALTER, false),
    DESENVOLVIMENTO_HALTERES("Desenvolvimento com halteres", MuscleGroup.OMBROS, Equipment.HALTER, false),
    ROSCA_DIRETA("Rosca direta", MuscleGroup.BICEPS, Equipment.BARRA_LIVRE, false),
    ROSCA_ALTERNADA("Rosca alternada", MuscleGroup.BICEPS, Equipment.HALTER, false),
    TRICEPS_CORDA("Tríceps corda", MuscleGroup.TRICEPS, Equipment.CABO, false),
    TRICEPS_TESTA("Tríceps testa", MuscleGroup.TRICEPS, Equipment.BARRA_LIVRE, false),
    MERGULHO("Mergulho", MuscleGroup.TRICEPS, Equipment.PESO_CORPORAL, false),
    LEG_PRESS("Leg press", MuscleGroup.QUADRICEPS, Equipment.MAQUINA, false),
    CADEIRA_EXTENSORA("Cadeira extensora", MuscleGroup.QUADRICEPS, Equipment.MAQUINA, false),
    CADEIRA_FLEXORA("Cadeira flexora", MuscleGroup.POSTERIORES, Equipment.MAQUINA, false),
    MESA_FLEXORA("Mesa flexora", MuscleGroup.POSTERIORES, Equipment.MAQUINA, false),
    STIFF("Stiff", MuscleGroup.POSTERIORES, Equipment.BARRA_LIVRE, false),
    ELEVACAO_PELVICA("Elevação pélvica", MuscleGroup.GLUTEOS, Equipment.BARRA_LIVRE, false),
    AFUNDO("Afundo", MuscleGroup.GLUTEOS, Equipment.HALTER, false),
    PANTURRILHA_EM_PE("Panturrilha em pé", MuscleGroup.PANTURRILHAS, Equipment.MAQUINA, false),
    ABDOMINAL_SUPRA("Abdominal supra", MuscleGroup.ABDOMEN, Equipment.PESO_CORPORAL, false),
    PRANCHA("Prancha", MuscleGroup.ABDOMEN, Equipment.PESO_CORPORAL, false),
    DESENVOLVIMENTO_MAQUINA("Desenvolvimento na máquina", MuscleGroup.OMBROS, Equipment.MAQUINA, false),
    SUPINO_MAQUINA("Supino na máquina", MuscleGroup.PEITO, Equipment.MAQUINA, false),
    ROSCA_MARTELO("Rosca martelo", MuscleGroup.BICEPS, Equipment.HALTER, false),
    ROSCA_DIRETA_HALTERES("Rosca direta com halteres", MuscleGroup.BICEPS, Equipment.HALTER, false),
    ABDOMINAL_INFRA("Abdominal infra", MuscleGroup.ABDOMEN, Equipment.PESO_CORPORAL, false),
    ABDOMINAL_MAQUINA("Abdominal na máquina", MuscleGroup.ABDOMEN, Equipment.MAQUINA, false),
    ABDOMINAL_ARGOLAS("Abdominal nas argolas", MuscleGroup.ABDOMEN, Equipment.PESO_CORPORAL, false),
    PANTURRILHA_SENTADA("Panturrilha sentada", MuscleGroup.PANTURRILHAS, Equipment.MAQUINA, false);

    private final String displayName;
    private final MuscleGroup muscleGroup;
    private final Equipment equipment;
    private final boolean rulerLift;

    Exercise(String displayName, MuscleGroup muscleGroup, Equipment equipment, boolean rulerLift) {
        this.displayName = displayName;
        this.muscleGroup = muscleGroup;
        this.equipment = equipment;
        this.rulerLift = rulerLift;
    }

    public String displayName() {
        return displayName;
    }

    public MuscleGroup muscleGroup() {
        return muscleGroup;
    }

    public Equipment equipment() {
        return equipment;
    }

    /** Whether the load of a set is what was added to the body (barra fixa, paralelas). */
    public boolean bodyweight() {
        return equipment == Equipment.PESO_CORPORAL;
    }

    /** Whether a set of the exercise starts "por lado": every dumbbell exercise does, the rest start both sides together. */
    public boolean perSide() {
        return equipment == Equipment.HALTER;
    }

    public boolean rulerLift() {
        return rulerLift;
    }

    /** The exercise a caller means by its code or its Portuguese name, ignoring case and accents. */
    public static Optional<Exercise> fromName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        String wanted = normalize(name);
        for (Exercise exercise : values()) {
            if (normalize(exercise.name()).equals(wanted)
                    || normalize(exercise.displayName).equals(wanted)) {
                return Optional.of(exercise);
            }
        }
        return Optional.empty();
    }

    private static String normalize(String text) {
        String plain = Normalizer.normalize(text.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return plain.toLowerCase(Locale.ROOT).replace('_', ' ').replaceAll("\\s+", " ");
    }
}
