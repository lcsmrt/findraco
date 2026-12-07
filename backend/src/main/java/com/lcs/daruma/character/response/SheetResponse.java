package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.AttributeChanges;
import com.lcs.daruma.character.model.CharacterInput;
import com.lcs.daruma.character.model.CharacterState;
import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.Forca;
import com.lcs.daruma.character.model.LiftResult;
import com.lcs.daruma.character.model.MonthlySeries;
import com.lcs.daruma.character.model.PersonalRecord;
import com.lcs.daruma.character.model.RecordKind;
import com.lcs.daruma.character.model.Resistencia;
import com.lcs.daruma.character.model.Sabedoria;
import com.lcs.daruma.character.model.Tier;
import com.lcs.daruma.character.model.Vigor;
import com.lcs.daruma.character.model.WeightInput;
import com.lcs.daruma.profile.model.Animal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import org.jspecify.annotations.Nullable;

/**
 * Ficha: the four attributes with tier, progress and the 30-day change, the personal records and the 12-month series.
 * {@code profileMissing} says the rulers lack a bodyweight, a birth date or a sex, so the e1RMs show without a tier.
 */
public record SheetResponse(
        int rulesVersion,
        SheetProfileResponse profile,
        boolean profileMissing,
        VigorResponse vigor,
        ForcaResponse forca,
        ResistenciaResponse resistencia,
        SabediriaResponse sabedoria,
        List<RecordResponse> records,
        SeriesResponse series) {

    public static SheetResponse of(CharacterView view) {
        CharacterInput input = view.input();
        CharacterState state = view.state();
        AttributeChanges changes = state.changes();
        Forca forca = state.forca();
        return new SheetResponse(
                state.rulesVersion(),
                profile(input, view.animal()),
                forca.profileMissing(),
                vigor(state.vigor(), changes),
                new ForcaResponse(
                        number(forca.overall()),
                        name(forca.tier()),
                        next(forca.tier()),
                        progress(forca.tier()),
                        number(changes.forca()),
                        forca.lifts().stream().map(SheetResponse::lift).toList()),
                resistencia(state.resistencia(), changes),
                sabedoria(state.sabedoria()),
                state.records().stream().map(SheetResponse::record).toList(),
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

    private static VigorResponse vigor(Vigor vigor, AttributeChanges changes) {
        return new VigorResponse(
                number(vigor.value()),
                vigor.nights(),
                name(vigor.tier()),
                next(vigor.tier()),
                progress(vigor.tier()),
                number(changes.vigor()));
    }

    private static LiftResponse lift(LiftResult lift) {
        return new LiftResponse(
                lift.exercise(),
                lift.exercise().displayName(),
                lift.e1rm(),
                lift.lastSetOn(),
                number(lift.ratio()),
                name(lift.tier()),
                next(lift.tier()),
                progress(lift.tier()));
    }

    private static ResistenciaResponse resistencia(Resistencia resistencia, AttributeChanges changes) {
        return new ResistenciaResponse(
                number(resistencia.vo2max()),
                resistencia.source(),
                resistencia.measuredOn(),
                resistencia.stale(),
                name(resistencia.tier()),
                next(resistencia.tier()),
                progress(resistencia.tier()),
                number(changes.resistencia()));
    }

    private static SabediriaResponse sabedoria(Sabedoria sabedoria) {
        List<AreaPagesResponse> byArea = sabedoria.pagesByArea().entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(entry ->
                        new AreaPagesResponse(entry.getKey(), entry.getKey().label(), entry.getValue()))
                .sorted(Comparator.comparingInt(AreaPagesResponse::pages).reversed())
                .toList();
        return new SabediriaResponse(sabedoria.totalPages(), byArea, sabedoria.booksFinished());
    }

    private static RecordResponse record(PersonalRecord record) {
        if (record.kind() == RecordKind.E1RM) {
            String gym = record.gym() == null ? "" : " (" + record.gym() + ")";
            return new RecordResponse(
                    record.kind(), record.exercise().displayName() + gym, record.value(), "kg", record.date());
        }
        boolean run = record.kind() == RecordKind.GOOD_NIGHT_RUN;
        return new RecordResponse(
                record.kind(),
                run ? "Boas noites seguidas" : "Páginas em um dia",
                record.value(),
                run ? "noites" : "páginas",
                record.date());
    }

    private static SeriesResponse series(LocalDate today, MonthlySeries series) {
        List<String> months = new ArrayList<>();
        for (int back = series.vigor().size() - 1; back >= 0; back--) {
            months.add(YearMonth.from(today).minusMonths(back).toString());
        }
        return new SeriesResponse(
                months, numbers(series.vigor()), numbers(series.forca()), numbers(series.resistencia()));
    }

    private static List<Double> numbers(List<OptionalDouble> values) {
        List<Double> result = new ArrayList<>();
        values.forEach(value -> result.add(number(value)));
        return result;
    }

    static @Nullable Double number(OptionalDouble value) {
        return value.isPresent() ? value.getAsDouble() : null;
    }

    private static @Nullable String name(Optional<Tier> tier) {
        return tier.map(Tier::name).orElse(null);
    }

    private static @Nullable String next(Optional<Tier> tier) {
        return tier.map(Tier::nextName).orElse(null);
    }

    private static @Nullable Double progress(Optional<Tier> tier) {
        return tier.map(Tier::progressPercent).orElse(null);
    }
}
