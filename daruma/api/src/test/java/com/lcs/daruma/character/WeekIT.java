package com.lcs.daruma.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.agenda.response.AgendaBlockResponse;
import com.lcs.daruma.agenda.service.AgendaService;
import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.character.response.DayNightResponse;
import com.lcs.daruma.character.response.WeekDayResponse;
import com.lcs.daruma.character.response.WeekResponse;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.profile.model.TargetsCommand;
import com.lcs.daruma.profile.service.ProfileService;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.service.SleepService;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Semana: the agenda of a week, the summary it leads with on its last day (Saturday) and how v0 nights show beside v1 ones. */
class WeekIT extends AbstractDarumaIT {

    private static final LocalDate SUNDAY = LocalDate.of(2026, 11, 29);

    /** When the facts below are written: the Sunday after the week of 29 November. */
    private static final Instant WRITTEN = at(2026, 12, 6);

    @Autowired
    private SleepService sleep;

    @Autowired
    private AgendaService agenda;

    @Autowired
    private CharacterService characters;

    @Autowired
    private ProfileService profiles;

    private static Instant at(int year, int month, int day) {
        return ZonedDateTime.of(year, month, day, 12, 0, 0, 0, PlayerZones.DEFAULT)
                .toInstant();
    }

    private static PlayerRef ref(String subject) {
        return new PlayerRef(ISSUER, subject);
    }

    /** A good night (7 h 30 around 02:45) of the given date. */
    private void goodNight(String subject, LocalDate night) {
        sleep.record(
                ref(subject),
                new RecordSleepCommand(night, LocalTime.of(23, 0), LocalTime.of(6, 30), 3, null, null, NightSource.MCP),
                WRITTEN);
    }

    /** A weak night (6 h around 01:00, so neither duration nor timing) of the given date. */
    private void weakNight(String subject, LocalDate night) {
        sleep.record(
                ref(subject),
                new RecordSleepCommand(night, LocalTime.of(22, 0), LocalTime.of(4, 0), 3, null, null, NightSource.MCP),
                WRITTEN);
    }

    @Test
    void saturdayShowsTheWeekSummaryAndTheSundayNote() {
        String subject = "player-week-sunday";
        for (int offset = 0; offset < 4; offset++) {
            weakNight(subject, SUNDAY.plusDays(offset));
        }

        WeekResponse saturday = characters.week(ref(subject), null, null, at(2026, 12, 5));
        WeekResponse sunday = characters.week(ref(subject), null, null, at(2026, 12, 6));

        assertThat(saturday.isSunday()).isTrue();
        assertThat(saturday.sundayNote()).isEqualTo("Domingo começa uma semana nova.");
        assertThat(saturday.start()).isEqualTo(SUNDAY);
        assertThat(saturday.summary().weekStart()).isEqualTo(SUNDAY);
        assertThat(saturday.summary().closed()).isFalse();
        assertThat(saturday.summary().habits().get(0).done()).isZero();
        assertThat(saturday.summary().habits().get(0).good()).isFalse();
        assertThat(saturday.days()).hasSize(7);
        // The note belongs to the week that ends today, not to another week opened on a Saturday.
        WeekResponse nextWeek = characters.week(ref(subject), null, LocalDate.of(2026, 12, 6), at(2026, 12, 5));
        assertThat(nextWeek.sundayNote()).isNull();
        // The week closed with 4 recorded nights and none good, and the new week starts on Sunday, not at its end.
        assertThat(sunday.isSunday()).isFalse();
        assertThat(sunday.sundayNote()).isNull();
        assertThat(sunday.start()).isEqualTo(LocalDate.of(2026, 12, 6));
        assertThat(sunday.summary().weekStart()).isEqualTo(SUNDAY);
        assertThat(sunday.summary().closed()).isTrue();
    }

