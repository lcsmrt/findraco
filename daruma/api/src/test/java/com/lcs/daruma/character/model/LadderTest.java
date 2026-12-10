package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class LadderTest {

    private static final List<Double> STARTS = List.of(0.0, 20.0, 50.0, 65.0, 80.0, 95.0, 99.0, 99.5);

    private static String name(double position) {
        return Ladder.level(position, STARTS).name();
    }

    @Test
    void theLadderHasEightTiersOfFourDivisionsFromIvToI() {
        assertThat(Ladder.TIERS)
                .containsExactly(
                        "Iniciante",
                        "Praticante",
                        "Intermediário",
                        "Experiente",
                        "Avançado",
                        "Mestre",
                        "Grão-mestre",
                        "Lenda");
        Level first = new Level(0, 0);
        Level top = new Level(100, 31);
        Level middle = new Level(0, 5);
        assertThat(first.name()).isEqualTo("Iniciante IV");
        assertThat(top.name()).isEqualTo("Lenda I");
        assertThat(top.next()).isEmpty();
        assertThat(middle.name()).isEqualTo("Praticante III");
        assertThat(middle.next()).contains("Praticante II");
    }

    @Test
    void positionMapsToTierByStartsAndToDivisionByQuarters() {
        assertThat(name(0)).isEqualTo("Iniciante IV");
        assertThat(name(7.258)).isEqualTo("Iniciante III");
        assertThat(name(20)).isEqualTo("Praticante IV");
        assertThat(name(43.02)).isEqualTo("Praticante I");
        assertThat(name(50)).isEqualTo("Intermediário IV");
        assertThat(name(97.5)).isEqualTo("Mestre II");
        assertThat(name(99)).isEqualTo("Grão-mestre IV");
        assertThat(name(99.5)).isEqualTo("Lenda IV");
        assertThat(name(100)).isEqualTo("Lenda I");
        assertThat(name(120)).isEqualTo("Lenda I");
    }
}
