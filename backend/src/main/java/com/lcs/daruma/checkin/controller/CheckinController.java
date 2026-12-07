package com.lcs.daruma.checkin.controller;

import com.lcs.daruma.checkin.model.RecordCheckinCommand;
import com.lcs.daruma.checkin.model.SleepQualityScale;
import com.lcs.daruma.checkin.model.StillAnswer;
import com.lcs.daruma.checkin.request.RecordCheckinRequest;
import com.lcs.daruma.checkin.response.CheckinResponse;
import com.lcs.daruma.checkin.service.CheckinFeedbackService;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Check-in")
public class CheckinController {

    private final CheckinFeedbackService recordFeedback;

    public CheckinController(CheckinFeedbackService recordFeedback) {
        this.recordFeedback = recordFeedback;
    }

    @Operation(summary = "Records the morning check-in for the game day; a later one the same day supersedes it")
    @PostMapping(CheckinRoutes.CHECKIN)
    public ResponseEntity<CheckinResponse> recordCheckin(
            @RequestBody @Valid RecordCheckinRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        List<StillAnswer> answers = request.answers() == null
                ? List.of()
                : request.answers().stream()
                        .map(answer -> new StillAnswer(answer.condition(), answer.muscleGroup(), answer.still()))
                        .toList();
        return ResponseEntity.ok(recordFeedback.recordCheckin(
                player,
                new RecordCheckinCommand(
                        request.day(),
                        SleepQualityScale.toStored(request.sleepQuality()),
                        request.stress(),
                        request.fatigue(),
                        request.soreness(),
                        answers,
                        request.idempotencyKey(),
                        PlayerZones.parse(timeZone).orElse(null),
                        NightSource.PWA)));
    }
}