    @Test
    void saturdaySleepShowsOnNextWeeksSunday() {
        String subject = "player-week-sleep-boundary";
        // Saturday's night runs 23:00 to 06:00: its second part falls on the next week's Sunday.
        agenda.setSleep(
                ref(subject), Set.of(DayOfWeek.SATURDAY), null, LocalDate.of(2026, 12, 6), LocalTime.of(23, 0), 420);

        WeekResponse thisWeek = characters.week(ref(subject), null, LocalDate.of(2026, 12, 6), at(2026, 12, 12));
        WeekResponse nextWeek = characters.week(ref(subject), null, LocalDate.of(2026, 12, 13), at(2026, 12, 12));

        AgendaBlockResponse saturdayPart = sleepBlocks(thisWeek.days().get(6)).getFirst();
        assertThat(sleepBlocks(thisWeek.days().get(6))).hasSize(2);
        assertThat(saturdayPart.start()).isEqualTo("00:00");
        assertThat(sleepBlocks(thisWeek.days().get(6)).get(1).start()).isEqualTo("23:00");
        assertThat(sleepBlocks(thisWeek.days().get(6)).get(1).continuesNext()).isTrue();
        WeekDayResponse sunday = nextWeek.days().get(0);
        assertThat(sunday.date()).isEqualTo(LocalDate.of(2026, 12, 13));
        assertThat(sleepBlocks(sunday)).hasSize(1);
        AgendaBlockResponse sundayPart = sleepBlocks(sunday).getFirst();
        assertThat(sundayPart.start()).isEqualTo("00:00");
        assertThat(sundayPart.end()).isEqualTo("06:00");
        assertThat(sundayPart.fromPrevious()).isTrue();
        assertThat(sundayPart.fullStart()).isEqualTo(java.time.LocalDateTime.parse("2026-12-12T23:00"));
        assertThat(sundayPart.fullEnd()).isEqualTo(java.time.LocalDateTime.parse("2026-12-13T06:00"));
    }

    private static List<AgendaBlockResponse> sleepBlocks(WeekDayResponse day) {
        return day.agenda().blocks().stream()
                .filter(block -> "Sono".equals(block.type()))
                .toList();
    }

