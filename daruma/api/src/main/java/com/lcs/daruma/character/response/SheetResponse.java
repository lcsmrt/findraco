package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.CharacterInput;
import com.lcs.daruma.character.model.CharacterState;
import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.Forca;
import com.lcs.daruma.character.model.Ladder;
import com.lcs.daruma.character.model.Level;
import com.lcs.daruma.character.model.LevelMissing;
import com.lcs.daruma.character.model.LiftResult;
import com.lcs.daruma.character.model.MonthlySeries;
import com.lcs.daruma.character.model.RecordKind;
import com.lcs.daruma.character.model.Resistencia;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.Sabedoria;
import com.lcs.daruma.character.model.SourceSet;
import com.lcs.daruma.character.model.Vigor;
import com.lcs.daruma.character.model.WeightInput;
import com.lcs.daruma.profile.model.Animal;
import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import org.jspecify.annotations.Nullable;

/**
 * Ficha: the ladder, the four attributes with their level and the measure that reaches the next division, the sleep
 * and reading records (training records live in Evolução) and the 12-month series of levels. An attribute with no level says why ({@link LevelMissing}).
 */
public record SheetResponse(
        int rulesVersion,
        SheetProfileResponse profile,
        LadderResponse ladder,
        VigorResponse vigor,
        ForcaResponse forca,
        ResistenciaResponse resistencia,
        SabediriaResponse sabedoria,
        List<RecordResponse> records,
        SeriesResponse series) {

    public static SheetResponse of(CharacterView view) {
        CharacterInput input = view.input();
        CharacterState state = view.state();
        Rules rules = Rules.CURRENT;
        return new SheetResponse(
                state.rulesVersion(),
                profile(input, view.animal()),
                new LadderResponse(Ladder.TIERS, rules.levels().tierStarts()),
                vigor(state.vigor(), rules.attributes().vigorMinNights()),
                forca(state.forca()),
                resistencia(state.resistencia()),
                sabedoria(state.sabedoria()),
                state.records().stream()
                        .filter(record -> record.kind() != RecordKind.HEAVIEST_SET)
                        .map(RecordResponse::of)
                        .toList(),
                series(input.today(), state.series()));
    }

    private static SheetProfileResponse profile(CharacterInput input, Animal animal) {
        Integer age = input.profile() == null || input.profile().birthDate() == null
                ? null
                : (int) ChronoUnit.YEARS.between(input.profile().birthDate(), input.today());
        Double bodyweight = input.weights().stream()
                .filter(weight -> !weight.day().isAfter(input.today()))
                .max(Comparator.comparing(WeightInput::day))
                .map(WeightInput::kg)
                .orElse(null);
        return new SheetProfileResponse(
                animal.column(),
                input.profile() == null || input.profile().sex() == null
                        ? null
                        : input.profile().sex().name(),
                age,
                bodyweight);
    }

    private static VigorResponse vigor(Vigor vigor, int minNights) {
        return new VigorResponse(
                number(vigor.value()), vigor.nights(), minNights, level(vigor.level()), number(vigor.nextValue()));
    }

    private static ForcaResponse forca(Forca forca) {
        LevelMissing missing = null;
        if (forca.profileMissing()) {
            missing = LevelMissing.PROFILE;
        } else if (forca.level().isEmpty()) {
            missing = LevelMissing.RULER_SET;
        }
        List<Exercise> listed = forca.lifts().stream().map(LiftResult::exercise).toList();
        List<Exercise> rulerLifts =
                Arrays.stream(Exercise.values()).filter(Exercise::rulerLift).toList();
        return new ForcaResponse(
                level(forca.level()),
                missing,
                forca.lifts().stream().map(SheetResponse::lift).toList(),
                (int) forca.lifts().stream()
                        .filter(lift -> lift.level().isPresent())
                        .count(),
                rulerLifts.size(),
                rulerLifts.stream()
                        .filter(lift -> !listed.contains(lift))
                        .map(lift -> new UnmeasuredLiftResponse(lift, lift.displayName()))
                        .toList());
    }

    private static LiftResponse lift(LiftResult lift) {
        return new LiftResponse(
                lift.exercise(),
                lift.exercise().displayName(),
                lift.source().map(SourceSet::kg).orElse(null),
                lift.source().map(SourceSet::reps).orElse(null),
                lift.source().map(SourceSet::bodyweight).orElse(false),
                lift.lastSetOn(),
                number(lift.ratio()),
                level(lift.level()),
                number(lift.nextKg()),
                lift.needsShortSet());
    }

    private static ResistenciaResponse resistencia(Resistencia resistencia) {
        LevelMissing missing = null;
        if (resistencia.profileMissing()) {
            missing = LevelMissing.PROFILE;
        } else if (resistencia.vo2max().isEmpty()) {
            missing = LevelMissing.VO2MAX;
        }
        return new ResistenciaResponse(
                number(resistencia.vo2max()),
                resistencia.source(),
                resistencia.measuredOn(),
                resistencia.stale(),
                level(resistencia.level()),
                missing,
                number(resistencia.nextVo2max()));
    }

    private static SabediriaResponse sabedoria(Sabedoria sabedoria) {
        List<AreaPagesResponse> byArea = sabedoria.pagesByArea().entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(entry ->
                        new AreaPagesResponse(entry.getKey(), entry.getKey().label(), entry.getValue()))
                .sorted(Comparator.comparingInt(AreaPagesResponse::pages).reversed())
                .toList();
        return new SabediriaResponse(
                sabedoria.totalPages(),
                sabedoria.pagesYear(),
                byArea,
                sabedoria.booksFinished(),
                LevelResponse.of(sabedoria.level()),
                sabedoria.nextPages().isPresent() ? sabedoria.nextPages().getAsInt() : null);
    }

    private static SeriesResponse series(LocalDate today, MonthlySeries series) {
        List<String> months = new ArrayList<>();
        for (int back = series.vigor().size() - 1; back >= 0; back--) {
            months.add(YearMonth.from(today).minusMonths(back).toString());
        }
        return new SeriesResponse(
                months,
                points(series.vigor()),
                points(series.forca()),
                points(series.resistencia()),
                points(series.sabedoria()));
    }

    private static List<@Nullable SeriesPointResponse> points(List<Optional<Level>> levels) {
        List<@Nullable SeriesPointResponse> result = new ArrayList<>();
        levels.forEach(level -> result.add(
                level.map(l -> new SeriesPointResponse(l.position(), l.name())).orElse(null)));
        return result;
    }

    private static @Nullable LevelResponse level(Optional<Level> level) {
        return level.map(LevelResponse::of).orElse(null);
    }

    static @Nullable Double number(OptionalDouble value) {
        return value.isPresent() ? value.getAsDouble() : null;
    }
}
