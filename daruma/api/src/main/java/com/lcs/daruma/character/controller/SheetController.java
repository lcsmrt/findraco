package com.lcs.daruma.character.controller;

import com.lcs.daruma.character.response.SheetResponse;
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
public class SheetController {

    private final CharacterService characterService;

    public SheetController(CharacterService characterService) {
        this.characterService = characterService;
    }

    @Operation(summary = "Reads Ficha: the attributes with tier and progress, the records and the 12-month series")
    @GetMapping(CharacterRoutes.SHEET)
    public ResponseEntity<SheetResponse> getSheet(
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(characterService.sheet(player, timeZone));
    }
}
