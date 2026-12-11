package com.lcs.daruma.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
        profiles.setTargets(
                ref(targeted),
                new TargetsCommand(null, null, null, Map.of(DayOfWeek.MONDAY, LocalTime.of(7, 0))),
                null,
                NOW);
        String untargeted = "player-questions-no-target";
        night(untargeted, LocalDate.parse("2026-12-05"), LocalTime.of(22, 40), LocalTime.of(6, 30));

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
}
