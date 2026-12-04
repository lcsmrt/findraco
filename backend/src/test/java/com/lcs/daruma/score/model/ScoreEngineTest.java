package com.lcs.daruma.score.model;

import static com.lcs.daruma.night.model.NightResult.FALHEI;
import static com.lcs.daruma.night.model.NightResult.FIZ;
import static com.lcs.daruma.night.model.NightResult.FOLGA;
import static com.lcs.daruma.night.model.NightResult.REMOVIDA;
import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.pause.model.PauseRange;
import com.lcs.daruma.score.model.Score.OpenNight;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Weeks used: Mon 2026-12-07 to Sun 2026-12-13 (the "first week"), which closes at 23:59 of Mon 2026-12-14, and the
 * week of 2026-12-14.
 */
class ScoreEngineTest {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    private static LocalDate day(String date) {
        return LocalDate.parse(date);
    }

    /** A fact recorded at 21:00 of its own night, so facts of different nights never compete. */
    private static NightFact fact(long id, String night, NightResult result) {
        return new NightFact(
                id,
                day(night),
                result,
                day(night).atTime(21, 0).atZone(SAO_PAULO).toInstant());
    }

    private static NightFact fact(long id, String night, NightResult result, String recordedAt) {
        return new NightFact(
                id,
                day(night),
                result,
                LocalDateTime.parse(recordedAt).atZone(SAO_PAULO).toInstant());
    }

    /** Facts numbered in the order given, one result per night from {@code firstNight} on; a null leaves the night unrecorded. */
    private static List<NightFact> run(String firstNight, NightResult... results) {
        List<NightFact> facts = new ArrayList<>();
        for (int i = 0; i < results.length; i++) {
            if (results[i] != null) {
                facts.add(fact(i + 1L, day(firstNight).plusDays(i).toString(), results[i]));
            }
        }
        return facts;
    }

    private static Score score(String now, List<NightFact> facts) {
        return score(now, facts, List.of(), 1, Rules.CURRENT);
    }

    private static Score score(String now, List<NightFact> facts, List<PauseRange> pauses, int floor, Rules rules) {
        ZonedDateTime at = LocalDateTime.parse(now).atZone(SAO_PAULO);
        NightClock clock = new NightClock(at.toInstant(), SAO_PAULO);
        return ScoreEngine.score(
                new ScoreInput(facts, pauses, clock.currentNight(), clock.gameToday(), at, floor), rules);
    }

    private static Rules withXpPerFiz(int xpPerFiz) {
        Rules current = Rules.CURRENT;
        return new Rules(
                current.version() + 1,
                xpPerFiz,
                current.returnBonus(),
                current.returnWindowNights(),
                current.weeklyBonus(),
                current.weeklyGoal(),
                current.hpPerFailure(),
                current.hpWindowNights(),
                current.levelCostStep());
    }

    @Test
    void scoreIsDerivedFromFactsAndRules() {
        List<NightFact> facts = run("2026-12-07", FIZ, FIZ, FALHEI, FIZ, FIZ);

        Score score = score("2026-12-11T23:00", facts);

        // four fiz (40) plus the return bonus for Thursday answering Wednesday's falhei
        assertThat(score.xp()).isEqualTo(50);
        assertThat(score.level()).isEqualTo(2);
        assertThat(score.xpIntoLevel()).isZero();
        assertThat(score.xpForNextLevel()).isEqualTo(100);
        assertThat(score.hp()).isEqualTo(85);
        assertThat(score.week().done()).isEqualTo(4);
        assertThat(score.week().goal()).isEqualTo(5);
        assertThat(score.week().nights())
                .extracting(Score.WeekNight::state)
                .containsExactly(
                        NightState.FIZ,
                        NightState.FIZ,
                        NightState.FALHEI,
                        NightState.FIZ,
                        NightState.FIZ,
                        NightState.SEM_REGISTRO,
                        NightState.SEM_REGISTRO);

        Score underOtherRules = score("2026-12-11T23:00", facts, List.of(), 1, withXpPerFiz(20));
        assertThat(underOtherRules.xp()).isEqualTo(90);
    }

