package com.lcs.daruma.character.controller;

import com.lcs.daruma.character.response.HomeResponse;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.night.model.PlayerZones;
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
public class HomeController {

    private final CharacterService characterService;

    public HomeController(CharacterService characterService) {
        this.characterService = characterService;
    }

    @Operation(summary = "Reads Início: the companion, status, conditions, today and the habits' week")
    @GetMapping(CharacterRoutes.HOME)
    public ResponseEntity<HomeResponse> getHome(
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(characterService.home(player, timeZone));
    }
}