    @Test
    void routeTakesAnyDayOfTheWeekAndAnswersItsFirstDay() throws Exception {
        mockMvc.perform(get(CharacterRoutes.WEEK).param("start", "2026-12-02").with(asPlayer("player-week-route")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.start").value("2026-11-29"))
                .andExpect(jsonPath("$.days.length()").value(7));
    }

    @Test
    void otherDaysLeadWithTheLastClosedWeek() {
        String subject = "player-week-midweek";
        goodNight(subject, LocalDate.of(2026, 11, 25));

        WeekResponse wednesday = characters.week(ref(subject), null, null, at(2026, 12, 2));

        assertThat(wednesday.isSunday()).isFalse();
        assertThat(wednesday.sundayNote()).isNull();
        assertThat(wednesday.summary().weekStart()).isEqualTo(LocalDate.of(2026, 11, 22));
        assertThat(wednesday.summary().closed()).isTrue();
    }

    @Test
    void legacyNightsShownAsRegistroAntigo() {
        long id = player("player-week-legacy");
        fact(id, SUNDAY.plusDays(1), "fiz", WRITTEN, "America/Sao_Paulo");
        fact(id, SUNDAY.plusDays(2), "falhei", WRITTEN, "America/Sao_Paulo");
        fact(id, SUNDAY.plusDays(3), "folga", WRITTEN, "America/Sao_Paulo");

        WeekResponse week = characters.week(ref("player-week-legacy"), null, SUNDAY, WRITTEN);

        assertThat(week.days().stream()
                        .map(day -> day.legacy() == null ? "-" : day.legacy().result()))
                .containsExactly("-", "fiz", "falhei", "folga", "-", "-", "-");
        assertThat(week.days().stream().filter(day -> day.night() != null)).isEmpty();
    }

    @Test
    void v1NightHidesLegacyOfSameDate() {
        String subject = "player-week-v1-wins";
        long id = player(subject);
        fact(id, SUNDAY.plusDays(1), "fiz", WRITTEN, "America/Sao_Paulo");
        fact(id, SUNDAY.plusDays(2), "falhei", WRITTEN, "America/Sao_Paulo");
        goodNight(subject, SUNDAY.plusDays(1));

        WeekResponse week = characters.week(ref(subject), null, SUNDAY, WRITTEN);

        assertThat(week.days().get(1).night().points()).isGreaterThanOrEqualTo(2);
        assertThat(week.days().get(1).legacy()).isNull();
        assertThat(week.days().get(2).night()).isNull();
        assertThat(week.days().get(2).legacy().result()).isEqualTo("falhei");
    }

    @Test
    void otherWeeksCarryNoSuggestions() {
        String subject = "player-week-suggestions";
        goodNight(subject, LocalDate.of(2026, 11, 25));

        WeekResponse current = characters.week(ref(subject), null, null, at(2026, 12, 2));
        WeekResponse past = characters.week(ref(subject), null, SUNDAY.minusWeeks(1), at(2026, 12, 2));
        WeekResponse future = characters.week(ref(subject), null, SUNDAY.plusWeeks(1), at(2026, 12, 2));

        assertThat(current.current()).isTrue();
        assertThat(current.suggestions()).isNotEmpty();
        assertThat(past.current()).isFalse();
        assertThat(past.suggestions()).isEmpty();
        assertThat(future.suggestions()).isEmpty();
    }

    @Test
    void closedWeekCarriesItsOwnSummary() {
        String subject = "player-week-closed";
        for (int offset = 0; offset < 4; offset++) {
            weakNight(subject, SUNDAY.plusDays(offset));
        }

        WeekResponse closed = characters.week(ref(subject), null, SUNDAY, at(2026, 12, 9));

        assertThat(closed.summary().weekStart()).isEqualTo(SUNDAY);
        assertThat(closed.summary().closed()).isTrue();
    }

    @Test
    void currentWeekCarriesTheLastClosedSummary() {
        String subject = "player-week-last-closed";
        for (int offset = 0; offset < 4; offset++) {
            weakNight(subject, SUNDAY.plusDays(offset));
        }

        WeekResponse current = characters.week(ref(subject), null, null, at(2026, 12, 9));

        assertThat(current.current()).isTrue();
        assertThat(current.start()).isEqualTo(LocalDate.of(2026, 12, 6));
        assertThat(current.summary().weekStart()).isEqualTo(SUNDAY);
    }

    @Test
    void futureWeekHasNoSummary() {
        String subject = "player-week-future";
        goodNight(subject, LocalDate.of(2026, 11, 25));

        WeekResponse future = characters.week(ref(subject), null, LocalDate.of(2026, 12, 13), at(2026, 12, 9));

        assertThat(future.summary()).isNull();
    }

    @Test
    void otherWeeksCarryNoFolgaBalance() {
        String subject = "player-week-folgas";
        goodNight(subject, LocalDate.of(2026, 11, 25));

        WeekResponse current = characters.week(ref(subject), null, null, at(2026, 12, 2));
        WeekResponse past = characters.week(ref(subject), null, SUNDAY.minusWeeks(1), at(2026, 12, 2));

        assertThat(current.habits()).extracting(habit -> habit.folgas()).containsExactly(0, 0, 0);
        assertThat(past.habits()).extracting(habit -> habit.folgas()).containsOnlyNulls();
        assertThat(past.habits()).extracting(habit -> habit.folgaUsed()).containsExactly(0, 0, 0);
        assertThat(past.summary().habits()).extracting(habit -> habit.folgas()).containsOnlyNulls();
    }

    @Test
    void dayNightCarriesTheWakeTimeAndTargetOfTheWakeDay() {
        String subject = "player-week-wake";
        profiles.setTargets(
                ref(subject),
                new TargetsCommand(
                        SUNDAY,
                        null,
                        null,
                        Map.of(DayOfWeek.FRIDAY, LocalTime.of(6, 0), DayOfWeek.SATURDAY, LocalTime.of(8, 0))),
                null,
                WRITTEN);
        // Friday's night, woken on Saturday at 06:25 against Saturday's 08:00 (not Friday's 06:00).
        sleep.record(
                ref(subject),
                new RecordSleepCommand(
                        LocalDate.of(2026, 12, 4),
                        LocalTime.of(23, 0),
                        LocalTime.of(6, 25),
                        3,
                        null,
                        null,
                        NightSource.MCP),
                WRITTEN);

        WeekResponse week = characters.week(ref(subject), null, LocalDate.of(2026, 11, 29), WRITTEN);

        DayNightResponse night = week.days().get(5).night();
        assertThat(night.wokeAt()).isEqualTo("06:25");
        assertThat(night.wakeTarget()).isEqualTo("08:00");
        assertThat(night.wakeDriftMinutes()).isEqualTo(-95);
    }
}
