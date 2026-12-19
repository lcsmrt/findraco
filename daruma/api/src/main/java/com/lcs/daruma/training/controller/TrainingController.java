package com.lcs.daruma.training.controller;

import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.training.model.RecordWorkoutCommand;
import com.lcs.daruma.training.model.WorkoutSetEntry;
import com.lcs.daruma.training.request.CreateGymRequest;
import com.lcs.daruma.training.request.CreateMachineRequest;
import com.lcs.daruma.training.request.RecordWorkoutRequest;
import com.lcs.daruma.training.request.SaveEquivalenceRequest;
import com.lcs.daruma.training.request.UpdateMachineRequest;
import com.lcs.daruma.training.response.EquivalenceResponse;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.MachineResponse;
import com.lcs.daruma.training.response.RegisterResponse;
import com.lcs.daruma.training.response.TrainingResponse;
import com.lcs.daruma.training.response.WorkoutSavedResponse;
import com.lcs.daruma.training.service.EquivalenceService;
import com.lcs.daruma.training.service.MachineService;
import com.lcs.daruma.training.service.RegisterService;
import com.lcs.daruma.training.service.TrainingConfigService;
import com.lcs.daruma.training.service.TrainingReadService;
import com.lcs.daruma.training.service.WorkoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Training")
public class TrainingController {

    private final TrainingReadService trainingReadService;
    private final RegisterService registerService;
    private final WorkoutService workoutService;
    private final TrainingConfigService configService;
    private final MachineService machineService;
    private final EquivalenceService equivalenceService;

    public TrainingController(
            TrainingReadService trainingReadService,
            RegisterService registerService,
            WorkoutService workoutService,
            TrainingConfigService configService,
            MachineService machineService,
            EquivalenceService equivalenceService) {
        this.trainingReadService = trainingReadService;
        this.registerService = registerService;
        this.workoutService = workoutService;
        this.configService = configService;
        this.machineService = machineService;
        this.equivalenceService = equivalenceService;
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

    /** Answers 200 even for a first record: a retry with the same idempotency key answers the stored workout. */
    @Operation(summary = "Records a workout (or corrects it) and answers it with the equivalences to confirm")
    @PostMapping(TrainingRoutes.WORKOUTS)
    public ResponseEntity<WorkoutSavedResponse> recordWorkout(
            @RequestBody @Valid RecordWorkoutRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(workoutService.recordFromApp(
                player,
                new RecordWorkoutCommand(
                        null,
                        request.day(),
                        request.gym(),
                        request.routine(),
                        request.minutes(),
                        request.effort(),
                        request.sets().stream()
                                .map(set -> new WorkoutSetEntry(
                                        set.exercise(),
                                        set.machineId(),
                                        null,
                                        set.addedKg(),
                                        set.sets(),
                                        set.reps(),
                                        set.unilateral(),
                                        set.warmup()))
                                .toList(),
                        request.idempotencyKey(),
                        PlayerZones.parse(timeZone).orElse(null),
                        NightSource.PWA)));
    }

    /** Answers 200 even for a new gym: a name that already exists answers that gym with its machines. */
    @Operation(summary = "Creates a gym by name, or answers the one that already has it")
    @PostMapping(TrainingRoutes.GYMS)
    public ResponseEntity<GymResponse> createGym(
            @RequestBody @Valid CreateGymRequest request, @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(configService.createGym(player, request.name()));
    }

    @Operation(summary = "Creates a machine of an exercise in a gym, with its base weight")
    @PostMapping(TrainingRoutes.MACHINES)
    public ResponseEntity<MachineResponse> createMachine(
            @RequestBody @Valid CreateMachineRequest request, @CurrentPlayer PlayerRef player) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(machineService.create(
                        player, request.gym(), request.exercise(), request.name(), request.baseKg()));
    }

    @Operation(summary = "Renames a machine and changes its base weight")
    @PatchMapping(TrainingRoutes.MACHINE)
    public ResponseEntity<MachineResponse> updateMachine(
            @PathVariable long id, @RequestBody @Valid UpdateMachineRequest request, @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(machineService.update(player, id, request.name(), request.baseKg()));
    }

    @Operation(summary = "Stores the de-para between two machines of one exercise, replacing the pair's earlier one")
    @PutMapping(TrainingRoutes.EQUIVALENCES)
    public ResponseEntity<EquivalenceResponse> saveEquivalence(
            @RequestBody @Valid SaveEquivalenceRequest request, @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(equivalenceService.save(player, request));
    }
}
