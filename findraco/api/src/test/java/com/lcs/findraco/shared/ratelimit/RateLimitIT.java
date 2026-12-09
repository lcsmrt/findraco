package com.lcs.findraco.shared.ratelimit;

import static com.lcs.findraco.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.transaction.controller.ImportRoutes;
import com.lcs.findraco.user.model.User;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Each limited route answers 429 with {@code Retry-After} once its limit is used up. The limits here are
 * tight; every test uses addresses and e-mails of its own because the buckets live as long as the context.
 */
@TestPropertySource(properties = {"app.rate-limit.import-user.capacity=2"})
class RateLimitIT extends AbstractIntegrationTest {

    private ResultActions importCsv(Plan plan, User user) throws Exception {
        MockMultipartFile file =
                new MockMultipartFile("file", "nubank.csv", "text/csv", "header\n".getBytes(StandardCharsets.UTF_8));
        return mockMvc.perform(
                multipart(ImportRoutes.DRAFT, plan.getId()).file(file).with(testSessions.asUser(user)));
    }

    private static void assertRefused(ResultActions result) throws Exception {
        result.andExpect(problem(HttpStatus.TOO_MANY_REQUESTS, "rate-limited"));
        String retryAfter = result.andReturn().getResponse().getHeader("Retry-After");
        assertThat(retryAfter).isNotNull();
        assertThat(Long.parseLong(retryAfter)).isPositive();
    }

    @Test
    void csvImportIsLimitedPerUser() throws Exception {
        User user = fixtures.aUser();
        Plan plan = fixtures.aPlan(user);
        User other = fixtures.aUser();
        Plan otherPlan = fixtures.aPlan(other);

        importCsv(plan, user);
        importCsv(plan, user);

        assertRefused(importCsv(plan, user));
        importCsv(otherPlan, other).andExpect(header().doesNotExist("Retry-After"));
    }
}
