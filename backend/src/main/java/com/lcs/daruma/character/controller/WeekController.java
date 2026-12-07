package com.lcs.daruma.character.controller;

import com.lcs.daruma.character.response.WeekResponse;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Character")
public class WeekController {

    private final CharacterService characterService;

    public WeekController(CharacterService characterService) {
        this.characterService = characterService;
    }

    @Operation(summary = "Reads Semana: the agenda, the habits against their targets, suggestions and the summary")
    @GetMapping(CharacterRoutes.WEEK)
    public ResponseEntity<WeekResponse> getWeek(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(characterService.week(player, timeZone, start));
    }
}
