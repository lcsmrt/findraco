package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.character.model.Condition;
import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.character.model.ConditionKind;
import com.lcs.daruma.character.model.EnergiaBand;
import com.lcs.daruma.character.model.EnergiaState;
import com.lcs.daruma.character.model.FadigaSeries;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.character.model.Status;
import com.lcs.daruma.training.model.NextLoad.Suggestion;
import com.lcs.daruma.training.model.PrefillPlanner.PrefillSet;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

class NextLoadTest {

    private static final Rules RULES = Rules.CURRENT;
    private static final Condition PRIVADO = new Condition(
            ConditionCode.PRIVADO_DE_SONO,
            "Privado de sono",
            null,
            ConditionKind.DEBUFF,
            "origem",
            "efeito",
            null,
            "saída");

    private static SetInput puxada(double added, int sets, int reps) {
        return new SetInput(Exercise.PUXADA_FRONTAL, 0, added, sets, reps, 1, "Puxada frontal", false);
    }

    private static Status status(OptionalDouble energia, double fadiga) {
        return new Status(
                new EnergiaState(energia, 0, 0, 7, EnergiaBand.ALTA, 0),
                fadiga,
                true,
                OptionalDouble.empty(),
                false,
                Optional.empty(),
                new FadigaSeries(Map.of(), Map.of()));
    }

    private static Optional<String> holdBack(OptionalDouble energia, double fadiga, List<Condition> conditions) {
        return NextLoad.holdBack(status(energia, fadiga), conditions, RULES);
    }

    private static Suggestion suggest(List<SetInput> sets, Equipment equipment, Optional<String> holdBack) {
        return NextLoad.suggest(sets, equipment, 10, holdBack, RULES).orElseThrow();
    }

    @Test
    void allSetsAtTheTopLoadReachedTheTargetRaiseOneStep() {
        Suggestion cable = suggest(List.of(puxada(30, 3, 10)), Equipment.CABO, Optional.empty());
        Suggestion dumbbell = suggest(
                List.of(new SetInput(Exercise.ELEVACAO_LATERAL, 0, 8, 3, 12, 2, "Halteres", false)),
                Equipment.HALTER,
                Optional.empty());

        assertThat(cable.sets()).containsExactlyElementsOf(Collections.nCopies(3, new PrefillSet(32.5, 10, false)));
        assertThat(cable.line()).isEqualTo("Bateu 3×10 com 30 kg: sobe para 32,5 kg");
        assertThat(dumbbell.sets()).containsExactlyElementsOf(Collections.nCopies(3, new PrefillSet(9.0, 12, false)));
        assertThat(dumbbell.line()).isEqualTo("Bateu 3×10 com 8 kg: sobe para 9 kg");
    }

    @Test
    void warmUpsAreLeftOutOfTheSuggestion() {
        SetInput warmup = new SetInput(Exercise.PUXADA_FRONTAL, 0, 40, 1, 5, 1, "Puxada frontal", false, true);

        Suggestion suggestion = suggest(List.of(warmup, puxada(30, 3, 10)), Equipment.CABO, Optional.empty());

        assertThat(suggestion.sets())
                .containsExactlyElementsOf(Collections.nCopies(3, new PrefillSet(32.5, 10, false)));
        assertThat(suggestion.line()).isEqualTo("Bateu 3×10 com 30 kg: sobe para 32,5 kg");
    }

    @Test
    void aShortSetAtTheTopLoadKeepsTheLoad() {
        Suggestion suggestion = suggest(List.of(puxada(30, 2, 10), puxada(30, 1, 8)), Equipment.CABO, Optional.empty());

        assertThat(suggestion.sets())
                .containsExactly(
                        new PrefillSet(30.0, 10, false),
                        new PrefillSet(30.0, 10, false),
                        new PrefillSet(30.0, 8, false));
        assertThat(suggestion.line()).isEqualTo("Mantém 30 kg e busca 10 repetições");
    }

    @Test
    void lowEnergiaHighFadigaOrPrivadoKeepTheLoadWithTheReason() {
        OptionalDouble fine = OptionalDouble.of(80);

        assertThat(holdBack(OptionalDouble.of(30), 20, List.of())).contains("Energia baixa");
        assertThat(holdBack(fine, 70, List.of())).contains("Fadiga alta");
        assertThat(holdBack(fine, 20, List.of(PRIVADO))).contains("Privado de sono");
        assertThat(holdBack(OptionalDouble.of(30), 70, List.of(PRIVADO)))
                .contains("Energia baixa, Fadiga alta, Privado de sono");
        assertThat(holdBack(OptionalDouble.of(40), 69, List.of())).isEmpty();
        assertThat(holdBack(OptionalDouble.empty(), 20, List.of())).isEmpty();

        Suggestion held = suggest(List.of(puxada(30, 3, 10)), Equipment.CABO, Optional.of("Energia baixa"));
        assertThat(held.sets()).containsExactlyElementsOf(Collections.nCopies(3, new PrefillSet(30.0, 10, false)));
        assertThat(held.line()).isEqualTo("Mantém 30 kg hoje: Energia baixa");
    }

    @Test
    void onlyTheSetsAtTheHeaviestLoadAreJudged() {
        Suggestion suggestion = suggest(List.of(puxada(25, 1, 12), puxada(30, 2, 8)), Equipment.CABO, Optional.empty());

        assertThat(suggestion.sets())
                .containsExactly(
                        new PrefillSet(25.0, 12, false),
                        new PrefillSet(30.0, 8, false),
                        new PrefillSet(30.0, 8, false));
        assertThat(suggestion.line()).isEqualTo("Mantém 30 kg e busca 10 repetições");
    }

    @Test
    void unilateralRepsAreJudgedPerSide() {
        SetInput perSide = new SetInput(Exercise.CADEIRA_EXTENSORA, 0, 20, 2, 10, 3, "Extensora", true);

        Suggestion suggestion = suggest(List.of(perSide), Equipment.MAQUINA, Optional.empty());

        assertThat(suggestion.sets()).containsExactlyElementsOf(Collections.nCopies(2, new PrefillSet(22.5, 10, true)));
        assertThat(suggestion.line()).isEqualTo("Bateu 2×10 com 20 kg: sobe para 22,5 kg");
    }

    @Test
    void aMachineWithABaseAlsoNamesTheTotal() {
        SetInput terra = new SetInput(Exercise.LEVANTAMENTO_TERRA, 20, 75, 3, 10, 4, "Barra", false);

        assertThat(suggest(List.of(terra), Equipment.BARRA_LIVRE, Optional.empty())
                        .line())
                .isEqualTo("Bateu 3×10 com 75 kg: sobe para 77,5 kg (97,5 kg no total)");
        assertThat(suggest(List.of(terra), Equipment.BARRA_LIVRE, Optional.of("Fadiga alta"))
                        .line())
                .isEqualTo("Mantém 75 kg (95 kg no total) hoje: Fadiga alta");
        SetInput missed = new SetInput(Exercise.LEVANTAMENTO_TERRA, 20, 75, 3, 8, 4, "Barra", false);
        assertThat(suggest(List.of(missed), Equipment.BARRA_LIVRE, Optional.empty())
                        .line())
                .isEqualTo("Mantém 75 kg (95 kg no total) e busca 10 repetições");
    }

    @Test
    void aBodyweightExerciseGetsNoSuggestion() {
        assertThat(NextLoad.suggest(
                        List.of(new SetInput(Exercise.BARRA_FIXA, 0, 0, 3, 10)),
                        Equipment.PESO_CORPORAL,
                        10,
                        Optional.empty(),
                        RULES))
                .isEmpty();
    }
}
