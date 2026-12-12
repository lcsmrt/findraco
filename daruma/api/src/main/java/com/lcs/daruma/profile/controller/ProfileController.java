package com.lcs.daruma.profile.controller;

import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.profile.model.Animal;
import com.lcs.daruma.profile.model.TargetsCommand;
import com.lcs.daruma.profile.model.Vo2Source;
import com.lcs.daruma.profile.request.RecordVo2maxRequest;
import com.lcs.daruma.profile.request.RecordWeightRequest;
import com.lcs.daruma.profile.request.UpdateCompanionRequest;
import com.lcs.daruma.profile.request.UpdateProfileRequest;
import com.lcs.daruma.profile.request.UpdateTargetsRequest;
import com.lcs.daruma.profile.response.ProfileDetailResponse;
import com.lcs.daruma.profile.response.ProfileResponse;
import com.lcs.daruma.profile.response.TargetsResponse;
import com.lcs.daruma.profile.response.Vo2maxResponse;
import com.lcs.daruma.profile.response.WeightResponse;
import com.lcs.daruma.profile.service.MeasurementService;
import com.lcs.daruma.profile.service.ProfileReadService;
import com.lcs.daruma.profile.service.ProfileService;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Profile")
public class ProfileController {

    private final ProfileService profileService;
    private final ProfileReadService profileReadService;
    private final MeasurementService measurementService;
    private final Clock clock;

    public ProfileController(
            ProfileService profileService,
            ProfileReadService profileReadService,
            MeasurementService measurementService,
            Clock clock) {
        this.profileService = profileService;
        this.profileReadService = profileReadService;
        this.measurementService = measurementService;
        this.clock = clock;
    }

    @Operation(
            summary = "Reads Perfil: birth date, sex, companion, the targets in force and the latest weight and VO2max")
    @GetMapping(ProfileRoutes.PROFILE)
    public ResponseEntity<ProfileDetailResponse> getProfile(
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(profileReadService.profile(player, timeZone));
    }

    @Operation(summary = "Saves the birth date and the sex; only what is sent changes")
    @PutMapping(ProfileRoutes.PROFILE)
    public ResponseEntity<ProfileResponse> updateProfile(
            @RequestBody @Valid UpdateProfileRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(profileService.configure(
                player,
                request.birthDate(),
                request.sex(),
                null,
                PlayerZones.parse(timeZone).orElse(null),
                clock.instant()));
    }

    @Operation(summary = "Saves the targets from this week's first day; only what is sent changes")
    @PutMapping(ProfileRoutes.TARGETS)
    public ResponseEntity<TargetsResponse> updateTargets(
            @RequestBody @Valid UpdateTargetsRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        Map<DayOfWeek, LocalTime> wake = new EnumMap<>(DayOfWeek.class);
        if (request.wake() != null) {
            wake.putAll(request.wake());
        }
        return ResponseEntity.ok(profileService.setTargets(
                player,
                new TargetsCommand(null, request.trainingPerWeek(), request.readingDaysPerWeek(), wake),
                PlayerZones.parse(timeZone).orElse(null),
                clock.instant()));
    }

    @Operation(summary = "Records the body weight of a day (default: today); a later record of the day replaces it")
    @PostMapping(ProfileRoutes.WEIGHT)
    public ResponseEntity<WeightResponse> recordWeight(
            @RequestBody @Valid RecordWeightRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(measurementService.recordWeight(
                player,
                request.day(),
                request.kg(),
                PlayerZones.parse(timeZone).orElse(null),
                NightSource.PWA,
                clock.instant()));
    }

    @Operation(summary = "Records a VO2max of a day (default: today): a value, or a Cooper distance to convert")
    @PostMapping(ProfileRoutes.VO2MAX)
    public ResponseEntity<Vo2maxResponse> recordVo2max(
            @RequestBody @Valid RecordVo2maxRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(measurementService.recordVo2max(
                player,
                request.day(),
                Vo2Source.parse(request.source()).orElseThrow(),
                request.value(),
                request.cooperDistanceMeters(),
                PlayerZones.parse(timeZone).orElse(null),
                NightSource.PWA,
                clock.instant()));
    }

    @Operation(summary = "Chooses the companion: cat or dog")
    @PutMapping(ProfileRoutes.COMPANION)
    public ResponseEntity<ProfileResponse> chooseCompanion(
            @RequestBody @Valid UpdateCompanionRequest request,
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        Animal animal = Animal.ofColumn(request.companion());
        return ResponseEntity.ok(profileService.setCompanion(
                player, animal, PlayerZones.parse(timeZone).orElse(null)));
    }
}
