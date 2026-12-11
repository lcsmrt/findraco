package com.lcs.daruma.reading.controller;

import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.reading.model.RecordReadingCommand;
import com.lcs.daruma.reading.request.RecordReadingRequest;
import com.lcs.daruma.reading.response.ReadingRecordedResponse;
import com.lcs.daruma.reading.service.ReadingService;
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
@Tag(name = "Reading")
public class ReadingController {

    private final ReadingService readingService;

    public ReadingController(ReadingService readingService) {
        this.readingService = readingService;
    }

    @Operation(summary = "Records the pages read of a book on a day (or corrects the reading of a key)")
    @PostMapping(ReadingRoutes.READINGS)
    public ResponseEntity<ReadingRecordedResponse> record(
            @RequestBody @Valid RecordReadingRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(readingService.record(
                player,
                new RecordReadingCommand(
                        request.bookId(),
                        request.pages(),
                        request.day(),
                        request.key(),
                        PlayerZones.parse(timeZone).orElse(null),
                        NightSource.PWA)));
    }
}
