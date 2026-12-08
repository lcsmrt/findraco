package com.lcs.daruma.training.controller;

import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.training.response.RegisterResponse;
import com.lcs.daruma.training.response.TrainingResponse;
import com.lcs.daruma.training.service.RegisterService;
import com.lcs.daruma.training.service.TrainingReadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Training")
public class TrainingController {

    private final TrainingReadService trainingReadService;

    private final RegisterService registerService;

    public TrainingController(TrainingReadService trainingReadService, RegisterService registerService) {
        this.trainingReadService = trainingReadService;
        this.registerService = registerService;
    }

    @Operation(summary = "Reads Treino: gyms, routines, the last sessions with rendimento and the progression")
    @GetMapping(TrainingRoutes.TRAINING)
    public ResponseEntity<TrainingResponse> getTraining(
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(trainingReadService.training(player, timeZone));
    }

    @Operation(summary = "Opens the register screen: the gym, its machines and the prefill of every exercise")
    @GetMapping(TrainingRoutes.REGISTER)
    public ResponseEntity<RegisterResponse> getRegister(
            @RequestParam(required = false) @Nullable @Size(max = 60) String gym,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(registerService.register(player, gym, timeZone));
    }
}
