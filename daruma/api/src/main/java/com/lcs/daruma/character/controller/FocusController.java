package com.lcs.daruma.character.controller;

import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.request.ChooseFocusRequest;
import com.lcs.daruma.character.response.FociResponse;
import com.lcs.daruma.character.service.FocusService;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Character")
public class FocusController {

    private final FocusService focusService;

    public FocusController(FocusService focusService) {
        this.focusService = focusService;
    }

    @Operation(
            summary = "Chooses a habit to focus on; refused while a current focus is below Estável. "
                    + "Choosing a habit already in focus changes nothing")
    @PostMapping(CharacterRoutes.FOCUS)
    public ResponseEntity<FociResponse> choose(
            @RequestBody @Valid ChooseFocusRequest request, @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(focusService.add(player, habit(request.habit()), NightSource.PWA));
    }

    @Operation(summary = "Releases a habit from the focus; a habit not in focus changes nothing")
    @DeleteMapping(CharacterRoutes.FOCUS + "/{habit}")
    public ResponseEntity<FociResponse> release(@PathVariable String habit, @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(focusService.remove(player, habit(habit), NightSource.PWA));
    }

    private static Habit habit(String word) {
        return Habit.parse(word)
                .orElseThrow(
                        () -> new InvalidValueException("habit", "Hábito desconhecido: use sono, treino ou leitura."));
    }
}
