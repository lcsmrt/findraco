package com.lcs.daruma.character.controller;

import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.request.AnswerQuestionRequest;
import com.lcs.daruma.character.response.DailyAnswerResponse;
import com.lcs.daruma.character.service.DailyAnswerService;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Character")
public class QuestionController {

    private final DailyAnswerService answerService;

    public QuestionController(DailyAnswerService answerService) {
        this.answerService = answerService;
    }

    @Operation(
            summary = "Closes an open daily question with a negative answer; changes no count. "
                    + "Refused with 409 when no such question is open")
    @PostMapping(CharacterRoutes.QUESTION_ANSWERS)
    public ResponseEntity<DailyAnswerResponse> answer(
            @RequestBody @Valid AnswerQuestionRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        Habit habit = Habit.parse(request.habit())
                .orElseThrow(
                        () -> new InvalidValueException("habit", "Hábito desconhecido: use sono, treino ou leitura."));
        return ResponseEntity.ok(answerService.answer(
                player,
                habit,
                request.day(),
                request.idempotencyKey(),
                NightSource.PWA,
                PlayerZones.parse(timeZone).orElse(null)));
    }
}
