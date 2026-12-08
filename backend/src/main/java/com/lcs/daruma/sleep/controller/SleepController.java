package com.lcs.daruma.sleep.controller;

import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.request.RecordSleepRequest;
import com.lcs.daruma.sleep.response.SleepRecordedResponse;
import com.lcs.daruma.sleep.service.SleepFeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Sleep")
public class SleepController {

    private final SleepFeedbackService recordFeedback;

    public SleepController(SleepFeedbackService recordFeedback) {
        this.recordFeedback = recordFeedback;
    }

    /** Answers 200 even for a first record: a retry with the same idempotency key answers the stored night. */
    @Operation(summary = "Records a night (or corrects it) and answers its points")
    @PostMapping(SleepRoutes.SLEEP)
    public ResponseEntity<SleepRecordedResponse> recordSleep(
            @RequestBody @Valid RecordSleepRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(recordFeedback.recordNight(
                player,
                new RecordSleepCommand(
                        request.night(),
                        request.slept(),
                        request.woke(),
                        request.wakeFeeling(),
                        request.idempotencyKey(),
                        PlayerZones.parse(timeZone).orElse(null),
                        NightSource.PWA)));
    }
}