    @Test
    void emptyPlayerIsLevelOneWithFullHpAndSevenNightsWithoutRecord() {
        Score score = score("2026-12-09T10:00", List.of());

        assertThat(score.xp()).isZero();
        assertThat(score.level()).isEqualTo(1);
        assertThat(score.xpIntoLevel()).isZero();
        assertThat(score.xpForNextLevel()).isEqualTo(50);
        assertThat(score.hp()).isEqualTo(100);
        assertThat(score.week().nights())
                .hasSize(7)
                .extracting(Score.WeekNight::state)
                .containsOnly(NightState.SEM_REGISTRO);
    }

    @Test
    void levelCurveCostsFiftyTimesTheLevelForEachStep() {
        // One fiz alone earns no weekly bonus, so its XP is exactly xpPerFiz.
        List<NightFact> oneFiz = run("2026-12-07", FIZ);

        assertThat(levelAfter(49, oneFiz)).containsExactly(1, 49, 50);
        assertThat(levelAfter(50, oneFiz)).containsExactly(2, 0, 100);
        assertThat(levelAfter(500, oneFiz)).containsExactly(5, 0, 250);
        assertThat(levelAfter(2249, oneFiz)).containsExactly(9, 449, 450);
        assertThat(levelAfter(2250, oneFiz)).containsExactly(10, 0, 500);
    }

    private static List<Integer> levelAfter(int xp, List<NightFact> facts) {
        Score score = score("2026-12-08T10:00", facts, List.of(), 1, withXpPerFiz(xp));
        return List.of(score.level(), score.xpIntoLevel(), score.xpForNextLevel());
    }

    @Test
    void levelNeverFallsBelowTheHighestReached() {
        Score score = score("2026-12-08T10:00", run("2026-12-07", FIZ), List.of(), 3, Rules.CURRENT);

        assertThat(score.xp()).isEqualTo(10);
        assertThat(score.level()).isEqualTo(3);
        assertThat(score.xpIntoLevel()).isZero();
        assertThat(score.xpForNextLevel()).isEqualTo(150);
    }

    @Test
    void newestFactOfANightWinsAndAnEqualInstantFallsToTheHigherId() {
        List<NightFact> facts = List.of(
                fact(1, "2026-12-07", FIZ, "2026-12-07T21:00"),
                fact(2, "2026-12-07", FALHEI, "2026-12-08T09:00"),
                fact(3, "2026-12-08", FIZ, "2026-12-08T21:00"),
                fact(4, "2026-12-08", FALHEI, "2026-12-08T21:00"));

        Score score = score("2026-12-09T10:00", facts);

        assertThat(score.week().nights())
                .extracting(Score.WeekNight::state)
                .startsWith(NightState.FALHEI, NightState.FALHEI);
        assertThat(score.xp()).isZero();
        assertThat(score.hp()).isEqualTo(70);
    }

    @Test
    void aWithdrawnFolgaReadsAsNoFact() {
        List<NightFact> facts = List.of(
                fact(1, "2026-12-08", FOLGA, "2026-12-05T10:00"), fact(2, "2026-12-08", REMOVIDA, "2026-12-06T10:00"));

        Score score = score("2026-12-09T10:00", facts);

        assertThat(score.week().nights().get(1).state()).isEqualTo(NightState.SEM_REGISTRO);
    }

    @Test
    void lateRecordScoresLikeOnTime() {
        List<NightFact> onTime = List.of(
                fact(1, "2026-12-07", FIZ, "2026-12-07T22:00"), fact(2, "2026-12-08", FALHEI, "2026-12-08T23:00"));
        List<NightFact> late = List.of(
                fact(1, "2026-12-07", FIZ, "2026-12-14T10:00"), fact(2, "2026-12-08", FALHEI, "2026-12-14T10:01"));

        assertThat(score("2026-12-14T12:00", late)).isEqualTo(score("2026-12-14T12:00", onTime));
    }

    @Test
    void returnBonusOncePerWeek() {
        // falhei Mon, fiz Tue (+10), falhei Wed, fiz Thu: the week already had its return bonus.
        Score sameWeek = score("2026-12-13T10:00", run("2026-12-07", FALHEI, FIZ, FALHEI, FIZ));
        assertThat(sameWeek.xp()).isEqualTo(2 * 10 + 10);

        // The window is two nights: a fiz three nights after the falhei is not a return.
        Score tooLate = score("2026-12-13T10:00", run("2026-12-07", FALHEI, null, null, FIZ));
        assertThat(tooLate.xp()).isEqualTo(10);

        // Only the first fiz after a falhei answers it.
        Score firstFizOnly = score("2026-12-13T10:00", run("2026-12-07", FALHEI, FIZ, FIZ));
        assertThat(firstFizOnly.xp()).isEqualTo(2 * 10 + 10);

        // The bonus belongs to the week of the fiz night, so a falhei on Sunday is answered in the next week.
        Score acrossWeeks = score("2026-12-15T10:00", run("2026-12-13", FALHEI, FIZ, FIZ));
        assertThat(acrossWeeks.xp()).isEqualTo(2 * 10 + 10);
    }

