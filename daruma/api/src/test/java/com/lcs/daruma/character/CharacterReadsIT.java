package com.lcs.daruma.character;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.controller.TrainingRoutes;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Every response that carries status, conditions or attributes names the rules version it was derived under. */
class CharacterReadsIT extends AbstractDarumaIT {

    @Test
    void responsesCarryRulesVersionThree() throws Exception {
        for (String route :
                List.of(CharacterRoutes.HOME, CharacterRoutes.SHEET, CharacterRoutes.WEEK, TrainingRoutes.TRAINING)) {
            mockMvc.perform(get(route).with(asPlayer("player-reads")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.rulesVersion").value(9));
        }
    }
}
