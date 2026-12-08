package com.lcs.daruma.training.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The stored equivalences of one exercise as a graph of machines. A load converts from X to Y through the shortest chain
 * of pairs, multiplying each link's ratio: {@code B/A} from A to B, {@code A/B} back (TRR-05 AC5); a chain never passes
 * through a machine twice (Edge Cases).
 */
public final class EquivalenceGraph {

    /** A chain from {@code source} (a machine with history) to the target; {@code path} runs source first. */
    public record Chain(long source, double ratio, List<Long> path) {}

    private record Link(long to, double ratio) {}

    private final Map<Long, List<Link>> links = new HashMap<>();

    public EquivalenceGraph(List<Equivalence> equivalences) {
        for (Equivalence e : equivalences) {
            links.computeIfAbsent(e.machineAId(), k -> new ArrayList<>())
                    .add(new Link(e.machineBId(), e.loadBKg() / e.loadAKg()));
            links.computeIfAbsent(e.machineBId(), k -> new ArrayList<>())
                    .add(new Link(e.machineAId(), e.loadAKg() / e.loadBKg()));
        }
    }

    /**
     * The shortest chain into {@code target} from a machine in {@code withHistory}: the first depth that reaches one
     * wins; among those the most recently used ({@code lastUsed}), then the lowest id.
     */
    public Optional<Chain> shortestTo(long target, Set<Long> withHistory, Map<Long, LocalDate> lastUsed) {
        // Breadth-first from the target; each node keeps the ratio from it to the target and its path to the target.
        Map<Long, Double> ratioToTarget = new HashMap<>();
        Map<Long, List<Long>> pathToTarget = new HashMap<>();
        ratioToTarget.put(target, 1.0);
        pathToTarget.put(target, List.of(target));
        Set<Long> visited = new HashSet<>(Set.of(target));
        List<Long> frontier = List.of(target);
        while (!frontier.isEmpty()) {
            List<Long> next = new ArrayList<>();
            for (long node : frontier) {
                for (Link link : links.getOrDefault(node, List.of())) {
                    // The link runs node -> link.to; the chain runs link.to -> node, so its ratio is the inverse.
                    if (!visited.add(link.to())) {
                        continue;
                    }
                    ratioToTarget.put(link.to(), ratioToTarget.get(node) / link.ratio());
                    List<Long> path = new ArrayList<>();
                    path.add(link.to());
                    path.addAll(pathToTarget.get(node));
                    pathToTarget.put(link.to(), List.copyOf(path));
                    next.add(link.to());
                }
            }
            Optional<Long> source = next.stream()
                    .filter(withHistory::contains)
                    .min(Comparator.<Long, LocalDate>comparing(
                                    id -> lastUsed.getOrDefault(id, LocalDate.MIN), Comparator.reverseOrder())
                            .thenComparing(Comparator.naturalOrder()));
            if (source.isPresent()) {
                long id = source.get();
                return Optional.of(new Chain(id, ratioToTarget.get(id), pathToTarget.get(id)));
            }
            frontier = next;
        }
        return Optional.empty();
    }
}
