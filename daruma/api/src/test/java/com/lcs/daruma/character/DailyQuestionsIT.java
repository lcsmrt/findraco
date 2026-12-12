package com.lcs.daruma.character;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.character.model.RemovalKind;
import com.lcs.daruma.character.service.RemovalService;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.profile.model.TargetsCommand;
import com.lcs.daruma.profile.service.ProfileService;
import com.lcs.daruma.reading.model.RecordReadingCommand;
import com.lcs.daruma.reading.model.SaveBookCommand;
import com.lcs.daruma.reading.response.BookResponse;
import com.lcs.daruma.reading.service.ReadingService;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.service.SleepService;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.DayPlanEntry;
import com.lcs.daruma.training.model.RoutineEntry;
import com.lcs.daruma.training.service.TrainingConfigService;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * The daily questions on Início. The clock is pinned to Monday 2026-12-07 at noon in the default zone, so yesterday
 * (the 6th) is the only day asked about.
 */
@Import(DailyQuestionsIT.FixedClockConfig.class)
class DailyQuestionsIT extends AbstractDarumaIT {

    private static final Instant NOW = Instant.parse("2026-12-07T15:00:00Z");
    private static final LocalDate YESTERDAY = LocalDate.parse("2026-12-06");

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClockConfig {

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SleepService sleep;

    @Autowired
    private ReadingService reading;

    @Autowired
    private TrainingConfigService training;

    @Autowired
    private ProfileService profiles;

    @Autowired
    private RemovalService removals;

    private static PlayerRef ref(String player) {
        return new PlayerRef(ISSUER, player);
    }

    private JsonNode home(String player) throws Exception {
        return objectMapper.readTree(mockMvc.perform(get(CharacterRoutes.HOME).with(asPlayer(player)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    private void night(String player, LocalDate night, LocalTime slept, LocalTime woke) {
        sleep.record(ref(player), new RecordSleepCommand(night, slept, woke, 3, null, null, NightSource.MCP), NOW);
    }

    private BookResponse book(String player) {
        return reading.saveBook(
                ref(player), new SaveBookCommand(null, "Meditações", "Marco Aurélio", 320, "Filosofia", null, 3));
    }

    private void read(String player, BookResponse book, LocalDate day, String key) {
        reading.record(ref(player), new RecordReadingCommand(book.id(), 10, day, key, null, NightSource.MCP), NOW);
    }

    private static List<String> habits(JsonNode questions) {
        return questions.valueStream().map(q -> q.path("habit").asString()).toList();
    }

    @Test
    void homeListsTheOpenQuestions() throws Exception {
        String player = "player-questions-list";
        night(player, LocalDate.parse("2026-12-05"), LocalTime.of(23, 0), LocalTime.of(6, 30));
        BookResponse book = book(player);
        read(player, book, LocalDate.parse("2026-12-03"), "r-old");
        training.saveRoutine(ref(player), "A", "Empurrar", List.of(new RoutineEntry("Supino reto com barra", 3, 8)));
        training.planWeek(ref(player), List.of(new DayPlanEntry(YESTERDAY, "A")));

        JsonNode questions = home(player).path("questions");

        assertThat(habits(questions)).containsExactly("sleep", "training", "reading");
        assertThat(questions.valueStream().map(q -> q.path("when").asString())).containsOnly("ontem");
        assertThat(questions.valueStream().map(q -> q.path("day").asString())).containsOnly("2026-12-06");
        assertThat(questions.get(1).path("routine").path("code").asString()).isEqualTo("A");
        assertThat(questions.get(1).path("routine").path("name").asString()).isEqualTo("Empurrar");
        assertThat(questions.get(2).path("books")).hasSize(1);
        assertThat(questions.get(2).path("books").get(0).path("id").asLong()).isEqualTo(book.id());
        assertThat(questions.get(2).path("books").get(0).path("title").asString())
                .isEqualTo("Meditações");
    }

    @Test
    void theSleepQuestionIsPrefilled() throws Exception {
        String targeted = "player-questions-target";
        night(targeted, LocalDate.parse("2026-12-05"), LocalTime.of(22, 40), LocalTime.of(6, 30));
        night(targeted, LocalDate.parse("2026-12-03"), LocalTime.of(21, 15), LocalTime.of(5, 45));
        profiles.setTargets(
                ref(targeted),
                new TargetsCommand(null, null, null, Map.of(DayOfWeek.MONDAY, LocalTime.of(7, 0))),
                null,
                NOW);
        String untargeted = "player-questions-no-target";
        night(untargeted, LocalDate.parse("2026-12-05"), LocalTime.of(22, 40), LocalTime.of(6, 30));
        night(untargeted, LocalDate.parse("2026-12-03"), LocalTime.of(21, 15), LocalTime.of(5, 45));

        JsonNode withTarget = home(targeted).path("questions").get(0);
        JsonNode withoutTarget = home(untargeted).path("questions").get(0);

        assertThat(withTarget.path("habit").asString()).isEqualTo("sleep");
        assertThat(withTarget.path("slept").asString()).isEqualTo("22:40");
        assertThat(withTarget.path("woke").asString()).isEqualTo("07:00");
        assertThat(withoutTarget.path("slept").asString()).isEqualTo("22:40");
        assertThat(withoutTarget.path("woke").asString()).isEqualTo("06:30");
    }

    @Test
    void removingTheRecordOpensTheQuestionAgain() throws Exception {
        String player = "player-questions-reopen";
        night(player, LocalDate.parse("2026-12-06"), LocalTime.of(23, 0), LocalTime.of(6, 30));
        BookResponse book = book(player);
        read(player, book, LocalDate.parse("2026-12-03"), "r-old");
        read(player, book, YESTERDAY, "r-yesterday");

        assertThat(home(player).path("questions")).isEmpty();

        removals.remove(ref(player), RemovalKind.READING, "r-yesterday", NOW.plusSeconds(60));

        assertThat(habits(home(player).path("questions"))).containsExactly("reading");
    }

    private ResultActions answer(String player, String habit, LocalDate day) throws Exception {
        return mockMvc.perform(post(CharacterRoutes.QUESTION_ANSWERS)
                .with(asPlayer(player))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"habit\":\"" + habit + "\",\"day\":\"" + day + "\"}"));
    }

    private JsonNode read(String route, String player) throws Exception {
        return objectMapper.readTree(mockMvc.perform(get(route).with(asPlayer(player)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    /** A night and a book read before yesterday, so yesterday asks only about the reading. */
    private BookResponse readerAskedAboutReading(String player) {
        night(player, YESTERDAY, LocalTime.of(23, 0), LocalTime.of(6, 30));
        BookResponse book = book(player);
        read(player, book, LocalDate.parse("2026-12-03"), "r-old");
        return book;
    }

    @Test
    void aNegativeAnswerClosesTheQuestion() throws Exception {
        String player = "player-questions-answer";
        readerAskedAboutReading(player);
        assertThat(habits(home(player).path("questions"))).containsExactly("reading");

        answer(player, "reading", YESTERDAY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.habit").value("reading"))
                .andExpect(jsonPath("$.day").value("2026-12-06"));

        assertThat(home(player).path("questions")).isEmpty();
        assertThat(count("daily_answers WHERE habit = 'reading' AND day = DATE '2026-12-06' AND source = 'pwa'"))
                .isOne();
    }

    @Test
    void aNegativeAnswerChangesNoCount() throws Exception {
        String player = "player-questions-no-count";
        readerAskedAboutReading(player);
        JsonNode homeBefore = home(player);
        JsonNode sheetBefore = read(CharacterRoutes.SHEET, player);
        JsonNode weekBefore = read(CharacterRoutes.WEEK + "?start=2026-12-06", player);

        answer(player, "reading", YESTERDAY).andExpect(status().isOk());

        JsonNode homeAfter = home(player);
        assertThat(homeAfter.path("habits")).isEqualTo(homeBefore.path("habits"));
        assertThat(homeAfter.path("maturity")).isEqualTo(homeBefore.path("maturity"));
        assertThat(homeAfter.path("energia")).isEqualTo(homeBefore.path("energia"));
        assertThat(read(CharacterRoutes.SHEET, player)).isEqualTo(sheetBefore);
        assertThat(read(CharacterRoutes.WEEK + "?start=2026-12-06", player)).isEqualTo(weekBefore);
    }

    @Test
    void answeringAClosedQuestionIsRefused() throws Exception {
        String player = "player-questions-closed";
        readerAskedAboutReading(player);
        answer(player, "reading", YESTERDAY).andExpect(status().isOk());

        answer(player, "reading", YESTERDAY)
                .andExpect(problem(HttpStatus.CONFLICT, "question-not-open"))
                .andExpect(jsonPath("$.detail").value("Não há pergunta aberta para esse dia."));
        answer(player, "training", YESTERDAY)
                .andExpect(problem(HttpStatus.CONFLICT, "question-not-open"))
                .andExpect(jsonPath("$.detail").value("Não há pergunta aberta para esse dia."));

        assertThat(count("daily_answers")).isOne();
    }

    @Test
    void answeringUsesTheRequestZone() throws Exception {
        String player = "player-questions-zone";
        readerAskedAboutReading(player);
        LocalDate today = LocalDate.parse("2026-12-07");
        String body = "{\"habit\":\"reading\",\"day\":\"" + today + "\"}";

        // 15:00Z is noon in São Paulo (today's reading is not open) and 00:00 of the 8th in Tokyo (it is)
        mockMvc.perform(post(CharacterRoutes.QUESTION_ANSWERS)
                        .with(asPlayer(player))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(problem(HttpStatus.CONFLICT, "question-not-open"));
        mockMvc.perform(post(CharacterRoutes.QUESTION_ANSWERS)
                        .with(asPlayer(player))
                        .header("Time-Zone", "Asia/Tokyo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.day").value("2026-12-07"));
    }

    @Test
    void retryingAnAnswerWithItsKeyAnswersTheStoredOne() throws Exception {
        String player = "player-questions-retry";
        readerAskedAboutReading(player);
        String body = "{\"habit\":\"reading\",\"day\":\"" + YESTERDAY + "\",\"idempotencyKey\":\"k-retry\"}";

        for (int attempt = 0; attempt < 2; attempt++) {
            mockMvc.perform(post(CharacterRoutes.QUESTION_ANSWERS)
                            .with(asPlayer(player))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.habit").value("reading"))
                    .andExpect(jsonPath("$.day").value("2026-12-06"));
        }

        assertThat(count("daily_answers")).isOne();
    }

    @Test
    void aRecordAfterANegativeAnswerCounts() throws Exception {
        String player = "player-questions-after";
        BookResponse book = readerAskedAboutReading(player);
        answer(player, "reading", YESTERDAY).andExpect(status().isOk());
        int before = readingDays(player);

        read(player, book, YESTERDAY, "r-yesterday");

        assertThat(before).isZero();
        assertThat(readingDays(player)).isOne();
    }

    /** The days of reading that count in the week that started yesterday (a Sunday). */
    private int readingDays(String player) throws Exception {
        return read(CharacterRoutes.WEEK + "?start=2026-12-06", player)
                .path("habits")
                .valueStream()
                .filter(h -> h.path("habit").asString().equals("reading"))
                .findFirst()
                .orElseThrow()
                .path("done")
                .asInt();
    }
}
