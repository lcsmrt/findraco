package com.lcs.daruma.night.controller;

import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.model.RecordNightCommand;
import com.lcs.daruma.night.request.RecordNightRequest;
import com.lcs.daruma.night.response.RecordNightResponse;
import com.lcs.daruma.night.service.NightService;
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
@Tag(name = "Nights")
public class NightController {

    private final NightService nightService;

    public NightController(NightService nightService) {
        this.nightService = nightService;
    }

    /** Answers 200 even for a first record: a retry with the same idempotency key answers the stored fact. */
    @Operation(summary = "Records a night (or corrects it) and answers the XP earned and the character")
    @PostMapping(NightRoutes.NIGHT)
    public ResponseEntity<RecordNightResponse> recordNight(
            @RequestBody @Valid RecordNightRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        RecordNightCommand command = new RecordNightCommand(
                request.night(),
                request.result(),
                request.idempotencyKey(),
                PlayerZones.parse(timeZone).orElse(null),
                NightSource.PWA);
        return ResponseEntity.ok(nightService.record(player, command));
    }
}
