package com.lcs.daruma.character;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.service.SleepService;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Choosing and releasing the focus habits: the Estável rule, the repeat and the release. */
class FocusIT extends AbstractDarumaIT {

    private static final String REFUSAL = "Seu foco atual ainda não está Estável.";

    @Autowired
    private SleepService sleep;

    @Autowired
    private ObjectMapper objectMapper;

    private ResultActions choose(String player, String habit) throws Exception {
        return mockMvc.perform(post(CharacterRoutes.FOCUS)
                .with(asPlayer(player))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("habit", habit))));
    }

    /** The foci an answer carries; fails when the answer is not a 200. */
    private List<String> foci(ResultActions answer) throws Exception {
        String body =
                answer.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return objectMapper
                .readTree(body)
                .path("foci")
                .valueStream()
                .map(JsonNode::asString)
                .toList();
    }

    private ResultActions release(String player, String habit) throws Exception {
        return mockMvc.perform(delete(CharacterRoutes.FOCUS + "/" + habit).with(asPlayer(player)));
    }

    /** Five closed weeks of seven good nights, each recorded the next noon: 35 points of Sono, Estável. */
    private void stableSono(String player) {
        LocalDate monday = gameToday().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        for (LocalDate night = monday.minusWeeks(5); night.isBefore(monday); night = night.plusDays(1)) {
            sleep.record(
                    new PlayerRef(ISSUER, player),
                    new RecordSleepCommand(
                            night, LocalTime.of(23, 0), LocalTime.of(6, 30), 3, null, null, NightSource.MCP),
                    night.plusDays(1).atTime(12, 0).atZone(PlayerZones.DEFAULT).toInstant());
        }
    }

    @Test
    void choosingAFocusAddsItWhenEveryFocusIsStable() throws Exception {
        String player = "player-focus-add";

        assertThat(foci(choose(player, "training"))).containsExactly("training");
        assertThat(foci(release(player, "training"))).isEmpty();
        stableSono(player);
        assertThat(foci(choose(player, "sleep"))).containsExactly("sleep");
        assertThat(foci(choose(player, "reading"))).containsExactly("sleep", "reading");
    }

    @Test
    void choosingAFocusWhileOneIsBelowEstavelIsRefused() throws Exception {
        String player = "player-focus-refused";
        foci(choose(player, "training"));

        choose(player, "reading")
                .andExpect(problem(HttpStatus.CONFLICT, "focus-not-stable"))
                .andExpect(jsonPath("$.detail").value(REFUSAL));

        assertThat(count("focus_facts")).isEqualTo(1);
    }

    @Test
    void choosingACurrentFocusAgainChangesNothing() throws Exception {
        String player = "player-focus-repeat";
        foci(choose(player, "training"));

        assertThat(foci(choose(player, "treino"))).containsExactly("training");

        assertThat(count("focus_facts")).isEqualTo(1);
    }

    @Test
    void removingAFocusDropsIt() throws Exception {
        String player = "player-focus-remove";
        foci(choose(player, "training"));

        assertThat(foci(release(player, "training"))).isEmpty();
        assertThat(foci(release(player, "reading"))).isEmpty();
        assertThat(foci(choose(player, "reading"))).containsExactly("reading");

        assertThat(count("focus_facts")).isEqualTo(3);
    }

    @Test
    void withoutASessionTheFocusRoutesAnswerUnauthenticated() throws Exception {
        mockMvc.perform(post(CharacterRoutes.FOCUS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"habit\":\"training\"}"))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
        mockMvc.perform(delete(CharacterRoutes.FOCUS + "/training"))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
    }
}
