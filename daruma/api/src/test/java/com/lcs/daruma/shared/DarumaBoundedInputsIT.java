package com.lcs.daruma.shared;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.lcs.daruma.checkin.controller.CheckinRoutes;
import com.lcs.daruma.profile.controller.ProfileRoutes;
import com.lcs.daruma.sleep.controller.SleepRoutes;
import com.lcs.daruma.support.AbstractIntegrationTest;
import com.lcs.daruma.support.DarumaProblemMatchers;
import com.lcs.daruma.support.DarumaTokens;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;

/** Every Daruma input is bounded: one request per bound class answers 422 on the offending field. */
class DarumaBoundedInputsIT extends AbstractIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JWKSource<SecurityContext> jwkSource;

    @Test
    void aDarumaIdempotencyKeyLongerThanItsBoundIsRefused() throws Exception {
        mockMvc.perform(post(SleepRoutes.SLEEP)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + DarumaTokens.api(jwkSource, "bounded-player"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "slept",
                                "23:00",
                                "woke",
                                "07:00",
                                "wakeFeeling",
                                4,
                                "idempotencyKey",
                                "k".repeat(65)))))
                .andExpect(DarumaProblemMatchers.problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("idempotencyKey"))
                .andExpect(jsonPath("$.errors[0].code").value("Size"));
    }

    @Test
    void aDarumaCheckinWithMoreAnswersThanItsBoundIsRefused() throws Exception {
        Map<String, Object> answer = Map.of("condition", "DOR_MUSCULAR", "muscleGroup", "PEITO", "still", false);

        mockMvc.perform(post(CheckinRoutes.CHECKIN)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + DarumaTokens.api(jwkSource, "bounded-player"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "sleepQuality", 3,
                                "stress", 3,
                                "fatigue", 3,
                                "soreness", 3,
                                "answers", java.util.Collections.nCopies(11, answer)))))
                .andExpect(DarumaProblemMatchers.problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("answers"))
                .andExpect(jsonPath("$.errors[0].code").value("Size"));
    }

    @Test
    void aDarumaCompanionLongerThanItsBoundIsRefused() throws Exception {
        mockMvc.perform(put(ProfileRoutes.COMPANION)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + DarumaTokens.api(jwkSource, "bounded-player"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("companion", "c".repeat(4)))))
                .andExpect(DarumaProblemMatchers.problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                .andExpect(jsonPath("$.errors[?(@.field=='companion' && @.code=='Size')]")
                        .exists());
    }
}