    @Test
    void weeklyBonusThirtyOnceAtFive() {
        assertThat(score("2026-12-13T10:00", run("2026-12-07", FIZ, FIZ, FIZ, FIZ))
                        .xp())
                .as("four nights earn no weekly bonus")
                .isEqualTo(40);
        assertThat(score("2026-12-13T10:00", run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ))
                        .xp())
                .as("five nights earn 50 + 30")
                .isEqualTo(80);
        assertThat(score("2026-12-13T10:00", run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ, FIZ))
                        .xp())
                .as("a sixth night adds its 10 and no second bonus")
                .isEqualTo(90);
        assertThat(score("2026-12-13T10:00", run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ, FOLGA))
                        .xp())
                .as("a folga is not a fiz")
                .isEqualTo(80);
    }

    @Test
    void aCorrectionOfAnotherNightKeepsTheWeeklyBonusOnce() {
        List<NightFact> facts = new ArrayList<>(run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ, FIZ));
        facts.add(fact(7, "2026-12-12", FALHEI, "2026-12-13T09:00"));

        // five fiz (50) and the bonus, once; Saturday's falhei is not answered because Sunday has no fact yet
        assertThat(score("2026-12-13T10:00", facts).xp()).isEqualTo(80);
    }

    @Test
    void closedSemRegistroNightVoidsWeeklyBonus() {
        List<NightFact> fiveFizAndAFolga = run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ, FOLGA);

        assertThat(score("2026-12-14T23:59", fiveFizAndAFolga).xp())
                .as("while the week is open the bonus counts provisionally")
                .isEqualTo(80);
        assertThat(score("2026-12-15T00:00", fiveFizAndAFolga).xp())
                .as("closed with Sunday unrecorded: nightly XP stays, the bonus goes")
                .isEqualTo(50);

        List<NightFact> sundayRecorded = run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ, FOLGA, FALHEI);
        assertThat(score("2026-12-15T00:00", sundayRecorded).xp())
                .as("every night recorded: the bonus stays after the close")
                .isEqualTo(80);
    }

    @Test
    void correctionBelowGoalRemovesBonus() {
        List<NightFact> facts = new ArrayList<>(run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ));
        assertThat(score("2026-12-13T10:00", facts).xp()).isEqualTo(80);

        facts.add(fact(6, "2026-12-09", FALHEI, "2026-12-13T09:00"));

        // four fiz (40) and the return bonus of Thursday answering the corrected Wednesday; the 30 is gone
        assertThat(score("2026-12-13T10:00", facts).xp()).isEqualTo(50);
    }

    @Test
    void pausedNightNeitherCountsNorCostsHp() {
        List<NightFact> facts = List.of(fact(1, "2026-12-09", FALHEI), fact(2, "2026-12-10", FIZ));
        List<PauseRange> pause = List.of(new PauseRange(day("2026-12-09"), day("2026-12-10")));

        Score score = score("2026-12-11T10:00", facts, pause, 1, Rules.CURRENT);

        assertThat(score.hp()).isEqualTo(100);
        assertThat(score.xp()).isZero();
        assertThat(score.week().done()).isZero();
        assertThat(score.week().nights().get(2).state()).isEqualTo(NightState.PAUSA);
        assertThat(score.week().nights().get(3).state()).isEqualTo(NightState.PAUSA);
    }

    @Test
    void pausedWeekScalesGoals() {
        // Two paused nights leave five: the goal is round(5 x 5 / 7) = 4, so four fiz earn the weekly bonus.
        List<PauseRange> twoPaused = List.of(new PauseRange(day("2026-12-12"), day("2026-12-13")));
        Score reached = score("2026-12-13T10:00", run("2026-12-07", FIZ, FIZ, FIZ, FIZ), twoPaused, 1, Rules.CURRENT);
        assertThat(reached.week().goal()).isEqualTo(4);
        assertThat(reached.xp()).isEqualTo(40 + 30);

        // Four paused nights leave three: round(5 x 3 / 7) = 2.
        List<PauseRange> fourPaused = List.of(new PauseRange(day("2026-12-10"), day("2026-12-13")));
        assertThat(score("2026-12-09T10:00", List.of(), fourPaused, 1, Rules.CURRENT)
                        .week()
                        .goal())
                .isEqualTo(2);

        // Six paused nights leave one: round(5 / 7) = 1.
        List<PauseRange> sixPaused = List.of(new PauseRange(day("2026-12-08"), day("2026-12-13")));
        assertThat(score("2026-12-07T10:00", List.of(), sixPaused, 1, Rules.CURRENT)
                        .week()
                        .goal())
                .isEqualTo(1);

        // A fully paused week has goal 0, and nothing in it earns the weekly bonus.
        List<PauseRange> allPaused = List.of(new PauseRange(day("2026-12-07"), day("2026-12-13")));
        Score paused =
                score("2026-12-10T10:00", run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ), allPaused, 1, Rules.CURRENT);
        assertThat(paused.week().goal()).isZero();
        assertThat(paused.week().done()).isZero();
        assertThat(paused.xp()).isZero();
    }

    @Test
    void pausedNightCountsAsRecordedWhenTheWeekCloses() {
        List<PauseRange> pause = List.of(new PauseRange(day("2026-12-13"), day("2026-12-13")));

        // Sunday is paused, so the week closes with every night accounted for and keeps its bonus.
        Score score =
                score("2026-12-15T10:00", run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ, FOLGA), pause, 1, Rules.CURRENT);

        assertThat(score.xp()).isEqualTo(80);
    }

    @Test
    void semRegistroCostsNothing() {
        // Wednesday 04:00 has passed with Monday and Tuesday unrecorded.
        Score score = score("2026-12-09T05:00", run("2026-12-09", FIZ));

        assertThat(score.xp()).isEqualTo(10);
        assertThat(score.hp()).isEqualTo(100);
        assertThat(score.week().nights().get(0).state()).isEqualTo(NightState.SEM_REGISTRO);
        assertThat(score.week().nights().get(1).state()).isEqualTo(NightState.SEM_REGISTRO);
    }

    @Test
    void hpCountsFalheiOnTheSevenNightsEndingAtTheCurrentNight() {
        // Current night is 2026-12-10, so the window is 12-04 through 12-10.
        List<NightFact> facts = List.of(
                fact(1, "2026-12-03", FALHEI),
                fact(2, "2026-12-04", FALHEI),
                fact(3, "2026-12-10", FALHEI),
                fact(4, "2026-12-06", FOLGA));

        assertThat(score("2026-12-10T21:00", facts).hp()).isEqualTo(100 - 2 * 15);
    }

    @Test
    void hpStopsAtZero() {
        Score score =
                score("2026-12-13T21:00", run("2026-12-07", FALHEI, FALHEI, FALHEI, FALHEI, FALHEI, FALHEI, FALHEI));

        assertThat(score.hp()).isZero();
    }

    @Test
    void openWeekListsUnrecordedNightsWithDeadline() {
        // Monday 21:00: the first week closes in under three hours with Saturday and Sunday unrecorded.
        List<NightFact> facts = run("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ);

        List<OpenNight> open = score("2026-12-14T21:00", facts).openNights();

        ZonedDateTime firstWeekDeadline = ZonedDateTime.of(2026, 12, 14, 23, 59, 0, 0, SAO_PAULO);
        ZonedDateTime secondWeekDeadline = ZonedDateTime.of(2026, 12, 21, 23, 59, 0, 0, SAO_PAULO);
        assertThat(open)
                .containsExactly(
                        new OpenNight(day("2026-12-12"), firstWeekDeadline),
                        new OpenNight(day("2026-12-13"), firstWeekDeadline),
                        new OpenNight(day("2026-12-14"), secondWeekDeadline));

        assertThat(score("2026-12-15T09:00", facts).openNights())
                .as("the first week is closed and lists nothing; Tuesday's night has not started")
                .containsExactly(new OpenNight(day("2026-12-14"), secondWeekDeadline));
    }

    @Test
    void openNightsLeaveOutPausedAndNotYetStartedNights() {
        List<PauseRange> pause = List.of(new PauseRange(day("2026-12-08"), day("2026-12-08")));

        Score score = score("2026-12-09T10:00", run("2026-12-07", FIZ), pause, 1, Rules.CURRENT);

        assertThat(score.openNights()).isEmpty();
    }
}
