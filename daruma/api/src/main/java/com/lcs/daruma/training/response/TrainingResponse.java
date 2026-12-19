package com.lcs.daruma.training.response;

import java.util.List;

/**
 * Treino: the gyms with their machines, the routines, the last 20 sessions (newest first), the Evolução of each line
 * (exercise per machine and side) with the newest records, and the stored equivalences between machines.
 */
public record TrainingResponse(
        int rulesVersion,
        List<GymResponse> gyms,
        List<RoutineResponse> routines,
        List<TrainingSessionResponse> sessions,
        List<EvolutionLineResponse> evolution,
        List<RecentRecordResponse> recentRecords,
        List<EquivalenceResponse> equivalences) {}
