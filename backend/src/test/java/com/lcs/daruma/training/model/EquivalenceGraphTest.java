package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EquivalenceGraphTest {

    private static final Map<Long, LocalDate> NONE_USED = Map.of();

    @Test
    void convertsThroughTheShortestChainBothDirections() {
        EquivalenceGraph graph = new EquivalenceGraph(
                List.of(new Equivalence(1, 20, 10, 2, 15, 10), new Equivalence(2, 40, 10, 3, 50, 10)));

        EquivalenceGraph.Chain forward =
                graph.shortestTo(3, Set.of(1L), NONE_USED).orElseThrow();
        EquivalenceGraph.Chain backward =
                graph.shortestTo(1, Set.of(3L), NONE_USED).orElseThrow();

        assertThat(forward.source()).isEqualTo(1L);
        assertThat(forward.ratio()).isCloseTo(15.0 / 20 * (50.0 / 40), within(1e-9));
        assertThat(backward.source()).isEqualTo(3L);
        assertThat(backward.ratio()).isCloseTo(40.0 / 50 * (20.0 / 15), within(1e-9));
    }

    @Test
    void theShorterChainWinsOverAMoreRecentFartherSource() {
        EquivalenceGraph graph = new EquivalenceGraph(List.of(
                new Equivalence(1, 20, 10, 2, 15, 10),
                new Equivalence(2, 30, 10, 3, 30, 10),
                new Equivalence(1, 40, 10, 4, 20, 10)));

        EquivalenceGraph.Chain chain = graph.shortestTo(
                        1, Set.of(3L, 4L), Map.of(3L, LocalDate.parse("2026-12-01"), 4L, LocalDate.parse("2026-10-01")))
                .orElseThrow();

        assertThat(chain.source()).isEqualTo(4L);
        assertThat(chain.ratio()).isCloseTo(40.0 / 20, within(1e-9));
    }

    @Test
    void mostRecentSourceBreaksATie() {
        EquivalenceGraph graph = new EquivalenceGraph(
                List.of(new Equivalence(1, 20, 10, 2, 15, 10), new Equivalence(1, 20, 10, 3, 30, 10)));

        EquivalenceGraph.Chain chain = graph.shortestTo(
                        1, Set.of(2L, 3L), Map.of(2L, LocalDate.parse("2026-11-01"), 3L, LocalDate.parse("2026-11-05")))
                .orElseThrow();

        assertThat(chain.source()).isEqualTo(3L);
        assertThat(chain.ratio()).isCloseTo(20.0 / 30, within(1e-9));
    }

    @Test
    void ignoresPathsThatRevisitAMachine() {
        // A triangle 1-2-3 with the history behind 3: the chain is 4 -> 3 -> 1, never looping back through 1.
        EquivalenceGraph graph = new EquivalenceGraph(List.of(
                new Equivalence(1, 20, 10, 2, 20, 10),
                new Equivalence(2, 20, 10, 3, 40, 10),
                new Equivalence(1, 10, 10, 3, 30, 10),
                new Equivalence(3, 30, 10, 4, 60, 10)));

        EquivalenceGraph.Chain chain =
                graph.shortestTo(1, Set.of(4L), NONE_USED).orElseThrow();

        assertThat(chain.path()).containsExactly(4L, 3L, 1L).doesNotHaveDuplicates();
        assertThat(chain.ratio()).isCloseTo(30.0 / 60 * (10.0 / 30), within(1e-9));
        assertThat(graph.shortestTo(1, Set.of(1L), NONE_USED)).isEmpty();
        assertThat(graph.shortestTo(1, Set.of(9L), NONE_USED)).isEmpty();
    }
}
