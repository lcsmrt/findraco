package com.lcs.daruma.profile.controller;

import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.profile.model.Animal;
import com.lcs.daruma.profile.request.UpdateCompanionRequest;
import com.lcs.daruma.profile.response.ProfileDetailResponse;
import com.lcs.daruma.profile.response.ProfileResponse;
import com.lcs.daruma.profile.service.ProfileReadService;
import com.lcs.daruma.profile.service.ProfileService;
import com.lcs.daruma.shared.security.CurrentPlayer;
import com.lcs.daruma.shared.security.PlayerRef;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Profile")
public class ProfileController {

    private final ProfileService profileService;
    private final ProfileReadService profileReadService;

    public ProfileController(ProfileService profileService, ProfileReadService profileReadService) {
        this.profileService = profileService;
        this.profileReadService = profileReadService;
    }

    @Operation(
            summary = "Reads Perfil: birth date, sex, companion, the targets in force and the latest weight and VO2max")
    @GetMapping(ProfileRoutes.PROFILE)
    public ResponseEntity<ProfileDetailResponse> getProfile(
            @RequestHeader(name = PlayerZones.HEADER, required = false) String timeZone,
            @CurrentPlayer PlayerRef player) {
        return ResponseEntity.ok(profileReadService.profile(player, timeZone));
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
