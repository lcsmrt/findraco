package com.lcs.daruma.score.controller;

import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.score.response.CharacterResponse;
import com.lcs.daruma.score.service.ScoreService;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Character")
public class CharacterController {

    private final ScoreService scoreService;

    public CharacterController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @Operation(summary = "Reads the character and the current week")
    @GetMapping(ScoreRoutes.CHARACTER)
    public ResponseEntity<CharacterResponse> getCharacter(
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(scoreService.character(player, timeZone));
    }
}
